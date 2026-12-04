package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pricescout_prefs")

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val AUTO_CLEAR_CACHE = booleanPreferencesKey("auto_clear_cache")
        val HAS_SEEDED_DEFAULTS = booleanPreferencesKey("has_seeded_defaults")
    }

    val currencySymbol: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.CURRENCY_SYMBOL] ?: "₹"
    }

    val autoClearCache: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.AUTO_CLEAR_CACHE] ?: true
    }

    val hasSeededDefaults: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.HAS_SEEDED_DEFAULTS] ?: false
    }

    suspend fun setCurrencySymbol(symbol: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CURRENCY_SYMBOL] = symbol
        }
    }

    suspend fun setAutoClearCache(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_CLEAR_CACHE] = enabled
        }
    }

    suspend fun markDefaultsSeeded() {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_SEEDED_DEFAULTS] = true
        }
    }
}
