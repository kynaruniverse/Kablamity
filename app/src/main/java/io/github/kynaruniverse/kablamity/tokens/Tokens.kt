package io.github.kynaruniverse.kablamity.tokens

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import io.github.kynaruniverse.kablamity.R

object CardPalette {
    val InkBlack = Color(0xFF0B0B0D)
    val Twilight900 = Color(0xFF14123A)
    val PaperLight = Color(0xFFF3EBDD)
    val TextOnPaper = Color(0xFF15121C)
    val PanelNoir = Color(0xE00E0C1A)
    val TextOnDark = Color(0xFFF5F1FA)
    val Warn = Color(0xFFFFC857)
}

/** SETTLED generator parameters, spec 6.2 / 6.3 / 5.2. Display names only via strings.xml (H7). */
data class TierSpec(
    val id: String,
    @StringRes val nameRes: Int,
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
    val band: Color,
    val trim: Color,
    val pipFill: Color,
    val neonCore: Color?,
    val neonCoreWidthMm: Float,
    val neonInner: Color?,
    val neonInnerRadiusMm: Float,
    val neonOuter: Color?,
    val neonOuterRadiusMm: Float,
    val marqueeDots: Boolean,
    val breakoutTopMm: Float,
    val breakoutSideMm: Float,
    val nameBarHMm: Float,
    val panelNoirDefault: Boolean,
)

object Tiers {
    val Street = TierSpec(
        "street", R.string.tier_street,
        3.0f, 1, 1.0f, 2.0f, 1.0f,
        0, 0f, 0f, 0.40f, 3, 3.0f,
        Color(0xFF2B2F36), Color(0xFF3C424B), Color(0xFF3C424B),
        null, 0f, null, 0f, null, 0f,
        false, 0f, 0f, 7.0f, false
    )
    val Made = TierSpec(
        "made", R.string.tier_made,
        3.6f, 2, 0.8f, 1.8f, 2.2f,
        1, 0.30f, 0.50f, 0.40f, 4, 3.4f,
        Color(0xFFA9B4C0), Color(0xFF5E6A78), Color(0xFFE3E8EE),
        Color(0xFF3DE8FF), 0.40f, Color(0xFF2F7BFF), 1.2f, Color(0xFF00C8F0), 1.2f,
        false, 0f, 0f, 7.0f, false
    )
    val Kingpin = TierSpec(
        "kingpin", R.string.tier_kingpin,
        4.8f, 3, 0.9f, 2.0f, 2.8f,
        2, 0.35f, 0.50f, 0.50f, 6, 3.8f,
        Color(0xFFC89B3C), Color(0xFF7A5A1E), Color(0xFFF2D27A),
        Color(0xFFFF2E93), 0.50f, Color(0xFFFF5FB0), 1.6f, null, 0f,
        true, 0f, 0f, 7.0f, true
    )
    val Syndicate = TierSpec(
        "syndicate", R.string.tier_syndicate,
        4.2f, 4, 0.8f, 2.0f, 3.2f,
        3, 0.30f, 0.45f, 0.70f, 8, 4.2f,
        Color(0xFF1B1830), Color(0xFFF2D27A), Color(0xFFF2D27A),
        Color(0xFFFFFFFF), 0.25f, Color(0xFFFF4FA3), 0.9f, Color(0xFF7A3CFF), 2.2f,
        false, 6.0f, 2.0f, 10.0f, true
    )
    val all = listOf(Street, Made, Kingpin, Syndicate)
    fun byId(id: String): TierSpec = all.firstOrNull { it.id == id } ?: Street   // EC-043
}

/** 9.1 registry slice for session 3; EC-042: unbuilt or unknown ids render matte, id preserved. */
object FinishRegistry {
    val tierDefault = mapOf(
        "street" to "matte", "made" to "chrome",
        "kingpin" to "goldFoil", "syndicate" to "sunsetHolo"
    )
    val built = setOf("matte", "sunsetHolo", "gilded")
    val selectable = listOf("matte", "sunsetHolo", "gilded")

    data class Resolved(val requestedId: String, val builtId: String, val unbuilt: Boolean, val isDefault: Boolean)

    fun resolve(tierId: String, override: String?): Resolved {
        val raw = override ?: tierDefault[tierId] ?: "matte"
        val builtId = if (raw in built) raw else "matte"
        return Resolved(raw, builtId, builtId != raw, override == null)
    }
}

/** SETTLED 6.3 / 7.5: pip plate and keep-out, measured from right/bottom trim edges. */
object PipGeometry {
    const val PLATE_SIZE_MM = 7.0f
    const val CENTRE_INSET_MM = 4.5f      // centre 4.5 mm from right and bottom
    const val PLATE_STROKE_MM = 0.30f
    const val KEEP_OUT_MM = 9.0f
    const val THUMB_PIP_MIN_PX = 10f      // 6.3: pip floor in thumbnails
    const val MARQUEE_DOT_DIA_MM = 1.1f   // 6.2 Kingpin
    const val MARQUEE_DOT_SPACING_MM = 4.0f
}