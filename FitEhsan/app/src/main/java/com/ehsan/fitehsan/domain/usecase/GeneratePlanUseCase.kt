package com.ehsan.fitehsan.domain.usecase

import com.ehsan.fitehsan.domain.model.Equipment
import com.ehsan.fitehsan.domain.model.Exercise
import com.ehsan.fitehsan.domain.model.ExerciseType
import com.ehsan.fitehsan.domain.model.FitnessLevel
import com.ehsan.fitehsan.domain.model.Goal
import com.ehsan.fitehsan.domain.model.MuscleGroup
import com.ehsan.fitehsan.domain.model.PlannedExercise
import com.ehsan.fitehsan.domain.model.UserProfile
import com.ehsan.fitehsan.domain.model.WorkoutDay
import com.ehsan.fitehsan.domain.model.WorkoutPlan

class GeneratePlanUseCase {

    private data class Slot(val group: MuscleGroup, val count: Int)

    private data class DayTemplate(
        val title: String,
        val focus: String,
        val slots: List<Slot>
    )

    operator fun invoke(
        profile: UserProfile,
        library: List<Exercise>,
        createdAt: Long = System.currentTimeMillis()
    ): WorkoutPlan {
        val days = profile.daysPerWeek.coerceIn(2, 6)
        val templates = templatesFor(days, profile.goal)
        val trainingWeekdays = trainingWeekdays(days)
        val pool = eligiblePool(profile, library)
        val usage = mutableMapOf<Int, Int>()

        val week = (0..6).map { weekdayIndex ->
            val templateIndex = trainingWeekdays.indexOf(weekdayIndex)
            if (templateIndex == -1) {
                WorkoutDay(
                    dayNumber = weekdayIndex + 1,
                    title = "Rest & Recover",
                    focus = "Walking, mobility, sleep",
                    exercises = emptyList()
                )
            } else {
                buildDay(weekdayIndex + 1, templates[templateIndex], profile, pool, usage)
            }
        }

        return WorkoutPlan(
            id = 1,
            name = "${profile.goal.label} · ${profile.level.label}",
            goal = profile.goal,
            level = profile.level,
            daysPerWeek = days,
            days = week,
            createdAt = createdAt
        )
    }

    // ---------- Schedule ----------

    private fun trainingWeekdays(days: Int): List<Int> = when (days) {
        2 -> listOf(0, 3)
        3 -> listOf(0, 2, 4)
        4 -> listOf(0, 1, 3, 4)
        5 -> listOf(0, 1, 2, 4, 5)
        else -> listOf(0, 1, 2, 3, 4, 5)
    }

    private fun slot(group: MuscleGroup, count: Int) = Slot(group, count)

    private fun template(title: String, focus: String, vararg slots: Slot) =
        DayTemplate(title, focus, slots.toList())

    private fun fullBody(title: String) = template(
        title, "Total body",
        slot(MuscleGroup.LEGS, 1),
        slot(MuscleGroup.CHEST, 1),
        slot(MuscleGroup.BACK, 1),
        slot(MuscleGroup.SHOULDERS, 1),
        slot(MuscleGroup.FULL_BODY, 1),
        slot(MuscleGroup.CORE, 1)
    )

    private fun push(title: String) = template(
        title, "Chest · Shoulders · Arms",
        slot(MuscleGroup.CHEST, 2),
        slot(MuscleGroup.SHOULDERS, 1),
        slot(MuscleGroup.ARMS, 1),
        slot(MuscleGroup.CORE, 1)
    )

    private fun pull(title: String) = template(
        title, "Back · Arms",
        slot(MuscleGroup.BACK, 3),
        slot(MuscleGroup.ARMS, 1),
        slot(MuscleGroup.CORE, 1)
    )

    private fun legs(title: String) = template(
        title, "Quads · Glutes · Hamstrings",
        slot(MuscleGroup.LEGS, 4),
        slot(MuscleGroup.CORE, 1)
    )

    private fun upper(title: String) = template(
        title, "Chest · Back · Shoulders · Arms",
        slot(MuscleGroup.CHEST, 1),
        slot(MuscleGroup.BACK, 1),
        slot(MuscleGroup.SHOULDERS, 1),
        slot(MuscleGroup.ARMS, 1)
    )

    private fun lower(title: String) = template(
        title, "Legs · Core",
        slot(MuscleGroup.LEGS, 3),
        slot(MuscleGroup.CORE, 1)
    )

