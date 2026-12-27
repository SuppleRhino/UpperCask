package com.supplerhino.uppercask.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Liquor
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.supplerhino.uppercask.data.AppData
import com.supplerhino.uppercask.data.CASK_OPTIONS
import com.supplerhino.uppercask.data.FLAVOUR_GROUPS
import com.supplerhino.uppercask.data.NOSE_GROUPS
import com.supplerhino.uppercask.data.PhotoStore
import com.supplerhino.uppercask.data.PriceMode
import com.supplerhino.uppercask.data.SUGGESTED_FLAVOUR_TAGS
import com.supplerhino.uppercask.data.SUGGESTED_NOSE_TAGS
import com.supplerhino.uppercask.data.TagGroup
import com.supplerhino.uppercask.data.WhiskeyLog
import com.supplerhino.uppercask.data.WhiskeyType
import com.supplerhino.uppercask.data.colourLabel
import com.supplerhino.uppercask.data.customTags
import com.supplerhino.uppercask.data.formatDecimal
import com.supplerhino.uppercask.data.formatScore
import com.supplerhino.uppercask.data.legsLabel
import com.supplerhino.uppercask.data.snapToTenth
import com.supplerhino.uppercask.ui.components.ColourCompareDialog
import com.supplerhino.uppercask.ui.components.ColourGradientSlider
import com.supplerhino.uppercask.ui.components.ColourSwatch
import com.supplerhino.uppercask.ui.components.ConfirmDialog
import com.supplerhino.uppercask.ui.components.EmptyState
import com.supplerhino.uppercask.ui.components.LedgerPanel
import com.supplerhino.uppercask.ui.components.LedgerSlider
import com.supplerhino.uppercask.ui.components.LedgerToggle
import com.supplerhino.uppercask.ui.components.PrimaryButton
import com.supplerhino.uppercask.ui.components.UpperCaskChip
import com.supplerhino.uppercask.ui.components.UpperCaskTextField
import com.supplerhino.uppercask.ui.components.UpperCaskTopBar
import com.supplerhino.uppercask.ui.components.Rule
import com.supplerhino.uppercask.ui.components.SecondaryButton
import com.supplerhino.uppercask.ui.components.SquareIconButton
import com.supplerhino.uppercask.ui.components.WhiskeyImage
import com.supplerhino.uppercask.ui.components.numericKeyboard
import com.supplerhino.uppercask.ui.theme.AlegreyaSans
import com.supplerhino.uppercask.ui.theme.LocalUpperCaskPalette
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

private const val TAG_SEPARATOR = "\u001F"

/** LazyColumn item positions, used to jump to the first invalid section on save. */
private object FormItem {
    const val LABEL_CARD = 2
    const val CASK_CARD = 6
    const val RATING_CARD = 11
}

