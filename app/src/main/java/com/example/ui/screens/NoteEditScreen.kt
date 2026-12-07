package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.R
import com.example.data.media.NoteMediaBlock
import com.example.data.media.NoteMediaHelper
import com.example.data.model.NoteEntity
import com.example.data.preferences.UserDesignPreferences
import com.example.ui.components.FullscreenImagePreviewDialog
import com.example.ui.components.GlassCard
import com.example.ui.components.NoteBlockEditorState
import com.example.ui.components.NoteImageBlockEditorCard
import com.example.ui.components.NoteImageBlockPreviewCard
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.TagColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
        mediaBlocks: List<NoteMediaBlock>,
        stayInEdit: Boolean
    ) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var titleValue by remember { mutableStateOf(TextFieldValue("")) }
    var generalContentValue by remember { mutableStateOf(TextFieldValue("")) }
    var mediaBlocks by remember { mutableStateOf<List<NoteBlockEditorState>>(emptyList()) }
    var selectedCategory by remember { mutableStateOf(categories.getOrNull(1) ?: "Umum") }
    var isPinned by remember { mutableStateOf(false) }
    var isLocked by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf<String?>(null) }
    var selectedColorHex by remember { mutableLongStateOf(TagColors.first()) }

    var initialTitle by remember { mutableStateOf("") }
    var initialGeneralContent by remember { mutableStateOf("") }
    var initialBlocks by remember { mutableStateOf<List<NoteMediaBlock>>(emptyList()) }
    var sessionAddedImages by remember { mutableStateOf<List<String>>(emptyList()) }

    var showDiscardDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showSaveChoiceDialog by remember { mutableStateOf(false) }
    var showColorPalette by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }
    var previewImagePath by remember { mutableStateOf<String?>(null) }
    var stayInEditAfterSave by remember { mutableStateOf(false) }

    // Seleksi / blok gambar & teks (hanya memunculkan ikon Salin saat ada yang diblok)
    var selectedBlockIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var focusedBlockId by remember { mutableStateOf<String?>(null) }

    // State for password lock setup inside the save dialog
    var lockPasswordInput by remember { mutableStateOf("") }
    var lockPasswordError by remember { mutableStateOf(false) }
    var isEnteringPasswordMode by remember { mutableStateOf(false) }
    var showLockPasswordText by remember { mutableStateOf(false) }

    // Kartu menulis selalu langsung terbuka saat membuat atau membuka catatan agar bisa langsung diedit
    var isWritingCardsOpen by remember(noteId) { mutableStateOf(true) }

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
                    val carryOverText = if (mediaBlocks.isEmpty()) generalContentValue.text else ""
                    val newBlocks = addedPaths.mapIndexed { idx, path ->
                        val initialBlockText = if (idx == 0 && carryOverText.isNotBlank()) carryOverText else ""
                        NoteBlockEditorState(
                            id = UUID.randomUUID().toString(),
                            imagePath = path,
                            textValue = TextFieldValue(
                                text = initialBlockText,
                                selection = TextRange(initialBlockText.length)
                            )
                        )
                    }
                    mediaBlocks = (mediaBlocks + newBlocks).take(NoteMediaHelper.MAX_NOTE_IMAGES)
                    if (carryOverText.isNotEmpty()) {
                        generalContentValue = TextFieldValue("")
                    }
                    sessionAddedImages = sessionAddedImages + addedPaths
                    isWritingCardsOpen = true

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

    // Focus & Active Editing tracking
    val focusManager = LocalFocusManager.current
    var isTitleFocused by remember { mutableStateOf(false) }
    var isContentFocused by remember { mutableStateOf(false) }

    val titleBorderColor by animateColorAsState(
        targetValue = if (isTitleFocused) CrimsonPrimary else CrimsonPrimary.copy(alpha = 0.85f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "title_border_color"
    )

    val contentBorderColor by animateColorAsState(
        targetValue = if (isContentFocused) CrimsonPrimary else CrimsonPrimary.copy(alpha = 0.85f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "content_border_color"
    )

    LaunchedEffect(noteId) {
        if (noteId != null && noteId != 0L) {
            val existing = onFetchNote(noteId)
            if (existing != null) {
                val decodedBlocks = NoteMediaHelper.decodeMediaBlocks(
                    contentBlocksRaw = existing.contentBlocks,
                    legacyContent = existing.content,
                    legacyImagePathsRaw = existing.imagePaths
                )
                titleValue = TextFieldValue(existing.title, TextRange(existing.title.length))
                if (decodedBlocks.isEmpty()) {
                    generalContentValue = TextFieldValue(existing.content, TextRange(existing.content.length))
                    mediaBlocks = emptyList()
                    initialGeneralContent = existing.content
                    initialBlocks = emptyList()
                } else {
                    generalContentValue = TextFieldValue("")
                    mediaBlocks = decodedBlocks.map { block ->
                        NoteBlockEditorState(
                            id = block.id,
                            imagePath = block.imagePath,
                            textValue = TextFieldValue(block.text, TextRange(block.text.length))
                        )
                    }
                    initialGeneralContent = ""
                    initialBlocks = decodedBlocks
                }
                selectedCategory = existing.category
                isPinned = existing.isPinned
                isLocked = existing.isLocked
                password = existing.password
                lockPasswordInput = existing.password ?: ""
                selectedColorHex = existing.colorHex
                initialTitle = existing.title
                selectedBlockIds = emptySet()
                isWritingCardsOpen = true
            }
        }
    }

    val currentMediaBlocks by remember {
        derivedStateOf { mediaBlocks.map { it.toMediaBlock() } }
    }

    val currentCombinedContent by remember {
        derivedStateOf {
            if (mediaBlocks.isEmpty()) generalContentValue.text
            else NoteMediaHelper.combineBlocksText(currentMediaBlocks)
        }
    }

    val currentImagePaths by remember {
        derivedStateOf { mediaBlocks.map { it.imagePath } }
    }

    // Deteksi jika ada teks yang sedang diblok pada judul, isi umum, atau teks di bawah gambar
    val activeBlockedText by remember {
        derivedStateOf {
            val fields = buildList {
                add(titleValue)
                if (mediaBlocks.isEmpty()) {
                    add(generalContentValue)
                } else {
                    mediaBlocks.forEach { add(it.textValue) }
                }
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

    val hasSelectionBar by remember {
        derivedStateOf { selectedBlockIds.isNotEmpty() || activeBlockedText.isNotEmpty() }
    }

    val isModified by remember {
        derivedStateOf {
            titleValue.text != initialTitle ||
                (if (mediaBlocks.isEmpty()) generalContentValue.text else "") != initialGeneralContent ||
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

    val clearSelections: () -> Unit = {
        selectedBlockIds = emptySet()
        titleValue = titleValue.copy(selection = TextRange(titleValue.selection.end))
        generalContentValue = generalContentValue.copy(selection = TextRange(generalContentValue.selection.end))
        mediaBlocks = mediaBlocks.map {
            it.copy(textValue = it.textValue.copy(selection = TextRange(it.textValue.selection.end)))
        }
    }

    val handleCopySelection: () -> Unit = {
        if (selectedBlockIds.isNotEmpty()) {
            val chosenBlocks = currentMediaBlocks.filter { it.id in selectedBlockIds }
            NoteMediaHelper.copyBlocksToClipboard(context, chosenBlocks)
            selectedBlockIds = emptySet()
        } else if (activeBlockedText.isNotEmpty()) {
            NoteMediaHelper.copySelectedTextToClipboard(context, activeBlockedText)
            clearSelections()
        }
    }

    val appendSnippetToActiveField: (String) -> Unit = { snippet ->
        if (mediaBlocks.isEmpty()) {
            val current = generalContentValue.text
            val updated = if (current.isEmpty() || current.endsWith("\n")) "$current$snippet" else "$current\n$snippet"
            generalContentValue = TextFieldValue(updated, TextRange(updated.length))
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
        if (selectedBlockIds.isNotEmpty()) {
            selectedBlockIds = emptySet()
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

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (isWritingCardsOpen) CrimsonPrimary.copy(alpha = 0.35f)
                                else CrimsonPrimary
                            )
                            .clickable {
                                isWritingCardsOpen = !isWritingCardsOpen
                            }
                            .testTag("toggle_open_note_cards_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isWritingCardsOpen) Icons.Default.KeyboardArrowUp else Icons.Default.Add,
                            contentDescription = if (isWritingCardsOpen) "Tutup Kartu Catatan" else "Buka Kartu Catatan (+)",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Contextual Bar: Ikon Salin HANYA muncul ketika gambar atau tulisan diblok/dipilih
            AnimatedVisibility(
                visible = hasSelectionBar,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                ContextualCopySelectionBar(
                    selectedBlocksCount = selectedBlockIds.size,
                    totalBlocksCount = mediaBlocks.size,
                    hasBlockedText = activeBlockedText.isNotEmpty(),
                    onSelectAll = {
                        selectedBlockIds = mediaBlocks.map { it.id }.toSet()
                    },
                    onCopy = handleCopySelection,
                    onClear = clearSelections
                )
            }

            // KONTEN CATATAN: MODE PRATINJAU ATAU MODE EDIT
            if (!isWritingCardsOpen) {
                if (titleValue.text.isNotBlank() || currentCombinedContent.isNotBlank() || mediaBlocks.isNotEmpty()) {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(22.dp),
                        backgroundColor = Color(selectedColorHex),
                        opacity = preferences.cardGlassOpacity,
                        borderColor = CrimsonPrimary.copy(alpha = 0.85f),
                        borderWidth = 1.2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CrimsonPrimary.copy(alpha = 0.25f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = selectedCategory,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CrimsonPrimary
                                    )
                                }

                                // Hanya tombol Edit langsung (ikon salin permanen dihapus)
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CrimsonPrimary)
                                        .clickable { isWritingCardsOpen = true }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .testTag("preview_edit_note_button"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Catatan",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Edit",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            SelectionContainer {
                                Text(
                                    text = if (titleValue.text.isBlank()) "(Tanpa Judul)" else titleValue.text,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            if (mediaBlocks.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    currentMediaBlocks.forEachIndexed { index, block ->
                                        NoteImageBlockPreviewCard(
                                            index = index,
                                            block = block,
                                            isSelected = block.id in selectedBlockIds,
                                            isSelectionMode = selectedBlockIds.isNotEmpty(),
                                            onToggleSelect = { toggleBlockSelection(block.id) },
                                            onPreviewImage = { path -> previewImagePath = path }
                                        )
                                    }
                                }
                            } else if (generalContentValue.text.isNotBlank()) {
                                SelectionContainer {
                                    Text(
                                        text = generalContentValue.text,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.White.copy(alpha = 0.88f),
                                        lineHeight = 22.sp
                                    )
                                }
                            } else {
                                Text(
                                    text = "(Isi catatan kosong)",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White.copy(alpha = 0.55f)
                                )
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            } else {
                // Mode Edit & Menulis
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonPrimary)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (noteId != null && noteId != 0L) "Mode Edit Catatan" else "Kartu Menulis Terbuka",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }

                        TextButton(
                            onClick = { isWritingCardsOpen = false },
                            modifier = Modifier.testTag("hide_writing_cards_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowUp,
                                contentDescription = "Sembunyikan Kartu",
                                tint = AmberSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Sembunyikan",
                                color = AmberSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // KARTU 1: KARTU JUDUL (Outline warna merah)
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(18.dp),
                        backgroundColor = Color(selectedColorHex),
                        opacity = preferences.cardGlassOpacity,
                        borderColor = titleBorderColor,
                        borderWidth = if (isTitleFocused) 1.8.dp else 1.2.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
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
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // KARTU 2: KARTU GAMBAR DI ATAS + TULISAN DI BAWAH (1..10)
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(22.dp),
                        backgroundColor = Color(selectedColorHex),
                        opacity = preferences.cardGlassOpacity,
                        borderColor = contentBorderColor,
                        borderWidth = if (isContentFocused) 1.8.dp else 1.2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp)
                        ) {
                            // Toolbar: Stats + Tambah Gambar (0/10..10/10) + Bullet + Date/Time (TANPA ikon Salin permanen)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val wordCount = remember(currentCombinedContent) {
                                    if (currentCombinedContent.isBlank()) 0
                                    else currentCombinedContent.trim().split("\\s+".toRegex()).size
                                }

                                Text(
                                    text = "$wordCount kata • ${mediaBlocks.size}/${NoteMediaHelper.MAX_NOTE_IMAGES} gambar",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.65f)
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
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

                                    // Insert Bullet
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

                                    // Insert Date/Time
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
                                    .background(Color(0x22FF2A55))
                            )

                            // Area gulir: Jika ada gambar -> Urutan 1..10 (Gambar di atas, Tulisan teks di bawah)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (mediaBlocks.isEmpty()) {
                                    TextField(
                                        value = generalContentValue,
                                        onValueChange = { generalContentValue = it },
                                        placeholder = {
                                            Text(
                                                text = "Mulai menulis isi catatan Anda di sini...",
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = Color.White.copy(alpha = 0.4f)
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
                                        textStyle = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 180.dp)
                                            .onFocusChanged {
                                                isContentFocused = it.isFocused
                                                if (it.isFocused) focusedBlockId = null
                                            }
                                            .testTag("note_content_input")
                                    )
                                } else {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Tekan tahan gambar untuk blok/pilih lalu salin",
                                        fontSize = 10.5.sp,
                                        color = Color.White.copy(alpha = 0.5f)
                                    )

                                    mediaBlocks.forEachIndexed { index, block ->
                                        NoteImageBlockEditorCard(
                                            index = index,
                                            block = block,
                                            isSelected = block.id in selectedBlockIds,
                                            isSelectionMode = selectedBlockIds.isNotEmpty(),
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
                                                isContentFocused = true
                                                focusedBlockId = block.id
                                            },
                                            onToggleSelect = { toggleBlockSelection(block.id) },
                                            onPreviewImage = { path -> previewImagePath = path },
                                            onRemoveBlock = {
                                                val removed = mediaBlocks[index]
                                                val remaining = mediaBlocks.filterIndexed { i, _ -> i != index }
                                                if (remaining.isEmpty()) {
                                                    generalContentValue = TextFieldValue(
                                                        text = removed.textValue.text,
                                                        selection = TextRange(removed.textValue.text.length)
                                                    )
                                                } else if (removed.textValue.text.isNotBlank()) {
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
                                                } else {
                                                    mediaBlocks = remaining
                                                }
                                                if (remaining.isEmpty()) {
                                                    mediaBlocks = emptyList()
                                                }
                                                selectedBlockIds = selectedBlockIds - removed.id
                                                if (removed.imagePath in sessionAddedImages && initialBlocks.none { it.imagePath == removed.imagePath }) {
                                                    NoteMediaHelper.deleteImageFile(removed.imagePath)
                                                    sessionAddedImages = sessionAddedImages - removed.imagePath
                                                }
                                            }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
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
                                    val snapshotContent = currentCombinedContent
                                    val snapshotPaths = currentImagePaths
                                    initialTitle = titleValue.text
                                    initialGeneralContent = if (snapshotBlocks.isEmpty()) generalContentValue.text else ""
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
                                val snapshotContent = currentCombinedContent
                                val snapshotPaths = currentImagePaths
                                initialTitle = titleValue.text
                                initialGeneralContent = if (snapshotBlocks.isEmpty()) generalContentValue.text else ""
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
        FullscreenImagePreviewDialog(
            imagePath = path,
            onCopyImage = { imgPath ->
                NoteMediaHelper.copyImageToClipboard(context, imgPath)
            },
            onDismiss = { previewImagePath = null }
        )
    }
}

@Composable
private fun ContextualCopySelectionBar(
    selectedBlocksCount: Int,
    totalBlocksCount: Int,
    hasBlockedText: Boolean,
    onSelectAll: () -> Unit,
    onCopy: () -> Unit,
    onClear: () -> Unit
) {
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
            text = if (selectedBlocksCount > 0) "$selectedBlocksCount dipilih" else "Teks diblok",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (totalBlocksCount > 1 && selectedBlocksCount in 1 until totalBlocksCount) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable { onSelectAll() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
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

            if (selectedBlocksCount > 0 || hasBlockedText) {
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
