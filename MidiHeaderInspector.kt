package com.gerson.arrangerstylestudio.data

data class MidiHeaderInfo(val format: Int, val trackCount: Int, val division: Int, val ticksPerQuarter: Int?)

object MidiHeaderInspector {
    fun inspect(bytes: ByteArray): MidiHeaderInfo {
        require(bytes.size >= 14) { "El archivo es demasiado corto para ser un MIDI estándar." }
        val signature = String(bytes.copyOfRange(0, 4), Charsets.US_ASCII)
        require(signature == "MThd") { "El archivo no contiene una cabecera MIDI estándar (MThd)." }
        val headerLength = u32(bytes, 4)
        require(headerLength >= 6 && bytes.size >= 8 + headerLength) { "La cabecera MIDI está incompleta o dañada." }
        val format = u16(bytes, 8)
        val tracks = u16(bytes, 10)
        val division = u16(bytes, 12)
        require(format in 0..2) { "Formato MIDI no reconocido: $format." }
        require(tracks > 0) { "El MIDI no declara pistas." }
        val ppq = if ((division and 0x8000) == 0) division else null
        return MidiHeaderInfo(format, tracks, division, ppq)
    }

    private fun u16(b: ByteArray, i: Int) = ((b[i].toInt() and 0xff) shl 8) or (b[i + 1].toInt() and 0xff)
    private fun u32(b: ByteArray, i: Int): Long = ((b[i].toLong() and 0xff) shl 24) or
        ((b[i + 1].toLong() and 0xff) shl 16) or ((b[i + 2].toLong() and 0xff) shl 8) or
        (b[i + 3].toLong() and 0xff)
}