/** One unmet requirement, named the way the user sees it in the form. */
private data class FormIssue(val label: String, val itemIndex: Int)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LogFormScreen(
    logId: String?,
    data: AppData,
    onBack: () -> Unit,
    onSave: (WhiskeyLog) -> Unit,
    modifier: Modifier = Modifier,
) {
    val existing = remember(logId, data.logs) {
        logId?.let { id -> data.logs.firstOrNull { it.id == id } }
    }
    val isEditing = logId != null

    if (isEditing && existing == null) {
        Column(modifier = modifier.fillMaxSize()) {
            UpperCaskTopBar(title = "Edit log", onBack = onBack)
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Rounded.Liquor,
                    title = "Log not found",
                    body = "It may have been deleted. Head back to the shelf.",
                    actionLabel = "Go back",
                    onAction = onBack,
                )
            }
        }
        return
    }

    val c = LocalUpperCaskPalette.current
    val locale = LocalLocale.current.platformLocale
    val stateKey = logId ?: "new"
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val photoStore = remember(context) { PhotoStore(context) }

    // Values the form opened with. Comparing against these tells us whether leaving
    // would throw away unsaved edits; they stay stable while the form is open.
    val initialPhoto = existing?.labelPhoto ?: ""
    val initialTypeName = existing?.type?.name ?: ""
    val initialAge = existing?.ageYears?.toString() ?: ""
    val initialAbv = existing?.abv?.let { formatDecimal(it) } ?: ""
    val initialPrice = existing?.priceAmount?.let { formatDecimal(it) } ?: ""
    val initialPriceMode = (existing?.priceMode ?: PriceMode.PER_BOTTLE).name
    val initialCustomCasks = existing?.caskTypes?.filterNot { it in CASK_OPTIONS } ?: emptyList()
    val initialStandardCasks = encodeTags(existing?.caskTypes?.filter { it in CASK_OPTIONS } ?: emptyList())
    val initialNose = encodeTags(existing?.noseTags ?: emptyList())
    val initialFlavour = encodeTags(existing?.flavourTags ?: emptyList())
    val initialOtherText = initialCustomCasks.joinToString(", ")
    val initialOtherSelected = initialCustomCasks.isNotEmpty()

    var brand by rememberSaveable(stateKey) { mutableStateOf(existing?.brand ?: "") }
    var name by rememberSaveable(stateKey) { mutableStateOf(existing?.name ?: "") }
    var typeName by rememberSaveable(stateKey) { mutableStateOf(initialTypeName) }
    var ageText by rememberSaveable(stateKey) { mutableStateOf(initialAge) }
    var country by rememberSaveable(stateKey) { mutableStateOf(existing?.country ?: "") }
    var region by rememberSaveable(stateKey) { mutableStateOf(existing?.region ?: "") }
    var abvText by rememberSaveable(stateKey) { mutableStateOf(initialAbv) }
    var priceText by rememberSaveable(stateKey) { mutableStateOf(initialPrice) }
    var priceModeName by rememberSaveable(stateKey) { mutableStateOf(initialPriceMode) }
    var colour by rememberSaveable(stateKey) { mutableStateOf(existing?.colour) }
    var legs by rememberSaveable(stateKey) { mutableStateOf(existing?.legs) }
    var noseEncoded by rememberSaveable(stateKey) { mutableStateOf(initialNose) }
    var flavourEncoded by rememberSaveable(stateKey) { mutableStateOf(initialFlavour) }
    var rating by rememberSaveable(stateKey) { mutableDoubleStateOf(existing?.rating ?: 0.0) }
    var notes by rememberSaveable(stateKey) { mutableStateOf(existing?.notes ?: "") }
    var isFavourite by rememberSaveable(stateKey) { mutableStateOf(existing?.isFavorite ?: false) }

    var selectedStandardCasksEncoded by rememberSaveable(stateKey) { mutableStateOf(initialStandardCasks) }
    var otherCasksSelected by rememberSaveable(stateKey) { mutableStateOf(initialOtherSelected) }
    var otherCasksText by rememberSaveable(stateKey) { mutableStateOf(initialOtherText) }

    var submitted by rememberSaveable(stateKey) { mutableStateOf(false) }
    var showCompare by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    // Label photo state: either an existing private photo or a new draft waiting to be saved.
    var photoName by rememberSaveable(stateKey) { mutableStateOf(initialPhoto) }
    var photoIsDraft by rememberSaveable(stateKey) { mutableStateOf(false) }
    var photoBusy by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }
    var saved by remember { mutableStateOf(false) }

    val isDirty = !saved && (
        photoName != initialPhoto ||
            photoIsDraft ||
            brand != (existing?.brand ?: "") ||
            name != (existing?.name ?: "") ||
            typeName != initialTypeName ||
            ageText != initialAge ||
            country != (existing?.country ?: "") ||
            region != (existing?.region ?: "") ||
            abvText != initialAbv ||
            priceText != initialPrice ||
            priceModeName != initialPriceMode ||
            colour != existing?.colour ||
            legs != existing?.legs ||
            selectedStandardCasksEncoded != initialStandardCasks ||
            otherCasksSelected != initialOtherSelected ||
            otherCasksText != initialOtherText ||
            noseEncoded != initialNose ||
            flavourEncoded != initialFlavour ||
            rating != (existing?.rating ?: 0.0) ||
            notes != (existing?.notes ?: "") ||
            isFavourite != (existing?.isFavorite ?: false)
        )

    fun requestBack() {
        if (isDirty) showDiscardDialog = true else onBack()
    }

    BackHandler(enabled = isDirty) {
        showDiscardDialog = true
    }

    DisposableEffect(stateKey) {
        onDispose {
            if (!saved && photoIsDraft && photoName.isNotBlank()) {
                photoStore.delete(photoName)
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                photoBusy = true
                photoError = null
                val imported = photoStore.importFromUri(uri)
                if (imported != null) {
                    val oldDraft = photoName.takeIf { photoIsDraft }
                    photoName = imported
                    photoIsDraft = true
                    if (oldDraft != null) photoStore.delete(oldDraft)
                } else {
                    photoError = "That image couldn't be read. Try another one."
                }
                photoBusy = false
            }
        }
    }

    fun removePhoto() {
        if (photoIsDraft) photoStore.delete(photoName)
        photoName = ""
        photoIsDraft = false
        photoError = null
    }

    val type = WhiskeyType.entries.firstOrNull { it.name == typeName }
    val previewType = type ?: WhiskeyType.OTHER
    val priceMode = PriceMode.entries.firstOrNull { it.name == priceModeName } ?: PriceMode.PER_BOTTLE
    val selectedStandardCasks = remember(selectedStandardCasksEncoded) {
        decodeTags(selectedStandardCasksEncoded)
    }
    val customCasks = remember(otherCasksText) {
        otherCasksText.split(',', ';', '\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
    }

    // -- Validation -----------------------------------------------------------
    // Optional fields are only validated when something was typed into them; blank
    // means "not recorded" and is always allowed. Brand, name, type and rating are the
    // four things a log cannot be without, so they are marked with * in the UI.
    val trimmedAge = ageText.trim()
    val ageValue: Int? = trimmedAge.takeIf { it.isNotEmpty() }?.toIntOrNull()
    val ageInvalid = trimmedAge.isNotEmpty() && (ageValue == null || ageValue !in 0..100)

    val normalizedAbv = abvText.trim().replace(',', '.')
    val abvValue: Double? = normalizedAbv.takeIf { it.isNotEmpty() }?.toDoubleOrNull()
    val abvInvalid = normalizedAbv.isNotEmpty() &&
        (abvValue == null || !abvValue.isFinite() || abvValue < 0.0 || abvValue > 100.0)

    val normalizedPrice = priceText.trim().replace(',', '.')
    val priceValue: Double? = normalizedPrice.takeIf { it.isNotEmpty() }?.toDoubleOrNull()
    val priceInvalid = normalizedPrice.isNotEmpty() &&
        (priceValue == null || !priceValue.isFinite() || priceValue < 0.0 || priceValue > 10_000_000.0)

    val caskInvalid = otherCasksSelected && customCasks.isEmpty()
    val ratingInvalid = rating < 0.1

    val brandError = submitted && brand.isBlank()
    val nameError = submitted && name.isBlank()
    val typeError = submitted && type == null
    val ageError = submitted && ageInvalid
    val abvError = submitted && abvInvalid
    val priceError = submitted && priceInvalid
    val caskError = submitted && caskInvalid
    val ratingError = submitted && ratingInvalid

    val allIssues: List<FormIssue> = buildList {
        if (brand.isBlank()) add(FormIssue("Brand name", FormItem.LABEL_CARD))
        if (name.isBlank()) add(FormIssue("Whiskey name", FormItem.LABEL_CARD))
        if (type == null) add(FormIssue("Type", FormItem.LABEL_CARD))
        if (ageInvalid) add(FormIssue("Age", FormItem.LABEL_CARD))
        if (caskInvalid) add(FormIssue("Other cask type", FormItem.CASK_CARD))
        if (abvInvalid) add(FormIssue("ABV", FormItem.CASK_CARD))
        if (priceInvalid) add(FormIssue("Price", FormItem.CASK_CARD))
        if (ratingInvalid) add(FormIssue("Rating", FormItem.RATING_CARD))
    }
    val formValid = allIssues.isEmpty()

    fun submit() {
        submitted = true
        if (!formValid) {
            // Take the user straight to the first thing that needs attention; the
            // sticky bar lists every missing item so nothing is hidden above the fold.
            allIssues.firstOrNull()?.let { first ->
                scope.launch { listState.animateScrollToItem(first.itemIndex) }
            }
            return
        }
        val chosenType = type ?: return
        val allCasks = buildList {
            selectedStandardCasks.forEach { if (it !in this) add(it) }
            if (otherCasksSelected) customCasks.forEach { if (it !in this) add(it) }
        }
        val base = existing ?: WhiskeyLog()
        saved = true
        onSave(
            base.copy(
                labelPhoto = photoName.takeIf { it.isNotBlank() },
                brand = brand.trim(),
                name = name.trim(),
                ageYears = ageValue,
                type = chosenType,
                country = country.trim(),
                region = region.trim(),
                priceAmount = priceValue,
                priceMode = priceMode,
                colour = colour?.coerceIn(0, 100),
                legs = legs?.coerceIn(0, 100),
                noseTags = decodeTags(noseEncoded),
                flavourTags = decodeTags(flavourEncoded),
                rating = snapToTenth(rating),
                abv = abvValue,
                caskTypes = allCasks,
                notes = notes.trim(),
                isFavorite = isFavourite,
            ),
        )
        onBack()
    }

    Column(modifier = modifier.fillMaxSize()) {
        UpperCaskTopBar(
            title = if (isEditing) "Edit log" else "Log a whiskey",
            onBack = { requestBack() },
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item(key = "intro") {
                Text(
                    text = "Only brand, name, type and rating are required. Leave out anything you don't know.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onWood,
                )
            }

            // =================================================================
            // 01 THE LABEL
            // =================================================================
            item(key = "section-01") { FormSection("01", "The label") }
            item(key = "label-card") {
                LedgerPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(104.dp)
                                    .height(132.dp)
                                    .clip(RectangleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (photoName.isNotBlank()) {
                                    WhiskeyImage(
                                        photoName = photoName,
                                        type = previewType,
                                        modifier = Modifier.fillMaxSize(),
                                        iconSize = 40.dp,
                                        contentDescription = "Label photo preview",
                                    )
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(c.brass)
                                            .border(2.dp, c.ink),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AddAPhoto,
                                            contentDescription = null,
                                            tint = c.onBrass,
                                            modifier = Modifier.size(30.dp),
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "NO PHOTO",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                            color = c.onBrass,
                                        )
                                    }
                                }
                                if (photoBusy) {
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .background(Color(0xCC1B3644)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        CircularProgressIndicator(
                                            color = Color(0xFFFA9442),
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Label photo",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.ink,
                                )
                                if (photoName.isBlank()) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = "Snap it, or pick one from your gallery.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.inkMuted,
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                SecondaryButton(
                                    text = if (photoName.isNotBlank()) "Change photo" else "Add label photo",
                                    onClick = {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                        )
                                    },
                                    enabled = !photoBusy,
                                    icon = Icons.Rounded.AddAPhoto,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                if (photoName.isNotBlank()) {
                                    TextButton(
                                        onClick = { removePhoto() },
                                        enabled = !photoBusy,
                                        modifier = Modifier.align(Alignment.Start),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = null,
                                            tint = c.wax,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "REMOVE",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = AlegreyaSans,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.6.sp,
                                            ),
                                            color = c.wax,
                                        )
                                    }
                                }
                            }
                        }
                        if (photoError != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = photoError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = c.wax,
                            )
                        }

                        Spacer(Modifier.height(18.dp))
                        Rule(color = c.ink, thickness = 1.5.dp)
                        Spacer(Modifier.height(16.dp))

                        UpperCaskTextField(
                            value = brand,
                            onValueChange = { if (it.length <= 120) brand = it },
                            label = "Brand name *",
                            placeholder = "e.g. Lagavulin",
                            supportingText = if (brandError) "Add the brand or distillery." else null,
                            isError = brandError,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(14.dp))
                        UpperCaskTextField(
                            value = name,
                            onValueChange = { if (it.length <= 120) name = it },
                            label = "Whiskey name *",
                            placeholder = "e.g. 16 Year Old",
                            supportingText = if (nameError) "Add the whiskey's name." else null,
                            isError = nameError,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(16.dp))
                        FormLabel("Type *")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            WhiskeyType.entries.forEach { option ->
                                UpperCaskChip(
                                    text = option.label,
                                    selected = type == option,
                                    onClick = { typeName = option.name },
                                )
                            }
                        }
                        if (typeError) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Pick a type: Single Malt, Blend, Bourbon, Rye or Other.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.wax,
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        UpperCaskTextField(
                            value = ageText,
                            onValueChange = { ageText = it.filter { ch -> ch.isDigit() }.take(3) },
                            label = "Age (years)",
                            placeholder = "e.g. 16 — leave blank for NAS",
                            keyboardOptions = numericKeyboard(),
                            supportingText = if (ageError) "Whole number from 0 to 100, or leave blank." else null,
                            isError = ageError,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // =================================================================
            // 02 ORIGIN
            // =================================================================
            item(key = "section-02") { FormSection("02", "Origin") }
            item(key = "origin-card") {
                LedgerPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        UpperCaskTextField(
                            value = country,
                            onValueChange = { if (it.length <= 80) country = it },
                            label = "Country",
                            placeholder = "e.g. Scotland, USA, Ireland, Japan",
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(14.dp))
                        UpperCaskTextField(
                            value = region,
                            onValueChange = { if (it.length <= 80) region = it },
                            label = "Region (if available)",
                            placeholder = "e.g. Islay, Speyside, Kentucky",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // =================================================================
            // 03 CASK & PRICE
            // =================================================================
            item(key = "section-03") { FormSection("03", "Cask & price") }
            item(key = "cask-card") {
                LedgerPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        FormLabel("Cask types")
                        Text(
                            text = "Select all that apply.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.inkMuted,
                        )
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CASK_OPTIONS.forEach { option ->
                                UpperCaskChip(
                                    text = option,
                                    selected = option in selectedStandardCasks,
                                    onClick = {
                                        selectedStandardCasksEncoded = toggleTag(selectedStandardCasksEncoded, option)
                                    },
                                    compact = true,
                                )
                            }
                            UpperCaskChip(
                                text = "Other",
                                selected = otherCasksSelected,
                                onClick = { otherCasksSelected = !otherCasksSelected },
                                compact = true,
                            )
                        }
                        if (otherCasksSelected) {
                            Spacer(Modifier.height(14.dp))
                            UpperCaskTextField(
                                value = otherCasksText,
                                onValueChange = { if (it.length <= 200) otherCasksText = it },
                                label = "Other cask types",
                                placeholder = "e.g. Amburana, Sauternes",
                                supportingText = if (caskError) {
                                    "Type a cask type, or turn Other off."
                                } else {
                                    "Separate multiple casks with commas."
                                },
                                isError = caskError,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        Spacer(Modifier.height(18.dp))
                        Rule(color = c.ink, thickness = 1.5.dp)
                        Spacer(Modifier.height(16.dp))

                        UpperCaskTextField(
                            value = abvText,
                            onValueChange = { input ->
                                abvText = input.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(6)
                            },
                            label = "ABV (%)",
                            placeholder = "e.g. 46",
                            keyboardOptions = numericKeyboard(allowDecimal = true),
                            supportingText = if (abvError) "Strength must be between 0 and 100." else null,
                            isError = abvError,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(Modifier.height(18.dp))
                        Rule(color = c.ink, thickness = 1.5.dp)
                        Spacer(Modifier.height(16.dp))

                        UpperCaskTextField(
                            value = priceText,
                            onValueChange = { input ->
                                priceText = input.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(12)
                            },
                            label = "Price",
                            placeholder = "e.g. 65",
                            keyboardOptions = numericKeyboard(allowDecimal = true),
                            supportingText = if (priceError) "Enter a price of 0 or more." else null,
                            isError = priceError,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PriceMode.entries.forEach { mode ->
                                UpperCaskChip(
                                    text = mode.label,
                                    selected = priceMode == mode,
                                    onClick = { priceModeName = mode.name },
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Bottle price, or what the dram cost at the bar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.inkMuted,
                        )
                    }
                }
            }

            // =================================================================
            // 04 IN THE GLASS
            // =================================================================
            item(key = "section-04") { FormSection("04", "In the glass") }
            item(key = "colour-legs-card") {
                LedgerPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                FormLabel("Colour (optional)")
                                Text(
                                    text = colour?.let { colourLabel(it).uppercase(LocalLocale.current.platformLocale) } ?: "NOT RECORDED",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (colour == null) c.inkMuted else c.ink,
                                )
                                Text(
                                    text = colour?.let { "${it.toString().padStart(2, '0')} / 100" } ?: "Slide or compare to set it",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                    color = c.inkMuted,
                                )
                            }
                            val swatchColour = colour
                            if (swatchColour != null) {
                                ColourSwatch(colour = swatchColour, modifier = Modifier.size(62.dp))
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .background(c.canvas)
                                        .border(2.dp, c.ink),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "—",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = c.inkMuted,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        ColourGradientSlider(value = colour, onChange = { colour = it })
                        Row {
                            Text(
                                text = "CLEAR",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = c.inkMuted,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "DARK",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = c.inkMuted,
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        SecondaryButton(
                            text = if (colour == null) "Set colour full screen" else "Compare full screen",
                            onClick = { showCompare = true },
                            icon = Icons.Rounded.Fullscreen,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Hold the screen beside your glass and drag to match.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.inkMuted,
                        )

                        Spacer(Modifier.height(18.dp))
                        Rule(color = c.ink, thickness = 1.5.dp)
                        Spacer(Modifier.height(16.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                FormLabel("Legs (optional)")
                                Text(
                                    text = legs?.let { legsLabel(it).uppercase(LocalLocale.current.platformLocale) } ?: "NOT RECORDED",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (legs == null) c.inkMuted else c.ink,
                                )
                            }
                            Text(
                                text = legs?.let { "${it.toString().padStart(2, '0')} / 100" } ?: "SLIDE TO SET",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = c.inkMuted,
                            )
                        }
                        LedgerSlider(
                            value = (legs ?: 50).toFloat(),
                            onValueChange = { legs = it.roundToInt() },
                            valueRange = 0f..100f,
                            steps = 19,
                            modifier = Modifier.fillMaxWidth(),
                            contentDescription = "Legs, thin and quick to thick and slow",
                        )
                        Row {
                            Text(
                                text = "THIN & QUICK",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = c.inkMuted,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "THICK & SLOW",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = c.inkMuted,
                            )
                        }
                    }
                }
            }

            item(key = "nose-card") {
                LedgerPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        TagPicker(
                            title = "Nose",
                            caption = "Tap every aroma you find.",
                            groups = NOSE_GROUPS,
                            suggested = SUGGESTED_NOSE_TAGS,
                            selectedEncoded = noseEncoded,
                            onSelectedEncodedChange = { noseEncoded = it },
                            addPlaceholder = "Not listed? Type an aroma",
                        )
                    }
                }
            }

            item(key = "flavour-card") {
                LedgerPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        TagPicker(
                            title = "Flavour",
                            caption = "Tap every flavour you taste.",
                            groups = FLAVOUR_GROUPS,
                            suggested = SUGGESTED_FLAVOUR_TAGS,
                            selectedEncoded = flavourEncoded,
                            onSelectedEncodedChange = { flavourEncoded = it },
                            addPlaceholder = "Not listed? Type a flavour",
                        )
                    }
                }
            }

            item(key = "rating-card") {
                LedgerPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        FormLabel("Rating *")
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (rating > 0.0) formatScore(rating) else "—",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 64.sp,
                                    lineHeight = 62.sp,
                                    letterSpacing = (-2).sp,
                                ),
                                color = c.ink,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "/ 10",
                                style = MaterialTheme.typography.titleLarge,
                                color = c.inkMuted,
                                modifier = Modifier.padding(bottom = 8.dp),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LedgerSlider(
                            value = rating.toFloat().coerceIn(0f, 10f),
                            onValueChange = { rating = snapToTenth(it.toDouble()) },
                            valueRange = 0f..10f,
                            steps = 99,
                            modifier = Modifier.fillMaxWidth(),
                            contentDescription = "Rating out of 10",
                        )
                        Row {
                            Text(
                                text = "0",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = c.inkMuted,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "10",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = c.inkMuted,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SquareIconButton(
                                icon = Icons.Rounded.Remove,
                                contentDescription = "Decrease rating by 0.1",
                                onClick = { rating = snapToTenth(rating - 0.1) },
                            )
                            Text(
                                text = "TENTHS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = c.inkMuted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                            SquareIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Increase rating by 0.1",
                                onClick = { rating = snapToTenth(rating + 0.1) },
                                background = c.brass,
                                tint = c.onBrass,
                            )
                        }
                        if (ratingError) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Drag the slider, or tap + to rate from 0.1 to 10.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.wax,
                            )
                        }
                    }
                }
            }

            // =================================================================
            // 05 VERDICT
            // =================================================================
            item(key = "section-05") { FormSection("05", "Verdict") }
            item(key = "verdict-card") {
                LedgerPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        UpperCaskTextField(
                            value = notes,
                            onValueChange = { if (it.length <= 20_000) notes = it },
                            label = "Notes",
                            placeholder = "The moment, the pairing, whether you'd buy it again…",
                            singleLine = false,
                            minLines = 4,
                            maxLines = 10,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(16.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RectangleShape,
                            color = if (isFavourite) c.brass else c.canvas,
                            border = androidx.compose.foundation.BorderStroke(2.dp, c.ink),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "FAVOURITE",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = AlegreyaSans,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.4.sp,
                                        ),
                                        color = if (isFavourite) c.onBrass else c.ink,
                                    )
                                    Text(
                                        text = if (isFavourite) "Marked as a favourite." else "Keep this one close.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isFavourite) c.onBrass.copy(alpha = 0.8f) else c.inkMuted,
                                    )
                                }
                                LedgerToggle(
                                    checked = isFavourite,
                                    onCheckedChange = { isFavourite = it },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sticky save bar
        Column(modifier = Modifier.fillMaxWidth().background(c.panel)) {
            Rule(color = c.brass, thickness = 2.dp)
            Rule(color = c.ink.copy(alpha = 0.35f))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                if (submitted && allIssues.isNotEmpty()) {
                    Text(
                        text = "STILL NEEDED: " + allIssues.joinToString(" · ") { it.label.uppercase(locale) },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Normal,
                            lineHeight = 16.sp,
                        ),
                        color = c.wax,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .semantics { liveRegion = LiveRegionMode.Assertive },
                    )
                }
                PrimaryButton(
                    text = if (isEditing) "Save changes" else "Log whiskey",
                    onClick = { submit() },
                    icon = if (isEditing) Icons.Rounded.Check else null,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (showCompare) {
        ColourCompareDialog(
            initialColour = colour ?: 40,
            onDismiss = { showCompare = false },
            onSave = { newColour ->
                colour = newColour.coerceIn(0, 100)
                showCompare = false
            },
        )
    }

    if (showDiscardDialog) {
        ConfirmDialog(
            title = "Discard changes?",
            message = if (isEditing) "Your edits to this log won't be saved." else "This new log won't be saved.",
            confirmLabel = "Discard",
            dismissLabel = "Keep editing",
            destructive = true,
            onConfirm = {
                showDiscardDialog = false
                onBack()
            },
            onDismiss = { showDiscardDialog = false },
        )
    }
}

@Composable
private fun FormSection(index: String, title: String) {
    val c = LocalUpperCaskPalette.current
    Column {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = index,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 30.sp,
                    lineHeight = 32.sp,
                    letterSpacing = 0.2.sp,
                ),
                color = c.woodAccent,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = title.uppercase(LocalLocale.current.platformLocale),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = c.onWood,
            )
        }
        Spacer(Modifier.height(10.dp))
        Rule(color = c.onWood.copy(alpha = 0.55f), thickness = 1.5.dp)
    }
}

