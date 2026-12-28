package de.ronnyfriedland.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import de.ronnyfriedland.model.Entry
import de.ronnyfriedland.model.Machine
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.OutputStreamWriter

/**
 * Exports all machines and their entries as a JSON document.
 * Writes via a streaming [OutputStreamWriter] to avoid buffering the whole payload in memory.
 */
object DataExporter {

    /**
     * Writes the export JSON to [uri]. Returns true on success, false on failure.
     */
    fun export(context: Context, uri: Uri, machines: List<Machine>, entriesProvider: (Long) -> List<Entry>): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                OutputStreamWriter(stream, Charsets.UTF_8).use { writer ->
                    val root = JSONObject()
                        .put("version", 1)
                        .put("exportedAt", System.currentTimeMillis())
                        .put("machines", machinesToJson(machines, entriesProvider))
                    writer.write(root.toString(2))
                    writer.flush()
                }
            } ?: return false
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun machinesToJson(machines: List<Machine>, entriesProvider: (Long) -> List<Entry>): JSONArray {
        val array = JSONArray()
        machines.forEach { machine ->
            val entries = JSONArray()
            entriesProvider(machine.id).forEach { e ->
                entries.put(
                    JSONObject()
                        .put("date", e.date)
                        .put("weight", e.weight ?: JSONObject.NULL)
                        .put("reps", e.reps)
                        .put("rounds", e.rounds)
                )
            }
            array.put(
                JSONObject()
                    .put("id", machine.id)
                    .put("name", machine.name)
                    .put("image", imageToBase64(machine.image))
                    .put("entries", entries)
            )
        }
        return array
    }

    private fun imageToBase64(path: String): Any {
        if (path.isBlank() || path == "none") return JSONObject.NULL
        return try {
            val bytes = File(path).readBytes()
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (_: Exception) {
            JSONObject.NULL
        }
    }
}
