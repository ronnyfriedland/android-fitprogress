package de.ronnyfriedland.data

import android.content.Context
import androidx.core.content.edit
import de.ronnyfriedland.model.Entry
import de.ronnyfriedland.ui.util.parseDate
import org.json.JSONArray
import org.json.JSONObject

/**
 * Repository interface for managing workout entries for machines.
 */
interface EntryRepository {
    /** Returns all workout entries for a given machine, sorted with latest first. */
    fun getEntries(machineId: Long): List<Entry>

    /** Returns the latest workout entry for a given machine, or null if no entries exist. */
    fun getLatestEntry(machineId: Long): Entry?

    /** Adds a new workout entry to the given machine, returning the updated list of entries. */
    fun addEntry(machineId: Long, entry: Entry): List<Entry>

    /** Updates an existing workout entry for the given machine, returning the updated list. */
    fun updateEntry(machineId: Long, oldEntry: Entry, newEntry: Entry): List<Entry>

    /** Deletes a specific workout entry from the given machine, returning the updated list. */
    fun deleteEntry(machineId: Long, entry: Entry): List<Entry>

    /** Deletes all workout entries associated with a machine (e.g. when machine is deleted). */
    fun deleteEntriesForMachine(machineId: Long)
}

/**
 * SharedPreferences-backed implementation of [EntryRepository].
 */
class SharedPreferencesEntryRepository(context: Context) : EntryRepository {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val entryComparator = compareByDescending<Entry> { parseDate(it.date) }.thenByDescending { it.timestamp }

    override fun getEntries(machineId: Long): List<Entry> {
        val key = keyForMachine(machineId)
        val raw = prefs.getString(key, null)
        if (raw != null) {
            return deserializeEntries(raw)
        }

        // Migration fallback: check if legacy "machines" array contains entries for this machine
        val legacyEntries = migrateLegacyEntries(machineId)
        if (legacyEntries.isNotEmpty()) {
            saveEntries(machineId, legacyEntries)
            return legacyEntries
        }
        return emptyList()
    }

    override fun getLatestEntry(machineId: Long): Entry? {
        return getEntries(machineId).firstOrNull()
    }

    override fun addEntry(machineId: Long, entry: Entry): List<Entry> {
        val current = getEntries(machineId)
        val updated = (current + entry).sortedWith(entryComparator)
        saveEntries(machineId, updated)
        return updated
    }

    override fun updateEntry(machineId: Long, oldEntry: Entry, newEntry: Entry): List<Entry> {
        val current = getEntries(machineId)
        var replaced = false
        val updated = current.map { entry ->
            if (!replaced && entry == oldEntry) {
                replaced = true
                newEntry
            } else {
                entry
            }
        }.sortedWith(entryComparator)
        saveEntries(machineId, updated)
        return updated
    }

    override fun deleteEntry(machineId: Long, entry: Entry): List<Entry> {
        val current = getEntries(machineId)
        val updated = current.filterNot { it == entry }
        saveEntries(machineId, updated)
        return updated
    }

    override fun deleteEntriesForMachine(machineId: Long) {
        prefs.edit {
            remove(keyForMachine(machineId))
        }
    }

    private fun saveEntries(machineId: Long, entries: List<Entry>) {
        val array = JSONArray()
        entries.forEach { e ->
            val obj = JSONObject()
                .put("date", e.date)
                .put("reps", e.reps)
                .put("rounds", e.rounds)
                .put("timestamp", e.timestamp)
            if (e.weight != null) {
                obj.put("weight", e.weight)
            }
            array.put(obj)
        }
        prefs.edit {
            putString(keyForMachine(machineId), array.toString())
        }
    }

    private fun deserializeEntries(raw: String): List<Entry> {
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                val date = obj.optString("date")
                val weight = if (obj.has("weight") && !obj.isNull("weight")) obj.optDouble("weight") else null
                val reps = obj.optInt("reps")
                val rounds = obj.optInt("rounds", 1).coerceAtLeast(1)
                val timestamp = if (obj.has("timestamp")) {
                    obj.optLong("timestamp")
                } else {
                    parseDate(date) + i
                }
                Entry(date, weight, reps, rounds, timestamp)
            }.sortedWith(entryComparator)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun migrateLegacyEntries(machineId: Long): List<Entry> {
        val legacyRaw = prefs.getString("machines", null) ?: return emptyList()
        return try {
            val array = JSONArray(legacyRaw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                if (obj.optLong("id") == machineId) {
                    val arr = obj.optJSONArray("entries") ?: return emptyList()
                    return (0 until arr.length()).map { j ->
                        val e = arr.getJSONObject(j)
                        val date = e.optString("date")
                        val weight = if (e.has("weight") && !e.isNull("weight")) e.optDouble("weight") else null
                        val reps = e.optInt("reps")
                        val rounds = e.optInt("rounds", 1).coerceAtLeast(1)
                        val timestamp = if (e.has("timestamp")) {
                            e.optLong("timestamp")
                        } else {
                            parseDate(date) + j
                        }
                        Entry(date, weight, reps, rounds, timestamp)
                    }.sortedWith(entryComparator)
                }
            }
            emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun keyForMachine(machineId: Long): String = "entries_$machineId"

    companion object {
        private const val PREFS_NAME = "fitprogress"
    }
}
