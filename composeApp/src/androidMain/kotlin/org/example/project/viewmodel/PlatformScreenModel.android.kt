package org.example.project.ui.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import org.example.project.data.ApiService
import org.example.project.data.LocationService
import org.example.project.data.model.Configuracao
import org.example.project.di.Dependencies

@Composable
actual fun Screen.getPlatformScreenModel(config: Configuracao): EvaluationViewModel {
    val context = LocalContext.current
    val repository = Dependencies.evaluationRepository
    val locationService = remember { LocationService(context.applicationContext) }

    return rememberScreenModel(tag = config.id?.toString() ?: "eval") {
        EvaluationViewModel(
            config = config,
            locationService = locationService,
            evaluationRepository = repository
        )
    }
}