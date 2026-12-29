package io.github.kynaruniverse.kablamity.config

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kynaruniverse.kablamity.R

internal data class SetupOption(
    val id: String,
    val labelRes: Int,
)

internal object SetupPanelConfig {
    const val DEFAULT_TIER_ID = "street"
    const val DEFAULT_FINISH_ID = "matte"
    const val DEFAULT_INPUT_MODE_ID = "touch"

    val tiers = listOf(
        SetupOption("street", R.string.tier_street),
        SetupOption("made", R.string.tier_made),
        SetupOption("kingpin", R.string.tier_kingpin),
        SetupOption("syndicate", R.string.tier_syndicate),
    )

    val finishes = listOf(
        SetupOption("matte", R.string.finish_matte),
        SetupOption("chrome", R.string.finish_chrome),
        SetupOption("goldFoil", R.string.finish_gold_foil),
        SetupOption("sunsetHolo", R.string.finish_sunset_holo),
        SetupOption("rainbowHolo", R.string.finish_rainbow_holo),
        SetupOption("oilSlick", R.string.finish_oil_slick),
        SetupOption("prism", R.string.finish_prism),
        SetupOption("brushedMetal", R.string.finish_brushed_metal),
        SetupOption("sar", R.string.finish_sar),
        SetupOption("sparkle", R.string.finish_sparkle),
        SetupOption("neonGlow", R.string.finish_neon_glow),
        SetupOption("gilded", R.string.finish_gilded),
        SetupOption("blackMarket", R.string.finish_black_market),
    )

    val inputModes = listOf(
        SetupOption("touch", R.string.input_touch),
        SetupOption("rotation_vector", R.string.input_rotation_vector),
        SetupOption("scripted_sweep", R.string.input_scripted_sweep),
    )
}

internal object Session1Assets {
    const val STARTER_ART = "starter_art.png"
    const val CHARACTER_CUTOUT = "character_cutout.png"
    const val IMAGE_DECODE_SAMPLE_SIZE = 2
}

internal object Session1Layout {
    val screenPadding = 16.dp
    val sectionSpacing = 12.dp
    val cardPadding = 16.dp
    val cardItemSpacing = 8.dp
    val cardCornerCut = 8.dp
    val chipCornerCut = 4.dp
    val heroPreviewHeight = 300.dp
    val cutoutPreviewHeight = 192.dp
    val cutoutPreviewWidth = 128.dp
    val ornamentSize = 84.dp
    val warningIconSize = 24.dp
    val topBarTitleTextSize = 22.sp
    val licenseDialogMaxHeight = 420.dp
    val debugHudBottomPadding = 12.dp
    val scrollBottomPadding = 64.dp
}
