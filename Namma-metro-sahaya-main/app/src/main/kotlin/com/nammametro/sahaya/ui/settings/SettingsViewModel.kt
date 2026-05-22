package com.nammametro.sahaya.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammametro.sahaya.core.util.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val language: AppLanguage = AppLanguage.KANNADA,
    val fontSize: FontSize = FontSize.LARGE
)

@HiltViewModel
class SettingsViewModel @Inject constructor(private val settings: SettingsDataStore) : ViewModel() {
    val state: StateFlow<SettingsUiState> = combine(settings.language, settings.fontSize) { lang, size ->
        SettingsUiState(lang, size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { settings.setLanguage(lang) }
    fun setFontSize(size: FontSize) = viewModelScope.launch { settings.setFontSize(size) }
}
