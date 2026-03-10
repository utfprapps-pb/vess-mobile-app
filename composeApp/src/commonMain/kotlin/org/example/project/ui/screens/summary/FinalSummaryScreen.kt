package org.example.project.ui.screens.summary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import org.example.project.data.model.SampleData
import org.example.project.ui.screens.history.HistoryScreen
import org.example.project.ui.viewmodel.EvaluationViewModel
import org.example.project.util.format

private fun getManagementDecision(score: Float?): String {
    return when {
        score == null -> "Não foi possível calcular a decisão de manejo."
        score <= 2.9f -> "Amostras com escores Qe-VESS entre 1-2,9 indicam um solo com boa qualidade estrutural e não requerem mudanças no manejo."
        score <= 3.9f -> "Amostras com escores Qe-VESS entre 3-3,9 indicam um solo com qualidade estrutural razoável que pode ser melhorado. Para maximizar a exploração do solo pelas raízes e ajudar no desempenho de outras funções do solo, as mudanças no manejo devem ser a longo prazo."
        else -> "Amostras com escores Qe-VESS entre 4-5 indicam um solo com qualidade estrutural degradada/ruim, que restringe a exploração das raízes. Práticas de manejo devem ser adotadas para mitigar a compactação."
    }
}

class FinalSummaryScreen(private val viewModel: EvaluationViewModel) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val coroutineScope = rememberCoroutineScope()
        val snackbarHostState = remember { SnackbarHostState() }

        val finalAverageScore = viewModel.getFinalAverageScore()
        val startTime = viewModel.startTime
        val endTime = Clock.System.now()
        val duration = remember(startTime, endTime) { (endTime - startTime).inWholeSeconds }

        val managementDecision = remember(finalAverageScore) { getManagementDecision(finalAverageScore) }

        Scaffold(
            topBar = { EvaluationHeader(onBackClick = { navigator.pop() }, title = "Resumo Final da Avaliação") },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                Surface(
                    shadowElevation = 8.dp,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    var isSaving by remember { mutableStateOf(false) }

                    Button(
                        onClick = {
                            if (isSaving) return@Button
                            coroutineScope.launch {
                                isSaving = true
                                val success = viewModel.saveEvaluationLocally(endTime)

                                if (success) {
                                    snackbarHostState.showSnackbar("Avaliação salva localmente!")
                                    navigator.replaceAll(HistoryScreen)
                                } else {
                                    snackbarHostState.showSnackbar("Erro ao salvar a avaliação.")
                                }
                                isSaving = false
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .height(52.dp),
                        shape = MaterialTheme.shapes.large
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = LocalContentColor.current,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("SALVAR E FECHAR", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
            ) {
                item {
                    Text("Resultado Geral", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    ScoreDisplayCard(score = finalAverageScore)
                    Spacer(Modifier.height(24.dp))
                }
                item {
                    Text("Detalhes da Avaliação", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Total de Amostras: ${viewModel.samples.size}", style = MaterialTheme.typography.bodyLarge)
                    Text("Duração da Avaliação: $duration segundos", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(16.dp))
                }

                item {
                    SampleSummaryCard(
                        samples = viewModel.samples.toList(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Text("Decisão de manejo:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    EvaluationTextField(
                        label = "Decisão de manejo",
                        value = managementDecision,
                        onValueChange = {},
                        minLines = 4,
                        readOnly = true
                    )
                    Spacer(Modifier.height(16.dp))
                }

                item {
                    Text("Outras Informações:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    EvaluationTextField(
                        label = "Outras Informações Importantes",
                        value = viewModel.outrasInformacoes,
                        onValueChange = { viewModel.outrasInformacoes = it },
                        minLines = 2,
                        readOnly = false
                    )
                }
            }
        }
    }
}

@Composable
private fun SampleSummaryCard(
    samples: List<SampleData>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Resumo das Amostras",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            samples.forEach { sample ->
                Column(
                    modifier = Modifier.padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = sample.nomeAmostra,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    sample.camadas.forEachIndexed { index, camada ->
                        val scoreFormatted = camada.score.toFloatOrNull()?.let {
                            it.toDouble().format(1)
                        } ?: camada.score

                        Text(
                            text = "Camada ${index + 1}: Comp. ${camada.length} cm; Nota: $scoreFormatted",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (samples.size > 1 && sample != samples.last()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun ScoreDisplayCard(score: Float?) {
    val scoreText = remember(score) { (score ?: 0f).toDouble().format(2) }

    val (backgroundColor, contentColor, label) = when {
        score == null -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            "Não Calculado"
        )
        score <= 2.9f -> Triple(
            Color(0xFF4CAF50),
            Color.White,
            "Qualidade Boa"
        )
        score <= 3.9f -> Triple(
            Color(0xFFFFC107),
            Color.Black,
            "Qualidade Regular"
        )
        else -> Triple(
            Color(0xFFF44336),
            Color.White,
            "Qualidade Ruim"
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = backgroundColor, contentColor = contentColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Escore Médio Geral",
                style = MaterialTheme.typography.titleMedium,
                color = contentColor.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = scoreText,
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = contentColor
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EvaluationHeader(onBackClick: () -> Unit, title: String) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.Bold) },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
fun EvaluationTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    minLines: Int = 1,
    readOnly: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        minLines = minLines,
        shape = MaterialTheme.shapes.medium,
        readOnly = readOnly
    )
}