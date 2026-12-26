package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rafiq_preferences")

data class StoredAppState(
    val cityId: String = "makkah",
    val dailyDhikrIndex: Int = 0,
    val tasbihCount: Int = 0,
    val tasbihTotal: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihPhraseId: String = "subhanallah",
    val quranFontSizeSp: Float = 24f,
    val trackerDateKey: String = "",
    val completedTrackerIds: Set<String> = emptySet(),
    val wirdDailyPagesGoal: Int = 4,
    val wirdPagesDoneToday: Int = 0
)

class AppPreferences(private val context: Context) {

    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val DAILY_DHIKR_INDEX = intPreferencesKey("daily_dhikr_index")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_TOTAL = intPreferencesKey("tasbih_total")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val TASBIH_PHRASE_ID = stringPreferencesKey("tasbih_phrase_id")
        val QURAN_FONT_SIZE = floatPreferencesKey("quran_font_size")
        val TRACKER_DATE_KEY = stringPreferencesKey("tracker_date_key")
        val TRACKER_COMPLETED = stringSetPreferencesKey("tracker_completed")
        val WIRD_GOAL = intPreferencesKey("wird_goal")
        val WIRD_DONE = intPreferencesKey("wird_done")
    }

    val stateFlow: Flow<StoredAppState> = context.dataStore.data.map { prefs ->
        val todayKey = DateProvider.currentArabicDate().isoDayKey
        val savedDate = prefs[Keys.TRACKER_DATE_KEY] ?: ""
        val isSameDay = savedDate == todayKey
        StoredAppState(
            cityId = prefs[Keys.CITY_ID] ?: "makkah",
            dailyDhikrIndex = prefs[Keys.DAILY_DHIKR_INDEX] ?: 0,
            tasbihCount = prefs[Keys.TASBIH_COUNT] ?: 0,
            tasbihTotal = prefs[Keys.TASBIH_TOTAL] ?: 0,
            tasbihTarget = prefs[Keys.TASBIH_TARGET] ?: 33,
            tasbihPhraseId = prefs[Keys.TASBIH_PHRASE_ID] ?: "subhanallah",
            quranFontSizeSp = prefs[Keys.QURAN_FONT_SIZE] ?: 24f,
            trackerDateKey = todayKey,
            completedTrackerIds = if (isSameDay) prefs[Keys.TRACKER_COMPLETED] ?: emptySet() else emptySet(),
            wirdDailyPagesGoal = prefs[Keys.WIRD_GOAL] ?: 4,
            wirdPagesDoneToday = if (isSameDay) prefs[Keys.WIRD_DONE] ?: 0 else 0
        )
    }

    suspend fun setCity(cityId: String) {
        context.dataStore.edit { it[Keys.CITY_ID] = cityId }
    }

    suspend fun setDailyDhikrIndex(index: Int) {
        context.dataStore.edit { it[Keys.DAILY_DHIKR_INDEX] = index }
    }

    suspend fun incrementTasbih() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.TASBIH_COUNT] ?: 0
            val total = prefs[Keys.TASBIH_TOTAL] ?: 0
            prefs[Keys.TASBIH_COUNT] = current + 1
            prefs[Keys.TASBIH_TOTAL] = total + 1
        }
    }

    suspend fun resetTasbihCount() {
        context.dataStore.edit { it[Keys.TASBIH_COUNT] = 0 }
    }

    suspend fun setTasbihTarget(target: Int) {
        context.dataStore.edit { it[Keys.TASBIH_TARGET] = target }
    }

    suspend fun setTasbihPhrase(phraseId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TASBIH_PHRASE_ID] = phraseId
            prefs[Keys.TASBIH_COUNT] = 0
        }
    }

    suspend fun setQuranFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.QURAN_FONT_SIZE] = sizeSp.coerceIn(18f, 34f) }
    }

    suspend fun toggleTrackerItem(itemId: String, todayKey: String) {
        context.dataStore.edit { prefs ->
            val savedDate = prefs[Keys.TRACKER_DATE_KEY] ?: ""
            val currentSet = if (savedDate == todayKey) {
                prefs[Keys.TRACKER_COMPLETED]?.toMutableSet() ?: mutableSetOf()
            } else {
                mutableSetOf()
            }
            if (!currentSet.add(itemId)) {
                currentSet.remove(itemId)
            }
            prefs[Keys.TRACKER_DATE_KEY] = todayKey
            prefs[Keys.TRACKER_COMPLETED] = currentSet
        }
    }

    suspend fun setWirdGoal(pages: Int) {
        context.dataStore.edit { it[Keys.WIRD_GOAL] = pages.coerceIn(1, 20) }
    }

    suspend fun adjustWirdDone(delta: Int, todayKey: String) {
        context.dataStore.edit { prefs ->
            val savedDate = prefs[Keys.TRACKER_DATE_KEY] ?: ""
            val currentDone = if (savedDate == todayKey) prefs[Keys.WIRD_DONE] ?: 0 else 0
            val goal = prefs[Keys.WIRD_GOAL] ?: 4
            prefs[Keys.TRACKER_DATE_KEY] = todayKey
            prefs[Keys.WIRD_DONE] = (currentDone + delta).coerceIn(0, goal * 2)
        }
    }
}
