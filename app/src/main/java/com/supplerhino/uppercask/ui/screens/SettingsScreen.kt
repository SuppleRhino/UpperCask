package com.supplerhino.uppercask.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.supplerhino.uppercask.data.AppData
import com.supplerhino.uppercask.data.BackupCodec
import com.supplerhino.uppercask.data.SUPPORTED_CURRENCIES
import com.supplerhino.uppercask.data.ThemeMode
import com.supplerhino.uppercask.data.currencyName
import com.supplerhino.uppercask.ui.components.BrandMark
import com.supplerhino.uppercask.ui.components.LedgerPanel
import com.supplerhino.uppercask.ui.components.ConfirmDialog
import com.supplerhino.uppercask.ui.components.PosterTitle
import com.supplerhino.uppercask.ui.components.PrimaryButton
import com.supplerhino.uppercask.ui.components.UpperCaskChip
import com.supplerhino.uppercask.ui.components.UpperCaskTextField
import com.supplerhino.uppercask.ui.components.Rule
import com.supplerhino.uppercask.ui.components.SecondaryButton
import com.supplerhino.uppercask.ui.components.SectionLabel
import com.supplerhino.uppercask.ui.theme.AlegreyaSans
import com.supplerhino.uppercask.ui.theme.MrsSaintDelafield
import com.supplerhino.uppercask.ui.theme.LocalUpperCaskPalette

