package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.media.NoteMediaBlock
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CrimsonPrimary
import java.io.File

data class NoteBlockEditorState(
    val id: String,
    val imagePath: String,
    val textValue: TextFieldValue
) {
    fun toMediaBlock(): NoteMediaBlock = NoteMediaBlock(
        id = id,
        imagePath = imagePath,
        text = textValue.text
    )
}

/**
 * Tampilan isi catatan persis seperti email / dokumen:
 * Gambar tampil utuh tanpa badge nomor, tanpa tombol silang, tanpa kotak/border terpisah,
 * langsung diikuti tulisan teks di bawahnya.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun UnifiedMediaTextFlowItem(
    index: Int,
    block: NoteBlockEditorState,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    isFocusedBlock: Boolean,
    focusRequester: FocusRequester,
    onTextValueChange: (TextFieldValue) -> Unit,
    onFocused: () -> Unit,
    onToggleSelect: () -> Unit,
    onPreviewImage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isSelected) {
                    Modifier
                        .background(AmberSecondary.copy(alpha = 0.16f))
                        .border(1.5.dp, AmberSecondary.copy(alpha = 0.85f))
                } else {
                    Modifier
                }
            )
            .testTag("note_media_block_$index")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = {
                        if (isSelectionMode) {
                            onToggleSelect()
                        } else {
                            onPreviewImage(block.imagePath)
                        }
                    },
                    onLongClick = onToggleSelect
                )
                .testTag("note_image_item_$index")
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(File(block.imagePath))
                    .crossfade(true)
                    .build(),
                contentDescription = "Gambar ${index + 1}",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
            )

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(AmberSecondary.copy(alpha = 0.22f))
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AmberSecondary)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Diblok",
                        tint = Color(0xFF140E1E),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "Diblok",
                        color = Color(0xFF140E1E),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Tulisan teks langsung di bawah gambar tanpa folder/kolom/border
        Box(modifier = Modifier.fillMaxWidth()) {
            UnifiedInlineTextField(
                value = block.textValue,
                onValueChange = onTextValueChange,
                placeholder = if (isFocusedBlock) "Tulis teks..." else "",
                onFocused = onFocused,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .defaultMinSize(minHeight = 28.dp)
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .testTag("note_block_text_input_$index")
            )

            if (isSelectionMode) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .combinedClickable(
                            onClick = onToggleSelect,
                            onLongClick = onToggleSelect
                        )
                        .testTag("note_block_text_select_overlay_$index")
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun UnifiedSelectableLeadingTextBlock(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    placeholder: String,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    hasBlocksBelow: Boolean,
    onFocused: () -> Unit,
    onToggleSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isSelected) {
                    Modifier
                        .background(AmberSecondary.copy(alpha = 0.16f))
                        .border(1.5.dp, AmberSecondary.copy(alpha = 0.85f))
                } else {
                    Modifier
                }
            )
            .testTag("note_leading_text_block")
    ) {
        UnifiedInlineTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            onFocused = onFocused,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = if (hasBlocksBelow) 20.dp else 320.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .testTag("note_content_input")
        )

        if (isSelected) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AmberSecondary)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Teks Diblok",
                    tint = Color(0xFF140E1E),
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "Diblok",
                    color = Color(0xFF140E1E),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (isSelectionMode && value.text.isNotBlank()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .combinedClickable(
                        onClick = onToggleSelect,
                        onLongClick = onToggleSelect
                    )
                    .testTag("note_leading_text_select_overlay")
            )
        }
    }
}

@Composable
fun UnifiedInlineTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    placeholder: String,
    onFocused: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textStyle = MaterialTheme.typography.bodyLarge.copy(
        color = Color.White,
        lineHeight = 22.sp
    )

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = textStyle,
        cursorBrush = SolidColor(CrimsonPrimary),
        modifier = modifier
            .onFocusChanged { if (it.isFocused) onFocused() },
        decorationBox = { innerTextField ->
            Box(modifier = Modifier.fillMaxWidth()) {
                if (value.text.isEmpty() && placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = Color.White.copy(alpha = 0.38f),
                            lineHeight = 22.sp
                        )
                    )
                }
                innerTextField()
            }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun UnifiedMediaTextPreviewItem(
    index: Int,
    block: NoteMediaBlock,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onToggleSelect: () -> Unit,
    onPreviewImage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isSelected) {
                    Modifier
                        .background(AmberSecondary.copy(alpha = 0.16f))
                        .border(1.5.dp, AmberSecondary.copy(alpha = 0.85f))
                } else {
                    Modifier
                }
            )
            .testTag("note_preview_block_$index")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = {
                        if (isSelectionMode) onToggleSelect() else onPreviewImage(block.imagePath)
                    },
                    onLongClick = onToggleSelect
                )
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(File(block.imagePath))
                    .crossfade(true)
                    .build(),
                contentDescription = "Gambar Catatan ${index + 1}",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
            )

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(AmberSecondary.copy(alpha = 0.22f))
                )
            }
        }

        if (block.text.isNotBlank()) {
            SelectionContainer {
                Text(
                    text = block.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.92f),
                    lineHeight = 22.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FullscreenImagePreviewDialog(
    imagePath: String,
    onCopyImage: (String) -> Unit,
    onDeleteImage: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showCopyAction by remember(imagePath) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .combinedClickable(
                    onClick = {
                        if (showCopyAction) showCopyAction = false else onDismiss()
                    },
                    onLongClick = { showCopyAction = !showCopyAction }
                )
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(File(imagePath))
                    .crossfade(true)
                    .build(),
                contentDescription = "Pratinjau Gambar Penuh",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(
                    visible = showCopyAction,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(CrimsonPrimary)
                            .clickable {
                                onCopyImage(imagePath)
                                showCopyAction = false
                            }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                            .testTag("fullscreen_copy_image_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Salin Gambar",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Salin",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (onDeleteImage != null) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2B101A))
                            .border(1.dp, Color(0xFFFF5252), CircleShape)
                            .clickable {
                                onDeleteImage()
                                onDismiss()
                            }
                            .testTag("fullscreen_delete_image_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Hapus Gambar",
                            tint = Color(0xFFFF8A80),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E1728))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .clickable { onDismiss() }
                        .testTag("close_fullscreen_image_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup Pratinjau",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
