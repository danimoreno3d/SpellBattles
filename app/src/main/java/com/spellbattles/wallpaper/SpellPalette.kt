package com.spellbattles.wallpaper

/** A magical colour theme used by the renderer. */
data class SpellPalette(
    val name: String,
    val bgTop: Int,
    val bgBottom: Int,
    val particleColors: IntArray,
    val runeColor: Int
) {
    companion object {
        const val ARCANE = 0
        const val FIRE = 1
        const val FROST = 2
        const val NATURE = 3

        /** Available palettes, indexed by the constants above. */
        val ALL: List<SpellPalette> = listOf(
            SpellPalette(
                name = "Arcano",
                bgTop = 0xFF160E2E.toInt(),
                bgBottom = 0xFF2D0B45.toInt(),
                particleColors = intArrayOf(0xFFB36BFF.toInt(), 0xFFE07BFF.toInt(), 0xFF7C5CFF.toInt()),
                runeColor = 0xFFC9A6FF.toInt()
            ),
            SpellPalette(
                name = "Fuego",
                bgTop = 0xFF1A0A06.toInt(),
                bgBottom = 0xFF3D0F08.toInt(),
                particleColors = intArrayOf(0xFFFF9D3B.toInt(), 0xFFFFD15C.toInt(), 0xFFFF5E2B.toInt()),
                runeColor = 0xFFFFC773.toInt()
            ),
            SpellPalette(
                name = "Hielo",
                bgTop = 0xFF06121F.toInt(),
                bgBottom = 0xFF0A2C3D.toInt(),
                particleColors = intArrayOf(0xFF7FE3FF.toInt(), 0xFFBFF4FF.toInt(), 0xFF5BB8FF.toInt()),
                runeColor = 0xFFCFF6FF.toInt()
            ),
            SpellPalette(
                name = "Naturaleza",
                bgTop = 0xFF07160C.toInt(),
                bgBottom = 0xFF0F3318.toInt(),
                particleColors = intArrayOf(0xFF7CFF9D.toInt(), 0xFFCBFF6B.toInt(), 0xFF3CE0A0.toInt()),
                runeColor = 0xFFCDFFB0.toInt()
            )
        )

        fun byIndex(index: Int): SpellPalette = ALL[index.coerceIn(0, ALL.size - 1)]
    }
}
