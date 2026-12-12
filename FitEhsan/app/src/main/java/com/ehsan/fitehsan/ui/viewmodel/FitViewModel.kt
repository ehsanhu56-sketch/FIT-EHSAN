package com.ehsan.fitehsan.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ehsan.fitehsan.di.AppContainer
import com.ehsan.fitehsan.domain.model.Exercise
import com.ehsan.fitehsan.domain.model.UserProfile
import com.ehsan.fitehsan.domain.model.WeightEntry
import com.ehsan.fitehsan.domain.model.WorkoutPlan
import com.ehsan.fitehsan.domain.model.WorkoutSession
import com.ehsan.fitehsan.domain.repository.FitRepository
import com.ehsan.fitehsan.domain.usecase.GeneratePlanUseCase
import com.ehsan.fitehsan.domain.usecase.ProgressCalculator
import com.ehsan.fitehsan.domain.usecase.ProgressStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class StartupState { Loading, NeedsOnboarding, Ready }

class FitViewModel(
    private val repository: FitRepository,
    private val generatePlan: GeneratePlanUseCase
) : ViewModel() {

    /** Wrapper so "not loaded yet" (null) differs from "loaded, but no profile" (profile = null). */
    private data class ProfileSnapshot(val profile: UserProfile?)

    private val snapshot: StateFlow<ProfileSnapshot?> = repository.profile
        .map { ProfileSnapshot(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val startup: StateFlow<StartupState> = snapshot
        .map { s ->
            when {
                s == null -> StartupState.Loading
                s.profile?.onboardingDone == true -> StartupState.Ready
                else -> StartupState.NeedsOnboarding
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, StartupState.Loading)

    val profile: StateFlow<UserProfile?> = snapshot
        .map { it?.profile }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val plan: StateFlow<WorkoutPlan?> = repository.activePlan
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val exercises: StateFlow<List<Exercise>> = repository.exercises
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val sessions: StateFlow<List<WorkoutSession>> = repository.sessions
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val weights: StateFlow<List<WeightEntry>> = repository.weightEntries
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val stats: StateFlow<ProgressStats> = combine(sessions, weights) { s, w ->
        ProgressCalculator.compute(s, w)
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        ProgressCalculator.compute(emptyList(), emptyList())
    )

    // ---------- Actions ----------

    fun completeOnboarding(newProfile: UserProfile) {
        viewModelScope.launch {
            val finalProfile = newProfile.copy(onboardingDone = true)
            // Plan first, profile last: the profile is what flips the app to the home screen.
            rebuildPlan(finalProfile)
            repository.addWeight(
                WeightEntry(dateMillis = System.currentTimeMillis(), weightKg = finalProfile.weightKg)
            )
            repository.saveProfile(finalProfile)
        }
    }

    fun updateProfile(updated: UserProfile) {
        viewModelScope.launch {
            val old = profile.value
            val new = updated.copy(onboardingDone = true)

            val planChanged = old == null ||
                old.goal != new.goal ||
                old.level != new.level ||
                old.equipment != new.equipment ||
                old.daysPerWeek != new.daysPerWeek
            if (planChanged) rebuildPlan(new)

            if (old == null || old.weightKg != new.weightKg) {
                repository.addWeight(
                    WeightEntry(dateMillis = System.currentTimeMillis(), weightKg = new.weightKg)
                )
            }
            repository.saveProfile(new)
        }
    }

    fun addWeight(kg: Float) {
        viewModelScope.launch {
            repository.addWeight(
                WeightEntry(dateMillis = System.currentTimeMillis(), weightKg = kg)
            )
            profile.value?.let { repository.saveProfile(it.copy(weightKg = kg)) }
        }
    }

    fun saveSession(session: WorkoutSession) {
        viewModelScope.launch { repository.saveSession(session) }
    }

    fun resetAll() {
        viewModelScope.launch { repository.clearUserData() }
    }

    private suspend fun rebuildPlan(forProfile: UserProfile) {
        repository.ensureSeeded()
        val library = repository.getAllExercises()
        repository.savePlan(generatePlan(forProfile, library))
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { FitViewModel(container.repository, container.generatePlan) }
        }
    }
}
