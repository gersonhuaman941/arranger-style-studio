package com.gerson.arrangerstylestudio.data

import android.content.Context
import com.gerson.arrangerstylestudio.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class ProjectStore(private val context: Context) {
    fun save(project: StyleProject): File {
        val json = JSONObject().apply {
            put("name", project.name)
            put("format", project.format.name)
            put("bpm", project.bpm)
            put("numerator", project.numerator)
            put("denominator", project.denominator)
            put("currentSection", project.currentSection.name)
            put("tracks", tracksJson(project.tracks))
            put("sectionPatterns", JSONObject().apply {
                project.sectionPatterns.forEach { (section, tracks) ->
                    put(section, tracksJson(tracks))
                }
            })
            put("pianoNotes", JSONObject().apply {
                project.pianoNotes.forEach { (key, notes) ->
                    put(key, JSONArray().apply {
                        notes.forEach { note ->
                            put(JSONObject().apply {
                                put("startStep", note.startStep)
                                put("pitch", note.pitch)
                                put("durationSteps", note.durationSteps)
                                put("velocity", note.velocity)
                            })
                        }
                    })
                }
            })
        }
        val file = File(context.filesDir, "arranger_style_project.json")
        file.writeText(json.toString(2))
        return file
    }

    fun load(): StyleProject? = runCatching {
        val file = File(context.filesDir, "arranger_style_project.json")
        if (!file.exists()) return null
        val j = JSONObject(file.readText())
        val parsed = parseTracks(j.getJSONArray("tracks"))
        val sectionJson = j.optJSONObject("sectionPatterns")
        val sections = mutableMapOf<String, List<StyleTrack>>()
        if (sectionJson != null) {
            val keys = sectionJson.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                sections[key] = parseTracks(sectionJson.getJSONArray(key))
            }
        }
        val pianoNotes = mutableMapOf<String, List<MidiNote>>()
        val notesJson = j.optJSONObject("pianoNotes")
        if (notesJson != null) {
            val keys = notesJson.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val array = notesJson.getJSONArray(key)
                pianoNotes[key] = (0 until array.length()).map { index ->
                    val n = array.getJSONObject(index)
                    MidiNote(n.getInt("startStep"), n.getInt("pitch"),
                        n.optInt("durationSteps", 1), n.optInt("velocity", 96))
                }
            }
        }
        StyleProject(
            name = j.optString("name", "Nuevo ritmo"),
            format = StyleFormat.valueOf(j.optString("format", "KORG")),
            bpm = j.optInt("bpm", 100),
            numerator = j.optInt("numerator", 4),
            denominator = j.optInt("denominator", 4),
            currentSection = SectionType.valueOf(j.optString("currentSection", "VARIATION_1")),
            tracks = parsed,
            sectionPatterns = sections,
            pianoNotes = pianoNotes
        )
    }.getOrNull()

    private fun tracksJson(tracks: List<StyleTrack>) = JSONArray().apply {
        tracks.forEach { t ->
            put(JSONObject().apply {
                put("id", t.id); put("name", t.name); put("midiChannel", t.midiChannel)
                put("program", t.program); put("note", t.note); put("volume", t.volume)
                put("muted", t.muted); put("steps", JSONArray(t.steps))
            })
        }
    }

    private fun parseTracks(array: JSONArray): List<StyleTrack> =
        (0 until array.length()).map { i ->
            val t = array.getJSONObject(i)
            val steps = t.getJSONArray("steps")
            StyleTrack(
                t.getString("id"), t.getString("name"), t.getInt("midiChannel"),
                t.getInt("program"), t.getInt("note"), t.optInt("volume", 100),
                t.optBoolean("muted", false),
                (0 until steps.length()).map { steps.getInt(it) }
            )
        }
}
