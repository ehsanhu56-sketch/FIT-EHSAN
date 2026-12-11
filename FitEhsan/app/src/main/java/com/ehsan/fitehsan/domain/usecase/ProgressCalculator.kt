package com.ehsan.fitehsan.domain.usecase

import com.ehsan.fitehsan.domain.model.WeightEntry
import com.ehsan.fitehsan.domain.model.WorkoutSession
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

data class DayActivity(
    val date: LocalDate,
    val minutes: Int,
    val workouts: Int
)

data class ProgressStats(
    val totalWorkouts: Int,
    val totalMinutes: Int,
    val totalCalories: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val workoutsThisWeek: Int,
    val last7Days: List<DayActivity>,
    val weightChangeKg: Float?
)

object ProgressCalculator {

    fun compute(
        sessions: List<WorkoutSession>,
        weights: List<WeightEntry>,
        zone: ZoneId = ZoneId.systemDefault(),
        today: LocalDate = LocalDate.now(zone)
    ): ProgressStats {
        val byDay = sessions.groupBy { dateOf(it.startedAt, zone) }
        val activeDates = byDay.keys
        val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

        val last7 = (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val list = byDay[date].orEmpty()
            DayActivity(
                date = date,
                minutes = list.sumOf { it.durationSeconds } / 60,
                workouts = list.size
            )
        }

        val sortedWeights = weights.sortedBy { it.dateMillis }
        val change = if (sortedWeights.size >= 2) {
            sortedWeights.last().weightKg - sortedWeights.first().weightKg
        } else null

        return ProgressStats(
            totalWorkouts = sessions.size,
            totalMinutes = sessions.sumOf { it.durationSeconds } / 60,
            totalCalories = sessions.sumOf { it.caloriesBurned },
            currentStreak = currentStreak(activeDates, today),
            longestStreak = longestStreak(activeDates.sorted()),
            workoutsThisWeek = byDay.filterKeys { !it.isBefore(weekStart) }.values.sumOf { it.size },
            last7Days = last7,
            weightChangeKg = change
        )
    }

    private fun dateOf(millis: Long, zone: ZoneId): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    /** A streak stays alive until a full day passes with no workout. */
    private fun currentStreak(days: Set<LocalDate>, today: LocalDate): Int {
        var cursor = if (today in days) today else today.minusDays(1)
        var count = 0
        while (cursor in days) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }

    private fun longestStreak(sortedDays: List<LocalDate>): Int {
        var best = 0
        var run = 0
        var previous: LocalDate? = null
        for (day in sortedDays) {
            run = if (previous != null && previous.plusDays(1) == day) run + 1 else 1
            if (run > best) best = run
            previous = day
        }
        return best
    }

    fun bmi(heightCm: Int, weightKg: Float): Float {
        if (heightCm <= 0) return 0f
        val meters = heightCm / 100f
        return weightKg / (meters * meters)
    }

    fun bmiCategory(bmi: Float): String = when {
        bmi <= 0f -> "—"
        bmi < 18.5f -> "Underweight"
        bmi < 25f -> "Healthy"
        bmi < 30f -> "Overweight"
        else -> "High"
    }

    /** [caloriesPerMinute] is defined for a 70 kg person and scaled by body weight. */
    fun caloriesFor(caloriesPerMinute: Float, seconds: Int, weightKg: Float): Float =
        caloriesPerMinute * (seconds / 60f) * (weightKg / 70f)

    fun weeklyGoalProgress(done: Int, target: Int): Float =
        if (target <= 0) 0f else (done.toFloat() / target).coerceIn(0f, 1f)
}
