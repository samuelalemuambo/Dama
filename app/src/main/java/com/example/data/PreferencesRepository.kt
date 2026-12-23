package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.RuleVariant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.damaDataStore: DataStore<Preferences> by preferencesDataStore(name = "dama_club_prefs")

data class ClubPreferences(
    val selectedVariant: RuleVariant = RuleVariant.ETHIOPIAN,
    val showSquareNumbers: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val masteredOpenings: Set<String> = emptySet(),
    val solvedTraps: Set<String> = emptySet()
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_VARIANT = stringPreferencesKey("selected_variant")
        val SHOW_NUMBERS = booleanPreferencesKey("show_square_numbers")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val MASTERED_OPENINGS = stringSetPreferencesKey("mastered_openings")
        val SOLVED_TRAPS = stringSetPreferencesKey("solved_traps")
    }

    val preferences: Flow<ClubPreferences> = context.damaDataStore.data.map { prefs ->
        ClubPreferences(
            selectedVariant = RuleVariant.fromId(prefs[Keys.SELECTED_VARIANT]),
            showSquareNumbers = prefs[Keys.SHOW_NUMBERS] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            masteredOpenings = prefs[Keys.MASTERED_OPENINGS] ?: emptySet(),
            solvedTraps = prefs[Keys.SOLVED_TRAPS] ?: emptySet()
        )
    }

    suspend fun setSelectedVariant(variant: RuleVariant) {
        context.damaDataStore.edit { it[Keys.SELECTED_VARIANT] = variant.id }
    }

    suspend fun setShowSquareNumbers(show: Boolean) {
        context.damaDataStore.edit { it[Keys.SHOW_NUMBERS] = show }
    }

    suspend fun toggleMasteredOpening(id: String) {
        context.damaDataStore.edit { prefs ->
            val current = prefs[Keys.MASTERED_OPENINGS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(id)) current.remove(id)
            prefs[Keys.MASTERED_OPENINGS] = current
        }
    }

    suspend fun markTrapSolved(id: String) {
        context.damaDataStore.edit { prefs ->
            val current = prefs[Keys.SOLVED_TRAPS]?.toMutableSet() ?: mutableSetOf()
            current.add(id)
            prefs[Keys.SOLVED_TRAPS] = current
        }
    }
}
