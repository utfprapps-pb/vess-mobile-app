package org.example.project.ui.screens.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import org.example.project.data.model.Amostra
import org.example.project.data.model.Camada
import org.example.project.di.Dependencies
import org.example.project.ui.components.SharedAsyncImage
import org.example.project.util.format

data class EvaluationDetailScreen(val avaliacaoId: Long) : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val repository = Dependencies.evaluationRepository
        val viewModel = rememberScreenModel(tag = avaliacaoId.toString()) {
            EvaluationDetailViewModel(avaliacaoId, repository)
        }
        val state by viewModel.state.collectAsState()

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Detalhes da Avaliação", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                        }
                    }
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                when (val currentState = state) {
                    is DetailScreenState.Loading -> CircularProgressIndicator()
                    is DetailScreenState.Error -> Text(currentState.message)
                    is DetailScreenState.Success -> {
                        val avaliacao = currentState.avaliacao
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                Text(
                                    avaliacao.nomeAvaliacao ?: "Avaliação sem nome",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("Avaliador: ${avaliacao.avaliador ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
                                Text("Data: ${avaliacao.dataCriacao?.take(10) ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
                                val scoreText = avaliacao.escoreMedioGeral?.toDouble()?.format(2) ?: "N/A"
                                Text("Escore Médio Geral: $scoreText", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(8.dp))
                                Text("Descrição Manejo:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(avaliacao.descricaoManejoLocal ?: "Nenhuma", style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(8.dp))
                                Text("Informações Adicionais:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(avaliacao.informacoes ?: "Nenhuma", style = MaterialTheme.typography.bodyMedium)
                            }

                            item {
                                HorizontalDivider()
                                Text(
                                    "Amostras (${avaliacao.amostras?.size ?: 0})",
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.padding(top = 16.dp)
                                )
                            }

                            items(avaliacao.amostras ?: emptyList(), key = { it.id }) { amostra ->
                                AmostraDetailCard(amostra)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AmostraDetailCard(amostra: Amostra) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(amostra.nomeAmostra ?: "Amostra sem nome", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Localização: ${amostra.localizacao ?: "N/A"}", style = MaterialTheme.typography.bodySmall)
            val scoreText = amostra.escoreQeVess?.toDouble()?.format(2) ?: "N/A"
            Text("Escore Médio: $scoreText", style = MaterialTheme.typography.bodyMedium)

            if (!amostra.arquivoUpload.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                SharedAsyncImage(
                    imageUrl = amostra.arquivoUpload,
                    contentDescription = "Foto da ${amostra.nomeAmostra}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(MaterialTheme.shapes.medium)
                )
            }

            if (!amostra.camadas.isNullOrEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("Camadas:", style = MaterialTheme.typography.labelLarge)
                amostra.camadas.forEach { camada ->
                    CamadaItem(camada)
                }
            }
        }
    }
}

@Composable
fun CamadaItem(camada: Camada) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Camada ${camada.numeroCamada}:", style = MaterialTheme.typography.bodyMedium)
        Text("Comp.: ${camada.comprimentoCm} cm", style = MaterialTheme.typography.bodyMedium)
        Text("Nota: ${camada.notaCamada}", style = MaterialTheme.typography.bodyMedium)
    }
}