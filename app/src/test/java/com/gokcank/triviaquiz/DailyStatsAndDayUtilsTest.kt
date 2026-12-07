package com.gokcank.triviaquiz

import com.gokcank.triviaquiz.data.CategoryStat
import com.gokcank.triviaquiz.data.DailyState
import com.gokcank.triviaquiz.data.GameStats
import com.gokcank.triviaquiz.data.MissionType
import com.gokcank.triviaquiz.data.missionText
import com.gokcank.triviaquiz.util.epochDayFromMillis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyStatsAndDayUtilsTest {

    @Test
    fun epochDayFromMillis_handlesTimezoneRollover() {
        val oneDayMs = 86_400_000L
        val utc2059 = 100 * oneDayMs + (20 * 3_600_000L) + (59 * 60_000L)
        val utc2100 = 100 * oneDayMs + (21 * 3_600_000L)
        val trOffsetMs = 3 * 3_600_000

        assertEquals(100L, epochDayFromMillis(utc2059, trOffsetMs))
        assertEquals(101L, epochDayFromMillis(utc2100, trOffsetMs))
        assertEquals(100L, epochDayFromMillis(utc2100, 0))
    }

    @Test
    fun missionText_formatsAllMissionTypes() {
        MissionType.entries.forEach { type ->
            val state = DailyState(
                epochDay = 20_000L,
                missionType = type.name,
                missionParam = "Bilim & Doğa",
                target = type.target
            )
            val text = state.missionText
            assertTrue("Expected non-empty text for $type", text.isNotBlank())
            if (type == MissionType.CATEGORY_CORRECT) {
                assertTrue(text.contains("Bilim & Doğa"))
            }
        }
        assertEquals("", DailyState(missionType = "UNKNOWN").missionText)
    }

    @Test
    fun statsAndCategoryAccuracy_handleZeroAndNonZeroTotals() {
        val empty = GameStats()
        assertEquals(0, empty.accuracyPercent)
        assertEquals(0, CategoryStat().percent)

        val populated = GameStats(questionsAnswered = 40, correctAnswers = 30)
        assertEquals(75, populated.accuracyPercent)
        assertEquals(80, CategoryStat(correct = 8, total = 10).percent)
    }
}
