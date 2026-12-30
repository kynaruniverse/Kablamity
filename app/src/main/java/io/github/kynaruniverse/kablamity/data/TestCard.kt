package io.github.kynaruniverse.kablamity.data

/** Phase 0 starter content (spec 11.15). Card data, not localisable UI copy (D-025). */
object StarterContent {
    const val TITLE = "Neon Alley Cat"
    const val LONG_TITLE = "The Uncatchable Queen of Neon Alley East"   // exactly 40 chars (DM-01 limit)
    const val TYPE = "Character - Alley"
    const val RULES = "When this card enters play, draw a card."
    const val FLAVOUR = "Nobody owns the night. Some of us just rent it."
    val STATS = listOf("ATK" to "2", "DEF" to "1")
    const val TRIM_W_MM = 63f
    const val TRIM_H_MM = 88f
    const val PT_TO_MM = 0.3528f
}