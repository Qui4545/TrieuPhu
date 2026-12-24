package com.quyln.trieuphu.repository

import android.content.Context
import androidx.core.content.edit
import com.quyln.trieuphu.model.App
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

data class GameResult(
    val questionsReached: Int,
    val totalTimeSeconds: Int,
    val helpsRemaining: Int,
    val isWin: Boolean,
    val playedAt: Long = System.currentTimeMillis()
)

class CommonUtils {
    fun savePref(key: String?, value: String?) {
        val pref = App.instance.getSharedPreferences(FILE_SAVE, Context.MODE_PRIVATE)
        pref.edit { putString(key, value) }
    }

    fun getPref(key: String?): String? {
        val pref = App.instance.getSharedPreferences(FILE_SAVE, Context.MODE_PRIVATE)
        return pref.getString(key, null)
    }

    fun clearPref(key: String?) {
        val pref = App.instance.getSharedPreferences(FILE_SAVE, Context.MODE_PRIVATE)
        pref.edit { remove(key) }
    }

    fun saveGameResult(
        questionsReached: Int,
        totalTimeSeconds: Int,
        helpsRemaining: Int
    ): GameResult {
        val result = GameResult(
            questionsReached = questionsReached,
            totalTimeSeconds = totalTimeSeconds,
            helpsRemaining = helpsRemaining,
            isWin = questionsReached >= WIN_QUESTION
        )

        val array = readHistoryArray()
        array.put(
            JSONObject().apply {
                put("questionsReached", result.questionsReached)
                put("totalTimeSeconds", result.totalTimeSeconds)
                put("helpsRemaining", result.helpsRemaining)
                put("isWin", result.isWin)
                put("playedAt", result.playedAt)
            }
        )


        val trimmed = JSONArray()
        val start = maxOf(0, array.length() - MAX_HISTORY)
        for (i in start until array.length()) trimmed.put(array.get(i))

        savePref(KEY_HISTORY, trimmed.toString())
        return result
    }

    fun getGameHistory(): List<GameResult> {
        val array = readHistoryArray()
        val list = mutableListOf<GameResult>()
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            list.add(
                GameResult(
                    questionsReached = o.optInt("questionsReached"),
                    totalTimeSeconds = o.optInt("totalTimeSeconds"),
                    helpsRemaining = o.optInt("helpsRemaining"),
                    isWin = o.optBoolean("isWin"),
                    playedAt = o.optLong("playedAt")
                )
            )
        }
        return list.reversed()
    }

    private fun readHistoryArray(): JSONArray =
        try {
            JSONArray(getPref(KEY_HISTORY) ?: "[]")
        } catch (_: JSONException) {
            JSONArray()
        }
    fun getSoundVolume(): Int =
        (getPref(KEY_VOLUME)?.toIntOrNull() ?: DEFAULT_VOLUME).coerceIn(0, 100)

    fun saveSoundVolume(volume: Int) =
        savePref(KEY_VOLUME, volume.coerceIn(0, 100).toString())

    fun getQuestionTime(): Int =
        (getPref(KEY_TIME)?.toIntOrNull() ?: DEFAULT_TIME).coerceIn(MIN_TIME, MAX_TIME)

    fun saveQuestionTime(seconds: Int) =
        savePref(KEY_TIME, seconds.coerceIn(MIN_TIME, MAX_TIME).toString())

    fun setGameInProgress(inProgress: Boolean) =
        savePref(KEY_IN_PROGRESS, inProgress.toString())

    fun isGameInProgress(): Boolean = getPref(KEY_IN_PROGRESS) == "true"
    companion object {
        private const val FILE_SAVE = "pref_saved"
        private const val KEY_HISTORY = "game_history"
        private const val KEY_VOLUME = "setting_volume"
        private const val KEY_TIME = "setting_question_time"
        private const val KEY_IN_PROGRESS = "game_in_progress"
        private const val WIN_QUESTION = 15
        private const val MAX_HISTORY = 50
        const val DEFAULT_VOLUME = 100
        const val DEFAULT_TIME = 30
        const val MIN_TIME = 5
        const val MAX_TIME = 30
        const val TIME_STEP = 5
        var instance: CommonUtils? = null
            get() {
                if (field == null) {
                    field = CommonUtils()
                }
                return field
            }
            private set
    }
}