package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.media.NoteMediaHelper
import com.example.data.model.NoteEntity
import com.example.data.preferences.UserDesignPreferences
import com.example.ui.components.CosmicParticlesOverlay
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CrimsonPrimary
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NoteListScreen(
    notes: List<NoteEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    categories: List<String>,
    selectedCategory: String,
    onCategorySelect: (String) -> Unit,
    preferences: UserDesignPreferences,
    onOpenSettings: () -> Unit,
    onToggleViewMode: () -> Unit,
    onCreateNote: () -> Unit,
    onNoteClick: (Long) -> Unit,
    onTogglePin: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    onPreferencesChange: ((UserDesignPreferences) -> UserDesignPreferences) -> Unit = {}
) {
    var unlockTargetNote by remember { mutableStateOf<NoteEntity?>(null) }
    var enteredPassword by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }
    var showPasswordText by remember { mutableStateOf(false) }

    var isSearchOpen by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background Image 1 (Full screen, aligned to show from body down to feet)
        Image(
            painter = painterResource(id = R.drawable.bg_notes_main),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = androidx.compose.ui.BiasAlignment(0f, preferences.mainVerticalBias),
            modifier = Modifier.fillMaxSize()
        )

        // Custom Dimming / Vignette Overlay based on user's preference
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = preferences.mainDimming * 0.4f),
                            Color.Black.copy(alpha = preferences.mainDimming),
                            Color.Black.copy(alpha = preferences.mainDimming + 0.15f)
                        )
                    )
                )
        )

        // Fitur Istimewa: Cosmic Floating Particles Effect
        if (preferences.enableCosmicParticles) {
            CosmicParticlesOverlay(modifier = Modifier.fillMaxSize(), particleCount = 20)
        }

        // Content Area respecting system safe insets
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // Header Top Bar with Search button next to "Catatan", and Settings button at top right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        // Tombol pencarian dekat tulisan catatan
                        GlassPill(
                            modifier = Modifier
                                .testTag("search_toggle_button")
                                .clickable { isSearchOpen = !isSearchOpen }
                                .padding(2.dp),
                            opacity = if (isSearchOpen || searchQuery.isNotBlank()) 0.85f else 0.6f,
                            borderColor = if (isSearchOpen || searchQuery.isNotBlank()) CrimsonPrimary else Color(0x33FFFFFF)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Cari Catatan",
                                tint = if (isSearchOpen || searchQuery.isNotBlank()) CrimsonPrimary else Color.White,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = "${notes.size} Catatan tersimpan",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrimsonPrimary
                    )
                }

                // Settings Icon in the top right corner (tombol grid dihapus sesuai permintaan)
                GlassPill(
                    modifier = Modifier
                        .testTag("settings_button_top_right")
                        .clickable { onOpenSettings() }
                        .padding(4.dp),
                    opacity = 0.7f,
                    borderColor = Color(0x66FF2A55)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Pengaturan",
                        tint = CrimsonPrimary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
            }

            // Expandable Search Bar triggered by search button next to "Catatan"
            AnimatedVisibility(
                visible = isSearchOpen || searchQuery.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    opacity = 0.75f,
                    borderColor = Color(0x33FF2A55)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cari",
                            tint = CrimsonPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    text = "Cari judul catatan...",
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 14.sp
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
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_notes_input")
                        )
                        IconButton(
                            onClick = {
                                if (searchQuery.isNotEmpty()) {
                                    onSearchQueryChange("")
                                } else {
                                    isSearchOpen = false
                                }
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Tutup Pencarian",
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }


            // Notes List / Grid (Tampilan bersih tanpa placeholder "Belum ada catatan")
            if (notes.isEmpty()) {
                if (searchQuery.isNotEmpty()) {
                    // Hanya tampilkan jika sedang mencari dan tidak ada hasil
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        opacity = preferences.cardGlassOpacity,
                        borderColor = Color(0x33FF2A55)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonPrimary.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = CrimsonPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tidak ada hasil ditemukan",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Coba kata kunci pencarian lain atau pilih kategori Semua",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
                // Catatan kosong tanpa pencarian dibiarkan bersih tanpa kartu "Belum ada catatan"
            } else {
                if (preferences.isGridView) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp, top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(notes, key = { it.id }) { note ->
                            NoteTitleOnlyCardItem(
                                note = note,
                                cardOpacity = preferences.cardGlassOpacity,
                                useCardBackgroundImage = preferences.useCardBackgroundImage,
                                isStealthMode = preferences.stealthPrivacyMode,
                                onClick = {
                                    if (note.isLocked) {
                                        unlockTargetNote = note
                                        enteredPassword = ""
                                        passwordError = false
                                    } else {
                                        onNoteClick(note.id)
                                    }
                                },
                                onTogglePin = { onTogglePin(note) }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 96.dp, top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(notes, key = { it.id }) { note ->
                            NoteTitleOnlyCardItem(
                                note = note,
                                cardOpacity = preferences.cardGlassOpacity,
                                useCardBackgroundImage = preferences.useCardBackgroundImage,
                                isStealthMode = preferences.stealthPrivacyMode,
                                onClick = {
                                    if (note.isLocked) {
                                        unlockTargetNote = note
                                        enteredPassword = ""
                                        passwordError = false
                                    } else {
                                        onNoteClick(note.id)
                                    }
                                },
                                onTogglePin = { onTogglePin(note) }
                            )
                        }
                    }
                }
            }
        }

        // Floating Action Button (+) with glowing Crimson gradient
        FloatingActionButton(
            onClick = onCreateNote,
            containerColor = CrimsonPrimary,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(24.dp)
                .testTag("create_note_fab")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Buat Catatan Baru",
                modifier = Modifier.size(28.dp)
            )
        }
    }

    // Unlock Password Dialog
    unlockTargetNote?.let { targetNote ->
        AlertDialog(
            onDismissRequest = {
                unlockTargetNote = null
                enteredPassword = ""
                passwordError = false
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = CrimsonPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Catatan Terkunci", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        text = "Masukkan kata sandi untuk membuka catatan \"${targetNote.title}\":",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = enteredPassword,
                        onValueChange = {
                            enteredPassword = it
                            passwordError = false
                        },
                        placeholder = { Text("Kata sandi...", color = Color.White.copy(alpha = 0.4f)) },
                        visualTransformation = if (showPasswordText) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPasswordText = !showPasswordText }) {
                                Icon(
                                    imageVector = if (showPasswordText) Icons.Default.VisibilityOff else Icons.Default.Visibility,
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
                        isError = passwordError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("unlock_password_input")
                    )
                    if (passwordError) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Kata sandi salah! Silakan coba lagi.",
                            color = Color(0xFFFF5252),
                            fontSize = 12.sp
                        )
                    }
                }
            },
            containerColor = Color(0xFF1D1526),
            confirmButton = {
                TextButton(
                    onClick = {
                        if (targetNote.password == null || enteredPassword == targetNote.password) {
                            val id = targetNote.id
                            unlockTargetNote = null
                            enteredPassword = ""
                            passwordError = false
                            onNoteClick(id)
                        } else {
                            passwordError = true
                        }
                    },
                    modifier = Modifier.testTag("submit_unlock_button")
                ) {
                    Text(text = "Buka", color = CrimsonPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        unlockTargetNote = null
                        enteredPassword = ""
                        passwordError = false
                    }
                ) {
                    Text(text = "Batal", color = Color.White.copy(alpha = 0.7f))
                }
            }
        )
    }
}

