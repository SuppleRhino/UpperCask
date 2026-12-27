package com.supplerhino.uppercask

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.supplerhino.uppercask.data.AppData
import com.supplerhino.uppercask.data.BackupCodec
import com.supplerhino.uppercask.data.CURRENT_SCHEMA_VERSION
import com.supplerhino.uppercask.data.LocalStore
import com.supplerhino.uppercask.data.PhotoStore
import com.supplerhino.uppercask.data.SUPPORTED_CURRENCIES
import com.supplerhino.uppercask.data.ThemeMode
import com.supplerhino.uppercask.data.WhiskeyLog
import com.supplerhino.uppercask.data.snapToTenth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class ImportPreview(
    val data: AppData,
    val exportedAt: String,
    /** Label photo file name -> base64 JPEG, already validated by BackupCodec. */
    val photos: Map<String, String>,
)

data class UpperCaskUiState(
    val data: AppData = AppData(),
    val isLoading: Boolean = true,
    val pendingImport: ImportPreview? = null,
    val importError: String? = null,
    /** Non-null while a backup is being packed, read or restored; blocks duplicate taps. */
    val busyMessage: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val store = LocalStore(application)
    private val photos = PhotoStore(application)
    private val writeMutex = Mutex()

    private val _uiState = MutableStateFlow(UpperCaskUiState())
    val uiState: StateFlow<UpperCaskUiState> = _uiState.asStateFlow()

    /** One-shot snackbar messages. A channel keeps messages queued until the UI is ready. */
    private val _events = Channel<String>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            writeMutex.withLock {
                val loaded = store.load()
                _uiState.update { it.copy(data = loaded.data, isLoading = false) }
                if (loaded.notice == null) {
                    // Tidy up any draft photos left behind by an interrupted add flow.
                    withContext(Dispatchers.IO) {
                        photos.cleanupExcept(loaded.data.logs.mapNotNull { it.labelPhoto }.toSet())
                    }
                } else {
                    _events.send(loaded.notice)
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Whiskey logs
    // -------------------------------------------------------------------------

    fun saveLog(input: WhiskeyLog) {
        // Defensive guards mirror the form's required fields; the UI explains any gaps.
        if (input.name.isBlank() || input.brand.isBlank() || input.rating < 0.1) return
        viewModelScope.launch {
            writeMutex.withLock {
                val data = _uiState.value.data
                val existing = data.logs.firstOrNull { it.id == input.id }
                val now = System.currentTimeMillis()
                val saved = input.copy(
                    brand = input.brand.trim(),
                    name = input.name.trim(),
                    country = input.country.trim(),
                    region = input.region.trim(),
                    colour = input.colour?.coerceIn(0, 100),
                    legs = input.legs?.coerceIn(0, 100),
                    noseTags = cleanTags(input.noseTags, 40, 40),
                    flavourTags = cleanTags(input.flavourTags, 40, 40),
                    caskTypes = cleanTags(input.caskTypes, 30, 60),
                    rating = snapToTenth(input.rating),
                    notes = input.notes.trim(),
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now,
                )
                val updated = if (existing == null) {
                    data.copy(logs = data.logs + saved)
                } else {
                    data.copy(logs = data.logs.map { if (it.id == saved.id) saved else it })
                }
                try {
                    store.save(updated)
                    _uiState.update { it.copy(data = updated) }
                    val oldPhoto = existing?.labelPhoto
                    if (!oldPhoto.isNullOrBlank() && oldPhoto != saved.labelPhoto) {
                        photos.delete(oldPhoto)
                    }
                } catch (_: Exception) {
                    _events.send("Couldn't save your changes. Please try again.")
                }
            }
        }
    }

    fun deleteLog(logId: String) {
        mutate(successMessage = "Log deleted.", cleanupPhotos = true) { data ->
            data.copy(logs = data.logs.filterNot { it.id == logId })
        }
    }

    fun toggleFavorite(logId: String) {
        mutate { data ->
            val now = System.currentTimeMillis()
            data.copy(
                logs = data.logs.map { log ->
                    if (log.id == logId) log.copy(isFavorite = !log.isFavorite, updatedAt = now) else log
                },
            )
        }
    }

    fun setColour(logId: String, colour: Int) {
        mutate { data ->
            val now = System.currentTimeMillis()
            data.copy(
                logs = data.logs.map { log ->
                    if (log.id == logId) log.copy(colour = colour.coerceIn(0, 100), updatedAt = now) else log
                },
            )
        }
    }

    // -------------------------------------------------------------------------
    // Settings and library management
    // -------------------------------------------------------------------------

    fun saveProfile(tasterName: String, currency: String) {
        val safeCurrency = currency.takeIf { code -> SUPPORTED_CURRENCIES.any { it.first == code } } ?: "USD"
        mutate("Profile saved.") { data ->
            data.copy(
                settings = data.settings.copy(
                    tasterName = tasterName.trim().take(80),
                    currency = safeCurrency,
                ),
            )
        }
    }

    fun setTheme(theme: ThemeMode) {
        mutate { data ->
            data.copy(settings = data.settings.copy(theme = theme))
        }
    }

    fun eraseLibrary() {
        mutate(successMessage = "Library erased.", cleanupPhotos = true) { data ->
            // Keep the taster's name, currency and appearance so the app still feels theirs.
            data.copy(logs = emptyList())
        }
    }

    // -------------------------------------------------------------------------
    // Backup export and import
    // -------------------------------------------------------------------------

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyMessage = "Packing logs and photos…") }
            try {
                val result = writeMutex.withLock {
                    val snapshot = _uiState.value.data
                    // Photo files are read and base64-encoded off the main thread; large
                    // libraries would otherwise hitch the UI for a noticeable moment.
                    val photoData = withContext(Dispatchers.IO) {
                        val map = LinkedHashMap<String, String>()
                        snapshot.logs.forEach { log ->
                            val name = log.labelPhoto ?: return@forEach
                            photos.readBase64(name)?.let { map[name] = it }
                        }
                        map
                    }
                    val text = withContext(Dispatchers.IO) {
                        BackupCodec.encodeBackup(snapshot, photoData)
                    }
                    store.writeToUri(uri, text)
                    snapshot.logs.size to photoData.size
                }
                _events.send(
                    "Backup saved: ${result.first} log${if (result.first == 1) "" else "s"} and ${result.second} label photo${if (result.second == 1) "" else "s"}.",
                )
            } catch (_: Exception) {
                _events.send("Couldn't save the backup. Try choosing another location.")
            } finally {
                _uiState.update { it.copy(busyMessage = null) }
            }
        }
    }

    fun prepareImport(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyMessage = "Reading backup…") }
            try {
                val envelope = withContext(Dispatchers.IO) {
                    val text = store.readFromUri(uri)
                    BackupCodec.decodeBackup(text)
                }
                _uiState.update {
                    it.copy(
                        pendingImport = ImportPreview(
                            data = envelope.data,
                            exportedAt = envelope.exportedAt,
                            photos = envelope.photos,
                        ),
                        importError = null,
                        busyMessage = null,
                    )
                }
            } catch (error: BackupCodec.BackupException) {
                _uiState.update {
                    it.copy(
                        importError = error.message ?: "That backup couldn't be read.",
                        busyMessage = null,
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        importError = "That file couldn't be opened. Try choosing it again.",
                        busyMessage = null,
                    )
                }
            }
        }
    }

    fun confirmImport() {
        val preview = _uiState.value.pendingImport ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(busyMessage = "Restoring backup…") }
            writeMutex.withLock {
                val previous = _uiState.value.data
                try {
                    val clean = preview.data.copy(schemaVersion = CURRENT_SCHEMA_VERSION)
                    val neededPhotos = clean.logs.mapNotNull { it.labelPhoto }.toSet()
                    for (name in neededPhotos) {
                        val base64 = preview.photos[name] ?: continue
                        val written = photos.writeBase64(name, base64)
                        if (!written) throw java.io.IOException("Couldn't write label photo $name")
                    }
                    store.save(clean)
                    photos.cleanupExcept(neededPhotos)
                    _uiState.update { it.copy(data = clean, pendingImport = null, busyMessage = null) }
                    _events.send(
                        "Backup restored: ${clean.logs.size} log${if (clean.logs.size == 1) "" else "s"} and ${neededPhotos.size} label photo${if (neededPhotos.size == 1) "" else "s"}.",
                    )
                } catch (_: Exception) {
                    // Leave the existing library untouched and remove any photos written
                    // for the failed restore before reporting the failure.
                    photos.cleanupExcept(previous.logs.mapNotNull { it.labelPhoto }.toSet())
                    _uiState.update {
                        it.copy(
                            pendingImport = null,
                            importError = "The backup is valid, but it couldn't be saved on this device. Nothing was changed.",
                            busyMessage = null,
                        )
                    }
                }
            }
        }
    }

    fun cancelImport() {
        _uiState.update { it.copy(pendingImport = null) }
    }

    fun dismissImportError() {
        _uiState.update { it.copy(importError = null) }
    }

    // -------------------------------------------------------------------------

    private fun mutate(
        successMessage: String? = null,
        cleanupPhotos: Boolean = false,
        transform: (AppData) -> AppData,
    ) {
        viewModelScope.launch {
            writeMutex.withLock {
                val updated = transform(_uiState.value.data).copy(schemaVersion = CURRENT_SCHEMA_VERSION)
                try {
                    store.save(updated)
                    _uiState.update { it.copy(data = updated) }
                    if (cleanupPhotos) {
                        photos.cleanupExcept(updated.logs.mapNotNull { it.labelPhoto }.toSet())
                    }
                    successMessage?.let { _events.send(it) }
                } catch (_: Exception) {
                    _events.send("Couldn't save your changes. Please try again.")
                }
            }
        }
    }

    private fun cleanTags(values: List<String>, limit: Int, maxLength: Int): List<String> =
        values.map { it.trim().take(maxLength) }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(limit)
}
