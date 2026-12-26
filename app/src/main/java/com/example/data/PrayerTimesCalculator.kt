package com.example.data

import java.util.Calendar
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Pure offline astronomical prayer time calculator based on NOAA / PrayTimes standard equations.
 * Requires no network access, paid services, or API keys.
 */
object PrayerTimesCalculator {

    val supportedCities: List<CityLocation> = listOf(
        CityLocation("makkah", "مكة المكرمة", "المملكة العربية السعودية", 21.4225, 39.8262, 3.0, CalculationMethod.UMM_AL_QURA),
        CityLocation("madinah", "المدينة المنورة", "المملكة العربية السعودية", 24.4672, 39.6111, 3.0, CalculationMethod.UMM_AL_QURA),
        CityLocation("cairo", "القاهرة", "مصر", 30.0444, 31.2357, 2.0, CalculationMethod.EGYPT),
        CityLocation("alexandria", "الإسكندرية", "مصر", 31.2001, 29.9187, 2.0, CalculationMethod.EGYPT),
        CityLocation("riyadh", "الرياض", "المملكة العربية السعودية", 24.7136, 46.6753, 3.0, CalculationMethod.UMM_AL_QURA),
        CityLocation("dubai", "دبي", "الإمارات", 25.2048, 55.2708, 4.0, CalculationMethod.UMM_AL_QURA),
        CityLocation("amman", "عمّان", "الأردن", 31.9539, 35.9106, 3.0, CalculationMethod.MWL),
        CityLocation("jerusalem", "القدس", "فلسطين", 31.7683, 35.2137, 2.0, CalculationMethod.EGYPT),
        CityLocation("doha", "الدوحة", "قطر", 25.2854, 51.5310, 3.0, CalculationMethod.UMM_AL_QURA),
        CityLocation("kuwait", "الكويت", "الكويت", 29.3759, 47.9774, 3.0, CalculationMethod.UMM_AL_QURA),
        CityLocation("baghdad", "بغداد", "العراق", 33.3152, 44.3661, 3.0, CalculationMethod.MWL),
        CityLocation("rabat", "الرباط", "المغرب", 34.0209, -6.8416, 1.0, CalculationMethod.MWL),
        CityLocation("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, 1.0, CalculationMethod.MWL),
        CityLocation("tunis", "تونس", "تونس", 36.8065, 10.1815, 1.0, CalculationMethod.MWL),
        CityLocation("khartoum", "الخرطوم", "السودان", 15.5007, 32.5599, 2.0, CalculationMethod.EGYPT)
    )

    fun getCityById(id: String): CityLocation {
        return supportedCities.firstOrNull { it.id == id } ?: supportedCities.first()
    }

    fun calculateSchedule(
        city: CityLocation,
        now: Calendar = Calendar.getInstance()
    ): DailyPrayerSchedule {
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH) + 1
        val day = now.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val method = city.method

        val sun = sunPosition(jd + 0.5)
        val decl = sun.first
        val eqTime = sun.second

        val dhuhrTime = fixHour(12.0 + city.timeZoneOffsetHours - city.longitude / 15.0 - eqTime)
        val sunriseTime = dhuhrTime - hourAngle(city.latitude, decl, 0.833) / 15.0
        val sunsetTime = dhuhrTime + hourAngle(city.latitude, decl, 0.833) / 15.0
        val fajrTime = dhuhrTime - hourAngle(city.latitude, decl, method.fajrAngle) / 15.0
        val asrTime = dhuhrTime + asrAngle(city.latitude, decl, 1.0) / 15.0
        val maghribTime = sunsetTime
        val ishaTime = when {
            method.ishaMinutesAfterMaghrib != null -> maghribTime + method.ishaMinutesAfterMaghrib / 60.0
            method.ishaAngle != null -> dhuhrTime + hourAngle(city.latitude, decl, method.ishaAngle) / 15.0
            else -> maghribTime + 1.5
        }

        val rawEntries = listOf(
            toPrayerEntry(PrayerType.FAJR, fajrTime),
            toPrayerEntry(PrayerType.SUNRISE, sunriseTime),
            toPrayerEntry(PrayerType.DHUHR, dhuhrTime),
            toPrayerEntry(PrayerType.ASR, asrTime),
            toPrayerEntry(PrayerType.MAGHRIB, maghribTime),
            toPrayerEntry(PrayerType.ISHA, ishaTime)
        )

        val nowSeconds = now.get(Calendar.HOUR_OF_DAY) * 3600L +
            now.get(Calendar.MINUTE) * 60L +
            now.get(Calendar.SECOND)

        val fardCandidates = rawEntries.filter { it.type != PrayerType.SUNRISE }
        var nextCandidate = fardCandidates.firstOrNull { entry ->
            (entry.hour * 3600L + entry.minute * 60L) > nowSeconds
        }
        val remainingSeconds = if (nextCandidate != null) {
            (nextCandidate.hour * 3600L + nextCandidate.minute * 60L) - nowSeconds
        } else {
            nextCandidate = rawEntries.first()
            (24L * 3600L - nowSeconds) + (nextCandidate.hour * 3600L + nextCandidate.minute * 60L)
        }

        val markedEntries = rawEntries.map { entry ->
            entry.copy(isNext = entry.type == nextCandidate.type)
        }

        val nextMarked = markedEntries.first { it.isNext }

        return DailyPrayerSchedule(
            city = city,
            prayers = markedEntries,
            nextPrayer = nextMarked,
            remainingSeconds = remainingSeconds.coerceAtLeast(0L),
            remainingFormatted = formatCountdown(remainingSeconds.coerceAtLeast(0L))
        )
    }

