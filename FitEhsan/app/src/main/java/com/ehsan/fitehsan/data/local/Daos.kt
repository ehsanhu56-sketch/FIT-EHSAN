package com.ehsan.fitehsan.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises ORDER BY name ASC")
    fun observeAll(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    suspend fun getAll(): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): ExerciseEntity?

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ExerciseEntity>)
}

@Dao
abstract class PlanDao {
    @Transaction
    @Query("SELECT * FROM plans WHERE id = 1 LIMIT 1")
    abstract fun observePlan(): Flow<PlanWithDays?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertPlan(plan: PlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertDays(days: List<PlanDayEntity>)

    @Query("DELETE FROM plan_days")
    abstract suspend fun deleteAllDays()

    @Query("DELETE FROM plans")
    abstract suspend fun deleteAllPlans()

    @Transaction
    open suspend fun replace(plan: PlanEntity, days: List<PlanDayEntity>) {
        deleteAllDays()
        deleteAllPlans()
        insertPlan(plan)
        insertDays(days)
    }

    @Transaction
    open suspend fun clear() {
        deleteAllDays()
        deleteAllPlans()
    }
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<SessionEntity>>

    @Insert
    suspend fun insert(session: SessionEntity)

    @Query("DELETE FROM sessions")
    suspend fun deleteAll()
}

@Dao
interface WeightDao {
    @Query("SELECT * FROM weights ORDER BY dateMillis ASC")
    fun observeAll(): Flow<List<WeightEntity>>

    @Insert
    suspend fun insert(entry: WeightEntity)

    @Query("DELETE FROM weights")
    suspend fun deleteAll()
}
