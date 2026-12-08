package com.gerson.arrangerstylestudio.data

val INSTRUMENT_TRACKS = listOf(
    "Drums", "Percussion", "Bass", "Piano", "Guitar", "Strings", "Brass / Pad", "Melody / FX"
)

fun sectionsFor(brand: Brand): List<String> = if (brand == Brand.KORG) {
    listOf("Intro 1", "Intro 2", "Intro 3", "Variation 1", "Variation 2", "Variation 3", "Variation 4", "Fill 1", "Fill 2", "Fill 3", "Fill 4", "Break", "Ending 1", "Ending 2", "Ending 3")
} else {
    listOf("Intro A", "Intro B", "Intro C", "Main A", "Main B", "Main C", "Main D", "Fill In AA", "Fill In BB", "Fill In CC", "Fill In DD", "Fill In BA", "Fill In AB", "Break", "Ending A", "Ending B", "Ending C")
}
