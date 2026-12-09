package com.gerson.arrangerstylestudio

import com.gerson.arrangerstylestudio.model.*
import org.junit.Assert.*
import org.junit.Test

class StyleSectionTest {
    @Test fun defaultDrumTracksUseMidiChannelTen() {
        val drums = defaultTracks().filter { it.id in setOf("kick", "snare", "hat", "perc") }
        assertTrue(drums.all { it.midiChannel == 10 })
    }

    @Test fun sectionPatternMapCanHoldIndependentArrangements() {
        val base = defaultTracks()
        val variationOne = base.map { it.copy(steps = it.steps.toMutableList().also { steps -> steps[1] = 1 }) }
        val variationTwo = base.map { it.copy(steps = it.steps.toMutableList().also { steps -> steps[2] = 1 }) }
        val project = StyleProject(sectionPatterns = mapOf(
            SectionType.VARIATION_1.name to variationOne,
            SectionType.VARIATION_2.name to variationTwo
        ))
        assertNotEquals(
            project.sectionPatterns[SectionType.VARIATION_1.name],
            project.sectionPatterns[SectionType.VARIATION_2.name]
        )
    }
}
