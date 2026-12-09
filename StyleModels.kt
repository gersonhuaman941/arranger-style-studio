package com.gerson.arrangerstylestudio.model

enum class StyleFormat { KORG, YAMAHA }
enum class SectionType { INTRO_1, INTRO_2, INTRO_3, VARIATION_1, VARIATION_2, VARIATION_3, VARIATION_4, FILL_1, FILL_2, FILL_3, FILL_4, BREAK, ENDING_1, ENDING_2, ENDING_3 }

data class StyleSection(
    val type: SectionType,
    val bars: Int = 4,
    val stepsPerBar: Int = 16,
    val patterns: Map<String, List<Int>> = emptyMap()
)

data class StyleTrack(
    val id: String,
    val name: String,
    val midiChannel: Int,
    val program: Int,
    val note: Int,
    val volume: Int = 100,
    val muted: Boolean = false,
    val steps: List<Int> = List(16) { if (it in listOf(0, 4, 8, 12)) 1 else 0 }
)

data class MidiNote(
    val startStep: Int,
    val pitch: Int,
    val durationSteps: Int = 1,
    val velocity: Int = 96
)

data class StyleProject(
    val name: String = "Nuevo ritmo",
    val format: StyleFormat = StyleFormat.KORG,
    val bpm: Int = 100,
    val numerator: Int = 4,
    val denominator: Int = 4,
    val currentSection: SectionType = SectionType.VARIATION_1,
    val tracks: List<StyleTrack> = defaultTracks(),
    val sectionPatterns: Map<String, List<StyleTrack>> = emptyMap(),
    val pianoNotes: Map<String, List<MidiNote>> = emptyMap()
)

fun defaultTracks() = listOf(
    StyleTrack("kick", "Bombo", 10, 0, 36, steps = List(16) { if (it % 4 == 0) 1 else 0 }),
    StyleTrack("snare", "Caja", 10, 0, 38, steps = List(16) { if (it == 4 || it == 12) 1 else 0 }),
    StyleTrack("hat", "Hi-hat", 10, 0, 42, steps = List(16) { if (it % 2 == 0) 1 else 0 }),
    StyleTrack("perc", "Percusión", 10, 0,  shakerNote(), steps = List(16) { if (it % 4 == 2) 1 else 0 }),
    StyleTrack("bass", "Bajo", 1, 33, 36, steps = List(16) { if (it % 4 == 0) 1 else 0 }),
    StyleTrack("piano", "Piano", 2, 0, 60, steps = List(16) { if (it == 0 || it == 6 || it == 10) 1 else 0 }),
    StyleTrack("guitar", "Guitarra", 3, 24, 64, steps = List(16) { if (it % 4 == 2) 1 else 0 }),
    StyleTrack("brass", "Metales", 4, 61, 67, steps = List(16) { if (it == 0 || it == 8) 1 else 0 })
)

private fun shakerNote() = 82
