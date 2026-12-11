package com.ehsan.fitehsan.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ehsan.fitehsan.domain.model.Equipment
import com.ehsan.fitehsan.domain.model.FitnessLevel
import com.ehsan.fitehsan.domain.model.Gender
import com.ehsan.fitehsan.domain.model.Goal
import com.ehsan.fitehsan.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.profileDataStore by preferencesDataStore(name = "fit_ehsan_profile")

private inline fun <reified T : Enum<T>> enumOr(name: String?, default: T): T =
    name?.let { n -> runCatching { enumValueOf<T>(n) }.getOrNull() } ?: default

class ProfileStore(private val context: Context) {

    private object Keys {
        val NAME = stringPreferencesKey("name")
        val AGE = intPreferencesKey("age")
        val GENDER = stringPreferencesKey("gender")
        val HEIGHT = intPreferencesKey("height_cm")
        val WEIGHT = floatPreferencesKey("weight_kg")
        val GOAL = stringPreferencesKey("goal")
        val LEVEL = stringPreferencesKey("level")
        val EQUIPMENT = stringPreferencesKey("equipment")
        val DAYS = intPreferencesKey("days_per_week")
        val DONE = booleanPreferencesKey("onboarding_done")
    }

    /** Emits null until a profile has been saved at least once. */
    val profile: Flow<UserProfile?> = context.profileDataStore.data.map { prefs ->
        toProfile(prefs)
    }

    private fun toProfile(prefs: Preferences): UserProfile? {
        val name = prefs[Keys.NAME] ?: return null
        return UserProfile(
            name = name,
            age = prefs[Keys.AGE] ?: 25,
            gender = enumOr(prefs[Keys.GENDER], Gender.MALE),
            heightCm = prefs[Keys.HEIGHT] ?: 175,
            weightKg = prefs[Keys.WEIGHT] ?: 70f,
            goal = enumOr(prefs[Keys.GOAL], Goal.STAY_FIT),
            level = enumOr(prefs[Keys.LEVEL], FitnessLevel.BEGINNER),
            equipment = enumOr(prefs[Keys.EQUIPMENT], Equipment.NONE),
            daysPerWeek = prefs[Keys.DAYS] ?: 3,
            onboardingDone = prefs[Keys.DONE] ?: false
        )
    }

    suspend fun save(profile: UserProfile) {
        context.profileDataStore.edit { prefs ->
            prefs[Keys.NAME] = profile.name
            prefs[Keys.AGE] = profile.age
            prefs[Keys.GENDER] = profile.gender.name
            prefs[Keys.HEIGHT] = profile.heightCm
            prefs[Keys.WEIGHT] = profile.weightKg
            prefs[Keys.GOAL] = profile.goal.name
            prefs[Keys.LEVEL] = profile.level.name
            prefs[Keys.EQUIPMENT] = profile.equipment.name
            prefs[Keys.DAYS] = profile.daysPerWeek
            prefs[Keys.DONE] = profile.onboardingDone
        }
    }

    suspend fun clear() {
        context.profileDataStore.edit { it.clear() }
    }
}
