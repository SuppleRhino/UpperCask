package com.supplerhino.uppercask.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.LocalDate
import java.util.Base64

@Serializable
data class BackupEnvelope(
    val app: String = BackupCodec.APP_ID,
    val formatVersion: Int = BackupCodec.FORMAT_VERSION,
    val exportedAt: String = Instant.now().toString(),
    val data: AppData = AppData(),
    /** Label photo file name -> base64-encoded JPEG bytes. */
    val photos: Map<String, String> = emptyMap(),
)

/**
 * Serializes, parses and validates UpperCask data.
 *
 * A backup file is a JSON envelope holding every whiskey log plus any label photos
 * (base64 encoded, keyed by their private file names). Keeping this code free of
 * Android types makes the import rules easy to test on the JVM.
 */
object BackupCodec {

    const val APP_ID = "uppercask"
    const val FORMAT_VERSION = 2
    const val MIME_TYPE = "application/json"
    const val MAX_BYTES = 96 * 1024 * 1024
    /** Maximum decoded size of a single label photo, shared with PhotoStore. */
    const val MAX_PHOTO_BYTES = 6 * 1024 * 1024

    private const val MAX_LOGS = 10_000
    private const val MAX_NAME = 200
    private const val MAX_SHORT_TEXT = 200
    private const val MAX_LONG_TEXT = 20_000
    private const val MAX_TAGS = 40
    private const val MAX_TAG_LENGTH = 40
    private const val MAX_CASKS = 30
    private const val MAX_CASK_LENGTH = 60
    private val ID_PATTERN = Regex("^[A-Za-z0-9_-]{1,64}$")
    private val PHOTO_NAME_PATTERN = Regex("^[A-Za-z0-9_-]{1,80}\\.jpg$")

    class BackupException(message: String) : Exception(message)