@Composable
private fun FormLabel(text: String, modifier: Modifier = Modifier) {
    val c = LocalUpperCaskPalette.current
    Text(
        text = text.uppercase(LocalLocale.current.platformLocale),
        style = MaterialTheme.typography.labelSmall,
        color = c.ink,
        modifier = modifier.padding(bottom = 6.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagPicker(
    title: String,
    caption: String,
    groups: List<TagGroup>,
    suggested: Set<String>,
    selectedEncoded: String,
    onSelectedEncodedChange: (String) -> Unit,
    addPlaceholder: String,
) {
    val c = LocalUpperCaskPalette.current
    val selected = remember(selectedEncoded) { decodeTags(selectedEncoded) }
    val selectedSet = remember(selected) { selected.toSet() }
    val customSelected = remember(selected) { customTags(selected, suggested) }
    var customText by rememberSaveable { mutableStateOf("") }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title.uppercase(LocalLocale.current.platformLocale),
                style = MaterialTheme.typography.headlineSmall,
                color = c.ink,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = c.inkMuted,
            )
        }
        if (selected.isNotEmpty()) {
            Text(
                text = "${selected.size} SELECTED",
                style = MaterialTheme.typography.labelSmall,
                color = c.wax,
            )
        }
    }

    if (customSelected.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        FormLabel("Your own")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            customSelected.forEach { tag ->
                UpperCaskChip(
                    text = tag,
                    selected = true,
                    onClick = { onSelectedEncodedChange(toggleTag(selectedEncoded, tag)) },
                    compact = true,
                )
            }
        }
    }

    groups.forEach { group ->
        Spacer(Modifier.height(16.dp))
        Text(
            text = group.title.uppercase(LocalLocale.current.platformLocale),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
            color = c.inkMuted,
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            group.tags.forEach { tag ->
                UpperCaskChip(
                    text = tag,
                    selected = tag in selectedSet,
                    onClick = { onSelectedEncodedChange(toggleTag(selectedEncoded, tag)) },
                    compact = true,
                )
            }
        }
    }

    Spacer(Modifier.height(18.dp))
    Row(verticalAlignment = Alignment.Bottom) {
        UpperCaskTextField(
            value = customText,
            onValueChange = { if (it.length <= 40) customText = it },
            label = "Add your own",
            placeholder = addPlaceholder,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(10.dp))
        Surface(
            onClick = {
                val clean = customText.trim()
                if (clean.isNotEmpty() && clean !in selectedSet) {
                    onSelectedEncodedChange(toggleTag(selectedEncoded, clean))
                    customText = ""
                }
            },
            enabled = customText.isNotBlank(),
            shape = RectangleShape,
            color = if (customText.isNotBlank()) c.ink else c.panel,
            contentColor = if (customText.isNotBlank()) c.canvas else c.inkMuted.copy(alpha = 0.5f),
            border = androidx.compose.foundation.BorderStroke(2.dp, c.ink),
            modifier = Modifier.size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add custom ${title.lowercase(LocalLocale.current.platformLocale)} tag",
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

private fun encodeTags(tags: List<String>): String =
    tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString(TAG_SEPARATOR)

private fun decodeTags(encoded: String): List<String> =
    if (encoded.isEmpty()) emptyList() else encoded.split(TAG_SEPARATOR).filter { it.isNotBlank() }.distinct()

private fun toggleTag(encoded: String, tag: String): String {
    val clean = tag.trim()
    if (clean.isEmpty()) return encoded
    val current = decodeTags(encoded).toMutableList()
    if (!current.remove(clean)) current.add(clean)
    return encodeTags(current)
}
