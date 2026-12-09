package com.gerson.arrangerstylestudio

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gerson.arrangerstylestudio.audio.PatternPlayer
import com.gerson.arrangerstylestudio.data.ProjectStore
import com.gerson.arrangerstylestudio.export.StandardMidiWriter
import com.gerson.arrangerstylestudio.model.*
import com.gerson.arrangerstylestudio.ui.PianoRoll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Ink = Color(0xFF111827)
private val Panel = Color(0xFF1F2937)
private val Accent = Color(0xFF22C55E)

class MainActivity : ComponentActivity() {
    private val player = PatternPlayer()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Ink, surface = Panel)) {
            StudioScreen(
                store = ProjectStore(this),
                onPlay = { p, cb -> player.start(p, cb) },
                onStop = { player.stop() },
                onExport = { bytes -> exportMidi(bytes) }
            )
        } }
    }
    private fun exportMidi(bytes: ByteArray) {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE); type = "audio/midi"
            putExtra(Intent.EXTRA_TITLE, "ArrangerStyleStudio.mid")
        }
        midiBytes = bytes
        createMidi.launch(intent)
    }
    private var midiBytes: ByteArray = byteArrayOf()
    private val createMidi = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) result.data?.data?.let { uri ->
            contentResolver.openOutputStream(uri)?.use { it.write(midiBytes) }
        }
    }
    override fun onDestroy() { player.release(); super.onDestroy() }
}

@Composable
private fun StudioScreen(store: ProjectStore, onPlay: (StyleProject, (Int)->Unit)->Unit,
                         onStop: ()->Unit, onExport: (ByteArray)->Unit) {
    var project by remember { mutableStateOf(StyleProject()) }
    var playing by remember { mutableStateOf(false) }
    var activeStep by remember { mutableIntStateOf(-1) }
    var status by remember { mutableStateOf("Proyecto listo") }
    var editorMode by remember { mutableStateOf("SECUENCIADOR") }
    var selectedTrackId by remember { mutableStateOf("bass") }
    val scope = rememberCoroutineScope()
    val activeTracks = project.sectionPatterns[project.currentSection.name] ?: project.tracks
    fun updateActiveTracks(updated: List<StyleTrack>) {
        project = project.copy(
            tracks = updated,
            sectionPatterns = project.sectionPatterns + (project.currentSection.name to updated)
        )
    }
    LaunchedEffect(Unit) { project = store.load() ?: StyleProject() }

    Column(Modifier.fillMaxSize().background(Ink).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Accent, shape = RoundedCornerShape(14.dp), modifier = Modifier.size(54.dp)) {
                Box(contentAlignment = Alignment.Center) { Text("G", color = Ink, fontSize = 34.sp) }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("ARRANGER STYLE STUDIO", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text("CREA · EDITA · EXPORTA", color = Accent, style = MaterialTheme.typography.labelSmall)
            }
            Icon(Icons.Default.MusicNote, null, tint = Accent)
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FormatChip("KORG", project.format == StyleFormat.KORG) { project = project.copy(format = StyleFormat.KORG) }
            FormatChip("YAMAHA", project.format == StyleFormat.YAMAHA) { project = project.copy(format = StyleFormat.YAMAHA) }
            Spacer(Modifier.weight(1f))
            Text("v1.2.0", color = Color.LightGray)
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text("TEMPO · ${project.bpm} BPM", color = Color.White)
                Slider(value = project.bpm.toFloat(), onValueChange = { project = project.copy(bpm = it.toInt()) }, valueRange = 50f..220f)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("COMPÁS", color = Color.LightGray, fontSize = 11.sp)
                Text("${project.numerator}/4", color = Color.White)
                Row {
                    IconButton(onClick = { project = project.copy(numerator = (project.numerator - 1).coerceAtLeast(2)) }) { Icon(Icons.Default.Remove, null) }
                    IconButton(onClick = { project = project.copy(numerator = (project.numerator + 1).coerceAtMost(7)) }) { Icon(Icons.Default.Add, null) }
                }
            }
        }
        Text("SECCIONES DEL ESTILO", color = Accent, style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        LazyColumn(Modifier.heightIn(max = 116.dp)) {
            items(SectionType.entries.chunked(3)) { group ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    group.forEach { section ->
                        FilterChip(selected = project.currentSection == section, onClick = { project = project.copy(currentSection = section) },
                            label = { Text(section.label(), fontSize = 10.sp) })
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = editorMode == "SECUENCIADOR", onClick = { editorMode = "SECUENCIADOR" }, label = { Text("SECUENCIADOR") })
            FilterChip(selected = editorMode == "PIANO ROLL", onClick = { editorMode = "PIANO ROLL" }, label = { Text("PIANO ROLL") })
            Spacer(Modifier.weight(1f))
            Text(status, color = Color.LightGray, fontSize = 10.sp)
        }
        if (editorMode == "SECUENCIADOR") {
            Text("PATRÓN DE 16 PASOS", color = Accent, style = MaterialTheme.typography.titleMedium)
            LazyColumn(Modifier.weight(1f)) {
                items(activeTracks, key = { it.id }) { track ->
                    TrackEditor(track, activeStep) { updated ->
                        updateActiveTracks(activeTracks.map { if (it.id == updated.id) updated else it })
                    }
                }
            }
        } else {
            val melodicTracks = activeTracks.filter { it.midiChannel != 10 }
            if (melodicTracks.isNotEmpty()) {
                val chosen = melodicTracks.firstOrNull { it.id == selectedTrackId } ?: melodicTracks.first()
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                    melodicTracks.forEach { track ->
                        FilterChip(
                            selected = chosen.id == track.id,
                            onClick = { selectedTrackId = track.id },
                            label = { Text(track.name, fontSize = 10.sp) }
                        )
                    }
                }
                val noteKey = "${project.currentSection.name}|${chosen.id}"
                val notes = project.pianoNotes[noteKey].orEmpty()
                PianoRoll(
                    notes = notes,
                    onNotesChange = { updated ->
                        project = project.copy(pianoNotes = project.pianoNotes + (noteKey to updated))
                        status = "Notas modificadas"
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text("No hay pistas melódicas en esta sección.", color = Color.LightGray)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    project = project.copy(sectionPatterns = SectionType.entries.associate { it.name to activeTracks })
                    status = "Patrón copiado a todas las secciones"
                },
                modifier = Modifier.weight(1f)
            ) { Text("COPIAR A TODAS", fontSize = 10.sp) }
            OutlinedButton(
                onClick = {
                    updateActiveTracks(activeTracks.map { it.copy(steps = List(16) { 0 }) })
                    status = "Sección vaciada"
                },
                modifier = Modifier.weight(1f)
            ) { Text("LIMPIAR", fontSize = 10.sp) }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (!playing) {
                    playing = true; status = "Reproduciendo"
                    onPlay(project) { step ->
                        scope.launch { withContext(Dispatchers.Main) { activeStep = step } }
                    }
                } else { playing = false; onStop(); activeStep = -1; status = "Detenido" }
            }, modifier = Modifier.weight(1f)) {
                Icon(if (playing) Icons.Default.Stop else Icons.Default.PlayArrow, null)
                Spacer(Modifier.width(6.dp)); Text(if (playing) "DETENER" else "REPRODUCIR")
            }
            OutlinedButton(onClick = {
                scope.launch(Dispatchers.IO) { store.save(project) }
                status = "Guardado"
            }) { Icon(Icons.Default.Save, null); Text("GUARDAR") }
            OutlinedButton(onClick = { onExport(StandardMidiWriter.encode(project)); status = "Exportación MIDI" }) {
                Icon(Icons.Default.FileDownload, null); Text("MIDI")
            }
        }
        Text("STY nativo Korg/Yamaha: módulo de conversión pendiente de especificación y pruebas con archivos reales.",
            color = Color(0xFFFFD166), fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun FormatChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(label) })
}

