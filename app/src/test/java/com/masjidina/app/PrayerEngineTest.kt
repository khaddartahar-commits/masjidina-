package com.masjidina.app

import com.masjidina.app.data.BoardPhase
import com.masjidina.app.data.CalculationMethodOption
import com.masjidina.app.data.CitiesCatalog
import com.masjidina.app.data.MasjidinaSettings
import com.masjidina.app.data.PrayerKey
import com.masjidina.app.domain.PrayerEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate

class PrayerEngineTest {

    @Test
    fun calculatesAcrossCenturyOffline() {
        val settings = MasjidinaSettings(
            latitude = 36.1911,
            longitude = 5.4137,
            zoneId = "Africa/Algiers",
            method = CalculationMethodOption.ALGERIA
        )
        listOf(2026, 2027, 2050, 2100, 2127).forEach { year ->
            val (entries, sunrise) = PrayerEngine.calculateDayEntries(settings, LocalDate.of(year, 6, 15))
            assertEquals(6, entries.size)
            assertTrue(sunrise.isNotBlank())
            val fajr = entries.first { it.key == PrayerKey.FAJR }
            val dhuhr = entries.first { it.key == PrayerKey.DHUHR }
            val asr = entries.first { it.key == PrayerKey.ASR }
            val maghrib = entries.first { it.key == PrayerKey.MAGHRIB }
            val isha = entries.first { it.key == PrayerKey.ISHA }
            assertTrue(fajr.adhanInstant.isBefore(dhuhr.adhanInstant))
            assertTrue(dhuhr.adhanInstant.isBefore(asr.adhanInstant))
            assertTrue(asr.adhanInstant.isBefore(maghrib.adhanInstant))
            assertTrue(maghrib.adhanInstant.isBefore(isha.adhanInstant))
        }
    }

    @Test
    fun appliesOffsetsAndIqamahDelays() {
        val baseSettings = MasjidinaSettings(
            offsets = PrayerKey.adjustable.associate { it.id to 0 },
            iqamahDelays = mapOf("Fajr" to 20, "Dhuhr" to 15, "Asr" to 15, "Maghrib" to 5, "Isha" to 15)
        )
        val shiftedSettings = baseSettings.copy(
            offsets = baseSettings.offsets.toMutableMap().apply { put("Maghrib", 4) }
        )
        val date = LocalDate.of(2026, 12, 26)
        val baseMaghrib = PrayerEngine.calculateDayEntries(baseSettings, date).first.first { it.key == PrayerKey.MAGHRIB }
        val shiftedMaghrib = PrayerEngine.calculateDayEntries(shiftedSettings, date).first.first { it.key == PrayerKey.MAGHRIB }

        assertEquals(4L, Duration.between(baseMaghrib.adhanInstant, shiftedMaghrib.adhanInstant).toMinutes())
        assertEquals(5L, Duration.between(shiftedMaghrib.adhanInstant, shiftedMaghrib.iqamahInstant).toMinutes())
    }

    @Test
    fun entersPreAdhanFocusExactlyOneMinuteBeforeAdhan() {
        val settings = MasjidinaSettings(useSystemYear = true)
        val date = LocalDate.of(2026, 12, 26)
        val maghrib = PrayerEngine.calculateDayEntries(settings, date).first.first { it.key == PrayerKey.MAGHRIB }

        val sixtyOneBefore = maghrib.adhanInstant.minusSeconds(61)
        val normalState = PrayerEngine.buildBoardState(settings, sixtyOneBefore)
        assertEquals(BoardPhase.NORMAL, normalState.phase)
        assertEquals(PrayerKey.MAGHRIB, normalState.focusedKey)

        val fortyFiveBefore = maghrib.adhanInstant.minusSeconds(45)
        val focusState = PrayerEngine.buildBoardState(settings, fortyFiveBefore)
        assertEquals(BoardPhase.PRE_ADHAN_FOCUS, focusState.phase)
        assertEquals(PrayerKey.MAGHRIB, focusState.focusedKey)
        assertEquals(45L, focusState.countdownSeconds)
        assertEquals("00:45", focusState.countdownFormatted)
    }

    @Test
    fun transitionsFromAdhanNowToIqamahCountdown() {
        val settings = MasjidinaSettings(useSystemYear = true)
        val date = LocalDate.of(2026, 12, 26)
        val isha = PrayerEngine.calculateDayEntries(settings, date).first.first { it.key == PrayerKey.ISHA }

        val atAdhan = PrayerEngine.buildBoardState(settings, isha.adhanInstant.plusSeconds(10))
        assertEquals(BoardPhase.ADHAN_NOW, atAdhan.phase)
        assertEquals(PrayerKey.ISHA, atAdhan.focusedKey)

        val duringIqamah = PrayerEngine.buildBoardState(settings, isha.adhanInstant.plusSeconds(120))
        assertEquals(BoardPhase.IQAMAH_COUNTDOWN, duringIqamah.phase)
        assertEquals(PrayerKey.ISHA, duringIqamah.focusedKey)
    }

    @Test
    fun focusesJumuahOnFriday() {
        val settings = MasjidinaSettings(useSystemYear = true, jumuahHour = 12, jumuahMinute = 45)
        val friday = LocalDate.of(2026, 12, 25) // Friday
        val jumuah = PrayerEngine.calculateDayEntries(settings, friday).first.first { it.key == PrayerKey.JUMUAH }

        val focusState = PrayerEngine.buildBoardState(settings, jumuah.adhanInstant.minusSeconds(30))
        assertTrue(focusState.isFriday)
        assertEquals(BoardPhase.PRE_ADHAN_FOCUS, focusState.phase)
        assertEquals(PrayerKey.JUMUAH, focusState.focusedKey)
    }

    @Test
    fun offlineHijriAndCitiesCatalogWork() {
        val hijri = PrayerEngine.formatHijriArabic(LocalDate.of(2026, 12, 26), 0)
        assertTrue(hijri.contains("هـ"))
        assertTrue(CitiesCatalog.all.size >= 70)
        assertTrue(CitiesCatalog.search("سطيف").isNotEmpty())
    }
}
