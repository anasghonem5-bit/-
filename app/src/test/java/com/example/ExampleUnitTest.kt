package com.example

import com.example.data.DateProvider
import com.example.data.IslamicContentRepository
import com.example.data.PrayerTimesCalculator
import com.example.data.PrayerType
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun makkahPrayerTimes_areOrderedAndRealistic() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("GMT+3")).apply {
            set(2026, Calendar.DECEMBER, 26, 4, 0, 0)
        }
        val makkah = PrayerTimesCalculator.getCityById("makkah")
        val schedule = PrayerTimesCalculator.calculateSchedule(makkah, cal)

        assertEquals(6, schedule.prayers.size)
        val minutes = schedule.prayers.map { it.hour * 60 + it.minute }
        for (i in 0 until minutes.size - 1) {
            assertTrue("Expected ordered prayers: $minutes", minutes[i] < minutes[i + 1])
        }
        val fajr = schedule.prayers.first { it.type == PrayerType.FAJR }
        assertTrue("Expected Makkah Dec Fajr around 5 AM, got ${fajr.formattedTime}", fajr.hour in 5..6)
        assertEquals(PrayerType.FAJR, schedule.nextPrayer.type)
        assertTrue(schedule.remainingSeconds > 0L)
    }

    @Test
    fun arabicDateProvider_returnsNonEmptyHijriAndGregorian() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 26, 12, 0, 0)
        }
        val info = DateProvider.currentArabicDate(cal)
        assertTrue(info.hijriFormatted.contains("هـ"))
        assertTrue(info.gregorianFormatted.contains("2026"))
        assertFalse(info.dayOfWeekAr.isBlank())
    }

    @Test
    fun contentRepository_hasAuthenticData() {
        assertTrue(IslamicContentRepository.dailyDhikrs.size >= 5)
        assertTrue(IslamicContentRepository.morningAdhkar.isNotEmpty())
        assertTrue(IslamicContentRepository.eveningAdhkar.isNotEmpty())
        assertTrue(IslamicContentRepository.surahPreviews.isNotEmpty())
    }
}
