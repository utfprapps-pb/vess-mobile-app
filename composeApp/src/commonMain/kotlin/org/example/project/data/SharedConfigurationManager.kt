package org.example.project.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.example.project.data.model.Configuracao
import org.example.project.di.Dependencies

object SharedConfigurationManager {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private val repository: EvaluationRepository = Dependencies.evaluationRepository

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val config: StateFlow<Configuracao?> = repository.getConfig()
        .onStart { _isLoading.value = true }
        .onEach { _isLoading.value = false }
        .stateIn(
            scope = scope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    suspend fun saveConfig(configToSave: Configuracao): Boolean {
        return try {
            repository.saveConfig(configToSave)
            true
        } catch (e: Exception) {
            println("Falha ao salvar configuração localmente: ${e.message}")
            false
        }
    }
}