    private fun coreCardio(title: String) = template(
        title, "Core · Conditioning",
        slot(MuscleGroup.CORE, 3),
        slot(MuscleGroup.CARDIO, 2)
    )

    private fun templatesFor(days: Int, goal: Goal): List<DayTemplate> {
        val base = when (days) {
            2 -> listOf(fullBody("Full Body A"), fullBody("Full Body B"))
            3 -> listOf(fullBody("Full Body A"), fullBody("Full Body B"), fullBody("Full Body C"))
            4 -> listOf(
                upper("Upper Body A"), lower("Lower Body A"),
                upper("Upper Body B"), lower("Lower Body B")
            )
            5 -> listOf(
                push("Push Day"), pull("Pull Day"), legs("Leg Day"),
                coreCardio("Core & Cardio"), fullBody("Full Body")
            )
            else -> listOf(
                push("Push A"), pull("Pull A"), legs("Legs A"),
                push("Push B"), pull("Pull B"), legs("Legs B")
            )
        }
        return if (goal == Goal.LOSE_FAT) {
            base.map { t ->
                if (t.slots.any { it.group == MuscleGroup.CARDIO }) t
                else t.copy(slots = t.slots + slot(MuscleGroup.CARDIO, 1))
            }
        } else base
    }

    // ---------- Exercise selection ----------

    private fun eligiblePool(profile: UserProfile, library: List<Exercise>): List<Exercise> {
        val allowed = when (profile.equipment) {
            Equipment.NONE -> setOf(Equipment.NONE)
            Equipment.DUMBBELLS -> setOf(Equipment.NONE, Equipment.DUMBBELLS)
            Equipment.GYM -> setOf(Equipment.NONE, Equipment.DUMBBELLS, Equipment.GYM)
        }
        return library.filter { it.equipment in allowed }
    }

    private fun pick(
        group: MuscleGroup,
        count: Int,
        pool: List<Exercise>,
        level: FitnessLevel,
        usage: Map<Int, Int>,
        alreadyChosen: Set<Int>
    ): List<Exercise> {
        val inGroup = pool.filter { it.muscleGroup == group && it.id !in alreadyChosen }
        val withinLevel = inGroup.filter { it.difficulty.ordinal <= level.ordinal }
        val candidates = if (withinLevel.size >= count) withinLevel else inGroup
        return candidates
            .sortedWith(
                compareBy<Exercise>(
                    { usage[it.id] ?: 0 },
                    { -it.difficulty.ordinal },
                    { it.id }
                )
            )
            .take(count)
    }

    private fun buildDay(
        dayNumber: Int,
        template: DayTemplate,
        profile: UserProfile,
        pool: List<Exercise>,
        usage: MutableMap<Int, Int>
    ): WorkoutDay {
        val planned = mutableListOf<PlannedExercise>()
        val chosen = mutableSetOf<Int>()
        for (slot in template.slots) {
            val picks = pick(slot.group, slot.count, pool, profile.level, usage, chosen)
            for (exercise in picks) {
                chosen += exercise.id
                usage[exercise.id] = (usage[exercise.id] ?: 0) + 1
                planned += prescribe(exercise, profile)
            }
        }
        return WorkoutDay(
            dayNumber = dayNumber,
            title = template.title,
            focus = template.focus,
            exercises = planned
        )
    }

    // ---------- Sets / reps / rest ----------

    private fun prescribe(exercise: Exercise, profile: UserProfile): PlannedExercise {
        val goal = profile.goal
        val level = profile.level

        var sets = 2 + level.ordinal
        if (goal == Goal.BUILD_MUSCLE) sets = sets.coerceAtLeast(3)
        sets = sets.coerceIn(2, 4)
        if (exercise.muscleGroup == MuscleGroup.CARDIO) sets = sets.coerceAtMost(3)

        val rest = when (goal) {
            Goal.BUILD_MUSCLE -> 75
            Goal.LOSE_FAT -> 40
            Goal.STAY_FIT -> 60
            Goal.ENDURANCE -> 30
        }

        val timed = exercise.type == ExerciseType.TIME
        val target = if (timed) {
            30 + 10 * level.ordinal + if (goal == Goal.ENDURANCE) 10 else 0
        } else {
            when (goal) {
                Goal.BUILD_MUSCLE -> 10
                Goal.LOSE_FAT -> 15
                Goal.STAY_FIT -> 12
                Goal.ENDURANCE -> 18
            }
        }

        return PlannedExercise(
            exerciseId = exercise.id,
            sets = sets,
            target = target,
            isTimed = timed,
            restSeconds = rest
        )
    }
}
