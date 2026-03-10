package org.example.project.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import kotlinx.coroutines.launch
import org.example.project.data.SharedConfigurationManager
import org.example.project.ui.screens.config.ConfigScreen
import org.example.project.ui.screens.evaluation.EvaluationScreen
import org.example.project.ui.screens.history.HistoryScreen
import org.example.project.ui.screens.info.*

object HomeScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val config by SharedConfigurationManager.config.collectAsState()

        HomeScreenContentHorizontal(
            onEvaluateClick = { navigator.push(EvaluationScreen) },
            onConfigClick = { navigator.push(ConfigScreen) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContentHorizontal(
    onEvaluateClick: () -> Unit,
    onConfigClick: () -> Unit
) {
    val navigator = LocalNavigator.currentOrThrow
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val config by SharedConfigurationManager.config.collectAsState()
    val isLoadingConfig by SharedConfigurationManager.isLoading.collectAsState()

    val processMenuItems = listOf(
        MenuItem("Equipamentos", Icons.Default.Build) { navigator.push(EquipmentScreen) },
        MenuItem("Onde amostrar", Icons.Default.LocationOn) { navigator.push(SamplingLocationScreen) },
        MenuItem("Quando amostrar", Icons.Default.Schedule) { navigator.push(WhenToSampleScreen) },
        MenuItem("Extração", Icons.Default.ContentCut) { navigator.push(ExtractionScreen) },
        MenuItem("Fragmentação", Icons.Default.Grain) { navigator.push(FragmentationScreen) },
        MenuItem("Escores VESS", Icons.Default.Rule) { navigator.push(VessScoreAttributionScreen) }
    )

    val extrasMenuItems = listOf(
        MenuItem("Decisão de manejo", Icons.Default.Spa) { navigator.push(ManagementDecisionScreen) },
        MenuItem("Minhas avaliações", Icons.Default.History) { navigator.push(HistoryScreen) },
        MenuItem("O que é o VESS", Icons.Outlined.HelpOutline) { navigator.push(WhatIsVessScreen) },
        MenuItem("Info. Complementar", Icons.Outlined.Info) { navigator.push(ComplementaryInfoScreen) },
        MenuItem("Sobre", Icons.Default.Settings ) { navigator.push(AboutScreen) },
        MenuItem("Configurações", Icons.Default.Settings, onClick = onConfigClick)
    )

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("VESS", fontWeight = FontWeight.Bold) },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            item {
                HeaderContent()
            }

            item {
                EvaluateButton(
                    onClick = {
                        coroutineScope.launch {
                            if (isLoadingConfig) {
                                snackbarHostState.showSnackbar("Aguarde, carregando configuração...")
                            } else if (config == null) {
                                snackbarHostState.showSnackbar("Configure o aplicativo antes de iniciar uma avaliação.")
                                onConfigClick()
                            } else {
                                onEvaluateClick()
                            }
                        }
                    }
                )
            }

            item {
                SectionTitle("Processo de Avaliação")
                Spacer(Modifier.height(12.dp))
                MenuCarousel(items = processMenuItems)
            }

            item {
                SectionTitle("Mais Opções")
                Spacer(Modifier.height(12.dp))
                MenuCarousel(items = extrasMenuItems)
            }
        }
    }
}

/* Opção 1: Versão com carrossel horizontal (mantida conforme pedido)
   (Layout também pode herdar ajustes de espaçamento semelhantes)
*/

data class MenuItem(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun HeaderContent() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Bem-vindo",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Visual Evaluation of Soil Structure",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = MaterialTheme.typography.headlineSmall.lineHeight
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvaluateButton(onClick: () -> Unit) {
    val gradientBrush = Brush.horizontalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
        )
    )

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .background(gradientBrush)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Iniciar Nova Avaliação",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "Comece a analisar a qualidade do solo",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                )
            }
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
    )
}

@Composable
fun MenuCarousel(items: List<MenuItem>) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(items) { item ->
            MenuCard(item = item)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuCard(item: MenuItem) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(100),
        label = "card_scale"
    )

    Surface(
        onClick = item.onClick,
        modifier = Modifier
            .scale(scale)
            .width(140.dp)
            .height(150.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullWidthMenuCard(item: MenuItem) {
    Surface(
        onClick = item.onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
