package com.example.data

enum class CalculationMethod(
    val displayNameAr: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaMinutesAfterMaghrib: Int?
) {
    UMM_AL_QURA("أم القرى (مكة المكرمة)", 18.5, null, 90),
    EGYPT("الهيئة المصرية العامة للمساحة", 19.5, 17.5, null),
    MWL("رابطة العالم الإسلامي", 18.0, 17.0, null),
    KARACHI("جامعة العلوم الإسلامية بكراتشي", 18.0, 18.0, null)
}

data class CityLocation(
    val id: String,
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneOffsetHours: Double,
    val method: CalculationMethod
)

enum class PrayerType(val nameAr: String) {
    FAJR("الفجر"),
    SUNRISE("الشروق"),
    DHUHR("الظهر"),
    ASR("العصر"),
    MAGHRIB("المغرب"),
    ISHA("العشاء")
}

data class PrayerEntry(
    val type: PrayerType,
    val hour: Int,
    val minute: Int,
    val formattedTime: String,
    val isNext: Boolean = false
)

data class DailyPrayerSchedule(
    val city: CityLocation,
    val prayers: List<PrayerEntry>,
    val nextPrayer: PrayerEntry,
    val remainingSeconds: Long,
    val remainingFormatted: String
)

data class DhikrItem(
    val id: String,
    val text: String,
    val source: String,
    val virtue: String,
    val repeatCount: Int = 1,
    val category: DhikrCategory = DhikrCategory.DAILY
)

enum class DhikrCategory(val titleAr: String) {
    DAILY("ذكر اليوم"),
    MORNING("أذكار الصباح"),
    EVENING("أذكار المساء")
}

data class DuaItem(
    val id: String,
    val title: String,
    val text: String,
    val source: String
)

data class SurahPreview(
    val id: String,
    val number: Int,
    val nameAr: String,
    val typeAr: String,
    val ayahCount: Int,
    val showBismillah: Boolean,
    val ayahs: List<String>
)

data class TasbihPhrase(
    val id: String,
    val text: String,
    val virtue: String
)

data class TrackerItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String
)

enum class BottomTab(val route: String) {
    HOME("home"),
    SECTIONS("sections"),
    TASBIH("tasbih"),
    ABOUT("about")
}

sealed interface AppDestination {
    data class Tab(val tab: BottomTab) : AppDestination
    data object PrayerTimes : AppDestination
    data object Adhkar : AppDestination
    data object Quran : AppDestination
    data object Duas : AppDestination
    data object Wird : AppDestination
    data object Tracker : AppDestination
}
