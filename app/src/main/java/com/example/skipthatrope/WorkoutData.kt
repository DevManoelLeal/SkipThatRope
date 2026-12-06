package com.example.skipthatrope

import android.content.Context
import kotlin.math.roundToInt
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.text.DateFormat
import java.util.Date

/** One finished workout. */
data class WorkoutResult(
    val seconds: Int,
    val calories: Int,
    val jumps: Int,
    val timestamp: Long,
    val weightKg: Float,   // weight used for the calorie estimate, will make it available to different weight at different times, depending on the user's info
)

/**
 * Calorie estimate using the MET formula:  kcal = MET x weight(kg) x hours --> https://en.wikipedia.org/wiki/Metabolic_equivalent_of_task > Reference
 * The MET value depends on how fast the user skipped (jumps per minute),
 * using approximate values from the Compendium of Physical Activities: --> https://pacompendium.com/ > Reference
 *   under 100/min -> 8.3,  100-120/min -> 11.8,  over 120/min -> 12.3
 */

fun metFor(jumpsPerMinute: Float): Float = when {
    jumpsPerMinute < 100f -> 8.8f
    jumpsPerMinute <= 120f -> 11.8f
    else -> 12.3f
}
fun intensityLabel(jumpsPerMinute: Float): String = when {
    jumpsPerMinute < 100f -> "SLOW"
    jumpsPerMinute <= 120f -> "MODERATE"
    else -> "FAST"
}
fun estimateCalories(jumps: Int, seconds: Int, weightKg: Float): Int {
    if (jumps == 0 || seconds == 0) return 0
    val jumpsPerMinute = jumps * 60f / seconds
    return (metFor(jumpsPerMinute) * weightKg * (seconds / 3600f)).roundToInt()
}

fun formatTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

fun formatDate(timestamp: Long, style: Int = DateFormat.MEDIUM): String =
    DateFormat.getDateInstance(style).format(Date(timestamp))

fun formatTimeOfDay(timestamp: Long): String =
    DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(timestamp))

// Saves the user's info and last workout on the phone (no account needed)
class AppStorage(context: Context) {

    private val prefs = context.getSharedPreferences("skip_that_rope", Context.MODE_PRIVATE)

    var userName: String
        get() = prefs.getString(KEY_NAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_NAME, value).apply()

    var weightKg: Float
        get() = prefs.getFloat(KEY_WEIGHT, 70f)
        set(value) = prefs.edit().putFloat(KEY_WEIGHT, value).apply()

    /** Adds a workout to the history (newest first). */
    fun saveWorkout(workout: WorkoutResult) {
        writeHistory(listOf(workout) + allWorkouts())
    }

    /** Removes the workout at [index] (0 = newest e.g.) from the history. */
    fun deleteWorkout(index: Int) {
        val workouts = allWorkouts().toMutableList()
        if (index in workouts.indices) {
            workouts.removeAt(index)
            writeHistory(workouts)
        }
    }


    private fun writeHistory(workouts: List<WorkoutResult>) {
        val array = JSONArray()
        workouts.forEach { w ->
            array.put(
                JSONObject()
                    .put("seconds", w.seconds)
                    .put("calories", w.calories)
                    .put("jumps", w.jumps)
                    .put("timestamp", w.timestamp)
                    .put("weight", w.weightKg.toDouble()),
            )
        }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
    }

    /** All saved workouts, newest first. */
    fun allWorkouts(): List<WorkoutResult> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                WorkoutResult(
                    seconds = o.getInt("seconds"),
                    calories = o.getInt("calories"),
                    jumps = o.getInt("jumps"),
                    timestamp = o.getLong("timestamp"),
                    weightKg = o.getDouble("weight").toFloat(),
                )
            }
        } catch (e: JSONException) {
            emptyList()
        }
    }

    private companion object {
        const val KEY_NAME = "user_name"
        const val KEY_WEIGHT = "weight_kg"
        const val KEY_HISTORY = "workout_history"
    }
}