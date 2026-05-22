package com.nammametro.sahaya.ui.exit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammametro.sahaya.domain.model.ExitGate
import com.nammametro.sahaya.domain.usecase.GetExitsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExitUiState(
    val exits: List<ExitGate> = emptyList(),
    val filteredExits: List<ExitGate> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val stationId: String = ""
)

@HiltViewModel
class ExitFinderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getExitsUseCase: GetExitsUseCase
) : ViewModel() {
    private val stationId: String = checkNotNull(savedStateHandle["stationId"])

    private val _state = MutableStateFlow(ExitUiState(stationId = stationId))
    val state: StateFlow<ExitUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val exits = getExitsUseCase(stationId)
            _state.update { it.copy(exits = exits, filteredExits = exits, isLoading = false) }
        }
    }

    fun search(query: String) {
        _state.update { s ->
            val filtered = if (query.isBlank()) s.exits
            else s.exits.filter {
                it.landmarkKannada.contains(query) || it.landmarkEnglish.contains(query, ignoreCase = true)
            }
            s.copy(searchQuery = query, filteredExits = filtered)
        }
    }
}
