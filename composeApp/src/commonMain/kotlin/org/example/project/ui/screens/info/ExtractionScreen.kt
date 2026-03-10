package org.example.project.ui.screens.info

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import org.example.project.ui.components.*

data class ExtractionStep(
    override val title: String,
    override val description: String,
    override val icon: ImageVector
) : InfoCardItem

object ExtractionScreen : Screen {
    @Composable
    override fun Content() {
        InfoScreenLayout(title = "Extração da Amostra") { innerPadding ->
            ExtractionScreenContent(modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
fun ExtractionScreenContent(modifier: Modifier = Modifier) {
    val extractionSteps = listOf(
        ExtractionStep("Limpeza da Superfície", "Remova a vegetação e os resíduos da superfície do solo numa área de aproximadamente 25x25 cm, sem perturbar a estrutura do solo abaixo.", Icons.Default.CleaningServices),
        ExtractionStep("Inserção da Pá", "Insira uma pá reta verticalmente no solo até uma profundidade de cerca de 20-25 cm, usando o peso do corpo para uma inserção firme e estável.", Icons.Default.VerticalAlignBottom),
        ExtractionStep("Alavanca e Espaço", "Faça uma leve alavanca com a pá para a frente e para trás para criar um pequeno espaço de folga, facilitando a remoção do bloco.", Icons.Default.SyncAlt),
        ExtractionStep("Corte dos Lados Adjacentes", "Repita o processo de inserção da pá nos outros dois lados para definir um bloco cúbico de solo (aproximadamente 20x20 cm).", Icons.Default.AspectRatio),
        ExtractionStep("Corte Final e Remoção", "Insira a pá no quarto lado, um pouco mais inclinada, para cortar a base do bloco. Levante o bloco cuidadosamente, tentando mantê-lo o mais íntegro possível.", Icons.Default.FileUpload),
        ExtractionStep("Posicionamento na Bandeja", "Coloque o bloco de solo cuidadosamente numa bandeja ou lona, com a superfície original virada para cima, pronto para a próxima etapa.", Icons.Default.Inventory2)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeader(
                icon = Icons.Default.ContentCut,
                headline = "Obtendo a Amostra Perfeita",
                subhead = "A extração cuidadosa do bloco de solo é fundamental para não danificar sua estrutura. Siga estes passos para uma coleta precisa."
            )
        }

        itemsIndexed(extractionSteps) { index, step ->
            InfoCard(index = index + 1, item = step)
        }

        item {
            GoldenTipCard(
                tipText = "Dica de Ouro: O objetivo principal é obter um bloco de solo que represente a estrutura real. Evite deixar o bloco cair ou quebrar."
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            ScreenHeader(
                icon = Icons.Default.Videocam,
                headline = "Tutorial em Vídeo",
                subhead = "Veja o processo de extração em ação."
            )
        }

        item {
            VideoPlayer(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.medium),
                videoResourceId = "extraction_tutorial"
            )
        }
    }
}