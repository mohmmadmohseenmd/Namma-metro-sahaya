package com.nammametro.sahaya.ui.fare

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammametro.sahaya.domain.model.PathResult
import com.nammametro.sahaya.domain.usecase.FindRouteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FareUiState(
    val pathResult: PathResult? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class FareSummaryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val findRouteUseCase: FindRouteUseCase
) : ViewModel() {
    private val fromId: String = checkNotNull(savedStateHandle["fromId"])
    private val toId: String = checkNotNull(savedStateHandle["toId"])

    private val _state = MutableStateFlow(FareUiState())
    val state: StateFlow<FareUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val result = findRouteUseCase(fromId, toId)
            result.fold(
                onSuccess = { _state.update { s -> s.copy(pathResult = it, isLoading = false) } },
                onFailure = { _state.update { s -> s.copy(error = it.message, isLoading = false) } }
            )
        }
    }
}
