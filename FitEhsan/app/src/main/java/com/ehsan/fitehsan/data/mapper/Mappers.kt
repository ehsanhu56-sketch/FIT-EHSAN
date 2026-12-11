package com.ehsan.fitehsan.data.mapper

import com.ehsan.fitehsan.data.local.ExerciseEntity
import com.ehsan.fitehsan.data.local.PlanDayEntity
import com.ehsan.fitehsan.data.local.PlanEntity
import com.ehsan.fitehsan.data.local.PlanWithDays
import com.ehsan.fitehsan.data.local.SessionEntity
import com.ehsan.fitehsan.data.local.WeightEntity
import com.ehsan.fitehsan.domain.model.Equipment
import com.ehsan.fitehsan.domain.model.Exercise
import com.ehsan.fitehsan.domain.model.ExerciseType
import com.ehsan.fitehsan.domain.model.FitnessLevel
import com.ehsan.fitehsan.domain.model.Goal
import com.ehsan.fitehsan.domain.model.MuscleGroup
import com.ehsan.fitehsan.domain.model.PlannedExercise
import com.ehsan.fitehsan.domain.model.WeightEntry
import com.ehsan.fitehsan.domain.model.WorkoutDay
import com.ehsan.fitehsan.domain.model.WorkoutPlan
import com.ehsan.fitehsan.domain.model.WorkoutSession

private inline fun <reified T : Enum<T>> enumOr(name: String, default: T): T =
    runCatching { enumValueOf<T>(name) }.getOrDefault(default)

// ---------- Exercise ----------

fun Exercise.toEntity() = ExerciseEntity(
    id = id,
    name = name,
    muscleGroup = muscleGroup.name,
    equipment = equipment.name,
    difficulty = difficulty.name,
    type = type.name,
    description = description,
    steps = steps.joinToString("\n"),
    tips = tips,
    caloriesPerMinute = caloriesPerMinute
)

fun ExerciseEntity.toDomain() = Exercise(
    id = id,
    name = name,
    muscleGroup = enumOr(muscleGroup, MuscleGroup.FULL_BODY),
    equipment = enumOr(equipment, Equipment.NONE),
    difficulty = enumOr(difficulty, FitnessLevel.BEGINNER),
    type = enumOr(type, ExerciseType.REPS),
    description = description,
    steps = steps.split("\n").filter { it.isNotBlank() },
    tips = tips,
    caloriesPerMinute = caloriesPerMinute
)

// ---------- Plan ----------

private fun encodeExercises(list: List<PlannedExercise>): String =
    list.joinToString(",") {
        "${it.exerciseId}:${it.sets}:${it.target}:${if (it.isTimed) 1 else 0}:${it.restSeconds}"
    }

private fun decodeExercises(raw: String): List<PlannedExercise> =
    if (raw.isBlank()) emptyList()
    else raw.split(",").mapNotNull { part ->
        val f = part.split(":")
        if (f.size < 5) null
        else runCatching {
            PlannedExercise(
                exerciseId = f[0].toInt(),
                sets = f[1].toInt(),
                target = f[2].toInt(),
                isTimed = f[3] == "1",
                restSeconds = f[4].toInt()
            )
        }.getOrNull()
    }

fun WorkoutPlan.toEntities(): Pair<PlanEntity, List<PlanDayEntity>> {
    val plan = PlanEntity(
        id = id,
        name = name,
        goal = goal.name,
        level = level.name,
        daysPerWeek = daysPerWeek,
        createdAt = createdAt
    )
    val dayEntities = days.map {
        PlanDayEntity(
            planId = id,
            dayNumber = it.dayNumber,
            title = it.title,
            focus = it.focus,
            exercises = encodeExercises(it.exercises)
        )
    }
    return plan to dayEntities
}

fun PlanWithDays.toDomain() = WorkoutPlan(
    id = plan.id,
    name = plan.name,
    goal = enumOr(plan.goal, Goal.STAY_FIT),
    level = enumOr(plan.level, FitnessLevel.BEGINNER),
    daysPerWeek = plan.daysPerWeek,
    days = days.sortedBy { it.dayNumber }.map {
        WorkoutDay(
            dayNumber = it.dayNumber,
            title = it.title,
            focus = it.focus,
            exercises = decodeExercises(it.exercises)
        )
    },
    createdAt = plan.createdAt
)

// ---------- Session / Weight ----------

fun WorkoutSession.toEntity() = SessionEntity(
    id = id,
    title = title,
    startedAt = startedAt,
    durationSeconds = durationSeconds,
    caloriesBurned = caloriesBurned,
    exercisesCompleted = exercisesCompleted,
    totalExercises = totalExercises
)

fun SessionEntity.toDomain() = WorkoutSession(
    id = id,
    title = title,
    startedAt = startedAt,
    durationSeconds = durationSeconds,
    caloriesBurned = caloriesBurned,
    exercisesCompleted = exercisesCompleted,
    totalExercises = totalExercises
)

fun WeightEntry.toEntity() = WeightEntity(id = id, dateMillis = dateMillis, weightKg = weightKg)

fun WeightEntity.toDomain() = WeightEntry(id = id, dateMillis = dateMillis, weightKg = weightKg)
