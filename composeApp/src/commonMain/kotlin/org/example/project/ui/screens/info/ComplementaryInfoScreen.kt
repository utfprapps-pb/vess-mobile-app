package org.example.project.ui.screens.info

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import org.example.project.ui.components.SharedAsyncImage

data class SoilSample(
    val description: String,
    val imageUrl: String? = null
)

object ComplementaryInfoScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Informações Complementares", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                        }
                    }
                )
            }
        ) { innerPadding ->
            ComplementaryInfoContent(modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
fun ComplementaryInfoContent(modifier: Modifier = Modifier) {
    val samples = listOf(
        SoilSample(
            description = "Amostras solo argiloso com escore Qe-VESS: 1,0 e 2,5",
            imageUrl = "https://i.imgur.com/H5Rwoqd.jpeg"
        ),
        SoilSample(
            description = "Amostras solo argiloso com escore Qe-VESS: 1,5 e 3,5",
            imageUrl = "https://i.imgur.com/1fEDr19.jpeg"
        ),
        SoilSample(
            description = "Amostras solo argiloso com escore Qe-VESS: 1,5 e 4,0",
            imageUrl = "https://i.imgur.com/otZuLr7.jpeg"
        ),
        SoilSample(
            description = "Amostras solo argiloso com escore Qe-VESS 4,5",
            imageUrl = "https://i.imgur.com/WRNawMa.jpeg"
        ),
        SoilSample(
            description = "Amostra solo arenoso com escore Qe-VESS 4,5",
            imageUrl = "https://i.imgur.com/s4QN70j.jpeg"
        ),
        SoilSample(
            description = "Amostra solo argiloso com escores Qe-VESS 5,0",
            imageUrl = "https://i.ibb.co/99MxGmdY/IC-08.jpg"
        ),
        SoilSample(
        description = "Amostra solo argiloso com escores Qe-VESS 5,0",
        imageUrl = "https://i.ibb.co/tTQ01Wfg/IC-09.jpg"
    )
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            IntroductionText()
        }
        items(samples) { sample ->
            SampleCard(sample = sample)
        }
    }
}

@Composable
private fun SampleCard(sample: SoilSample) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = sample.description,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(16.dp)
            )

            if (!sample.imageUrl.isNullOrBlank()) {
                SharedAsyncImage(
                    imageUrl = sample.imageUrl,
                    contentDescription = sample.description,
                    modifier = Modifier
                        .fillMaxWidth()

                        .aspectRatio(1f)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ImageNotSupported,
                            contentDescription = "Imagem não disponível",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Imagem não disponível",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IntroductionText() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "A nota da qualidade estrutural do solo pode ser atribuída entre categorias se a camada apresentar características das duas.",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Por exemplo, um escore VESS de 1,5 pode ser atribuído se a camada apresentar uma proporção de ≈50% com qualidade estrutural 1, mas também apresentar agregados com qualidade estrutural 2.",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "As figuras abaixo são exemplos de solos com diferentes escores Qe-VESS para auxiliar o usuário na atribuição da nota da qualidade estrutural do solo.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                buildAnnotatedString {
                    withStyle(style = SpanStyle(fontStyle = FontStyle.Italic)) {
                        append("*Ressaltamos que a atribuição da nota não foi realizada somente de forma visual mas tátil também.")
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
