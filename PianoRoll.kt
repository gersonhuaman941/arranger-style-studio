package com.gerson.arrangerstylestudio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gerson.arrangerstylestudio.model.MidiNote

private val PianoBg = Color(0xFF111827)
private val GridLine = Color(0xFF374151)
private val NoteColor = Color(0xFF22C55E)
private val SelectedColor = Color(0xFFFBBF24)

/**
 * Compact 16-step piano roll. Tap an empty cell to add a note; tap a note to select it;
 * tap the selected note again to remove it. Pitch range is MIDI 48..71.
 */
@Composable
fun PianoRoll(
    notes: List<MidiNote>,
    onNotesChange: (List<MidiNote>) -> Unit,
    modifier: Modifier = Modifier
) {
    var selected by remember { mutableStateOf<MidiNote?>(null) }
    val minPitch = 48
    val pitchCount = 24
    val stepCount = 16

    Column(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("PIANO ROLL · 2 OCTAVAS", color = Color(0xFF22C55E), fontSize = 12.sp)
            Text("C3 – B4 · 16 pasos", color = Color.LightGray, fontSize = 10.sp)
        }
        Spacer(Modifier.height(6.dp))
        Canvas(
            Modifier.fillMaxWidth().height(300.dp)
                .background(PianoBg, RoundedCornerShape(8.dp))
                .pointerInput(notes) {
                    detectTapGestures { point ->
                        val cellW = size.width / stepCount
                        val cellH = size.height / pitchCount
                        val step = (point.x / cellW).toInt().coerceIn(0, stepCount - 1)
                        val row = (point.y / cellH).toInt().coerceIn(0, pitchCount - 1)
                        val pitch = minPitch + (pitchCount - 1 - row)
                        val hit = notes.firstOrNull {
                            step >= it.startStep && step < it.startStep + it.durationSteps &&
                                it.pitch == pitch
                        }
                        if (hit != null) {
                            if (selected == hit) {
                                onNotesChange(notes - hit)
                                selected = null
                            } else selected = hit
                        } else {
                            val created = MidiNote(step, pitch, 1, 96)
                            onNotesChange(notes + created)
                            selected = created
                        }
                    }
                }
        ) {
            val cellW = size.width / stepCount
            val cellH = size.height / pitchCount
            for (row in 0..pitchCount) {
                val y = row * cellH
                drawLine(GridLine, Offset(0f, y), Offset(size.width, y), 1f)
            }
            for (step in 0..stepCount) {
                val x = step * cellW
                drawLine(if (step % 4 == 0) Color(0xFF64748B) else GridLine,
                    Offset(x, 0f), Offset(x, size.height), if (step % 4 == 0) 2f else 1f)
            }
            for (pitch in 0 until pitchCount) {
                val midiPitch = minPitch + pitch
                val row = pitchCount - 1 - pitch
                if (midiPitch % 12 in listOf(1, 3, 6, 8, 10)) {
                    drawRect(Color(0x223B82F6), Offset(0f, row * cellH), Size(size.width, cellH))
                }
            }
            notes.forEach { note ->
                val row = pitchCount - 1 - (note.pitch - minPitch).coerceIn(0, pitchCount - 1)
                val left = note.startStep.coerceIn(0, stepCount - 1) * cellW + 2f
                val top = row * cellH + 2f
                val width = (note.durationSteps.coerceIn(1, stepCount - note.startStep.coerceIn(0, stepCount - 1)) * cellW) - 4f
                val color = if (note == selected) SelectedColor else NoteColor
                drawRoundRect(color, Offset(left, top), Size(width.coerceAtLeast(4f), cellH - 4f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
            }
        }
        Spacer(Modifier.height(8.dp))
        val current = selected
        if (current == null) {
            Text("Toca la cuadrícula para crear notas. Toca una nota para seleccionarla y vuelve a tocarla para borrarla.",
                color = Color.LightGray, fontSize = 10.sp)
        } else {
            Text("Nota MIDI ${current.pitch} · Inicio ${current.startStep + 1}", color = Color.White, fontSize = 11.sp)
            Text("Duración: ${current.durationSteps} pasos", color = Color.LightGray, fontSize = 10.sp)
            Slider(
                value = current.durationSteps.toFloat(),
                onValueChange = { value ->
                    val updated = current.copy(durationSteps = value.toInt().coerceIn(1, 16 - current.startStep))
                    selected = updated
                    onNotesChange(notes.map { if (it == current) updated else it })
                },
                valueRange = 1f..(16 - current.startStep).coerceAtLeast(1).toFloat()
            )
            Text("Velocidad: ${current.velocity}", color = Color.LightGray, fontSize = 10.sp)
            Slider(
                value = current.velocity.toFloat(),
                onValueChange = { value ->
                    val updated = current.copy(velocity = value.toInt().coerceIn(1, 127))
                    selected = updated
                    onNotesChange(notes.map { if (it == current) updated else it })
                },
                valueRange = 1f..127f
            )
        }
    }
}
