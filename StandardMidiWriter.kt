package com.gerson.arrangerstylestudio.export

import com.gerson.arrangerstylestudio.model.StyleProject
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream

/** Writes a Standard MIDI File (format 1) containing the current 16-step pattern. */
object StandardMidiWriter {
    fun encode(project: StyleProject): ByteArray {
        val tracks = mutableListOf<ByteArray>()
        tracks += trackChunk(listOf(0L to byteArrayOf(0xFF.toByte(), 0x51, 0x03,
            (60_000_000 / project.bpm shr 16).toByte(),
            (60_000_000 / project.bpm shr 8).toByte(),
            (60_000_000 / project.bpm).toByte())))
        val activeTracks = project.sectionPatterns[project.currentSection.name] ?: project.tracks
        activeTracks.filter { !it.muted }.forEach { track ->
            val events = mutableListOf<Pair<Long, ByteArray>>()
            if (track.midiChannel != 10) events += 0L to byteArrayOf((0xC0 or (track.midiChannel - 1).coerceIn(0, 15)).toByte(), track.program.toByte())
            for (step in 0 until 16) {
                if (track.steps.getOrElse(step) { 0 } == 1) {
                    val tick = step * 120L
                    val channel = (track.midiChannel - 1).coerceIn(0, 15)
                    events += tick to byteArrayOf((0x90 or channel).toByte(), track.note.toByte(), track.volume.toByte())
                    events += tick + 90 to byteArrayOf((0x80 or channel).toByte(), track.note.toByte(), 0)
                }
            }
            val pianoKey = "${project.currentSection.name}|${track.id}"
            project.pianoNotes[pianoKey].orEmpty().forEach { note ->
                val channel = (track.midiChannel - 1).coerceIn(0, 15)
                val start = note.startStep.coerceIn(0, 63) * 120L
                val end = start + note.durationSteps.coerceIn(1, 64) * 120L
                events += start to byteArrayOf((0x90 or channel).toByte(), note.pitch.coerceIn(0, 127).toByte(), note.velocity.coerceIn(1, 127).toByte())
                events += end to byteArrayOf((0x80 or channel).toByte(), note.pitch.coerceIn(0, 127).toByte(), 0)
            }
            tracks += trackChunk(events)
        }
        val out = ByteArrayOutputStream()
        val data = DataOutputStream(out)
        data.writeBytes("MThd"); data.writeInt(6); data.writeShort(1); data.writeShort(tracks.size); data.writeShort(480)
        tracks.forEach { data.write(it) }
        return out.toByteArray()
    }

    private fun trackChunk(events: List<Pair<Long, ByteArray>>): ByteArray {
        val body = ByteArrayOutputStream()
        var lastTick = 0L
        events.sortedBy { it.first }.forEach { (tick, msg) ->
            writeVarLen(body, tick - lastTick); body.write(msg); lastTick = tick
        }
        writeVarLen(body, 0); body.write(byteArrayOf(0xFF.toByte(), 0x2F, 0x00))
        val bytes = body.toByteArray()
        val chunk = ByteArrayOutputStream()
        val d = DataOutputStream(chunk)
        d.writeBytes("MTrk"); d.writeInt(bytes.size); d.write(bytes)
        return chunk.toByteArray()
    }

    private fun writeVarLen(out: ByteArrayOutputStream, value: Long) {
        var buffer = (value and 0x7F).toInt()
        var v = value shr 7
        while (v > 0) { buffer = (buffer shl 8) or ((v and 0x7F).toInt() or 0x80); v = v shr 7 }
        while (true) {
            out.write(buffer and 0xFF)
            if (buffer and 0x80 != 0) buffer = buffer shr 8 else break
        }
    }
}
