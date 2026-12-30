package com.hifzhuna.app.core.common

import kotlin.math.roundToInt

object HafalanScoreCalculator {

    const val MIN_CRITERION_SCORE = 1
    const val MAX_CRITERION_SCORE = 3
    const val CRITERIA_COUNT = 4

    /**
    - Menghitung skor linear rentang 0..100 dari 4 kriteria (masing-masing 1..3):
    - ((totalPoin - 4) / 8.0) * 100 dibulatkan.
     */
    fun calculate(
        fluencyScore: Int,
        accuracyScore: Int,
        maddScore: Int,
        tajwidScore: Int
    ): Int {
        val f = fluencyScore.coerceIn(MIN_CRITERION_SCORE, MAX_CRITERION_SCORE)
        val a = accuracyScore.coerceIn(MIN_CRITERION_SCORE, MAX_CRITERION_SCORE)
        val m = maddScore.coerceIn(MIN_CRITERION_SCORE, MAX_CRITERION_SCORE)
        val t = tajwidScore.coerceIn(MIN_CRITERION_SCORE, MAX_CRITERION_SCORE)

        val totalPoin = f + a + m + t
        return (((totalPoin - 4) / 8.0) * 100.0).roundToInt().coerceIn(0, 100)
    }
}