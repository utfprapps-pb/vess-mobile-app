package org.example.project.ui.screens.evaluation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Info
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
import org.example.project.ui.screens.summary.FinalSummaryScreen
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

class EvaluationResultScreen(private val viewModel: EvaluationViewModel) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val lastSample = remember { viewModel.samples.lastOrNull() }

        if (lastSample == null || lastSample.escoreMedio == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Erro: Nenhuma amostra válida encontrada.")
            }
            return
        }

        val score = lastSample.escoreMedio
        val scoreText = (score ?: 0f).toDouble().format(2)
        val managementDecision = remember(score) { getManagementDecision(score) }

        Scaffold(
            topBar = {
                EvaluationHeader(title = "Resultado da Amostra")
            },
            bottomBar = {
                Surface(
                    shadowElevation = 8.dp,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                navigator.push(FinalSummaryScreen(viewModel))
                            },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = MaterialTheme.shapes.large
                        ) {
                            Text("FINALIZAR")
                        }

                        Button(
                            onClick = { navigator.pop() },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = MaterialTheme.shapes.large
                        ) {
                            Text("PRÓXIMA AMOSTRA")
                        }
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
            ) {
                item {
                    Text(
                        "Resultado para: ${lastSample.nomeAmostra}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(16.dp))
                    SampleScoreDisplayCard(score = score)
                    Spacer(Modifier.height(24.dp))
                }

                item {
                    FormSection(title = "Análise e Recomendações") {
                        EvaluationTextField(
                            label = "Decisão de manejo",
                            value = managementDecision,
                            onValueChange = { },
                            minLines = 4,
                            readOnly = true
                        )
                        Spacer(Modifier.height(16.dp))
                        Text("Resumo da Avaliação:", fontWeight = FontWeight.Bold)
                        Text("Baseado na amostra '${lastSample.nomeAmostra}', o escore médio foi de $scoreText.")
                        Spacer(Modifier.height(16.dp))
                        EvaluationTextField(
                            label = "Outras Informações Importantes",
                            value = viewModel.outrasInformacoes,
                            onValueChange = { viewModel.outrasInformacoes = it },
                            minLines = 2
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SampleScoreDisplayCard(score: Float?) {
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
                text = "Escore Qe-VESS da Amostra",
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

@Composable
private fun FormSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { }) {
                Icon(Icons.Outlined.Info, contentDescription = "Ajuda sobre a seção", tint = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EvaluationHeader(title: String, onBackClick: (() -> Unit)? = null) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.Bold) },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                }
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