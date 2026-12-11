package com.ehsan.fitehsan.domain.repository

import com.ehsan.fitehsan.domain.model.Exercise
import com.ehsan.fitehsan.domain.model.UserProfile
import com.ehsan.fitehsan.domain.model.WeightEntry
import com.ehsan.fitehsan.domain.model.WorkoutPlan
import com.ehsan.fitehsan.domain.model.WorkoutSession
import kotlinx.coroutines.flow.Flow

interface FitRepository {

    val profile: Flow<UserProfile?>
    val exercises: Flow<List<Exercise>>
    val activePlan: Flow<WorkoutPlan?>
    val sessions: Flow<List<WorkoutSession>>
    val weightEntries: Flow<List<WeightEntry>>

    /** Fills the offline exercise library on first launch. Safe to call repeatedly. */
    suspend fun ensureSeeded()

    suspend fun saveProfile(profile: UserProfile)

    suspend fun getExercise(id: Int): Exercise?

    suspend fun getAllExercises(): List<Exercise>

    suspend fun savePlan(plan: WorkoutPlan)

    suspend fun saveSession(session: WorkoutSession)

    suspend fun addWeight(entry: WeightEntry)

    /** Wipes profile, plan, sessions and weight history. Keeps the exercise library. */
    suspend fun clearUserData()
}
