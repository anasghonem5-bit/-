package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDestination
import com.example.data.AppPreferences
import com.example.data.ArabicDateInfo
import com.example.data.BottomTab
import com.example.data.CityLocation
import com.example.data.DailyPrayerSchedule
import com.example.data.DateProvider
import com.example.data.DhikrItem
import com.example.data.IslamicContentRepository
import com.example.data.NetworkMonitor
import com.example.data.PrayerTimesCalculator
import com.example.data.StoredAppState
import com.example.data.TasbihPhrase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class RafiqUiState(
    val currentDestination: AppDestination = AppDestination.Tab(BottomTab.HOME),
    val lastTab: BottomTab = BottomTab.HOME,
    val dateInfo: ArabicDateInfo = DateProvider.currentArabicDate(),
    val city: CityLocation = PrayerTimesCalculator.supportedCities.first(),
    val schedule: DailyPrayerSchedule = PrayerTimesCalculator.calculateSchedule(PrayerTimesCalculator.supportedCities.first()),
    val dailyDhikr: DhikrItem = IslamicContentRepository.dailyDhikrs.first(),
    val dailyDhikrIndex: Int = 0,
    val isOnline: Boolean = true,
    val showCityPicker: Boolean = false,
    val tasbihCount: Int = 0,
    val tasbihTotal: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihPhrase: TasbihPhrase = IslamicContentRepository.tasbihPhrases.first(),
    val quranFontSizeSp: Float = 24f,
    val completedTrackerIds: Set<String> = emptySet(),
    val wirdDailyPagesGoal: Int = 4,
    val wirdPagesDoneToday: Int = 0,
    val adhkarProgress: Map<String, Int> = emptyMap(),
    val messageToast: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = AppPreferences(application.applicationContext)
    private val networkMonitor = NetworkMonitor(application.applicationContext)

    private val _uiState = MutableStateFlow(RafiqUiState())
    val uiState: StateFlow<RafiqUiState> = _uiState.asStateFlow()

    init {
        observePreferences()
        observeNetwork()
        startLiveClock()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            preferences.stateFlow.collect { stored: StoredAppState ->
                val city = PrayerTimesCalculator.getCityById(stored.cityId)
                val safeDhikrIdx = stored.dailyDhikrIndex.mod(IslamicContentRepository.dailyDhikrs.size)
                val phrase = IslamicContentRepository.tasbihPhrases
                    .firstOrNull { it.id == stored.tasbihPhraseId }
                    ?: IslamicContentRepository.tasbihPhrases.first()
                _uiState.update { state ->
                    state.copy(
                        city = city,
                        schedule = PrayerTimesCalculator.calculateSchedule(city),
                        dailyDhikrIndex = safeDhikrIdx,
                        dailyDhikr = IslamicContentRepository.dailyDhikrs[safeDhikrIdx],
                        tasbihCount = stored.tasbihCount,
                        tasbihTotal = stored.tasbihTotal,
                        tasbihTarget = stored.tasbihTarget,
                        tasbihPhrase = phrase,
                        quranFontSizeSp = stored.quranFontSizeSp,
                        completedTrackerIds = stored.completedTrackerIds,
                        wirdDailyPagesGoal = stored.wirdDailyPagesGoal,
                        wirdPagesDoneToday = stored.wirdPagesDoneToday
                    )
                }
            }
        }
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                _uiState.update { it.copy(isOnline = online) }
            }
        }
    }

    private fun startLiveClock() {
        viewModelScope.launch {
            while (isActive) {
                val nowDate = DateProvider.currentArabicDate()
                _uiState.update { state ->
                    state.copy(
                        dateInfo = nowDate,
                        schedule = PrayerTimesCalculator.calculateSchedule(state.city)
                    )
                }
                delay(1000L)
            }
        }
    }

    fun selectTab(tab: BottomTab) {
        _uiState.update {
            it.copy(
                currentDestination = AppDestination.Tab(tab),
                lastTab = tab
            )
        }
    }

    fun navigateTo(destination: AppDestination) {
        if (destination is AppDestination.Tab) {
            selectTab(destination.tab)
        } else {
            _uiState.update { it.copy(currentDestination = destination) }
        }
    }

    fun navigateBack() {
        _uiState.update { state ->
            when (state.currentDestination) {
                is AppDestination.Tab -> state.copy(
                    currentDestination = AppDestination.Tab(BottomTab.HOME),
                    lastTab = BottomTab.HOME
                )
                else -> state.copy(
                    currentDestination = AppDestination.Tab(state.lastTab)
                )
            }
        }
    }

    fun openCityPicker() {
        _uiState.update { it.copy(showCityPicker = true) }
    }

    fun dismissCityPicker() {
        _uiState.update { it.copy(showCityPicker = false) }
    }

    fun selectCity(city: CityLocation) {
        _uiState.update {
            it.copy(
                city = city,
                schedule = PrayerTimesCalculator.calculateSchedule(city),
                showCityPicker = false
            )
        }
        viewModelScope.launch { preferences.setCity(city.id) }
    }

    fun nextDailyDhikr() {
        val nextIndex = (_uiState.value.dailyDhikrIndex + 1) % IslamicContentRepository.dailyDhikrs.size
        viewModelScope.launch { preferences.setDailyDhikrIndex(nextIndex) }
    }

    fun incrementTasbih() {
        viewModelScope.launch { preferences.incrementTasbih() }
    }

    fun resetTasbih() {
        viewModelScope.launch { preferences.resetTasbihCount() }
    }

    fun selectTasbihTarget(target: Int) {
        viewModelScope.launch { preferences.setTasbihTarget(target) }
    }

    fun selectTasbihPhrase(phrase: TasbihPhrase) {
        viewModelScope.launch { preferences.setTasbihPhrase(phrase.id) }
    }

    fun adjustQuranFontSize(deltaSp: Float) {
        val next = (_uiState.value.quranFontSizeSp + deltaSp).coerceIn(18f, 34f)
        viewModelScope.launch { preferences.setQuranFontSize(next) }
    }

    fun toggleTrackerItem(itemId: String) {
        val todayKey = _uiState.value.dateInfo.isoDayKey
        viewModelScope.launch { preferences.toggleTrackerItem(itemId, todayKey) }
    }

    fun adjustWirdDone(delta: Int) {
        val todayKey = _uiState.value.dateInfo.isoDayKey
        viewModelScope.launch { preferences.adjustWirdDone(delta, todayKey) }
    }

    fun setWirdGoal(goal: Int) {
        viewModelScope.launch { preferences.setWirdGoal(goal) }
    }

    fun incrementDhikrProgress(dhikr: DhikrItem) {
        _uiState.update { state ->
            val current = state.adhkarProgress[dhikr.id] ?: 0
            val next = if (current >= dhikr.repeatCount) dhikr.repeatCount else current + 1
            state.copy(adhkarProgress = state.adhkarProgress + (dhikr.id to next))
        }
    }

    fun resetDhikrCategory(items: List<DhikrItem>) {
        val ids = items.map { it.id }.toSet()
        _uiState.update { state ->
            state.copy(adhkarProgress = state.adhkarProgress.filterKeys { it !in ids })
        }
    }

    fun showToastMessage(message: String) {
        _uiState.update { it.copy(messageToast = message) }
    }

    fun consumeToastMessage() {
        _uiState.update { it.copy(messageToast = null) }
    }
}
