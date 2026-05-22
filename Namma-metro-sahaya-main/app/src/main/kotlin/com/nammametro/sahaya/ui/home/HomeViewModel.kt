package com.nammametro.sahaya.ui.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammametro.sahaya.R
import com.nammametro.sahaya.data.repository.MetroRepository
import com.nammametro.sahaya.domain.model.Station
import com.nammametro.sahaya.domain.usecase.AskAiUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class HomeUiState(
    val fromStation: Station? = null,
    val toStation: Station? = null,
    val fromQuery: String = "",
    val toQuery: String = "",
    val allStations: List<Station> = emptyList(),
    val fromSuggestions: List<Station> = emptyList(),
    val toSuggestions: List<Station> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val aiResponse: String? = null
)

@OptIn(FlowPreview::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: MetroRepository,
    private val askAiUseCase: AskAiUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()
    private val fromQueryFlow = MutableStateFlow("")
    private val toQueryFlow = MutableStateFlow("")

    init {
        viewModelScope.launch {
            // Collect stations once for suggestion source
            repository.getAllStationsFlow().collect { stations ->
                _state.update { it.copy(allStations = stations) }
            }
        }
        // Debounce from query suggestions
        viewModelScope.launch {
            fromQueryFlow
                .debounce(300)
                .collect { query ->
                    val suggestions = withContext(Dispatchers.Default) {
                        if (query.isBlank()) emptyList()
                        else _state.value.allStations.filter {
                            it.nameEnglish.startsWith(query, ignoreCase = true) || it.nameKannada.startsWith(query)
                        }.take(3)
                    }
                    _state.update { it.copy(fromSuggestions = suggestions) }
                }
        }
        // Debounce to query suggestions
        viewModelScope.launch {
            toQueryFlow
                .debounce(300)
                .collect { query ->
                    val suggestions = withContext(Dispatchers.Default) {
                        if (query.isBlank()) emptyList()
                        else _state.value.allStations.filter {
                            it.nameEnglish.startsWith(query, ignoreCase = true) || it.nameKannada.startsWith(query)
                        }.take(3)
                    }
                    _state.update { it.copy(toSuggestions = suggestions) }
                }
        }
    }

    fun setFromQuery(query: String) {
        _state.update { it.copy(fromQuery = query, fromStation = null) }
        fromQueryFlow.value = query
    }

    fun setToQuery(query: String) {
        _state.update { it.copy(toQuery = query, toStation = null) }
        toQueryFlow.value = query
    }

    // Selections remain unchanged
    fun selectFromStation(station: Station) =
        _state.update { it.copy(fromStation = station, fromQuery = station.nameEnglish, fromSuggestions = emptyList()) }

    fun selectToStation(station: Station) =
        _state.update { it.copy(toStation = station, toQuery = station.nameEnglish, toSuggestions = emptyList()) }

    fun clearError() = _state.update { it.copy(error = null) }

    fun clearAiResponse() = _state.update { it.copy(aiResponse = null) }

    fun validateAndRoute(): Boolean {
        val s = _state.value
        if (s.fromStation == null || s.toStation == null) {
            _state.update { it.copy(error = context.getString(R.string.select_both_stations)) }
            return false
        }
        if (s.fromStation.id == s.toStation.id) {
            _state.update { it.copy(error = context.getString(R.string.same_station_error)) }
            return false
        }
        return true
    }

    fun askAi(query: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, aiResponse = null) }
            askAiUseCase(query).fold(
                onSuccess = { aiResult ->
                    val fromStation = _state.value.allStations.find {
                        it.nameEnglish.equals(aiResult.fromStation, ignoreCase = true)
                    }
                    val toStation = _state.value.allStations.find {
                        it.nameEnglish.equals(aiResult.toStation, ignoreCase = true)
                    }
                    _state.update {
                        it.copy(
                            isLoading = false,
                            aiResponse = aiResult.responseText,
                            fromStation = fromStation ?: it.fromStation,
                            toStation = toStation ?: it.toStation,
                            fromQuery = fromStation?.nameEnglish ?: it.fromQuery,
                            toQuery = toStation?.nameEnglish ?: it.toQuery,
                            fromSuggestions = emptyList(),
                            toSuggestions = emptyList()
                        )
                    }
                },
                onFailure = { e ->
                    _state.update { it.copy(isLoading = false, aiResponse = "Error: ${e.localizedMessage ?: "Unknown error"}") }
                }
            )
        }
    }
}