private const val APP_VERSION = "0.1.0"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    data: AppData,
    onSaveProfile: (String, String) -> Unit,
    onSetTheme: (ThemeMode) -> Unit,
    onExportTo: (android.net.Uri) -> Unit,
    onImportFrom: (android.net.Uri) -> Unit,
    onEraseLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalUpperCaskPalette.current
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(BackupCodec.MIME_TYPE),
    ) { uri ->
        if (uri != null) onExportTo(uri)
    }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) onImportFrom(uri)
    }

    var tasterName by rememberSaveable { mutableStateOf(data.settings.tasterName) }
    var currency by rememberSaveable { mutableStateOf(data.settings.currency) }
    var currencyMenuOpen by remember { mutableStateOf(false) }
    var confirmErase by remember { mutableStateOf(false) }

    // Keep local fields in step after a backup is restored or the profile is saved.
    LaunchedEffect(data.settings.tasterName, data.settings.currency) {
        tasterName = data.settings.tasterName
        currency = data.settings.currency
    }

    val profileDirty = tasterName.trim() != data.settings.tasterName || currency != data.settings.currency
    val hasLibrary = data.logs.isNotEmpty()
    val photoCount = data.logs.count { !it.labelPhoto.isNullOrBlank() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        item(key = "header") {
            Column {
                BrandMark()
                Spacer(Modifier.height(28.dp))
                PosterTitle(
                    title = "House rules",
                    meta = "v$APP_VERSION  ·  ${plural(data.logs.size, "log")}  ·  ${plural(photoCount, "label photo")}",
                )
            }
        }

        // ---------------------------------------------------------------------
        // Profile
        // ---------------------------------------------------------------------
        item(key = "profile") {
            LedgerPanel(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                SettingsSection("Profile")
                if (data.settings.tasterName.isNotBlank()) {
                    Text(
                        text = data.settings.tasterName,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = MrsSaintDelafield,
                            fontWeight = FontWeight.Normal,
                            fontSize = 38.sp,
                            lineHeight = 40.sp,
                        ),
                        color = c.wax,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                UpperCaskTextField(
                    value = tasterName,
                    onValueChange = { if (it.length <= 80) tasterName = it },
                    label = "Taster name",
                    placeholder = "e.g. Dean",
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(14.dp))
                SectionLabel("Currency")
                Spacer(Modifier.height(6.dp))
                Box {
                    Surface(
                        onClick = { currencyMenuOpen = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RectangleShape,
                        color = c.panel,
                        border = BorderStroke(2.dp, c.ink),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = currency,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = AlegreyaSans, fontWeight = FontWeight.Bold),
                                color = c.ink,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = currencyName(currency),
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.inkMuted,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Change currency",
                                tint = c.ink,
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = currencyMenuOpen,
                        onDismissRequest = { currencyMenuOpen = false },
                        modifier = Modifier.widthIn(min = 248.dp),
                    ) {
                        SUPPORTED_CURRENCIES.forEach { (code, name) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "$code · $name",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = c.ink,
                                    )
                                },
                                trailingIcon = if (code == currency) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = c.wax,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                } else {
                                    null
                                },
                                onClick = {
                                    currency = code
                                    currencyMenuOpen = false
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    text = if (profileDirty) "Save profile" else "Saved",
                    onClick = { onSaveProfile(tasterName, currency) },
                    enabled = profileDirty,
                    icon = if (profileDirty) null else Icons.Rounded.Check,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            }
        }

        // ---------------------------------------------------------------------
        // Appearance
        // ---------------------------------------------------------------------
        item(key = "appearance") {
            LedgerPanel(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                SettingsSection("Appearance")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeMode.entries.forEach { mode ->
                        UpperCaskChip(
                            text = mode.label,
                            selected = data.settings.theme == mode,
                            onClick = { if (data.settings.theme != mode) onSetTheme(mode) },
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = when (data.settings.theme) {
                        ThemeMode.SYSTEM -> "Follows your phone."
                        ThemeMode.LIGHT -> "Honey oak staves with cream paper labels."
                        ThemeMode.DARK -> "Charred oak staves with copper accents."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkMuted,
                )
            }
            }
        }

        // ---------------------------------------------------------------------
        // Backup
        // ---------------------------------------------------------------------
        item(key = "backup") {
            LedgerPanel(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                SettingsSection("Backup")
                Text(
                    text = "Logs and label photos travel together in one file. Save it here, then import it on the new phone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.inkMuted,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${plural(data.logs.size, "log").uppercase()}  ·  ${plural(photoCount, "photo").uppercase()}  ·  JSON v${BackupCodec.FORMAT_VERSION}",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.ink,
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    text = "Export backup",
                    onClick = { exportLauncher.launch(BackupCodec.defaultFileName()) },
                    icon = Icons.Rounded.Save,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                SecondaryButton(
                    text = "Import backup",
                    onClick = { importLauncher.launch(arrayOf("*/*")) },
                    icon = Icons.Rounded.FolderOpen,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Importing replaces the shelf on this device. You'll be asked to confirm.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkMuted,
                )
            }
            }
        }

        // ---------------------------------------------------------------------
        // Start over
        // ---------------------------------------------------------------------
        item(key = "erase") {
            LedgerPanel(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                SettingsSection("Start over")
                Text(
                    text = "Erase every log, note and label photo. Profile and appearance stay.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.inkMuted,
                )
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = { confirmErase = true },
                    enabled = hasLibrary,
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        tint = if (hasLibrary) c.wax else c.inkMuted,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ERASE LIBRARY",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = AlegreyaSans,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                        ),
                        color = if (hasLibrary) c.wax else c.inkMuted,
                    )
                }
                if (!hasLibrary) {
                    Text(
                        text = "Nothing to erase yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkMuted,
                    )
                }
            }
            }
        }

        item(key = "footer") {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Rule(color = c.onWood.copy(alpha = 0.5f))
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "UPPERCASK v$APP_VERSION  ·  LOCAL ONLY  ·  NO ACCOUNT  ·  NO CLOUD  ·  NO INTERNET PERMISSION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 18.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    ),
                    color = c.onWood,
                )
            }
        }
    }

    if (confirmErase) {
        ConfirmDialog(
            title = "Erase your library?",
            message = "This removes ${plural(data.logs.size, "log")} and ${plural(photoCount, "label photo")} from this device. This can't be undone.",
            confirmLabel = "Erase everything",
            destructive = true,
            onConfirm = {
                confirmErase = false
                onEraseLibrary()
            },
            onDismiss = { confirmErase = false },
        )
    }
}

/** "1 log" / "0 logs"; keeps metadata lines grammatical at every count. */
private fun plural(count: Int, noun: String): String = "$count $noun${if (count == 1) "" else "s"}"

@Composable
private fun SettingsSection(title: String) {
    val c = LocalUpperCaskPalette.current
    Column {
        Text(
            text = title.uppercase(LocalLocale.current.platformLocale),
            style = MaterialTheme.typography.headlineSmall,
            color = c.ink,
        )
        Spacer(Modifier.height(10.dp))
        Rule(color = c.ink)
        Spacer(Modifier.height(14.dp))
    }
}
