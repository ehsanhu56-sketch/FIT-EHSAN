package com.ehsan.fitehsan

import android.app.Application
import com.ehsan.fitehsan.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FitEhsanApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Load the offline exercise library as early as possible.
        appScope.launch { container.repository.ensureSeeded() }
    }
}
