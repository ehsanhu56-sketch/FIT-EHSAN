package com.ehsan.fitehsan.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val difficulty: String,
    val type: String,
    val description: String,
    /** Steps joined by a newline character. */
    val steps: String,
    val tips: String,
    val caloriesPerMinute: Float
)

@Entity(tableName = "plans")
data class PlanEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val goal: String,
    val level: String,
    val daysPerWeek: Int,
    val createdAt: Long
)

@Entity(tableName = "plan_days")
data class PlanDayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Int,
    val dayNumber: Int,
    val title: String,
    val focus: String,
    /** Encoded as "id:sets:target:timed(0/1):rest" entries separated by commas. */
    val exercises: String
)

data class PlanWithDays(
    @Embedded val plan: PlanEntity,
    @Relation(parentColumn = "id", entityColumn = "planId")
    val days: List<PlanDayEntity>
)

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val startedAt: Long,
    val durationSeconds: Int,
    val caloriesBurned: Int,
    val exercisesCompleted: Int,
    val totalExercises: Int
)

@Entity(tableName = "weights")
data class WeightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val weightKg: Float
)