/**
 * Note Card Item:
 * Custom background image with Genshin Asmoday's Domain artwork
 * Title text is styled with crisp drop shadow and high contrast ensuring it is 100% clearly readable!
 */
@Composable
fun NoteTitleOnlyCardItem(
    note: NoteEntity,
    cardOpacity: Float,
    useCardBackgroundImage: Boolean,
    isStealthMode: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit
) {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("d MMM yyyy, HH:mm", Locale("id", "ID")) }
    val formattedDate = remember(note.updatedAt) { dateFormat.format(Date(note.updatedAt)) }
    val attachedImages = remember(note.imagePaths) { NoteMediaHelper.decodeImagePaths(note.imagePaths) }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "card_press_scale"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .testTag("note_card_${note.id}"),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF140C1A),
        border = BorderStroke(
            if (note.isPinned) 1.8.dp else 1.2.dp,
            CrimsonPrimary.copy(alpha = if (note.isPinned) 1f else 0.85f)
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Background Image: Asmoday's Domain (clean, vibrant, without murky dark overlays)
            if (useCardBackgroundImage) {
                Image(
                    painter = painterResource(id = R.drawable.bg_note_card),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color(note.colorHex).copy(alpha = cardOpacity))
                )
            }

            // Card Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                // Header Row: Category Badge & Badges (Lock & Pin) with floating translucent badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xD90D0814))
                            .border(1.dp, CrimsonPrimary.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = note.category,
                            color = CrimsonPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!note.isLocked) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xD90D0814))
                                    .border(1.dp, Color(0x33FFFFFF), CircleShape)
                                    .clickable {
                                        NoteMediaHelper.copyNoteAndImagesToClipboard(
                                            context = context,
                                            title = note.title,
                                            content = note.content,
                                            imagePaths = attachedImages
                                        )
                                    }
                                    .testTag("card_copy_note_${note.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Salin Catatan",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        if (note.isLocked) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xD90D0814))
                                    .border(1.dp, AmberSecondary.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Catatan Terkunci",
                                    tint = AmberSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xD90D0814))
                                .border(
                                    1.dp,
                                    if (note.isPinned) CrimsonPrimary else Color(0x33FFFFFF),
                                    CircleShape
                                )
                                .clickable { onTogglePin() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (note.isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                                contentDescription = if (note.isPinned) "Lepas Sematan" else "Sematkan Catatan",
                                tint = if (note.isPinned) CrimsonPrimary else Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Title Text inside a slim localized glass plaque - wraps content to match title length
                val displayTitle = if (isStealthMode && note.isLocked) "••••••••••••" else note.title
                Box(
                    modifier = Modifier
                        .wrapContentWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xD90E0818))
                        .border(1.2.dp, CrimsonPrimary, RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = displayTitle,
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            shadow = Shadow(
                                color = Color.Black,
                                offset = Offset(1.2f, 1.2f),
                                blurRadius = 3f
                            )
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 19.sp
                    )
                }

                if (attachedImages.isNotEmpty() && !(isStealthMode && note.isLocked)) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        attachedImages.take(3).forEach { imgPath ->
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(File(imgPath))
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Lampiran Gambar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, CrimsonPrimary.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                            )
                        }
                        if (attachedImages.size > 3) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xD90E0818))
                                    .border(1.dp, CrimsonPrimary.copy(alpha = 0.7f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+${attachedImages.size - 3}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Date stamp & image count badge
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xD90D0814))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = formattedDate,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    if (attachedImages.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xD90D0814))
                                .border(0.8.dp, CrimsonPrimary.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Jumlah Gambar",
                                tint = CrimsonPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${attachedImages.size}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }
    }
}
