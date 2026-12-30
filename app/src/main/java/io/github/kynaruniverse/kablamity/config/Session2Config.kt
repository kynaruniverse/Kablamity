package io.github.kynaruniverse.kablamity.config

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kynaruniverse.kablamity.R

internal data class TierPreviewLayout(
    val nameTopMm: Float,
    val nameHeightMm: Float,
    val artTopMm: Float,
    val artBottomMm: Float,
    val typeTopMm: Float,
    val typeBottomMm: Float,
    val rulesTopMm: Float,
    val rulesBottomMm: Float,
    val footerTopMm: Float,
    val footerBottomMm: Float,
)

internal data class TierPreviewPreset(
    val id: String,
    val labelRes: Int,
    val borderWidthMm: Float,
    val cornerSteps: Int,
    val stepDepthMm: Float,
    val stepLengthMm: Float,
    val cornerCutMm: Float,
    val trimLines: Int,
    val trimLineWidthMm: Float,
    val trimGapMm: Float,
    val inkOutlineMm: Float,
    val pipSides: Int,
    val pipDiameterMm: Float,
    val neonTubeWidthMm: Float,
    val neonInnerGlowRadiusMm: Float,
    val neonOuterGlowRadiusMm: Float,
    val neonWhiteCore: Boolean,
    val marqueeDotDiameterMm: Float,
    val marqueeDotSpacingMm: Float,
    val breakoutTopMm: Float,
    val breakoutSideMm: Float,
    val layout: TierPreviewLayout,
)

internal object Session2Config {
    const val CARD_WIDTH_MM = 63f
    const val CARD_HEIGHT_MM = 88f
    const val BLEED_MM = 3f
    const val CRITICAL_CONTENT_INSET_MM = 3f

    const val TITLE_ZONE_X_MM = 5.5f
    const val TITLE_ZONE_WIDTH_MM = 52f
    const val BODY_ZONE_X_MM = 5.5f
    const val BODY_ZONE_WIDTH_MM = 52f
    const val FOOTER_ZONE_WIDTH_MM = 48.5f
    const val TOP_BAR_TITLE_SIZE_SP = 22f
    const val TITLE_START_PT = 14f
    const val TITLE_FLOOR_PT = 9f
    const val TITLE_STEP_PT = 0.25f
    const val TYPE_LINE_SIZE_PT = 6.5f
    const val RULES_TEXT_START_PT = 7.5f
    const val RULES_LINE_HEIGHT_MULTIPLIER = 1.25f
    const val RULES_HORIZONTAL_PADDING_MM = 1f
    const val RULES_VERTICAL_PADDING_MM = 0.5f
    const val STAT_LABEL_SIZE_PT = 6f
    const val STAT_NUMBER_SIZE_PT = 11f
    const val SYNDICATE_TITLE_OUTLINE_MM = 0.70f
    const val SYNDICATE_TITLE_OFFSET_MM = 0.30f

    const val PIP_PLATE_SIZE_MM = 7f
    const val PIP_PLATE_EDGE_INSET_MM = 1f
    const val PIP_CENTER_FROM_EDGE_MM = 4.5f
    const val PIP_STROKE_MM = 0.30f
    const val MARQUEE_EDGE_INSET_MM = 0.75f

    val screenPadding = 16.dp
    val sectionSpacing = 12.dp
    val headerItemSpacing = 4.dp
    val cardGap = 8.dp
    val gridGap = 12.dp
    val scrollBottomPadding = 64.dp
    val topBarTitleTextSize = TOP_BAR_TITLE_SIZE_SP.sp

    val street = TierPreviewPreset(
        id = "street",
        labelRes = R.string.tier_street,
        borderWidthMm = 3.0f,
        cornerSteps = 1,
        stepDepthMm = 1.0f,
        stepLengthMm = 2.0f,
        cornerCutMm = 1.0f,
        trimLines = 0,
        trimLineWidthMm = 0f,
        trimGapMm = 0f,
        inkOutlineMm = 0.40f,
        pipSides = 3,
        pipDiameterMm = 3.0f,
        neonTubeWidthMm = 0f,
        neonInnerGlowRadiusMm = 0f,
        neonOuterGlowRadiusMm = 0f,
        neonWhiteCore = false,
        marqueeDotDiameterMm = 0f,
        marqueeDotSpacingMm = 0f,
        breakoutTopMm = 0f,
        breakoutSideMm = 0f,
        layout = TierPreviewLayout(3.0f, 7.0f, 11.0f, 50.5f, 51.5f, 56.0f, 57.0f, 79.0f, 80.0f, 85.0f),
    )

