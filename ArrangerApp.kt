package com.gerson.arrangerstylestudio.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gerson.arrangerstylestudio.R
import com.gerson.arrangerstylestudio.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class Screen { HOME, MODELS, DASHBOARD, EDITOR, CONVERTER }

@Composable
fun ArrangerApp() {
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    var brand by remember { mutableStateOf<Brand?>(null) }
    var model by remember { mutableStateOf<KeyboardModel?>(null) }

    when (screen) {
        Screen.HOME -> HomeScreen(
            onBrand = { chosen -> brand = chosen; screen = Screen.MODELS }
        )
        Screen.MODELS -> ModelSelectionScreen(
            brand = brand ?: Brand.KORG,
            onBack = { screen = Screen.HOME },
            onSelect = { selected -> model = selected; screen = Screen.DASHBOARD }
        )
        Screen.DASHBOARD -> DashboardScreen(
            model = model ?: KeyboardCatalog.korg.first(),
            onBack = { screen = Screen.MODELS },
            onCreate = { screen = Screen.EDITOR },
            onConvert = { screen = Screen.CONVERTER }
        )
        Screen.EDITOR -> StyleEditorScreen(
            model = model ?: KeyboardCatalog.korg.first(),
            onBack = { screen = Screen.DASHBOARD }
        )
        Screen.CONVERTER -> MidiConverterScreen(
            model = model ?: KeyboardCatalog.korg.first(),
            onBack = { screen = Screen.DASHBOARD }
        )
    }
}

@Composable
private fun HomeScreen(onBrand: (Brand) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.brand_logo),
            contentDescription = "Logotipo G sty studio",
            modifier = Modifier.size(230.dp),
            contentScale = ContentScale.Fit
        )
        Text("ARRANGER STYLE STUDIO", fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
        Text("CREA · EDITA · CONVIERTE", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(34.dp))
        Text("Selecciona tu teclado", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp)
        Spacer(Modifier.height(16.dp))
        BrandCard("KORG", "Serie PA y modelos compatibles", Icons.Default.Keyboard, Color(0xFF123D59)) { onBrand(Brand.KORG) }
        Spacer(Modifier.height(12.dp))
        BrandCard("YAMAHA", "PSR-E · PSR-S · PSR-SX", Icons.Default.Piano, Color(0xFF244D3B)) { onBrand(Brand.YAMAHA) }
        Spacer(Modifier.height(28.dp))
        Text("Proyecto independiente · Gerson", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
    }
}

@Composable
private fun BrandCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(104.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Row(Modifier.fillMaxSize().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(42.dp))
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color.White.copy(alpha = .78f), fontSize = 12.sp)
            }
            Text("›", color = Color.White, fontSize = 34.sp)
        }
    }
}

