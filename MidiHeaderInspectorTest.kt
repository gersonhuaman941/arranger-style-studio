package com.gerson.arrangerstylestudio.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class MidiHeaderInspectorTest {
    @Test
    fun readsStandardFormatOneHeader() {
        val bytes = byteArrayOf(
            0x4D, 0x54, 0x68, 0x64, // MThd
            0x00, 0x00, 0x00, 0x06, // header length
            0x00, 0x01, // format 1
            0x00, 0x08, // eight tracks
            0x01, 0xE0.toByte() // 480 ticks per quarter
        )
        val result = MidiHeaderInspector.inspect(bytes)
        assertEquals(1, result.format)
        assertEquals(8, result.trackCount)
        assertEquals(480, result.ticksPerQuarter)
    }

    @Test
    fun rejectsNonMidiSignature() {
        val bytes = ByteArray(14)
        assertThrows(IllegalArgumentException::class.java) { MidiHeaderInspector.inspect(bytes) }
    }

    @Test
    fun rejectsTruncatedHeader() {
        assertThrows(IllegalArgumentException::class.java) { MidiHeaderInspector.inspect(byteArrayOf(0x4D, 0x54, 0x68, 0x64)) }
    }

    @Test
    fun recognizesSmpteDivision() {
        val bytes = byteArrayOf(
            0x4D, 0x54, 0x68, 0x64, 0, 0, 0, 6,
            0, 0, 0, 1, 0xE7.toByte(), 40
        )
        assertNull(MidiHeaderInspector.inspect(bytes).ticksPerQuarter)
    }
}
