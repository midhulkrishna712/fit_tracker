package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

interface CampusFitRepository {
    fun loadData(): CampusFitData
    fun saveData(data: CampusFitData)
}

class SharedPreferencesCampusFitRepository(
    context: Context,
    prefsName: String = PREFS_NAME,
) : CampusFitRepository {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

    override fun loadData(): CampusFitData {
        val rawGoal = prefs.getInt(KEY_DAILY_GOAL_MINUTES, DEFAULT_DAILY_GOAL_MINUTES)
        val goal = if (rawGoal in MIN_VALID_MINUTES..MAX_VALID_MINUTES) {
            rawGoal
        } else {
            DEFAULT_DAILY_GOAL_MINUTES
        }
        val activities = parseActivities(prefs.getString(KEY_ACTIVITIES_JSON, null))
        val waterEntries = parseWaterEntries(prefs.getString(KEY_WATER_JSON, null))
        return CampusFitData(
            dailyGoalMinutes = goal,
            activities = activities,
            waterEntries = waterEntries,
        )
    }

    override fun saveData(data: CampusFitData) {
        val safeGoal = if (data.dailyGoalMinutes in MIN_VALID_MINUTES..MAX_VALID_MINUTES) {
            data.dailyGoalMinutes
        } else {
            DEFAULT_DAILY_GOAL_MINUTES
        }
        prefs.edit()
            .putInt(KEY_DAILY_GOAL_MINUTES, safeGoal)
            .putString(KEY_ACTIVITIES_JSON, serializeActivities(data.activities))
            .putString(KEY_WATER_JSON, serializeWaterEntries(data.waterEntries))
            .apply()
    }

    companion object {
        const val PREFS_NAME = "campus_fit_prefs"
        private const val KEY_DAILY_GOAL_MINUTES = "daily_goal_minutes"
        private const val KEY_ACTIVITIES_JSON = "activities_json"
        private const val KEY_WATER_JSON = "water_json"

        internal fun serializeActivities(entries: List<ActivityEntry>): String {
            val array = JSONArray()
            for (entry in entries) {
                val obj = JSONObject()
                    .put("id", entry.id)
                    .put("dateKey", entry.dateKey)
                    .put("type", entry.type.name)
                    .put("minutes", entry.minutes)
                    .put("timestampMillis", entry.timestampMillis)
                array.put(obj)
            }
            return array.toString()
        }

        internal fun parseActivities(json: String?): List<ActivityEntry> {
            if (json.isNullOrBlank()) return emptyList()
            val result = mutableListOf<ActivityEntry>()
            try {
                val array = JSONArray(json)
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                    val dateKey = obj.optString("dateKey").takeIf { DateUtils.isValidDateKey(it) }
                        ?: continue
                    val minutes = obj.optInt("minutes", -1)
                    if (minutes !in MIN_VALID_MINUTES..MAX_VALID_MINUTES) continue
                    val type = ActivityType.fromNameOrOther(obj.optString("type"))
                    val timestamp = obj.optLong("timestampMillis", 0L)
                    result.add(
                        ActivityEntry(
                            id = id,
                            dateKey = dateKey,
                            type = type,
                            minutes = minutes,
                            timestampMillis = timestamp,
                        ),
                    )
                }
            } catch (_: JSONException) {
                return emptyList()
            }
            return result
        }

        internal fun serializeWaterEntries(entries: List<WaterEntry>): String {
            val array = JSONArray()
            for (entry in entries) {
                val obj = JSONObject()
                    .put("id", entry.id)
                    .put("dateKey", entry.dateKey)
                    .put("amountMl", entry.amountMl)
                    .put("timestampMillis", entry.timestampMillis)
                array.put(obj)
            }
            return array.toString()
        }

        internal fun parseWaterEntries(json: String?): List<WaterEntry> {
            if (json.isNullOrBlank()) return emptyList()
            val result = mutableListOf<WaterEntry>()
            try {
                val array = JSONArray(json)
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                    val dateKey = obj.optString("dateKey").takeIf { DateUtils.isValidDateKey(it) }
                        ?: continue
                    val amountMl = obj.optInt("amountMl", 0)
                    if (amountMl <= 0) continue
                    val timestamp = obj.optLong("timestampMillis", 0L)
                    result.add(
                        WaterEntry(
                            id = id,
                            dateKey = dateKey,
                            amountMl = amountMl,
                            timestampMillis = timestamp,
                        ),
                    )
                }
            } catch (_: JSONException) {
                return emptyList()
            }
            return result
        }
    }
}
