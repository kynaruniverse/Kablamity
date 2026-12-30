package io.github.kynaruniverse.kablamity.tokens

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import io.github.kynaruniverse.kablamity.R

object CardPalette {
    val InkBlack = Color(0xFF0B0B0D)
    val PaperLight = Color(0xFFF3EBDD)
    val TextOnPaper = Color(0xFF15121C)
    val PanelNoir = Color(0xE00E0C1A)   // 88% alpha (5.3)
    val TextOnDark = Color(0xFFF5F1FA)
}

/** SETTLED values from 6.2 / 5.2 / 6.3. Display names only via strings.xml (H7, AC-26). */
data class TierSpec(
    val id: String,
    @StringRes val nameRes: Int,
    val borderWidthMm: Float,
    val inkOutlineMm: Float,
    val pipSides: Int,
    val pipDiameterMm: Float,
    val band: Color,
    val pipFill: Color,
    val panelNoirDefault: Boolean,
)

object Tiers {
    val Street = TierSpec("street", R.string.tier_street, 3.0f, 0.40f, 3, 3.0f,
        Color(0xFF2B2F36), Color(0xFF3C424B), false)
    val Made = TierSpec("made", R.string.tier_made, 3.6f, 0.40f, 4, 3.4f,
        Color(0xFFA9B4C0), Color(0xFFE3E8EE), false)
    val Kingpin = TierSpec("kingpin", R.string.tier_kingpin, 4.8f, 0.50f, 6, 3.8f,
        Color(0xFFC89B3C), Color(0xFFF2D27A), true)
    val Syndicate = TierSpec("syndicate", R.string.tier_syndicate, 4.2f, 0.70f, 8, 4.2f,
        Color(0xFF1B1830), Color(0xFFF2D27A), true)
    val all = listOf(Street, Made, Kingpin, Syndicate)
    fun byId(id: String): TierSpec = all.firstOrNull { it.id == id } ?: Street   // EC-043
}

object Finishes {
    const val MATTE = "matte"
    const val SUNSET_HOLO = "sunsetHolo"
}