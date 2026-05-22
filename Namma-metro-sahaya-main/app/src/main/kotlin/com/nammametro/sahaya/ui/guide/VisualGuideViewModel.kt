package com.nammametro.sahaya.ui.guide

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammametro.sahaya.domain.model.JourneyStep
import com.nammametro.sahaya.domain.model.PathResult
import com.nammametro.sahaya.domain.usecase.FindRouteUseCase
import com.nammametro.sahaya.domain.usecase.GetVisualGuideUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GuideUiState(
    val steps: List<JourneyStep> = emptyList(),
    val currentStep: Int = 0,
    val pathResult: PathResult? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class VisualGuideViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val findRouteUseCase: FindRouteUseCase,
    private val getVisualGuideUseCase: GetVisualGuideUseCase
) : ViewModel() {
    private val fromId: String = checkNotNull(savedStateHandle["fromId"])
    private val toId: String = checkNotNull(savedStateHandle["toId"])

    private val _state = MutableStateFlow(GuideUiState())
    val state: StateFlow<GuideUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val result = findRouteUseCase(fromId, toId)
            result.fold(
                onSuccess = { path ->
                    val steps = getVisualGuideUseCase(path)
                    _state.update { it.copy(steps = steps, pathResult = path, isLoading = false) }
                },
                onFailure = { _state.update { s -> s.copy(error = it.message, isLoading = false) } }
            )
        }
    }

    fun nextStep() = _state.update { it.copy(currentStep = (it.currentStep + 1).coerceAtMost(it.steps.lastIndex)) }
    fun prevStep() = _state.update { it.copy(currentStep = (it.currentStep - 1).coerceAtLeast(0)) }
    fun goToStep(index: Int) = _state.update { it.copy(currentStep = index.coerceIn(0, it.steps.lastIndex)) }
}
