package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteImageBlockEditorCard(
    index: Int,
    block: NoteBlockEditorState,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onTextValueChange: (TextFieldValue) -> Unit,
    onFocused: () -> Unit,
    onToggleSelect: () -> Unit,
    onPreviewImage: (String) -> Unit,
    onRemoveBlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val borderColor = if (isSelected) AmberSecondary else CrimsonPrimary.copy(alpha = 0.85f)
    val borderWidth = if (isSelected) 2.2.dp else 1.2.dp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("note_media_block_$index"),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) Color(0xFF281524) else Color(0xFF120C1B).copy(alpha = 0.85f),
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. GAMBAR DI ATAS (dengan nomor urut 1..10, zoom, hapus, dan long-press untuk blok/pilih)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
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
                    contentDescription = "Gambar Catatan ${index + 1}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 150.dp, max = 240.dp)
                )

                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(AmberSecondary.copy(alpha = 0.22f))
                    )
                }

                // Top-left: Nomor gambar (1..10) + ikon zoom / status diblok
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) AmberSecondary else Color(0xD9140E1E)
                            )
                            .border(
                                1.dp,
                                if (isSelected) AmberSecondary else CrimsonPrimary.copy(alpha = 0.85f),
                                RoundedCornerShape(12.dp)
                            )
                            .combinedClickable(
                                onClick = {
                                    if (isSelectionMode) onToggleSelect() else onPreviewImage(block.imagePath)
                                },
                                onLongClick = onToggleSelect
                            )
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Diblok",
                                tint = Color(0xFF140E1E),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                        }
                        Text(
                            text = if (isSelected) "${index + 1} • Diblok" else "${index + 1}",
                            color = if (isSelected) Color(0xFF140E1E) else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (!isSelectionMode) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ZoomIn,
                                contentDescription = "Perbesar Gambar",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                // Top-right: hanya tombol hapus gambar (tanpa ikon salin permanen)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(0xD92B101A))
                        .border(1.dp, Color(0xFFFF5252), CircleShape)
                        .clickable { onRemoveBlock() }
                        .testTag("remove_image_button_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Hapus Gambar ${index + 1}",
                        tint = Color(0xFFFF8A80),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            // Garis pemisah tipis antara gambar di atas dan tulisan di bawah
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isSelected) AmberSecondary.copy(alpha = 0.5f) else CrimsonPrimary.copy(alpha = 0.35f))
                    .padding(top = 1.dp)
            )

            // 2. TULISAN TEKS DI BAWAH GAMBAR
            TextField(
                value = block.textValue,
                onValueChange = onTextValueChange,
                placeholder = {
                    Text(
                        text = "Tulis teks di bawah gambar ${index + 1}...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.42f)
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
                    .heightIn(min = 72.dp)
                    .onFocusChanged { if (it.isFocused) onFocused() }
                    .testTag("note_block_text_input_$index")
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteImageBlockPreviewCard(
    index: Int,
    block: NoteMediaBlock,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onToggleSelect: () -> Unit,
    onPreviewImage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val borderColor = if (isSelected) AmberSecondary else CrimsonPrimary.copy(alpha = 0.85f)
    val borderWidth = if (isSelected) 2.2.dp else 1.2.dp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("note_preview_block_$index"),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) Color(0xFF281524) else Color(0xFF120C1B).copy(alpha = 0.82f),
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Gambar di atas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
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
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 150.dp, max = 240.dp)
                )

                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(AmberSecondary.copy(alpha = 0.22f))
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) AmberSecondary else Color(0xD9140E1E))
                            .border(
                                1.dp,
                                if (isSelected) AmberSecondary else CrimsonPrimary.copy(alpha = 0.85f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Diblok",
                                tint = Color(0xFF140E1E),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                        }
                        Text(
                            text = if (isSelected) "${index + 1} • Diblok" else "${index + 1}",
                            color = if (isSelected) Color(0xFF140E1E) else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Tulisan di bawah gambar (bisa diblok/disalin secara native)
            if (block.text.isNotBlank()) {
                SelectionContainer {
                    Text(
                        text = block.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.9f),
                        lineHeight = 22.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FullscreenImagePreviewDialog(
    imagePath: String,
    onCopyImage: (String) -> Unit,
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
                            text = "Salin Gambar",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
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
