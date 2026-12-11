package com.ehsan.fitehsan.di

import android.content.Context
import androidx.room.Room
import com.ehsan.fitehsan.data.datastore.ProfileStore
import com.ehsan.fitehsan.data.local.FitDatabase
import com.ehsan.fitehsan.data.repository.FitRepositoryImpl
import com.ehsan.fitehsan.domain.repository.FitRepository
import com.ehsan.fitehsan.domain.usecase.GeneratePlanUseCase

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val database: FitDatabase by lazy {
        Room.databaseBuilder(appContext, FitDatabase::class.java, "fit_ehsan.db").build()
    }

    private val profileStore: ProfileStore by lazy { ProfileStore(appContext) }

    val repository: FitRepository by lazy { FitRepositoryImpl(database, profileStore) }

    val generatePlan: GeneratePlanUseCase by lazy { GeneratePlanUseCase() }
}
