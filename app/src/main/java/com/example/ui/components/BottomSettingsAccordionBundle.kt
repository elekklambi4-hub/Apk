package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NoteEntity
import com.example.data.preferences.UserDesignPreferences
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CrimsonPrimary

/**
 * Bundles the 4 main feature sections:
 * 1. Fokus Latar Utama (Background focus / vertical bias & dimming)
 * 2. Fitur Istimewa (Special features: wallpaper card, cosmic particles, stealth privacy, cinema mode)
 * 3. Kecerahan Latar & Tata Letak (Dimming sliders, card opacity, view mode)
 * 4. Statistik & Cadangan (Notes stats & clipboard backup)
 *
 * Positioned in the bottom-left corner with an animated Plus (+) FAB and expandable accordion elements.
 */
@Composable
fun BottomSettingsAccordionBundle(
    preferences: UserDesignPreferences,
    notes: List<NoteEntity>,
    onPreferencesChange: ((UserDesignPreferences) -> UserDesignPreferences) -> Unit,
    modifier: Modifier = Modifier,
    isBundleOpen: Boolean = false,
    onBundleOpenChange: (Boolean) -> Unit = {},
    onCinemaModeClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var isCameraPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val settingsCameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        isCameraPermissionGranted = granted
        Toast.makeText(
            context,
            if (granted) "Izin kamera diizinkan perangkat" else "Izin kamera ditolak — buka Pengaturan HP",
            Toast.LENGTH_SHORT
        ).show()
    }

    // Individual accordion states for each of the 4 features (always closed by default)
    var isFocusExpanded by remember { mutableStateOf(false) }
    var isSpecialExpanded by remember { mutableStateOf(false) }
    var isBrightnessExpanded by remember { mutableStateOf(false) }
    var isStatsExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        // Scrim backdrop when accordion bundle is opened (tappable to close)
        if (isBundleOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onBundleOpenChange(false)
                    }
            )
        }

        // Expandable Accordion Panel dropping down smoothly below the top bar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 64.dp, bottom = 20.dp, start = 16.dp, end = 16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedVisibility(
                visible = isBundleOpen,
                enter = expandVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
                    expandFrom = Alignment.Top
                ) + fadeIn(),
                exit = shrinkVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
                    shrinkTowards = Alignment.Top
                ) + fadeOut()
            ) {
                GlassCard(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .heightIn(max = 500.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .testTag("bottom_left_accordion_panel"),
                    shape = RoundedCornerShape(24.dp),
                    backgroundColor = Color(0xFF140F1B),
                    opacity = 0.92f,
                    borderColor = Color(0x66FF2A55),
                    borderWidth = 1.5.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Header Bar of Accordion Panel
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(CrimsonPrimary.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = null,
                                        tint = CrimsonPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Fitur & Pengaturan",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "4 Elemen Accordion",
                                        color = AmberSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            // Close Button
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF22162B))
                                    .clickable { onBundleOpenChange(false) }
                                    .testTag("close_accordion_bundle_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Tutup Panel",
                                    tint = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Scrollable List containing the 4 Accordion Elements
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // 1. ACCORDION: FOKUS LATAR UTAMA
                            AccordionItemCard(
                                isExpanded = isFocusExpanded,
                                onToggle = { isFocusExpanded = !isFocusExpanded },
                                icon = Icons.Default.Tune,
                                iconTint = CrimsonPrimary,
                                iconBgColor = CrimsonPrimary.copy(alpha = 0.25f),
                                title = "Fokus Latar Utama",
                                subtitle = if (isFocusExpanded) "Tutup fokus tubuh & kecerahan" else "Buka fokus tubuh & kecerahan",
                                cardOpacity = preferences.cardGlassOpacity,
                                borderColor = Color(0x40FF2A55)
                            ) {
                                Text(
                                    text = "Pilih bagian tubuh karakter yang ingin ditampilkan:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontSize = 12.sp
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                val focusOptions = listOf(
                                    "Badan & Kaki" to 0.35f,
                                    "Tengah" to 0.0f,
                                    "Wajah & Bahu" to -0.3f
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    focusOptions.forEach { (label, bias) ->
                                        val isSelected = kotlin.math.abs(preferences.mainVerticalBias - bias) < 0.08f
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (isSelected) CrimsonPrimary.copy(alpha = 0.35f)
                                                    else Color(0xFF22182D).copy(alpha = 0.7f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isSelected) CrimsonPrimary else Color(0x22FFFFFF),
                                                    RoundedCornerShape(10.dp)
                                                )
                                                .clickable {
                                                    onPreferencesChange { it.copy(mainVerticalBias = bias) }
                                                }
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) CrimsonPrimary else Color.White
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Slider Kegelapan Latar Utama
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Kegelapan Latar Utama",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${(preferences.mainDimming * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrimsonPrimary
                                    )
                                }

                                Slider(
                                    value = preferences.mainDimming,
                                    onValueChange = { newValue ->
                                        onPreferencesChange { it.copy(mainDimming = newValue) }
                                    },
                                    valueRange = 0.10f..0.70f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = CrimsonPrimary,
                                        activeTrackColor = CrimsonPrimary,
                                        inactiveTrackColor = Color(0xFF33203E)
                                    ),
                                    modifier = Modifier.testTag("bundle_slider_main_dimming")
                                )
                            }

                            // 2. ACCORDION: FITUR ISTIMEWA
                            AccordionItemCard(
                                isExpanded = isSpecialExpanded,
                                onToggle = { isSpecialExpanded = !isSpecialExpanded },
                                icon = Icons.Default.AutoAwesome,
                                iconTint = AmberSecondary,
                                iconBgColor = AmberSecondary.copy(alpha = 0.25f),
                                title = "✨ Fitur Istimewa",
                                subtitle = if (isSpecialExpanded) "Tutup fitur visual eksklusif" else "Buka partikel, stealth & wallpaper",
                                cardOpacity = preferences.cardGlassOpacity,
                                borderColor = Color(0x66FFB74D)
                            ) {
                                // Latar Gambar Kartu Catatan
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF22162B).copy(alpha = 0.6f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Latar Gambar Kartu",
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = "Ilustrasi Temple of Space pada kartu",
                                            color = Color.White.copy(alpha = 0.6f),
                                            fontSize = 10.sp
                                        )
                                    }
                                    Switch(
                                        checked = preferences.useCardBackgroundImage,
                                        onCheckedChange = { isChecked ->
                                            onPreferencesChange { it.copy(useCardBackgroundImage = isChecked) }
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = AmberSecondary,
                                            checkedTrackColor = AmberSecondary.copy(alpha = 0.4f),
                                            uncheckedThumbColor = Color.Gray,
                                            uncheckedTrackColor = Color(0xFF33203E)
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Efek Partikel Kosmik
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF22162B).copy(alpha = 0.6f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Efek Partikel Kosmik",
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = "Taburan debu bintang melayang",
                                            color = Color.White.copy(alpha = 0.6f),
                                            fontSize = 10.sp
                                        )
                                    }
                                    Switch(
                                        checked = preferences.enableCosmicParticles,
                                        onCheckedChange = { isChecked ->
                                            onPreferencesChange { it.copy(enableCosmicParticles = isChecked) }
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = AmberSecondary,
                                            checkedTrackColor = AmberSecondary.copy(alpha = 0.4f),
                                            uncheckedThumbColor = Color.Gray,
                                            uncheckedTrackColor = Color(0xFF33203E)
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Mode Penyamaran Judul Terkunci
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF22162B).copy(alpha = 0.6f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Mode Penyamaran Terkunci",
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = "Sensor judul (••••••••)",
                                            color = Color.White.copy(alpha = 0.6f),
                                            fontSize = 10.sp
                                        )
                                    }
                                    Switch(
                                        checked = preferences.stealthPrivacyMode,
                                        onCheckedChange = { isChecked ->
                                            onPreferencesChange { it.copy(stealthPrivacyMode = isChecked) }
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = CrimsonPrimary,
                                            checkedTrackColor = CrimsonPrimary.copy(alpha = 0.4f),
                                            uncheckedThumbColor = Color.Gray,
                                            uncheckedTrackColor = Color(0xFF33203E)
                                        )
                                    )
                                }

                                if (onCinemaModeClick != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(Color(0xFF5A2A1A), Color(0xFF7A3A25))
                                                )
                                            )
                                            .clickable {
                                                onBundleOpenChange(false)
                                                onCinemaModeClick()
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Collections,
                                                    contentDescription = null,
                                                    tint = AmberSecondary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Mode Galeri Wallpaper Penuh",
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    fontSize = 12.sp
                                                )
                                            }
                                            Text(
                                                text = "Buka",
                                                fontWeight = FontWeight.Bold,
                                                color = AmberSecondary,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }

                            // 3. ACCORDION: KECERAHAN LATAR & TATA LETAK
                            AccordionItemCard(
                                isExpanded = isBrightnessExpanded,
                                onToggle = { isBrightnessExpanded = !isBrightnessExpanded },
                                icon = Icons.Default.Palette,
                                iconTint = CrimsonPrimary,
                                iconBgColor = CrimsonPrimary.copy(alpha = 0.25f),
                                title = "Kecerahan Latar & Tata Letak",
                                subtitle = if (isBrightnessExpanded) "Tutup slider redup & mode grid" else "Buka slider redup & mode grid",
                                cardOpacity = preferences.cardGlassOpacity,
                                borderColor = Color(0x33FF2A55)
                            ) {
                                // Layar Edit Dimming
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Layar Edit (Gambar No. 2)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${(preferences.editDimming * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrimsonPrimary
                                    )
                                }

                                Slider(
                                    value = preferences.editDimming,
                                    onValueChange = { newValue ->
                                        onPreferencesChange { it.copy(editDimming = newValue) }
                                    },
                                    valueRange = 0.05f..0.60f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = CrimsonPrimary,
                                        activeTrackColor = CrimsonPrimary,
                                        inactiveTrackColor = Color(0xFF33203E)
                                    )
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                // Layar Pengaturan Dimming
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Layar Pengaturan (Gambar No. 3)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${(preferences.settingsDimming * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberSecondary
                                    )
                                }

                                Slider(
                                    value = preferences.settingsDimming,
                                    onValueChange = { newValue ->
                                        onPreferencesChange { it.copy(settingsDimming = newValue) }
                                    },
                                    valueRange = 0.05f..0.60f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = AmberSecondary,
                                        activeTrackColor = AmberSecondary,
                                        inactiveTrackColor = Color(0xFF33203E)
                                    )
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Mode Skala Gambar Pengaturan (Full Layar Tanpa Blur vs Crop vs Fit)
                                Text(
                                    text = "Format Gambar Pengaturan",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val scaleOptions = listOf(
                                        Triple("Utuh (Asli)", "FIT", "Sesuai gambar asli, tanpa zoom & tanpa potongan"),
                                        Triple("Crop Layar", "CROP", "Penuh layar (terpotong sisi)"),
                                        Triple("Regang Penuh", "FILL_BOUNDS", "Isi penuh layar")
                                    )

                                    scaleOptions.forEach { (label, mode, _) ->
                                        val isSelected = preferences.settingsScaleMode == mode
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (isSelected) AmberSecondary.copy(alpha = 0.35f)
                                                    else Color(0xFF22182D).copy(alpha = 0.7f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isSelected) AmberSecondary else Color(0x22FFFFFF),
                                                    RoundedCornerShape(10.dp)
                                                )
                                                .clickable {
                                                    onPreferencesChange {
                                                        it.copy(
                                                            settingsScaleMode = mode,
                                                            settingsFitAmbientMode = (mode == "FIT")
                                                        )
                                                    }
                                                }
                                                .padding(vertical = 8.dp, horizontal = 2.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) AmberSecondary else Color.White
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Transparansi Kaca Catatan
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Transparansi Kaca Catatan",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${(preferences.cardGlassOpacity * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberSecondary
                                    )
                                }

                                Slider(
                                    value = preferences.cardGlassOpacity,
                                    onValueChange = { newValue ->
                                        onPreferencesChange { it.copy(cardGlassOpacity = newValue) }
                                    },
                                    valueRange = 0.25f..0.90f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = AmberSecondary,
                                        activeTrackColor = AmberSecondary,
                                        inactiveTrackColor = Color(0xFF33203E)
                                    )
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Toggle Grid / List
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF22182D).copy(alpha = 0.7f))
                                        .clickable {
                                            onPreferencesChange { it.copy(isGridView = !it.isGridView) }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (preferences.isGridView) Icons.Default.GridView else Icons.Default.ViewAgenda,
                                            contentDescription = null,
                                            tint = AmberSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (preferences.isGridView) "Mode Tampilan: Grid (2 Kolom)" else "Mode Tampilan: Daftar (1 Kolom)",
                                            fontSize = 12.sp,
                                            color = Color.White,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Text(
                                        text = "Ubah",
                                        fontSize = 11.sp,
                                        color = AmberSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // 4. ACCORDION: STATISTIK & CADANGAN CATATAN
                            val totalNotes = notes.size
                            val lockedNotesCount = notes.count { it.isLocked }
                            val pinnedNotesCount = notes.count { it.isPinned }
                            val totalWordCount = notes.sumOf { note ->
                                if (note.content.isBlank()) 0 else note.content.trim().split("\\s+".toRegex()).size
                            }

                            AccordionItemCard(
                                isExpanded = isStatsExpanded,
                                onToggle = { isStatsExpanded = !isStatsExpanded },
                                icon = Icons.Default.Security,
                                iconTint = AmberSecondary,
                                iconBgColor = AmberSecondary.copy(alpha = 0.25f),
                                title = "Statistik & Cadangan Catatan",
                                subtitle = if (isStatsExpanded) "Tutup data catatan & cadangan" else "Buka data catatan & cadangan",
                                cardOpacity = preferences.cardGlassOpacity,
                                borderColor = Color(0x33FF2A55)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Ringkasan Data Tersimpan",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )

                                    TextButton(
                                        onClick = {
                                            val summary = buildString {
                                                appendLine("=== RINGKASAN CATATAN PRIBADI ===")
                                                appendLine("Total Catatan: $totalNotes")
                                                appendLine("Catatan Terkunci: $lockedNotesCount")
                                                appendLine("Catatan Tersemat: $pinnedNotesCount")
                                                appendLine("Total Kata: $totalWordCount")
                                                appendLine("---------------------------------")
                                                notes.forEachIndexed { i, n ->
                                                    appendLine("${i + 1}. [${n.category}] ${n.title} ${if (n.isLocked) "🔒" else ""}")
                                                }
                                            }
                                            clipboardManager.setText(AnnotatedString(summary))
                                            Toast.makeText(context, "Ringkasan disalin ke papan klip!", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = null,
                                            tint = CrimsonPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = "Salin Data", color = CrimsonPrimary, fontSize = 11.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF22162B).copy(alpha = 0.7f))
                                            .padding(vertical = 8.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(text = "$totalNotes", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                                            Text(text = "Total", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF22162B).copy(alpha = 0.7f))
                                            .padding(vertical = 8.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(text = "$lockedNotesCount", fontWeight = FontWeight.Bold, color = AmberSecondary, fontSize = 16.sp)
                                            Text(text = "Terkunci", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF22162B).copy(alpha = 0.7f))
                                            .padding(vertical = 8.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(text = "$totalWordCount", fontWeight = FontWeight.Bold, color = CrimsonPrimary, fontSize = 16.sp)
                                            Text(text = "Total Kata", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Status Izin Perangkat
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF22162B).copy(alpha = 0.7f))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Izin Perangkat (Kamera)",
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = if (isCameraPermissionGranted) "Diizinkan perangkat" else "Belum diizinkan — ketuk Izinkan",
                                            color = if (isCameraPermissionGranted) AmberSecondary else Color.White.copy(alpha = 0.6f),
                                            fontSize = 10.sp
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (!isCameraPermissionGranted) {
                                            Text(
                                                text = "Izinkan",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(CrimsonPrimary)
                                                    .clickable {
                                                        settingsCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                        Text(
                                            text = "Info HP",
                                            color = AmberSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color.White.copy(alpha = 0.08f))
                                                .clickable {
                                                    val intent = Intent(
                                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                        Uri.fromParts("package", context.packageName, null)
                                                    )
                                                    context.startActivity(intent)
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Reusable animated Accordion Item Card for the bottom-left bundle.
 */
@Composable
fun AccordionItemCard(
    modifier: Modifier = Modifier,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    icon: ImageVector,
    iconTint: Color,
    iconBgColor: Color,
    title: String,
    subtitle: String,
    cardOpacity: Float,
    borderColor: Color = Color(0x33FF2A55),
    content: @Composable ColumnScope.() -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "accordion_item_arrow_rotation"
    )

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        opacity = cardOpacity,
        borderColor = borderColor
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(iconBgColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                        Text(
                            text = subtitle,
                            fontSize = 10.5.sp,
                            color = iconTint
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Tutup Panel" else "Buka Panel",
                    tint = Color.White,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(rotation)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy)) + fadeIn(),
                exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy)) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp)
                ) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0x22FFFFFF))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    content()
                }
            }
        }
    }
}
