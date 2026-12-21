package com.cubyy.timer.scramble

import org.worldcubeassociation.tnoodle.svglite.Color

/** Fixed tonal colors for puzzle stickers, independent of the app's accent palette. */
object PuzzlePalette {
    const val WHITE = 0xF2F1F6
    const val YELLOW = 0xF5C542
    const val GREEN = 0x43A66B
    const val BLUE = 0x4C80CF
    const val RED = 0xE45B55
    const val ORANGE = 0xEF8A3B

    private val tones = mapOf(
        0xFFFFFF to WHITE, 0xFFFF00 to YELLOW, 0x00FF00 to GREEN,
        0x0000FF to BLUE, 0xFF0000 to RED, 0xFF8000 to ORANGE,
        0xFFCC00 to 0xF5C542, 0x0000B3 to 0x405BB0,
        0xDD0000 to 0xD95050, 0x006600 to 0x368354,
        0x8A1AFF to 0x8759C9, 0x999999 to 0x92929D,
        0xFFFFB3 to 0xF4DFA0, 0xFF99FF to 0xD77FC0,
        0x71E600 to 0x8ABF49, 0xFF8433 to 0xE98241,
        0x88DDFF to 0x6EBBD4, 0x7C029E to 0x8755A6,
        0x808080 to 0x858591,
        0x113366 to 0x334A70, 0xCCDDEE to 0xD6E4F4,
        0xFFCC44 to 0xF5C542, 0x88AACC to 0x80A9CF,
        0xCC6600 to 0xC77A32, 0x446699 to 0x5479A5
    )

    fun scheme(original: Map<String, Color>): Map<String, Color> =
        original.mapValues { (_, color) ->
            val rgb = color.rgb and 0xFFFFFF
            tones[rgb]?.let { Color(it) } ?: color
        }
}
