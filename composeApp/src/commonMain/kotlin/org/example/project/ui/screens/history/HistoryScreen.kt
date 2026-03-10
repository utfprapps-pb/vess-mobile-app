package org.example.project.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import kotlin.math.round
import kotlinx.coroutines.delay
import org.example.project.data.model.Avaliacao
import org.example.project.di.Dependencies
import org.example.project.ui.screens.detail.EvaluationDetailScreen
import org.example.project.ui.viewmodel.HistoryViewModel
import org.example.project.ui.viewmodel.SyncState

object HistoryScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val repository = Dependencies.evaluationRepository
        val viewModel = rememberScreenModel { HistoryViewModel(repository) }
        val snackbarHostState = remember { SnackbarHostState() }
        val syncState by viewModel.syncState.collectAsState()

        var showConfirmDialog by remember { mutableStateOf(false) }

        LaunchedEffect(syncState) {
            when (syncState) {
                SyncState.SUCCESS -> snackbarHostState.showSnackbar(
                    "Dados compartilhados com sucesso!",
                    duration = SnackbarDuration.Short
                )
                SyncState.ERROR -> snackbarHostState.showSnackbar(
                    "Falha ao compartilhar dados.",
                    duration = SnackbarDuration.Short
                )
                else -> {}
            }
            if (syncState == SyncState.SUCCESS || syncState == SyncState.ERROR) {
                delay(2000)
                viewModel.resetSyncState()
            }
        }

        if (showConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmDialog = false },
                title = { Text("Compartilhar Avaliações") },
                text = { Text("Deseja compartilhar as avaliações realizadas com a UTFPR?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.syncData()
                            showConfirmDialog = false
                        }
                    ) {
                        Text("Sim")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmDialog = false }) {
                        Text("Não")
                    }
                }
            )
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text("Minhas Avaliações", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar"
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showConfirmDialog = true },
                            enabled = syncState != SyncState.SYNCING
                        ) {
                            if (syncState == SyncState.SYNCING) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            } else {
                                Icon(
                                    Icons.Default.Share,
                                    contentDescription = "Compartilhar Avaliações"
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.primary,
                        actionIconContentColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        ) { innerPadding ->
            HistoryScreenContent(
                modifier = Modifier.padding(innerPadding),
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun HistoryScreenContent(modifier: Modifier = Modifier, viewModel: HistoryViewModel) {
    val evaluations by viewModel.evaluations.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest),
        contentAlignment = Alignment.Center
    ) {
        when {
            isLoading -> CircularProgressIndicator()
            evaluations.isEmpty() -> EmptyHistoryState()
            else -> EvaluationList(evaluations)
        }
    }
}

@Composable
private fun EmptyHistoryState() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(32.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Assessment,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Nenhuma avaliação encontrada.",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Text(
            text = "As avaliações que você salvar aparecerão aqui.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun EvaluationList(evaluations: List<Avaliacao>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = evaluations,
            key = { it.id }
        ) { avaliacao ->
            HistoryItemCard(avaliacao = avaliacao)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryItemCard(avaliacao: Avaliacao) {
    val navigator = LocalNavigator.currentOrThrow
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = { navigator.push(EvaluationDetailScreen(avaliacao.id)) },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)) {
            Text(
                text = avaliacao.nomeAvaliacao?.takeIf { it.isNotBlank() } ?: "Avaliação sem nome",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Avaliador: ${avaliacao.avaliador?.takeIf { it.isNotBlank() } ?: "N/A"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val formattedDate = avaliacao.dataCriacao?.take(10) ?: "Data desconhecida"
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Assessment,
                    contentDescription = "Escore",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                val scoreText = avaliacao.escoreMedioGeral?.let {
                    (round(it * 100) / 100.0).toString()
                } ?: "N/A"
                Text(
                    text = "Escore Médio: $scoreText",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                val statusText = when(avaliacao.status) {
                    "PENDING" -> "Pendente"
                    "SYNCED" -> "Compartilhado"
                    "ERROR" -> "Erro"
                    else -> avaliacao.status
                }
                if (statusText != null) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = when(avaliacao.status) {
                            "PENDING" -> MaterialTheme.colorScheme.tertiary
                            "SYNCED" -> MaterialTheme.colorScheme.primary
                            "ERROR" -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outline
                        }
                    )
                }
            }
        }
    }
}