@Composable
private fun ModelSelectionScreen(brand: Brand, onBack: () -> Unit, onSelect: (KeyboardModel) -> Unit) {
    val models = KeyboardCatalog.modelsFor(brand)
    Scaffold(topBar = { StudioTopBar("Seleccionar ${brand.displayName}", onBack) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text(if (brand == Brand.KORG) "MODELOS KORG" else "MODELOS YAMAHA", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("Elige el modelo para abrir su espacio de trabajo.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
            }
            items(models) { keyboard ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSelect(keyboard) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Piano, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(keyboard.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(keyboard.series, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                        Text("›", color = MaterialTheme.colorScheme.primary, fontSize = 26.sp)
                    }
                }
            }
            item { Text("Los perfiles se ampliarán y validarán por modelo durante las fases de compatibilidad.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp) }
        }
    }
}

@Composable
private fun DashboardScreen(model: KeyboardModel, onBack: () -> Unit, onCreate: () -> Unit, onConvert: () -> Unit) {
    Scaffold(topBar = { StudioTopBar("${model.brand.displayName} · ${model.name}", onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("ÁREA DE TRABAJO", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("¿Qué deseas hacer?", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            ModuleCard("CREADOR DE ESTILOS", "Construye un ritmo desde cero, sección por sección y con ocho pistas como mínimo.", Icons.Default.Tune, onCreate)
            ModuleCard("CONVERTIR MIDI A ESTILO", "Carga un archivo MIDI y revisa sus datos. La generación automática de secciones se incorporará en la siguiente fase.", Icons.Default.AutoAwesome, onConvert)
            Spacer(Modifier.weight(1f))
            Text("Perfil seleccionado: ${model.name}. La compatibilidad de exportación se validará con archivos y teclados reales.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ModuleCard(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(20.dp)) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(38.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, lineHeight = 16.sp)
            }
            Text("›", color = MaterialTheme.colorScheme.primary, fontSize = 28.sp)
        }
    }
}

@Composable
private fun StyleEditorScreen(model: KeyboardModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var styleName by rememberSaveable { mutableStateOf("Nuevo estilo") }
    var meter by rememberSaveable { mutableStateOf("4/4") }
    var bpm by rememberSaveable { mutableFloatStateOf(120f) }
    var bars by rememberSaveable { mutableFloatStateOf(2f) }
    val sections = remember(model.brand) { sectionsFor(model.brand) }
    var selectedSection by rememberSaveable(model.id) { mutableStateOf(sections.first()) }
    var enabledTracks by remember { mutableStateOf(INSTRUMENT_TRACKS.toSet()) }
    var saveMessage by remember { mutableStateOf("") }

    Scaffold(topBar = { StudioTopBar("Creador de estilos", onBack) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 28.dp, top = 12.dp)) {
            item {
                Text("${model.brand.displayName} · ${model.name}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = styleName, onValueChange = { styleName = it }, label = { Text("Nombre del estilo") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            item {
                SectionCardTitle("CONFIGURACIÓN MUSICAL")
                Text("Compás", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("2/4", "3/4", "4/4", "6/8").forEach { option ->
                        FilterChip(selected = meter == option, onClick = { meter = option }, label = { Text(option) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Tempo", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text("${bpm.toInt()} BPM", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Slider(value = bpm, onValueChange = { bpm = it }, valueRange = 40f..240f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Compases por sección", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text("${bars.toInt()}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Slider(value = bars, onValueChange = { bars = it }, valueRange = 1f..32f, steps = 30)
            }
            item {
                SectionCardTitle("ESTRUCTURA DEL ESTILO")
                Text("Selecciona la sección que deseas preparar.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                FlowRowCompat(sections = sections, selected = selectedSection, onSelect = { selectedSection = it })
            }
            item {
                SectionCardTitle("PISTAS INSTRUMENTALES · ${enabledTracks.size}/8 ACTIVAS")
                Text("Cada sección dispondrá de estas ocho pistas independientes.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            items(INSTRUMENT_TRACKS) { track ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(track, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium, fontSize = 13.sp)
                        Switch(checked = track in enabledTracks, onCheckedChange = { checked ->
                            enabledTracks = if (checked) enabledTracks + track else enabledTracks - track
                        })
                    }
                }
            }
            item {
                Button(onClick = {
                    val project = StyleProject(styleName, model.brand, model.name, meter, bpm.toInt(), bars.toInt(), enabledTracks, selectedSection)
                    runCatching { StyleProjectStore.save(context, project) }
                        .onSuccess { saveMessage = "Configuración guardada en ${it.name}" }
                        .onFailure { saveMessage = "No se pudo guardar: ${it.message}" }
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Guardar configuración del estilo")
                }
                if (saveMessage.isNotBlank()) Text(saveMessage, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
                Text("Esta primera fase guarda la configuración del proyecto. El piano roll, la edición de notas, la reproducción multipista y la exportación nativa se implementarán y probarán en sus fases correspondientes.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, lineHeight = 15.sp)
            }
        }
    }
}

@Composable
private fun FlowRowCompat(sections: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        sections.chunked(3).forEach { group ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                group.forEach { section ->
                    FilterChip(selected = selected == section, onClick = { onSelect(section) }, label = { Text(section, fontSize = 10.sp) })
                }
            }
        }
    }
}

@Composable
private fun SectionCardTitle(text: String) {
    Text(text, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = .7.sp)
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun MidiConverterScreen(model: KeyboardModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var fileName by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("Todavía no has seleccionado un archivo MIDI.") }
    var busy by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            busy = true
            fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "Archivo MIDI seleccionado"
            scope.launch {
                val inspection = withContext(Dispatchers.IO) {
                    runCatching {
                        val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                            val all = input.readBytes()
                            require(all.size <= 50 * 1024 * 1024) { "El archivo supera el límite de 50 MB de esta fase." }
                            all
                        } ?: error("No se pudo abrir el archivo.")
                        MidiHeaderInspector.inspect(bytes)
                    }
                }
                result = inspection.fold(
                    onSuccess = { info ->
                        val division = info.ticksPerQuarter?.let { "$it ticks por negra" } ?: "división SMPTE ${info.division}"
                        "Cabecera MIDI válida. Formato ${info.format}; ${info.trackCount} pista(s); $division."
                    },
                    onFailure = { "No se pudo validar el MIDI: ${it.message}" }
                )
                busy = false
            }
        }
    }

    Scaffold(topBar = { StudioTopBar("Convertir MIDI a estilo", onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("DESTINO: ${model.brand.displayName} · ${model.name}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text("Importa un archivo MIDI estándar para revisar su cabecera y preparar el análisis musical.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Button(onClick = { picker.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth(), enabled = !busy) {
                Icon(Icons.Default.AudioFile, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Seleccionar archivo MIDI")
            }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (fileName.isNotBlank()) Text("Archivo: $fileName", fontWeight = FontWeight.SemiBold)
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Text(result, Modifier.padding(16.dp), fontSize = 12.sp, lineHeight = 18.sp)
            }
            Text("La lectura de la cabecera ya está activa. El análisis de notas, detección de acordes, asignación de intros/variaciones/fills y generación automática se desarrollarán después; esta pantalla todavía no afirma convertir el MIDI.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudioTopBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        title = { Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Volver") } },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}
