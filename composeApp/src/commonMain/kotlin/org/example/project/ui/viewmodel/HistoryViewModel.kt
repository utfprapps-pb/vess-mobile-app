package org.example.project.ui.viewmodel

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.example.project.data.EvaluationRepository
import org.example.project.data.model.Avaliacao

enum class SyncState { IDLE, SYNCING, SUCCESS, ERROR }

class HistoryViewModel(
    private val evaluationRepository: EvaluationRepository
) : ScreenModel {

    private val _evaluations = MutableStateFlow<List<Avaliacao>>(emptyList())
    val evaluations: StateFlow<List<Avaliacao>> = _evaluations.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _syncState = MutableStateFlow(SyncState.IDLE)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    init {
        loadHistoryFromLocalDb()
    }

    private fun loadHistoryFromLocalDb() {
        screenModelScope.launch {
            _isLoading.value = true
            evaluationRepository.getAllEvaluations()
                .catch { exception ->
                    println("Erro ao carregar histórico do DB: ${exception.message}")
                    _isLoading.value = false
                }
                .collectLatest { avaliacoesDoBanco ->
                    _evaluations.value = avaliacoesDoBanco
                    _isLoading.value = false
                }
        }
    }

    fun syncData() {
        if (_syncState.value == SyncState.SYNCING) return

        screenModelScope.launch {
            _syncState.value = SyncState.SYNCING
            val success = evaluationRepository.syncAllDataToServer()
            _syncState.value = if (success) SyncState.SUCCESS else SyncState.ERROR
        }
    }

    fun resetSyncState() {
        _syncState.value = SyncState.IDLE
    }
}
