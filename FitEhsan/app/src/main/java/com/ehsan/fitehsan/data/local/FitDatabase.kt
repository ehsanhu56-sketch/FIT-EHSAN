package com.ehsan.fitehsan.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ExerciseEntity::class,
        PlanEntity::class,
        PlanDayEntity::class,
        SessionEntity::class,
        WeightEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FitDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun planDao(): PlanDao
    abstract fun sessionDao(): SessionDao
    abstract fun weightDao(): WeightDao
}
