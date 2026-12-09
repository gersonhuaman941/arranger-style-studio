package com.gerson.arrangerstylestudio

import com.gerson.arrangerstylestudio.export.StandardMidiWriter
import com.gerson.arrangerstylestudio.model.StyleProject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StandardMidiWriterTest {
    @Test fun writesStandardMidiHeader() {
        val bytes = StandardMidiWriter.encode(StyleProject())
        assertEquals("MThd", String(bytes.copyOfRange(0, 4)))
        assertEquals(0, bytes[8].toInt())
        assertEquals(1, bytes[9].toInt())
        assertTrue(bytes.size > 100)
    }
}
