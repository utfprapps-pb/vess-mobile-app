package org.example.project.ui.viewmodel

import androidx.compose.runtime.Composable
import cafe.adriel.voyager.core.screen.Screen
import org.example.project.data.model.Configuracao

@Composable
expect fun Screen.getPlatformScreenModel(config: Configuracao): EvaluationViewModel