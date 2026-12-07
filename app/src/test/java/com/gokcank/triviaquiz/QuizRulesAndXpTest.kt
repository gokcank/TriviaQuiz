package com.gokcank.triviaquiz

import com.gokcank.triviaquiz.data.XP_DAILY_MISSION_BONUS
import com.gokcank.triviaquiz.data.XP_PERFECT_GAME_BONUS
import com.gokcank.triviaquiz.data.XP_PER_CORRECT_ANSWER
import com.gokcank.triviaquiz.data.calculateLevel
import com.gokcank.triviaquiz.data.calculateTotalGameXp
import com.gokcank.triviaquiz.ui.quiz.QuizQuestion
import com.gokcank.triviaquiz.ui.quiz.QuizUiState
import com.gokcank.triviaquiz.ui.quiz.calculateJokerRights
import org.junit.Assert.assertEquals
import org.junit.Test

class QuizRulesAndXpTest {

    @Test
    fun jokerRights_matchQuestionCountAndDailyBonus() {
        assertEquals(1, calculateJokerRights(amount = 10, isTwoPlayer = false, dailyBonusActive = false))
        assertEquals(2, calculateJokerRights(amount = 10, isTwoPlayer = false, dailyBonusActive = true))
        assertEquals(2, calculateJokerRights(amount = 15, isTwoPlayer = false, dailyBonusActive = false))
        assertEquals(3, calculateJokerRights(amount = 20, isTwoPlayer = false, dailyBonusActive = true))
    }

    @Test
    fun jokerRights_disabledInTwoPlayerMode() {
        assertEquals(0, calculateJokerRights(amount = 10, isTwoPlayer = true, dailyBonusActive = false))
        assertEquals(0, calculateJokerRights(amount = 20, isTwoPlayer = true, dailyBonusActive = true))
    }

    @Test
    fun totalGameXp_appliesCorrectPerfectAndDailyBonuses() {
        assertEquals(
            7 * XP_PER_CORRECT_ANSWER,
            calculateTotalGameXp(correctCount = 7, scorePercent = 70, dailyCompletedNow = false)
        )
        assertEquals(
            10 * XP_PER_CORRECT_ANSWER + XP_PERFECT_GAME_BONUS,
            calculateTotalGameXp(correctCount = 10, scorePercent = 100, dailyCompletedNow = false)
        )
        assertEquals(
            10 * XP_PER_CORRECT_ANSWER + XP_PERFECT_GAME_BONUS + XP_DAILY_MISSION_BONUS,
            calculateTotalGameXp(correctCount = 10, scorePercent = 100, dailyCompletedNow = true)
        )
        assertEquals(0, calculateTotalGameXp(correctCount = -3, scorePercent = 0, dailyCompletedNow = false))
    }

    @Test
    fun calculateLevel_mapsThresholdsAndTitlesCorrectly() {
        val rookie = calculateLevel(0)
        assertEquals(1, rookie.level)
        assertEquals("Çaylak", rookie.title)
        assertEquals(0f, rookie.progress, 0.0001f)

        val level4 = calculateLevel(350)
        assertEquals(4, level4.level)
        assertEquals("Meraklı", level4.title)
        assertEquals(50, level4.currentLevelXp)
        assertEquals(0.5f, level4.progress, 0.0001f)

        assertEquals("Bilgi Avcısı", calculateLevel(700).title)
        assertEquals("Bilge", calculateLevel(1200).title)
        assertEquals("Büyük Üstat", calculateLevel(1800).title)
    }

    @Test
    fun twoPlayerState_alternatesPlayersAndSplitsTotals() {
        val dummyQuestion = QuizQuestion(
            question = "Soru?",
            shuffledAnswers = listOf("A", "B", "C", "D"),
            correctAnswer = "A",
            category = "Genel",
            difficulty = "easy"
        )
        val state = QuizUiState.Playing(
            questions = List(5) { dummyQuestion },
            currentIndex = 0,
            isTwoPlayer = true
        )
        assertEquals(1, state.currentPlayer)
        assertEquals(2, state.nextPlayer)
        assertEquals(3, state.player1Total)
        assertEquals(2, state.player2Total)

        val turn2 = state.copy(currentIndex = 1)
        assertEquals(2, turn2.currentPlayer)
        assertEquals(1, turn2.nextPlayer)
    }
}
