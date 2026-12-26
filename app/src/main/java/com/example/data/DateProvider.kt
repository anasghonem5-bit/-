package com.example.data

import android.os.Build
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.util.Calendar
import kotlin.math.floor

data class ArabicDateInfo(
    val dayOfWeekAr: String,
    val hijriFormatted: String,
    val gregorianFormatted: String,
    val isoDayKey: String
)

object DateProvider {
    private val weekDaysAr = mapOf(
        Calendar.SATURDAY to "السبت",
        Calendar.SUNDAY to "الأحد",
        Calendar.MONDAY to "الإثنين",
        Calendar.TUESDAY to "الثلاثاء",
        Calendar.WEDNESDAY to "الأربعاء",
        Calendar.THURSDAY to "الخميس",
        Calendar.FRIDAY to "الجمعة"
    )

    private val gregorianMonthsAr = arrayOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val hijriMonthsAr = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun currentArabicDate(calendar: Calendar = Calendar.getInstance()): ArabicDateInfo {
        val gYear = calendar.get(Calendar.YEAR)
        val gMonth = calendar.get(Calendar.MONTH) + 1
        val gDay = calendar.get(Calendar.DAY_OF_MONTH)
        val dayOfWeek = weekDaysAr[calendar.get(Calendar.DAY_OF_WEEK)] ?: ""

        val gregorianText = "$gDay ${gregorianMonthsAr[(gMonth - 1).coerceIn(0, 11)]} $gYear م"
        val (hYear, hMonth, hDay) = computeHijriDate(gYear, gMonth, gDay)
        val hijriText = "$hDay ${hijriMonthsAr[(hMonth - 1).coerceIn(0, 11)]} $hYear هـ"
        val isoKey = "%04d-%02d-%02d".format(gYear, gMonth, gDay)

        return ArabicDateInfo(
            dayOfWeekAr = dayOfWeek,
            hijriFormatted = hijriText,
            gregorianFormatted = gregorianText,
            isoDayKey = isoKey
        )
    }

    private fun computeHijriDate(year: Int, month: Int, day: Int): Triple<Int, Int, Int> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return try {
                val hijrah = HijrahDate.from(LocalDate.of(year, month, day))
                Triple(
                    hijrah.get(ChronoField.YEAR_OF_ERA),
                    hijrah.get(ChronoField.MONTH_OF_YEAR),
                    hijrah.get(ChronoField.DAY_OF_MONTH)
                )
            } catch (_: Exception) {
                kuwaitiHijriFallback(year, month, day)
            }
        }
        return kuwaitiHijriFallback(year, month, day)
    }

    /**
     * Standard tabular Islamic (Kuwaiti) calendar fallback for API 24-25.
     */
    private fun kuwaitiHijriFallback(year: Int, month: Int, day: Int): Triple<Int, Int, Int> {
        var m = month
        var y = year
        if (m < 3) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        var b = 2 - a + floor(a / 4.0)
        if (y < 1583) b = 0.0
        if (y == 1582) {
            if (m > 10) b = -10.0
            if (m == 10 && day > 4) b = -10.0
        }
        val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524
        val iYear = 10631.0 / 30.0
        val epochAstro = 1948084.0
        val shift1 = 8.01 / 60.0
        var z = jd - epochAstro
        val cyc = floor(z / 10631.0)
        z -= 10631.0 * cyc
        val j = floor((z - shift1) / iYear)
        val iy = (30 * cyc + j).toInt()
        z -= floor(j * iYear + shift1)
        var im = floor((z + 28.5001) / 29.5).toInt()
        if (im == 13) im = 12
        val id = (z - floor(29.5001 * im - 29)).toInt().coerceAtLeast(1)
        return Triple(iy, im.coerceIn(1, 12), id.coerceIn(1, 30))
    }
}
