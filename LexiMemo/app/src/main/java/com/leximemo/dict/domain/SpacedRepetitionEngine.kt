package com.leximemo.dict.domain

import com.leximemo.dict.model.ReviewRating
import com.leximemo.dict.model.StudyCard
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToLong

/**
 * Thuật toán lặp lại ngắt quãng lấy cảm hứng từ FSRS (Free Spaced Repetition Scheduler).
 * Theo dõi độ ổn định trí nhớ (stability) và độ khó (difficulty) riêng cho từng từ.
 */
object SpacedRepetitionEngine {

    private const val MILLIS_PER_MINUTE = 60_000L
    private const val MILLIS_PER_DAY = 86_400_000L

    fun schedule(card: StudyCard, rating: ReviewRating, nowMillis: Long = System.currentTimeMillis()): StudyCard {
        val prevStability = max(0.5, card.stability)
        val prevDifficulty = card.difficulty.coerceIn(1.0, 10.0)

        val newDifficulty: Double
        val newStability: Double
        val nextIntervalDays: Double
        val newReps: Int
        val newLapses: Int
        val isCorrect = rating != ReviewRating.AGAIN

        when (rating) {
            ReviewRating.AGAIN -> {
                newDifficulty = min(10.0, prevDifficulty + 0.85)
                newStability = max(0.4, prevStability * 0.35)
                nextIntervalDays = 10.0 / (24.0 * 60.0) // 10 phút
                newReps = 0
                newLapses = card.lapses + 1
            }
            ReviewRating.HARD -> {
                newDifficulty = min(10.0, prevDifficulty + 0.30)
                newStability = if (card.repetitions == 0) 0.8 else max(1.0, prevStability * 1.25)
                nextIntervalDays = max(0.5, newStability)
                newReps = card.repetitions + 1
                newLapses = card.lapses
            }
            ReviewRating.GOOD -> {
                newDifficulty = (prevDifficulty - 0.15).coerceIn(1.0, 10.0)
                val difficultyFactor = (11.0 - newDifficulty) / 5.0
                newStability = when (card.repetitions) {
                    0 -> 1.0
                    1 -> 3.0
                    else -> prevStability * (1.6 + 0.45 * difficultyFactor).coerceIn(1.5, 2.8)
                }
                nextIntervalDays = max(1.0, newStability)
                newReps = card.repetitions + 1
                newLapses = card.lapses
            }
            ReviewRating.EASY -> {
                newDifficulty = max(1.0, prevDifficulty - 0.45)
                val bonus = 1.35.pow(1.0 + (10.0 - newDifficulty) / 10.0)
                newStability = when (card.repetitions) {
                    0 -> 4.0
                    1 -> 7.0
                    else -> prevStability * bonus.coerceIn(2.2, 3.6)
                }
                nextIntervalDays = max(4.0, newStability)
                newReps = card.repetitions + 1
                newLapses = card.lapses
            }
        }

        val deltaMillis = if (rating == ReviewRating.AGAIN) {
            10L * MILLIS_PER_MINUTE
        } else {
            (nextIntervalDays * MILLIS_PER_DAY).roundToLong()
        }

        return card.copy(
            stability = newStability,
            difficulty = newDifficulty,
            intervalDays = nextIntervalDays,
            repetitions = newReps,
            lapses = newLapses,
            nextReviewAt = nowMillis + deltaMillis,
            lastReviewedAt = nowMillis,
            totalReviews = card.totalReviews + 1,
            correctReviews = card.correctReviews + if (isCorrect) 1 else 0
        )
    }

    fun previewIntervalLabel(card: StudyCard, rating: ReviewRating): String {
        val next = schedule(card, rating, 0L)
        if (rating == ReviewRating.AGAIN) return "10 phút"
        val days = next.intervalDays
        return when {
            days < 1.0 -> "${max(1, (days * 24).toInt())} giờ"
            days < 30.0 -> "${days.roundToLong()} ngày"
            days < 365.0 -> "${max(1, (days / 30.0).roundToLong())} tháng"
            else -> "${max(1, (days / 365.0).roundToLong())} năm"
        }
    }
}