@Composable
private fun TrackEditor(track: StyleTrack, activeStep: Int, onChange: (StyleTrack)->Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp).background(Panel, RoundedCornerShape(12.dp)).padding(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(track.name, color = Color.White, modifier = Modifier.weight(1f))
            Text("CH ${track.midiChannel}", color = Color.LightGray, fontSize = 10.sp)
            Checkbox(checked = !track.muted, onCheckedChange = { onChange(track.copy(muted = !it)) })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            (0 until 16).forEach { step ->
                val enabled = track.steps.getOrElse(step) { 0 } == 1
                Box(
                    Modifier.weight(1f).height(28.dp)
                        .background(
                            when { activeStep == step -> Color(0xFFFBBF24); enabled -> Accent; else -> Color(0xFF374151) },
                            RoundedCornerShape(4.dp)
                        )
                        .clickable {
                            val next = track.steps.toMutableList()
                            next[step] = if (enabled) 0 else 1
                            onChange(track.copy(steps = next))
                        }
                )
            }
        }
    }
}

private fun SectionType.label() = when (this) {
    SectionType.INTRO_1 -> "Intro 1"; SectionType.INTRO_2 -> "Intro 2"; SectionType.INTRO_3 -> "Intro 3"
    SectionType.VARIATION_1 -> "Var 1"; SectionType.VARIATION_2 -> "Var 2"; SectionType.VARIATION_3 -> "Var 3"; SectionType.VARIATION_4 -> "Var 4"
    SectionType.FILL_1 -> "Fill 1"; SectionType.FILL_2 -> "Fill 2"; SectionType.FILL_3 -> "Fill 3"; SectionType.FILL_4 -> "Fill 4"
    SectionType.BREAK -> "Break"; SectionType.ENDING_1 -> "Ending 1"; SectionType.ENDING_2 -> "Ending 2"; SectionType.ENDING_3 -> "Ending 3"
}
