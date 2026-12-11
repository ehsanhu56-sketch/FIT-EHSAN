package com.ehsan.fitehsan.domain.model

import kotlin.math.roundToInt

enum class Gender(val label: String) {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other")
}

enum class Goal(val label: String, val blurb: String) {
    LOSE_FAT("Lose Fat", "Higher reps, short rests, extra cardio"),
    BUILD_MUSCLE("Build Muscle", "Heavier sets, longer rests"),
    STAY_FIT("Stay Fit", "Balanced training for overall health"),
    ENDURANCE("Endurance", "High reps, minimal rest")
}

enum class FitnessLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class Equipment(val label: String) {
    NONE("Bodyweight"),
    DUMBBELLS("Dumbbells"),
    GYM("Full Gym")
}

enum class MuscleGroup(val label: String) {
    CHEST("Chest"),
    BACK("Back"),
    SHOULDERS("Shoulders"),
    ARMS("Arms"),
    LEGS("Legs"),
    CORE("Core"),
    FULL_BODY("Full Body"),
    CARDIO("Cardio")
}

enum class ExerciseType { REPS, TIME }

val WEEKDAY_NAMES = listOf(
    "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
)

data class UserProfile(
    val name: String = "",
    val age: Int = 25,
    val gender: Gender = Gender.MALE,
    val heightCm: Int = 175,
    val weightKg: Float = 70f,
    val goal: Goal = Goal.STAY_FIT,
    val level: FitnessLevel = FitnessLevel.BEGINNER,
    val equipment: Equipment = Equipment.NONE,
    val daysPerWeek: Int = 3,
    val onboardingDone: Boolean = false
)

data class Exercise(
    val id: Int,
    val name: String,
    val muscleGroup: MuscleGroup,
    val equipment: Equipment,
    val difficulty: FitnessLevel,
    val type: ExerciseType,
    val description: String,
    val steps: List<String>,
    val tips: String,
    val caloriesPerMinute: Float
)

/**
 * One exercise inside a workout day.
 * [target] is the number of reps, or seconds when [isTimed] is true.
 */
data class PlannedExercise(
    val exerciseId: Int,
    val sets: Int,
    val target: Int,
    val isTimed: Boolean,
    val restSeconds: Int
) {
    val estimatedSeconds: Int
        get() {
            val work = if (isTimed) target else target * 3
            return sets * work + (sets - 1).coerceAtLeast(0) * restSeconds
        }
}

/** [dayNumber] is 1 = Monday ... 7 = Sunday. An empty exercise list means a rest day. */
data class WorkoutDay(
    val dayNumber: Int,
    val title: String,
    val focus: String,
    val exercises: List<PlannedExercise>
) {
    val isRest: Boolean get() = exercises.isEmpty()

    val estimatedMinutes: Int
        get() = if (isRest) 0
        else (exercises.sumOf { it.estimatedSeconds } / 60.0).roundToInt().coerceAtLeast(1)

    val dayName: String get() = WEEKDAY_NAMES[(dayNumber - 1).coerceIn(0, 6)]
}

data class WorkoutPlan(
    val id: Int = 1,
    val name: String,
    val goal: Goal,
    val level: FitnessLevel,
    val daysPerWeek: Int,
    val days: List<WorkoutDay>,
    val createdAt: Long
) {
    val trainingDays: List<WorkoutDay> get() = days.filter { !it.isRest }
}

data class WorkoutSession(
    val id: Long = 0,
    val title: String,
    val startedAt: Long,
    val durationSeconds: Int,
    val caloriesBurned: Int,
    val exercisesCompleted: Int,
    val totalExercises: Int
)

data class WeightEntry(
    val id: Long = 0,
    val dateMillis: Long,
    val weightKg: Float
)
