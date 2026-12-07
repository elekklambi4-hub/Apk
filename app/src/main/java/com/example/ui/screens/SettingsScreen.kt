package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RestartAlt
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.NoteEntity
import com.example.data.preferences.UserDesignPreferences
import com.example.ui.components.BottomSettingsAccordionBundle
import com.example.ui.components.CosmicParticlesOverlay
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CrimsonPrimary

@Composable
fun SettingsScreen(
    preferences: UserDesignPreferences,
    notes: List<NoteEntity> = emptyList(),
    onPreferencesChange: ((UserDesignPreferences) -> UserDesignPreferences) -> Unit,
    onNavigateBack: () -> Unit
) {
    BackHandler {
        onNavigateBack()
    }

    val context = LocalContext.current

    // Fullscreen Wallpaper Cinema Mode state
    var isCinemaModeActive by remember { mutableStateOf(false) }
    // Master open/close state for settings accordion features
    var isBundleOpen by remember { mutableStateOf(false) }

    val plusRotation by animateFloatAsState(
        targetValue = if (isBundleOpen) 45f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "settings_plus_rotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF130E19),
                        Color(0xFF161020),
                        Color(0xFF0C101E),
                        Color(0xFF050812)
                    )
                )
            )
    ) {
        val settingsContentScale = when (preferences.settingsScaleMode) {
            "CROP" -> ContentScale.Crop
            "FILL_BOUNDS" -> ContentScale.FillBounds
            else -> ContentScale.Fit
        }

        val settingsBitmap = ImageBitmap.imageResource(id = R.drawable.bg_notes_settings)

        // Gambar Pengaturan utuh sesuai gambar: tajam, jernih, tanpa zoom dan tanpa potongan
        Image(
            bitmap = settingsBitmap,
            contentDescription = "Gambar Pengaturan Utuh",
            contentScale = settingsContentScale,
            alignment = Alignment.Center,
            filterQuality = FilterQuality.High,
            modifier = Modifier.fillMaxSize()
        )

        // Scrim minimal hanya jika dimming diaktifkan agar gambar tetap tajam maksimal
        if (!isCinemaModeActive && preferences.settingsDimming > 0.02f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = preferences.settingsDimming * 0.25f),
                                Color.Transparent,
                                Color.Black.copy(alpha = preferences.settingsDimming * 0.45f)
                            )
                        )
                    )
            )
        }

        // Fitur Istimewa: Cosmic Floating Particles Effect
        if (preferences.enableCosmicParticles) {
            CosmicParticlesOverlay(modifier = Modifier.fillMaxSize(), particleCount = 20)
        }

        // CINEMA WALLPAPER MODE OVERLAY (Tap to exit)
        if (isCinemaModeActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF130E19),
                                Color(0xFF161020),
                                Color(0xFF0C101E),
                                Color(0xFF050812)
                            )
                        )
                    )
                    .clickable { isCinemaModeActive = false }
            ) {
                // Fullscreen unblurred image (tajam, jernih, tanpa potongan)
                Image(
                    bitmap = settingsBitmap,
                    contentDescription = "Gambar Utuh Penuh Layar",
                    contentScale = settingsContentScale,
                    alignment = Alignment.Center,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable { isCinemaModeActive = false }
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Keluar dari Mode Penuh",
                        tint = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Ketuk layar untuk kembali ke Pengaturan",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            // Main Settings Content Container
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                // Top Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF140F1B).copy(alpha = 0.85f))
                                    .clickable { onNavigateBack() }
                                    .testTag("settings_back_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Kembali ke Catatan",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "Pengaturan",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Kustomisasi & Preferensi Desain",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmberSecondary
                                )
                            }
                        }

                        // Right action buttons: + button (smaller, no red border) positioned to the left of the refresh button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Tombol + di Pengaturan: lebih kecil (36.dp), TANPA border merah, di sebelah kiri tombol refresh
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF181222).copy(alpha = 0.85f))
                                    .clickable { isBundleOpen = !isBundleOpen }
                                    .testTag("bottom_left_plus_accordion_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = if (isBundleOpen) "Tutup Fitur Tambahan" else "Buka Fitur Tambahan",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .rotate(plusRotation)
                                )
                            }

                            // Tombol Refresh/Atur Ulang ke Default (tanpa border merah)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF181222).copy(alpha = 0.85f))
                                    .clickable {
                                        onPreferencesChange { UserDesignPreferences() }
                                        Toast.makeText(context, "Pengaturan diatur ulang ke bawaan", Toast.LENGTH_SHORT).show()
                                    }
                                    .testTag("reset_preferences_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = "Atur Ulang ke Default",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                // Bundled Accordion features controlled by top-right + button
                BottomSettingsAccordionBundle(
                    preferences = preferences,
                    notes = notes,
                    onPreferencesChange = onPreferencesChange,
                    isBundleOpen = isBundleOpen,
                    onBundleOpenChange = { isBundleOpen = it },
                    onCinemaModeClick = { isCinemaModeActive = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                )
            }
        }
    }
}
