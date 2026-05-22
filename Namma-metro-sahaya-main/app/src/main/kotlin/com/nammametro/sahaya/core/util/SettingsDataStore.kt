package com.nammametro.sahaya.core.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class AppLanguage { ENGLISH, KANNADA }
enum class FontSize { NORMAL, LARGE, EXTRA_LARGE }

@Singleton
class SettingsDataStore @Inject constructor(@ApplicationContext private val context: Context) {
    private val LANGUAGE_KEY = stringPreferencesKey("language")
    private val FONT_SIZE_KEY = stringPreferencesKey("font_size")

    val language: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        AppLanguage.valueOf(prefs[LANGUAGE_KEY] ?: AppLanguage.KANNADA.name)
    }

    val fontSize: Flow<FontSize> = context.dataStore.data.map { prefs ->
        FontSize.valueOf(prefs[FONT_SIZE_KEY] ?: FontSize.LARGE.name)
    }

    suspend fun setLanguage(lang: AppLanguage) {
        context.dataStore.edit { it[LANGUAGE_KEY] = lang.name }
    }

    suspend fun setFontSize(size: FontSize) {
        context.dataStore.edit { it[FONT_SIZE_KEY] = size.name }
    }
}