    private val backupJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
        isLenient = false
    }

    private val storedJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = false
    }

    fun defaultFileName(date: LocalDate = LocalDate.now()): String = "uppercask-backup-$date.json"

    fun encodeBackup(
        data: AppData,
        photos: Map<String, String> = emptyMap(),
        exportedAt: String = Instant.now().toString(),
    ): String {
        val envelope = BackupEnvelope(
            exportedAt = exportedAt,
            data = data.copy(schemaVersion = CURRENT_SCHEMA_VERSION),
            photos = photos,
        )
        return backupJson.encodeToString(BackupEnvelope.serializer(), envelope)
    }

    /** Parses and validates a backup file. Throws [BackupException] with a user-facing message. */
    fun decodeBackup(text: String): BackupEnvelope {
        if (text.isBlank()) throw BackupException("That file is empty.")
        val envelope = try {
            backupJson.decodeFromString(BackupEnvelope.serializer(), text)
        } catch (_: Exception) {
            throw BackupException("That file isn't an UpperCask backup, or it's damaged.")
        }
        if (envelope.app != APP_ID) {
            throw BackupException("That file isn't an UpperCask backup.")
        }
        if (envelope.formatVersion > FORMAT_VERSION) {
            throw BackupException("This backup was made by a newer version of UpperCask. Update the app, then try again.")
        }
        if (envelope.formatVersion < FORMAT_VERSION) {
            throw BackupException("This backup was made by an older version of UpperCask and can't be restored.")
        }

        // Validate every photo before touching the library.
        val validatedPhotos = LinkedHashMap<String, String>()
        envelope.photos.forEach { (rawName, rawBase64) ->
            val name = rawName.trim()
            if (!PHOTO_NAME_PATTERN.matches(name)) {
                throw BackupException("This backup contains an invalid photo reference.")
            }
            val bytes = try {
                Base64.getDecoder().decode(rawBase64)
            } catch (_: Exception) {
                throw BackupException("A label photo in this backup is damaged.")
            }
            if (bytes.isEmpty() || bytes.size > MAX_PHOTO_BYTES) {
                throw BackupException("A label photo in this backup is damaged.")
            }
            validatedPhotos[name] = rawBase64
        }

        val clean = sanitize(envelope.data, validatedPhotos.keys)

        // Only keep photos that a surviving log actually points at.
        val usedPhotos = LinkedHashMap<String, String>()
        clean.logs.forEach { log ->
            val name = log.labelPhoto ?: return@forEach
            validatedPhotos[name]?.let { usedPhotos[name] = it }
        }

        return envelope.copy(
            formatVersion = FORMAT_VERSION,
            data = clean,
            photos = usedPhotos,
        )
    }

    fun encodeStored(data: AppData): String =
        storedJson.encodeToString(AppData.serializer(), data.copy(schemaVersion = CURRENT_SCHEMA_VERSION))

    /** Parses the app's private data file. Throws [BackupException] when it cannot be trusted. */
    fun decodeStored(text: String, availablePhotos: Set<String> = emptySet()): AppData {
        if (text.isBlank()) throw BackupException("The saved file is empty.")
        val data = try {
            storedJson.decodeFromString(AppData.serializer(), text)
        } catch (_: Exception) {
            throw BackupException("The saved file isn't valid UpperCask data.")
        }
        return sanitize(data, availablePhotos)
    }

    /**
     * Checks limits and repairs cosmetic issues (padding, unknown photo links, rating
     * precision) without silently dropping whole logs. Structural problems fail loudly.
     */
    fun sanitize(data: AppData, availablePhotos: Set<String> = emptySet()): AppData {
        if (data.schemaVersion > CURRENT_SCHEMA_VERSION) {
            throw BackupException("This data was made by a newer version of UpperCask. Update the app, then try again.")
        }
        if (data.schemaVersion < CURRENT_SCHEMA_VERSION) {
            throw BackupException("This data uses an older UpperCask format that can't be restored.")
        }
        if (data.logs.size > MAX_LOGS) throw BackupException("This backup has too many whiskey logs.")

        val seenIds = HashSet<String>()
        val now = System.currentTimeMillis()
        val logs = data.logs.map { raw ->
            val id = raw.id.trim()
            if (!ID_PATTERN.matches(id)) {
                throw BackupException("This backup contains an invalid log ID.")
            }
            if (!seenIds.add(id)) {
                throw BackupException("This backup contains two entries with the same ID.")
            }
            val name = raw.name.trim()
            val brand = raw.brand.trim()
            if (name.isEmpty()) throw BackupException("Every whiskey in a backup needs a name.")
            if (brand.isEmpty()) throw BackupException("Every whiskey in a backup needs a brand name.")
            if (name.length > MAX_NAME || brand.length > MAX_NAME) {
                throw BackupException("A whiskey name in this backup is too long.")
            }
            val age = raw.ageYears
            if (age != null && age !in 0..100) throw BackupException("A whiskey age is outside the supported range.")
            val abv = raw.abv
            if (abv != null && (!abv.isFinite() || abv < 0.0 || abv > 100.0)) {
                throw BackupException("A whiskey's ABV is outside the supported range.")
            }
            val price = raw.priceAmount
            if (price != null && (!price.isFinite() || price < 0.0 || price > 10_000_000.0)) {
                throw BackupException("A price in this backup is outside the supported range.")
            }
            if (!raw.rating.isFinite() || raw.rating < 0.1 || raw.rating > 10.0) {
                throw BackupException("A rating in this backup is outside the 0 to 10 range.")
            }

            val requestedPhoto = raw.labelPhoto?.trim()?.takeIf { it.isNotEmpty() }
            val photo = requestedPhoto?.takeIf { PHOTO_NAME_PATTERN.matches(it) && it in availablePhotos }

            raw.copy(
                id = id,
                labelPhoto = photo,
                brand = brand,
                name = name,
                country = raw.country.trim().take(MAX_SHORT_TEXT),
                region = raw.region.trim().take(MAX_SHORT_TEXT),
                colour = raw.colour?.coerceIn(0, 100),
                legs = raw.legs?.coerceIn(0, 100),
                noseTags = cleanTags(raw.noseTags, MAX_TAGS, MAX_TAG_LENGTH),
                flavourTags = cleanTags(raw.flavourTags, MAX_TAGS, MAX_TAG_LENGTH),
                caskTypes = cleanTags(raw.caskTypes, MAX_CASKS, MAX_CASK_LENGTH),
                rating = snapToTenth(raw.rating),
                notes = raw.notes.trim().take(MAX_LONG_TEXT),
                createdAt = if (raw.createdAt > 0) raw.createdAt else now,
                updatedAt = if (raw.updatedAt > 0) raw.updatedAt else now,
            )
        }

        val currency = data.settings.currency.takeIf { code -> SUPPORTED_CURRENCIES.any { it.first == code } } ?: "USD"
        val settings = data.settings.copy(
            tasterName = data.settings.tasterName.trim().take(80),
            currency = currency,
        )

        return AppData(
            schemaVersion = CURRENT_SCHEMA_VERSION,
            logs = logs,
            settings = settings,
        )
    }

    private fun cleanTags(values: List<String>, limit: Int, maxLength: Int): List<String> =
        values.map { it.trim().take(maxLength) }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(limit)
}