    private fun toPrayerEntry(type: PrayerType, timeHours: Double): PrayerEntry {
        val fixed = fixHour(timeHours + 0.5 / 60.0)
        val hour = floor(fixed).toInt()
        val minute = floor((fixed - hour) * 60.0).toInt().coerceIn(0, 59)
        return PrayerEntry(
            type = type,
            hour = hour,
            minute = minute,
            formattedTime = formatArabic12Hour(hour, minute)
        )
    }

    private fun formatArabic12Hour(hour24: Int, minute: Int): String {
        val suffix = if (hour24 < 12) "ص" else "م"
        val h12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return "%d:%02d %s".format(h12, minute, suffix)
    }

    private fun formatCountdown(totalSeconds: Long): String {
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return "%02d:%02d:%02d".format(hours, minutes, seconds)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        return Pair(decl, eqt)
    }

    private fun hourAngle(lat: Double, decl: Double, angle: Double): Double {
        val cosH = (-sinDeg(angle) - sinDeg(lat) * sinDeg(decl)) /
            (cosDeg(lat) * cosDeg(decl))
        return acosDeg(cosH.coerceIn(-1.0, 1.0))
    }

    private fun asrAngle(lat: Double, decl: Double, shadowFactor: Double): Double {
        val target = atanDeg(1.0 / (shadowFactor + tanDeg(abs(lat - decl))))
        val cosH = (sinDeg(target) - sinDeg(lat) * sinDeg(decl)) /
            (cosDeg(lat) * cosDeg(decl))
        return acosDeg(cosH.coerceIn(-1.0, 1.0))
    }

    private fun fixAngle(a: Double): Double = a - 360.0 * floor(a / 360.0)
    private fun fixHour(h: Double): Double = h - 24.0 * floor(h / 24.0)
    private fun dtr(d: Double): Double = Math.toRadians(d)
    private fun rtd(r: Double): Double = Math.toDegrees(r)
    private fun sinDeg(d: Double): Double = sin(dtr(d))
    private fun cosDeg(d: Double): Double = cos(dtr(d))
    private fun tanDeg(d: Double): Double = tan(dtr(d))
    private fun asinDeg(x: Double): Double = rtd(asin(x.coerceIn(-1.0, 1.0)))
    private fun acosDeg(x: Double): Double = rtd(acos(x.coerceIn(-1.0, 1.0)))
    private fun atanDeg(x: Double): Double = rtd(atan(x))
    private fun atan2Deg(y: Double, x: Double): Double = rtd(atan2(y, x))
}