    val made = TierPreviewPreset(
        id = "made",
        labelRes = R.string.tier_made,
        borderWidthMm = 3.6f,
        cornerSteps = 2,
        stepDepthMm = 0.8f,
        stepLengthMm = 1.8f,
        cornerCutMm = 2.2f,
        trimLines = 1,
        trimLineWidthMm = 0.30f,
        trimGapMm = 0.50f,
        inkOutlineMm = 0.40f,
        pipSides = 4,
        pipDiameterMm = 3.4f,
        neonTubeWidthMm = 0.40f,
        neonInnerGlowRadiusMm = 1.2f,
        neonOuterGlowRadiusMm = 0f,
        neonWhiteCore = false,
        marqueeDotDiameterMm = 0f,
        marqueeDotSpacingMm = 0f,
        breakoutTopMm = 0f,
        breakoutSideMm = 0f,
        layout = TierPreviewLayout(3.6f, 7.0f, 11.6f, 49.9f, 50.9f, 55.4f, 56.4f, 78.4f, 79.4f, 84.4f),
    )

    val kingpin = TierPreviewPreset(
        id = "kingpin",
        labelRes = R.string.tier_kingpin,
        borderWidthMm = 4.8f,
        cornerSteps = 3,
        stepDepthMm = 0.9f,
        stepLengthMm = 2.0f,
        cornerCutMm = 2.8f,
        trimLines = 2,
        trimLineWidthMm = 0.35f,
        trimGapMm = 0.50f,
        inkOutlineMm = 0.50f,
        pipSides = 6,
        pipDiameterMm = 3.8f,
        neonTubeWidthMm = 0.50f,
        neonInnerGlowRadiusMm = 1.6f,
        neonOuterGlowRadiusMm = 0f,
        neonWhiteCore = false,
        marqueeDotDiameterMm = 1.1f,
        marqueeDotSpacingMm = 4.0f,
        breakoutTopMm = 0f,
        breakoutSideMm = 0f,
        layout = TierPreviewLayout(4.8f, 7.0f, 12.8f, 48.7f, 49.7f, 54.2f, 55.2f, 77.2f, 78.2f, 83.2f),
    )

    val syndicate = TierPreviewPreset(
        id = "syndicate",
        labelRes = R.string.tier_syndicate,
        borderWidthMm = 4.2f,
        cornerSteps = 4,
        stepDepthMm = 0.8f,
        stepLengthMm = 2.0f,
        cornerCutMm = 3.2f,
        trimLines = 3,
        trimLineWidthMm = 0.30f,
        trimGapMm = 0.45f,
        inkOutlineMm = 0.70f,
        pipSides = 8,
        pipDiameterMm = 4.2f,
        neonTubeWidthMm = 0.25f,
        neonInnerGlowRadiusMm = 0.9f,
        neonOuterGlowRadiusMm = 2.2f,
        neonWhiteCore = true,
        marqueeDotDiameterMm = 0f,
        marqueeDotSpacingMm = 0f,
        breakoutTopMm = 6.0f,
        breakoutSideMm = 2.0f,
        layout = TierPreviewLayout(4.2f, 10.0f, 15.2f, 49.3f, 50.3f, 54.8f, 55.8f, 77.8f, 78.8f, 83.8f),
    )

    val tiers = listOf(street, made, kingpin, syndicate)
}

internal object Session2GrayscalePalette {
    val screen = Color(0xFF14123A)
    val band = Color(0xFFB8B8B8)
    val trim = Color(0xFF656565)
    val inner = Color(0xFFF1F1F1)
    val panel = Color(0xFFE0E0E0)
    val artBackdrop = Color(0xFFCCCCCC)
    val ink = Color(0xFF171717)
    val pipFill = Color(0xFFFAFAFA)
}
