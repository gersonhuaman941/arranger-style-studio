package com.gerson.arrangerstylestudio

import com.gerson.arrangerstylestudio.model.MidiNote
import org.junit.Assert.assertEquals
import org.junit.Test

class PianoNoteTest {
    @Test fun noteStoresPitchTimingAndVelocity() {
        val note = MidiNote(startStep = 3, pitch = 60, durationSteps = 2, velocity = 110)
        assertEquals(3, note.startStep)
        assertEquals(60, note.pitch)
        assertEquals(2, note.durationSteps)
        assertEquals(110, note.velocity)
    }
}
