package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.media.NoteMediaBlock
import com.example.data.media.NoteMediaHelper
import com.example.data.model.NoteEntity
import com.example.data.preferences.UserDesignPreferences
import com.example.ui.components.FullscreenImagePreviewDialog
import com.example.ui.components.NoteBlockEditorState
import com.example.ui.components.UnifiedMediaTextFlowItem
import com.example.ui.components.UnifiedSelectableLeadingTextBlock
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.TagColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun NoteEditScreen(
    noteId: Long?,
    onFetchNote: suspend (Long) -> NoteEntity?,
    categories: List<String>,
    preferences: UserDesignPreferences,
    onSaveNote: (
        id: Long?,
        title: String,
        content: String,
        category: String,
        isPinned: Boolean,
        isLocked: Boolean,
        password: String?,
        colorHex: Long,
        imagePaths: List<String>,
        leadingText: String,
        mediaBlocks: List<NoteMediaBlock>,
        stayInEdit: Boolean
    ) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var titleValue by remember { mutableStateOf(TextFieldValue("")) }
    var leadingTextValue by remember { mutableStateOf(TextFieldValue("")) }
    var mediaBlocks by remember { mutableStateOf<List<NoteBlockEditorState>>(emptyList()) }
    var selectedCategory by remember { mutableStateOf(categories.getOrNull(1) ?: "Umum") }
    var isPinned by remember { mutableStateOf(false) }
    var isLocked by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf<String?>(null) }
    var selectedColorHex by remember { mutableLongStateOf(TagColors.first()) }

    var initialTitle by remember { mutableStateOf("") }
    var initialLeadingText by remember { mutableStateOf("") }
    var initialBlocks by remember { mutableStateOf<List<NoteMediaBlock>>(emptyList()) }
    var sessionAddedImages by remember { mutableStateOf<List<String>>(emptyList()) }

    var showDiscardDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showSaveChoiceDialog by remember { mutableStateOf(false) }
    var showColorPalette by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }
    var previewImagePath by remember { mutableStateOf<String?>(null) }
    var stayInEditAfterSave by remember { mutableStateOf(false) }

    // Seleksi / blok gambar & tulisan (hanya memunculkan bar Salin saat ada yang diblok atau mode Blok aktif)
    var isBlockSelectionMode by remember { mutableStateOf(false) }
    var isLeadingTextSelected by remember { mutableStateOf(false) }
    var selectedBlockIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var focusedBlockId by remember { mutableStateOf<String?>(null) }
    var hasEverFocusedEditor by remember { mutableStateOf(false) }
    var pendingFocusBlockId by remember { mutableStateOf<String?>(null) }
    val blockFocusRequesters = remember { mutableStateMapOf<String, FocusRequester>() }

    // State for password lock setup inside the save dialog
    var lockPasswordInput by remember { mutableStateOf("") }
    var lockPasswordError by remember { mutableStateOf(false) }
    var isEnteringPasswordMode by remember { mutableStateOf(false) }
    var showLockPasswordText by remember { mutableStateOf(false) }

    val insertNewImages: (List<String>) -> Unit = { addedPaths ->
        val newBlocks = addedPaths.map { path ->
            NoteBlockEditorState(
                id = UUID.randomUUID().toString(),
                imagePath = path,
                textValue = TextFieldValue("")
            )
        }
        val insertIndex = when {
            mediaBlocks.isEmpty() -> 0
            !hasEverFocusedEditor -> mediaBlocks.size
            focusedBlockId == null -> 0
            else -> {
                val idx = mediaBlocks.indexOfFirst { it.id == focusedBlockId }
                if (idx >= 0) idx + 1 else mediaBlocks.size
            }
        }
        val updated = mediaBlocks.toMutableList().apply {
            addAll(insertIndex.coerceIn(0, size), newBlocks)
        }.take(NoteMediaHelper.MAX_NOTE_IMAGES)
        mediaBlocks = updated
        sessionAddedImages = sessionAddedImages + addedPaths
        pendingFocusBlockId = newBlocks.lastOrNull()?.id
    }

    LaunchedEffect(pendingFocusBlockId, mediaBlocks.size) {
        val targetId = pendingFocusBlockId ?: return@LaunchedEffect
        val requester = blockFocusRequesters[targetId]
        if (requester != null) {
            try {
                requester.requestFocus()
                focusedBlockId = targetId
                hasEverFocusedEditor = true
            } catch (_: Exception) {
                // Ignore if layout not yet attached
            }
            pendingFocusBlockId = null
        }
    }

    // Photo Picker launcher (maksimal 10 gambar per catatan)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = NoteMediaHelper.MAX_NOTE_IMAGES)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val remainingSlots = (NoteMediaHelper.MAX_NOTE_IMAGES - mediaBlocks.size).coerceAtLeast(0)
            if (remainingSlots <= 0) {
                Toast.makeText(
                    context,
                    "Maksimal ${NoteMediaHelper.MAX_NOTE_IMAGES} gambar per catatan",
                    Toast.LENGTH_SHORT
                ).show()
                return@rememberLauncherForActivityResult
            }
            val urisToImport = uris.take(remainingSlots)
            coroutineScope.launch {
                val addedPaths = withContext(Dispatchers.IO) {
                    urisToImport.mapNotNull { uri -> NoteMediaHelper.saveImageFromUri(context, uri) }
                }
                if (addedPaths.isNotEmpty()) {
                    insertNewImages(addedPaths)
                    val skippedCount = uris.size - addedPaths.size
                    val msg = if (skippedCount > 0) {
                        "${addedPaths.size} gambar ditambahkan (maksimal ${NoteMediaHelper.MAX_NOTE_IMAGES} gambar)"
                    } else {
                        "${addedPaths.size} gambar ditambahkan (${mediaBlocks.size}/${NoteMediaHelper.MAX_NOTE_IMAGES})"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Gagal memuat gambar", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Kamera langsung ke catatan dengan izin CAMERA runtime
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val capturedFile = pendingCameraFile
        pendingCameraFile = null
        if (success && capturedFile != null && capturedFile.exists() && capturedFile.length() > 0L) {
            if (mediaBlocks.size >= NoteMediaHelper.MAX_NOTE_IMAGES) {
                NoteMediaHelper.deleteImageFile(capturedFile.absolutePath)
                Toast.makeText(
                    context,
                    "Maksimal ${NoteMediaHelper.MAX_NOTE_IMAGES} gambar per catatan",
                    Toast.LENGTH_SHORT
                ).show()
                return@rememberLauncherForActivityResult
            }
            insertNewImages(listOf(capturedFile.absolutePath))
            Toast.makeText(
                context,
                "Foto kamera ditambahkan (${mediaBlocks.size}/${NoteMediaHelper.MAX_NOTE_IMAGES})",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            if (capturedFile != null && capturedFile.exists() && capturedFile.length() == 0L) {
                capturedFile.delete()
            }
        }
    }

    val startCameraCapture: () -> Unit = {
        val target = NoteMediaHelper.createCameraImageTarget(context)
        if (target != null) {
            pendingCameraFile = target.first
            takePictureLauncher.launch(target.second)
        } else {
            Toast.makeText(context, "Tidak dapat membuka penyimpanan kamera", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startCameraCapture()
        } else {
            Toast.makeText(
                context,
                "Izin kamera diperlukan untuk mengambil foto langsung",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Focus & Active Editing tracking
    val focusManager = LocalFocusManager.current
    var isTitleFocused by remember { mutableStateOf(false) }

    LaunchedEffect(noteId) {
        if (noteId != null && noteId != 0L) {
            val existing = onFetchNote(noteId)
            if (existing != null) {
                val doc = NoteMediaHelper.decodeMediaDocument(
                    contentBlocksRaw = existing.contentBlocks,
                    legacyContent = existing.content,
                    legacyImagePathsRaw = existing.imagePaths
                )
                titleValue = TextFieldValue(existing.title, TextRange(existing.title.length))
                leadingTextValue = TextFieldValue(doc.leadingText, TextRange(doc.leadingText.length))
                mediaBlocks = doc.blocks.map { block ->
                    NoteBlockEditorState(
                        id = block.id,
                        imagePath = block.imagePath,
                        textValue = TextFieldValue(block.text, TextRange(block.text.length))
                    )
                }
                selectedCategory = existing.category
                isPinned = existing.isPinned
                isLocked = existing.isLocked
                password = existing.password
                lockPasswordInput = existing.password ?: ""
                selectedColorHex = existing.colorHex
                initialTitle = existing.title
                initialLeadingText = doc.leadingText
                initialBlocks = doc.blocks
                selectedBlockIds = emptySet()
            }
        }
    }

    val currentMediaBlocks by remember {
        derivedStateOf { mediaBlocks.map { it.toMediaBlock() } }
    }

    val currentCombinedContent by remember {
        derivedStateOf {
            NoteMediaHelper.combineDocumentText(leadingTextValue.text, currentMediaBlocks)
        }
    }

    val currentImagePaths by remember {
        derivedStateOf { mediaBlocks.map { it.imagePath } }
    }

    // Deteksi jika ada teks yang sedang diblok pada judul, teks atas, atau teks di bawah gambar
    val activeBlockedText by remember {
        derivedStateOf {
            val fields = buildList {
                add(titleValue)
                add(leadingTextValue)
                mediaBlocks.forEach { add(it.textValue) }
            }
            val selectedField = fields.firstOrNull { !it.selection.collapsed }
            if (selectedField != null) {
                val start = selectedField.selection.min.coerceIn(0, selectedField.text.length)
                val end = selectedField.selection.max.coerceIn(start, selectedField.text.length)
                selectedField.text.substring(start, end)
            } else {
                ""
            }
        }
    }

    val isAnySelectionMode by remember {
        derivedStateOf {
            isBlockSelectionMode || selectedBlockIds.isNotEmpty() || isLeadingTextSelected
        }
    }

    val hasSelectionBar by remember {
        derivedStateOf {
            isBlockSelectionMode ||
                selectedBlockIds.isNotEmpty() ||
                isLeadingTextSelected ||
                activeBlockedText.isNotEmpty()
        }
    }

    val hasSelectableDocumentItems by remember {
        derivedStateOf {
            leadingTextValue.text.isNotBlank() || mediaBlocks.isNotEmpty()
        }
    }

    val isEverythingSelected by remember {
        derivedStateOf {
            val allLeadingSelected = leadingTextValue.text.isBlank() || isLeadingTextSelected
            val allBlocksSelected = mediaBlocks.all { it.id in selectedBlockIds }
            hasSelectableDocumentItems && allLeadingSelected && allBlocksSelected
        }
    }

    val totalSelectedItemsCount by remember {
        derivedStateOf {
            selectedBlockIds.size + (if (isLeadingTextSelected && leadingTextValue.text.isNotBlank()) 1 else 0)
        }
    }

    val isModified by remember {
        derivedStateOf {
            titleValue.text != initialTitle ||
                leadingTextValue.text != initialLeadingText ||
                currentMediaBlocks != initialBlocks
        }
    }

    val toggleBlockSelection: (String) -> Unit = { blockId ->
        selectedBlockIds = if (blockId in selectedBlockIds) {
            selectedBlockIds - blockId
        } else {
            selectedBlockIds + blockId
        }
    }

    val removeBlockById: (String) -> Unit = { targetId ->
        val index = mediaBlocks.indexOfFirst { it.id == targetId }
        if (index >= 0) {
            val removed = mediaBlocks[index]
            val remaining = mediaBlocks.filterIndexed { i, _ -> i != index }
            if (removed.textValue.text.isNotBlank()) {
                if (index == 0) {
                    val merged = if (leadingTextValue.text.isBlank()) {
                        removed.textValue.text
                    } else {
                        "${leadingTextValue.text}\n${removed.textValue.text}"
                    }
                    leadingTextValue = TextFieldValue(merged, TextRange(merged.length))
                    mediaBlocks = remaining
                } else {
                    val mergeIdx = (index - 1).coerceAtLeast(0)
                    val target = remaining[mergeIdx]
                    val merged = if (target.textValue.text.isBlank()) {
                        removed.textValue.text
                    } else {
                        "${target.textValue.text}\n${removed.textValue.text}"
                    }
                    mediaBlocks = remaining.mapIndexed { idx, item ->
                        if (idx == mergeIdx) {
                            item.copy(textValue = TextFieldValue(merged, TextRange(merged.length)))
                        } else {
                            item
                        }
                    }
                }
            } else {
                mediaBlocks = remaining
            }
            selectedBlockIds = selectedBlockIds - removed.id
            if (focusedBlockId == removed.id) {
                focusedBlockId = if (index > 0) remaining.getOrNull(index - 1)?.id else null
            }
            if (removed.imagePath in sessionAddedImages && initialBlocks.none { it.imagePath == removed.imagePath }) {
                NoteMediaHelper.deleteImageFile(removed.imagePath)
                sessionAddedImages = sessionAddedImages - removed.imagePath
            }
        }
    }

    val deleteSelectedBlocks: () -> Unit = {
        val idsToDelete = selectedBlockIds.toList()
        idsToDelete.forEach { removeBlockById(it) }
        selectedBlockIds = emptySet()
        if (isLeadingTextSelected) {
            leadingTextValue = TextFieldValue("")
            isLeadingTextSelected = false
        }
        isBlockSelectionMode = false
    }

    val clearSelections: () -> Unit = {
        isBlockSelectionMode = false
        isLeadingTextSelected = false
        selectedBlockIds = emptySet()
        titleValue = titleValue.copy(selection = TextRange(titleValue.selection.end))
        leadingTextValue = leadingTextValue.copy(selection = TextRange(leadingTextValue.selection.end))
        mediaBlocks = mediaBlocks.map {
            it.copy(textValue = it.textValue.copy(selection = TextRange(it.textValue.selection.end)))
        }
    }

    val selectAllDocumentItems: () -> Unit = {
        isBlockSelectionMode = true
        if (leadingTextValue.text.isNotBlank()) {
            isLeadingTextSelected = true
        }
        selectedBlockIds = mediaBlocks.map { it.id }.toSet()
    }

    val handleCopySelection: () -> Unit = {
        val textParts = buildList {
            if (!titleValue.selection.collapsed) {
                val start = titleValue.selection.min.coerceIn(0, titleValue.text.length)
                val end = titleValue.selection.max.coerceIn(start, titleValue.text.length)
                val sub = titleValue.text.substring(start, end).trim()
                if (sub.isNotEmpty()) add(sub)
            }
            if (isLeadingTextSelected) {
                if (leadingTextValue.text.isNotBlank()) add(leadingTextValue.text.trim())
            } else if (!leadingTextValue.selection.collapsed) {
                val start = leadingTextValue.selection.min.coerceIn(0, leadingTextValue.text.length)
                val end = leadingTextValue.selection.max.coerceIn(start, leadingTextValue.text.length)
                val sub = leadingTextValue.text.substring(start, end).trim()
                if (sub.isNotEmpty()) add(sub)
            }
            mediaBlocks.forEach { block ->
                if (block.id in selectedBlockIds) {
                    if (block.textValue.text.isNotBlank()) add(block.textValue.text.trim())
                } else if (!block.textValue.selection.collapsed) {
                    val start = block.textValue.selection.min.coerceIn(0, block.textValue.text.length)
                    val end = block.textValue.selection.max.coerceIn(start, block.textValue.text.length)
                    val sub = block.textValue.text.substring(start, end).trim()
                    if (sub.isNotEmpty()) add(sub)
                }
            }
        }
        val selectedImages = mediaBlocks.filter { it.id in selectedBlockIds }.map { it.imagePath }
        val combinedText = textParts.joinToString("\n\n")

        if (selectedImages.isNotEmpty() || combinedText.isNotBlank()) {
            NoteMediaHelper.copyNoteAndImagesToClipboard(
                context = context,
                title = "",
                content = combinedText,
                imagePaths = selectedImages
            )
            clearSelections()
        } else {
            Toast.makeText(context, "Ketuk gambar atau blok tulisan terlebih dahulu", Toast.LENGTH_SHORT).show()
        }
    }

    val appendSnippetToActiveField: (String) -> Unit = { snippet ->
        if (mediaBlocks.isEmpty() || (hasEverFocusedEditor && focusedBlockId == null)) {
            val current = leadingTextValue.text
            val updated = if (current.isEmpty() || current.endsWith("\n")) "$current$snippet" else "$current\n$snippet"
            leadingTextValue = TextFieldValue(updated, TextRange(updated.length))
        } else {
            val targetId = focusedBlockId ?: mediaBlocks.last().id
            mediaBlocks = mediaBlocks.map { block ->
                if (block.id == targetId) {
                    val current = block.textValue.text
                    val updated = if (current.isEmpty() || current.endsWith("\n")) "$current$snippet" else "$current\n$snippet"
                    block.copy(textValue = TextFieldValue(updated, TextRange(updated.length)))
                } else {
                    block
                }
            }
        }
    }

    val handleBack = {
        if (isAnySelectionMode) {
            clearSelections()
        } else if (isModified) {
            showDiscardDialog = true
        } else {
            onNavigateBack()
        }
    }

    BackHandler {
        handleBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { focusManager.clearFocus() }
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_notes_edit),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.15f),
                            Color.Black.copy(alpha = preferences.editDimming),
                            Color.Black.copy(alpha = preferences.editDimming + 0.20f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .imePadding()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF140F1B).copy(alpha = 0.7f))
                        .border(1.dp, Color(0x33FF2A55), CircleShape)
                        .clickable { handleBack() }
                        .testTag("edit_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali ke Catatan",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF140F1B).copy(alpha = 0.7f))
                                .border(1.dp, Color(0x33FF2A55), RoundedCornerShape(12.dp))
                                .clickable { showCategoryMenu = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("select_category_button")
                        ) {
                            Text(
                                text = selectedCategory,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CrimsonPrimary
                            )
                        }

                        DropdownMenu(
                            expanded = showCategoryMenu,
                            onDismissRequest = { showCategoryMenu = false },
                            modifier = Modifier.background(Color(0xFF1A1224))
                        ) {
                            categories.filter { it != "Semua" }.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(text = cat, color = Color.White) },
                                    onClick = {
                                        selectedCategory = cat
                                        showCategoryMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (isPinned) CrimsonPrimary.copy(alpha = 0.35f)
                                else Color(0xFF140F1B).copy(alpha = 0.7f)
                            )
                            .border(1.dp, if (isPinned) CrimsonPrimary else Color(0x33FF2A55), CircleShape)
                            .clickable { isPinned = !isPinned }
                            .testTag("toggle_pin_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Sematkan Catatan",
                            tint = if (isPinned) CrimsonPrimary else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(selectedColorHex).copy(alpha = 0.85f))
                                .border(1.dp, Color(0x4DFF2A55), CircleShape)
                                .clickable { showColorPalette = !showColorPalette }
                                .testTag("color_palette_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Pilih Warna Catatan",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showColorPalette,
                            onDismissRequest = { showColorPalette = false },
                            modifier = Modifier.background(Color(0xFF1A1224))
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TagColors.forEach { colorVal ->
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(colorVal))
                                            .border(
                                                width = if (selectedColorHex == colorVal) 2.dp else 1.dp,
                                                color = if (selectedColorHex == colorVal) CrimsonPrimary else Color.White.copy(alpha = 0.3f),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                selectedColorHex = colorVal
                                                showColorPalette = false
                                            }
                                    )
                                }
                            }
                        }
                    }

                    if (noteId != null && noteId != 0L) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF140F1B).copy(alpha = 0.7f))
                                .border(1.dp, Color(0x33FF2A55), CircleShape)
                                .clickable { showDeleteDialog = true }
                                .testTag("delete_note_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus Catatan",
                                tint = Color(0xFFFF5252),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(CrimsonPrimary)
                            .clickable {
                                isEnteringPasswordMode = false
                                lockPasswordError = false
                                showSaveChoiceDialog = true
                            }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                            .testTag("save_note_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Simpan",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Contextual Bar: Ikon Salin & Hapus muncul saat gambar/tulisan diblok atau mode Blok aktif
            AnimatedVisibility(
                visible = hasSelectionBar,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                ContextualCopySelectionBar(
                    selectedCount = totalSelectedItemsCount,
                    isBlockSelectionMode = isBlockSelectionMode,
                    canSelectAll = hasSelectableDocumentItems && !isEverythingSelected,
                    hasBlockedText = activeBlockedText.isNotEmpty(),
                    onSelectAll = selectAllDocumentItems,
                    onCopy = handleCopySelection,
                    onDeleteSelected = deleteSelectedBlocks,
                    onClear = clearSelections
                )
            }

            // Halaman catatan tunggal mengalir mulus seperti Email / MS Word (Judul -> Toolbar -> Teks -> Gambar -> Teks ...)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        Color(selectedColorHex).copy(
                            alpha = (preferences.cardGlassOpacity * 0.78f).coerceIn(0.42f, 0.88f)
                        )
                    )
                    .verticalScroll(rememberScrollState())
            ) {
                TextField(
                    value = titleValue,
                    onValueChange = { titleValue = it },
                    placeholder = {
                        Text(
                            text = "Judul Catatan...",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White.copy(alpha = 0.45f)
                        )
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = CrimsonPrimary,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isTitleFocused = it.isFocused }
                        .testTag("note_title_input")
                )

                // Toolbar ringkas: stats + tambah gambar + kamera + blok + poin + waktu
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val wordCount = remember(currentCombinedContent) {
                        if (currentCombinedContent.isBlank()) 0
                        else currentCombinedContent.trim().split("\\s+".toRegex()).size
                    }

                    Text(
                        text = "$wordCount kata • ${mediaBlocks.size}/${NoteMediaHelper.MAX_NOTE_IMAGES}",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.65f)
                    )

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val canAddMore = mediaBlocks.size < NoteMediaHelper.MAX_NOTE_IMAGES
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (canAddMore) CrimsonPrimary.copy(alpha = 0.24f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    1.dp,
                                    if (canAddMore) CrimsonPrimary.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.2f),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    if (canAddMore) {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Maksimal ${NoteMediaHelper.MAX_NOTE_IMAGES} gambar tercapai",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                                .testTag("add_image_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Tambah Gambar",
                                tint = if (canAddMore) Color.White else Color.White.copy(alpha = 0.5f),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (canAddMore) "Gambar (${mediaBlocks.size}/10)" else "Maks 10/10",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (canAddMore) Color.White else Color.White.copy(alpha = 0.55f)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .clickable {
                                    if (!canAddMore) {
                                        Toast.makeText(
                                            context,
                                            "Maksimal ${NoteMediaHelper.MAX_NOTE_IMAGES} gambar tercapai",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                        startCameraCapture()
                                    } else {
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                }
                                .padding(horizontal = 7.dp, vertical = 5.dp)
                                .testTag("take_photo_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Ambil Foto Kamera",
                                tint = if (canAddMore) Color.White else Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        // Tombol Blok untuk memilih gambar & tulisan yang akan disalin
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isAnySelectionMode) AmberSecondary.copy(alpha = 0.25f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    1.dp,
                                    if (isAnySelectionMode) AmberSecondary.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    if (!hasSelectableDocumentItems) {
                                        Toast.makeText(
                                            context,
                                            "Belum ada gambar atau tulisan untuk diblok",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else if (isAnySelectionMode) {
                                        clearSelections()
                                    } else {
                                        focusManager.clearFocus()
                                        isBlockSelectionMode = true
                                        if (mediaBlocks.isEmpty() && leadingTextValue.text.isNotBlank()) {
                                            isLeadingTextSelected = true
                                        }
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                                .testTag("toggle_block_selection_mode_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SelectAll,
                                contentDescription = "Blok Gambar dan Tulisan",
                                tint = if (isAnySelectionMode) AmberSecondary else Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Blok",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isAnySelectionMode) AmberSecondary else Color.White.copy(alpha = 0.9f)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .clickable { appendSnippetToActiveField("• ") }
                                .padding(horizontal = 7.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
                                contentDescription = "Tambah Poin",
                                tint = CrimsonPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .clickable {
                                    val timeStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                                    appendSnippetToActiveField("[$timeStr] ")
                                }
                                .padding(horizontal = 7.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "Tambah Waktu",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(if (isTitleFocused) CrimsonPrimary.copy(alpha = 0.7f) else Color(0x28FF2A55))
                )

                // Isi catatan langsung di bawah judul tanpa kotak/folder: Teks -> Gambar -> Teks -> Gambar ...
                UnifiedSelectableLeadingTextBlock(
                    value = leadingTextValue,
                    onValueChange = { leadingTextValue = it },
                    placeholder = if (mediaBlocks.isEmpty()) "Mulai menulis catatan Anda di sini..." else "",
                    isSelected = isLeadingTextSelected,
                    isSelectionMode = isAnySelectionMode,
                    hasBlocksBelow = mediaBlocks.isNotEmpty(),
                    onFocused = {
                        focusedBlockId = null
                        hasEverFocusedEditor = true
                    },
                    onToggleSelect = {
                        if (leadingTextValue.text.isNotBlank()) {
                            isLeadingTextSelected = !isLeadingTextSelected
                        }
                    }
                )

                mediaBlocks.forEachIndexed { index, block ->
                    val requester = remember(block.id) {
                        blockFocusRequesters.getOrPut(block.id) { FocusRequester() }
                    }
                    UnifiedMediaTextFlowItem(
                        index = index,
                        block = block,
                        isSelected = block.id in selectedBlockIds,
                        isSelectionMode = isAnySelectionMode,
                        isFocusedBlock = focusedBlockId == block.id,
                        focusRequester = requester,
                        onTextValueChange = { updatedValue ->
                            mediaBlocks = mediaBlocks.map { existing ->
                                if (existing.id == block.id) {
                                    existing.copy(textValue = updatedValue)
                                } else {
                                    existing
                                }
                            }
                        },
                        onFocused = {
                            focusedBlockId = block.id
                            hasEverFocusedEditor = true
                        },
                        onToggleSelect = { toggleBlockSelection(block.id) },
                        onPreviewImage = { path -> previewImagePath = path }
                    )
                }

                Spacer(modifier = Modifier.height(64.dp))
            }

            Spacer(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(8.dp)
            )
        }
    }

    // DIALOG NOTIFIKASI SIMPAN: "Simpan Langsung" ATAU "Kunci dengan Password"
    if (showSaveChoiceDialog) {
        AlertDialog(
            onDismissRequest = {
                showSaveChoiceDialog = false
                isEnteringPasswordMode = false
                lockPasswordError = false
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        tint = CrimsonPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isEnteringPasswordMode) "Atur Kata Sandi Kunci" else "Pilihan Simpan Catatan",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                Column {
                    if (!isEnteringPasswordMode) {
                        Text(
                            text = "Bagaimana Anda ingin menyimpan catatan ini?",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF261D33))
                                .border(1.dp, Color(0x33FF2A55), RoundedCornerShape(14.dp))
                                .clickable {
                                    showSaveChoiceDialog = false
                                    val stay = stayInEditAfterSave
                                    val snapshotBlocks = currentMediaBlocks
                                    val snapshotLeading = leadingTextValue.text
                                    val snapshotContent = currentCombinedContent
                                    val snapshotPaths = currentImagePaths
                                    initialTitle = titleValue.text
                                    initialLeadingText = snapshotLeading
                                    initialBlocks = snapshotBlocks
                                    sessionAddedImages = emptyList()
                                    onSaveNote(
                                        noteId,
                                        titleValue.text,
                                        snapshotContent,
                                        selectedCategory,
                                        isPinned,
                                        false,
                                        null,
                                        selectedColorHex,
                                        snapshotPaths,
                                        snapshotLeading,
                                        snapshotBlocks,
                                        stay
                                    )
                                    Toast.makeText(
                                        context,
                                        if (stay) "Catatan disimpan — lanjut mengedit" else "Catatan berhasil disimpan",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .padding(14.dp)
                                .testTag("save_direct_option")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF3B284C)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LockOpen,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Simpan Langsung",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "Catatan terbuka tanpa kata sandi",
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF38192A))
                                .border(1.dp, CrimsonPrimary, RoundedCornerShape(14.dp))
                                .clickable {
                                    isEnteringPasswordMode = true
                                    lockPasswordError = false
                                }
                                .padding(14.dp)
                                .testTag("save_with_password_option")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(CrimsonPrimary.copy(alpha = 0.3f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = CrimsonPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Kunci dengan Password",
                                        fontWeight = FontWeight.Bold,
                                        color = CrimsonPrimary,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "Perlu kata sandi untuk membukanya nanti",
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "Masukkan kata sandi untuk mengunci catatan ini:",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = lockPasswordInput,
                            onValueChange = {
                                lockPasswordInput = it
                                lockPasswordError = false
                            },
                            placeholder = { Text("Kata sandi baru...", color = Color.White.copy(alpha = 0.4f)) },
                            visualTransformation = if (showLockPasswordText) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showLockPasswordText = !showLockPasswordText }) {
                                    Icon(
                                        imageVector = if (showLockPasswordText) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle password",
                                        tint = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CrimsonPrimary,
                                unfocusedBorderColor = Color(0x40FF2A55),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = CrimsonPrimary
                            ),
                            singleLine = true,
                            isError = lockPasswordError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("set_lock_password_input")
                        )

                        if (lockPasswordError) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Kata sandi tidak boleh kosong!",
                                color = Color(0xFFFF5252),
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { stayInEditAfterSave = !stayInEditAfterSave }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = stayInEditAfterSave,
                            onCheckedChange = { stayInEditAfterSave = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = CrimsonPrimary,
                                uncheckedColor = Color.White.copy(alpha = 0.6f)
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tetap edit catatan setelah disimpan",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                    }
                }
            },
            containerColor = Color(0xFF1C1326),
            confirmButton = {
                if (isEnteringPasswordMode) {
                    TextButton(
                        onClick = {
                            if (lockPasswordInput.isBlank()) {
                                lockPasswordError = true
                            } else {
                                showSaveChoiceDialog = false
                                val stay = stayInEditAfterSave
                                val snapshotBlocks = currentMediaBlocks
                                val snapshotLeading = leadingTextValue.text
                                val snapshotContent = currentCombinedContent
                                val snapshotPaths = currentImagePaths
                                initialTitle = titleValue.text
                                initialLeadingText = snapshotLeading
                                initialBlocks = snapshotBlocks
                                sessionAddedImages = emptyList()
                                onSaveNote(
                                    noteId,
                                    titleValue.text,
                                    snapshotContent,
                                    selectedCategory,
                                    isPinned,
                                    true,
                                    lockPasswordInput.trim(),
                                    selectedColorHex,
                                    snapshotPaths,
                                    snapshotLeading,
                                    snapshotBlocks,
                                    stay
                                )
                                Toast.makeText(
                                    context,
                                    if (stay) "Catatan dikunci & disimpan — lanjut mengedit" else "Catatan dikunci & disimpan",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier.testTag("confirm_lock_save_button")
                    ) {
                        Text(text = "Simpan & Kunci", color = CrimsonPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        if (isEnteringPasswordMode) {
                            isEnteringPasswordMode = false
                        } else {
                            showSaveChoiceDialog = false
                        }
                    }
                ) {
                    Text(
                        text = if (isEnteringPasswordMode) "Kembali" else "Batal",
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        )
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(text = "Buang Perubahan?", color = Color.White) },
            text = { Text(text = "Catatan telah diubah tetapi belum disimpan. Apakah Anda ingin keluar tanpa menyimpan?", color = Color.White.copy(alpha = 0.8f)) },
            containerColor = Color(0xFF1C1425),
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        val initialSet = initialBlocks.map { it.imagePath }.toSet()
                        sessionAddedImages.filterNot { it in initialSet }.forEach {
                            NoteMediaHelper.deleteImageFile(it)
                        }
                        onNavigateBack()
                    }
                ) {
                    Text(text = "Buang", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(text = "Tetap Edit", color = Color.White)
                }
            }
        )
    }

    if (showDeleteDialog && noteId != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(text = "Hapus Catatan?", color = Color.White) },
            text = { Text(text = "Catatan ini akan dihapus secara permanen.", color = Color.White.copy(alpha = 0.8f)) },
            containerColor = Color(0xFF1C1425),
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteNote(noteId)
                        onNavigateBack()
                    }
                ) {
                    Text(text = "Hapus", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(text = "Batal", color = Color.White)
                }
            }
        )
    }

    previewImagePath?.let { path ->
        val matchingBlockId = mediaBlocks.firstOrNull { it.imagePath == path }?.id
        FullscreenImagePreviewDialog(
            imagePath = path,
            onCopyImage = { imgPath ->
                NoteMediaHelper.copyImageToClipboard(context, imgPath)
            },
            onDeleteImage = if (matchingBlockId != null) {
                { removeBlockById(matchingBlockId) }
            } else null,
            onDismiss = { previewImagePath = null }
        )
    }
}

@Composable
private fun ContextualCopySelectionBar(
    selectedCount: Int,
    isBlockSelectionMode: Boolean,
    canSelectAll: Boolean,
    hasBlockedText: Boolean,
    onSelectAll: () -> Unit,
    onCopy: () -> Unit,
    onDeleteSelected: () -> Unit,
    onClear: () -> Unit
) {
    val label = when {
        selectedCount > 0 -> "$selectedCount diblok"
        hasBlockedText -> "Teks diblok"
        isBlockSelectionMode -> "Ketuk gambar/tulisan"
        else -> "Diblok"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xEB221329))
            .border(1.2.dp, AmberSecondary.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("contextual_copy_bar"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (canSelectAll) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable { onSelectAll() }
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                        .testTag("select_all_blocks_button")
                ) {
                    Text(
                        text = "Semua",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (selectedCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF3A1622))
                        .clickable { onDeleteSelected() }
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                        .testTag("delete_selected_blocks_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Hapus Bagian Terpilih",
                        tint = Color(0xFFFF8A80),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (selectedCount > 0 || hasBlockedText) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CrimsonPrimary)
                        .clickable { onCopy() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("contextual_copy_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Salin Pilihan",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Salin",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
                    .clickable { onClear() }
                    .testTag("clear_selection_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Batal Pilih",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
