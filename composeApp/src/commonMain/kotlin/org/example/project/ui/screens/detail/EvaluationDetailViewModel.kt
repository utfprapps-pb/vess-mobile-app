package org.example.project.ui.screens.detail

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.project.data.EvaluationRepository
import org.example.project.data.model.Avaliacao

sealed interface DetailScreenState {
    object Loading : DetailScreenState
    data class Success(val avaliacao: Avaliacao) : DetailScreenState
    data class Error(val message: String) : DetailScreenState
}

class EvaluationDetailViewModel(
    private val avaliacaoId: Long,
    private val evaluationRepository: EvaluationRepository
) : ScreenModel {

    private val _state = MutableStateFlow<DetailScreenState>(DetailScreenState.Loading)
    val state: StateFlow<DetailScreenState> = _state.asStateFlow()

    init {
        loadEvaluationDetails()
    }

    private fun loadEvaluationDetails() {
        screenModelScope.launch {
            _state.value = DetailScreenState.Loading
            val result = evaluationRepository.getEvaluationWithDetails(avaliacaoId)
            _state.value = if (result != null) {
                DetailScreenState.Success(result)
            } else {
                DetailScreenState.Error("Falha ao carregar detalhes da avaliação.")
            }
        }
    }
}