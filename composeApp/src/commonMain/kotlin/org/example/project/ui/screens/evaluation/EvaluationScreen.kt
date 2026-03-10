package org.example.project.ui.screens.evaluation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import org.example.project.data.SharedConfigurationManager
import org.example.project.ui.viewmodel.EvaluationViewModel
import org.example.project.ui.viewmodel.getPlatformScreenModel

object EvaluationScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow

        val configState by SharedConfigurationManager.config.collectAsState()
        val currentConfig = configState ?: return

        val viewModel = getPlatformScreenModel(currentConfig)

        PlatformEvaluationScreenContent(
            viewModel = viewModel,
            onNavigateToResult = {
                navigator.push(EvaluationResultScreen(viewModel))
            },
            onBackClick = { navigator.pop() }
        )
    }
}

@Composable
expect fun PlatformEvaluationScreenContent(
    viewModel: EvaluationViewModel,
    onNavigateToResult: () -> Unit,
    onBackClick: () -> Unit
)