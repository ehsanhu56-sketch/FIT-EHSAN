package com.ehsan.fitehsan.data.repository

import com.ehsan.fitehsan.data.datastore.ProfileStore
import com.ehsan.fitehsan.data.local.FitDatabase
import com.ehsan.fitehsan.data.mapper.toDomain
import com.ehsan.fitehsan.data.mapper.toEntities
import com.ehsan.fitehsan.data.mapper.toEntity
import com.ehsan.fitehsan.data.seed.ExerciseSeed
import com.ehsan.fitehsan.domain.model.Exercise
import com.ehsan.fitehsan.domain.model.UserProfile
import com.ehsan.fitehsan.domain.model.WeightEntry
import com.ehsan.fitehsan.domain.model.WorkoutPlan
import com.ehsan.fitehsan.domain.model.WorkoutSession
import com.ehsan.fitehsan.domain.repository.FitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FitRepositoryImpl(
    private val db: FitDatabase,
    private val profileStore: ProfileStore
) : FitRepository {

    override val profile: Flow<UserProfile?> = profileStore.profile

    override val exercises: Flow<List<Exercise>> =
        db.exerciseDao().observeAll().map { list -> list.map { it.toDomain() } }

    override val activePlan: Flow<WorkoutPlan?> =
        db.planDao().observePlan().map { it?.toDomain() }

    override val sessions: Flow<List<WorkoutSession>> =
        db.sessionDao().observeAll().map { list -> list.map { it.toDomain() } }

    override val weightEntries: Flow<List<WeightEntry>> =
        db.weightDao().observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun ensureSeeded() {
        val dao = db.exerciseDao()
        if (dao.count() != ExerciseSeed.all.size) {
            dao.insertAll(ExerciseSeed.all.map { it.toEntity() })
        }
    }

    override suspend fun saveProfile(profile: UserProfile) {
        profileStore.save(profile)
    }

    override suspend fun getExercise(id: Int): Exercise? =
        db.exerciseDao().getById(id)?.toDomain()

    override suspend fun getAllExercises(): List<Exercise> =
        db.exerciseDao().getAll().map { it.toDomain() }

    override suspend fun savePlan(plan: WorkoutPlan) {
        val (planEntity, dayEntities) = plan.toEntities()
        db.planDao().replace(planEntity, dayEntities)
    }

    override suspend fun saveSession(session: WorkoutSession) {
        db.sessionDao().insert(session.toEntity())
    }

    override suspend fun addWeight(entry: WeightEntry) {
        db.weightDao().insert(entry.toEntity())
    }

    override suspend fun clearUserData() {
        profileStore.clear()
        db.planDao().clear()
        db.sessionDao().deleteAll()
        db.weightDao().deleteAll()
    }
}
