package com.gerson.arrangerstylestudio.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class StyleProject(
    val name: String,
    val brand: Brand,
    val model: String,
    val timeSignature: String,
    val tempo: Int,
    val barsPerSection: Int,
    val enabledTracks: Set<String>,
    val selectedSection: String
)

object StyleProjectStore {
    fun save(context: Context, project: StyleProject): File {
        val directory = File(context.filesDir, "style-projects").apply { mkdirs() }
        val safeName = project.name.trim().ifBlank { "Nuevo estilo" }
            .replace(Regex("[^A-Za-z0-9_-]"), "_").take(40)
        val json = JSONObject().apply {
            put("name", project.name)
            put("brand", project.brand.name)
            put("model", project.model)
            put("timeSignature", project.timeSignature)
            put("tempo", project.tempo)
            put("barsPerSection", project.barsPerSection)
            put("selectedSection", project.selectedSection)
            put("enabledTracks", JSONArray(project.enabledTracks.toList()))
            put("sections", JSONArray(sectionsFor(project.brand)))
            put("formatVersion", 1)
        }
        return File(directory, "$safeName.json").apply { writeText(json.toString(2)) }
    }
}
