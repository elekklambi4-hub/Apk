package com.example.data.preferences

data class UserDesignPreferences(
    val mainVerticalBias: Float = 0.35f, // 0f is center, >0 shifts downward so body to feet are prominently framed
    val mainDimming: Float = 0.30f,
    val cardGlassOpacity: Float = 0.65f,
    val editDimming: Float = 0.25f,
    val settingsDimming: Float = 0.0f,
    val isGridView: Boolean = false,
    val blurBackground: Boolean = false,
    // Special features (Fitur Istimewa)
    val enableCosmicParticles: Boolean = true,
    val stealthPrivacyMode: Boolean = false,
    val useCardBackgroundImage: Boolean = true,
    val settingsFitAmbientMode: Boolean = false,
    val settingsScaleMode: String = "FIT" // "FIT" (Sesuai gambar asli, tanpa zoom & tanpa potongan), "CROP", "FILL_BOUNDS"
)
