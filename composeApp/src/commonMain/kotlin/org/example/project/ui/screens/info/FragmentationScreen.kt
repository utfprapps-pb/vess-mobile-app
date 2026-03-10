package org.example.project.ui.screens.info

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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

data class FragmentationStep(
    override val title: String,
    override val description: String,
    override val icon: ImageVector
) : InfoCardItem

object FragmentationScreen : Screen {
    @Composable
    override fun Content() {
        InfoScreenLayout(title = "Fragmentação da Amostra") { innerPadding ->
            FragmentationScreenContent(modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
fun FragmentationScreenContent(modifier: Modifier = Modifier) {
    val fragmentationSteps = listOf(
        FragmentationStep("Avaliação Visual Inicial", "Antes de quebrar, observe o bloco de solo. Verifique a presença de camadas compactadas, a distribuição de raízes e a porosidade visível.", Icons.Default.Visibility),
        FragmentationStep("Primeira Quebra Manual", "Deixe o bloco cair de uma pequena altura (cerca de 1 metro) sobre a bandeja. Faça isso de 1 a 3 vezes. O solo deve começar a se separar em seus agregados naturais.", Icons.Default.PanTool),
        FragmentationStep("Separação dos Agregados", "Com as mãos, separe cuidadosamente os agregados, aplicando uma leve pressão. O objetivo é quebrar o solo em suas unidades estruturais, não esfarelá-lo.", Icons.Default.ScatterPlot),
        FragmentationStep("Identificação das Camadas", "Observe as diferentes camadas que se formaram. Cada camada com uma estrutura distinta deve ser avaliada separadamente.", Icons.Default.Layers),
        FragmentationStep("Análise Tátil e Visual", "Para cada camada, pegue um punhado de agregados. Sinta sua resistência, observe a forma, o tamanho e a quantidade de raízes e poros. Compare com o guia de escores VESS.", Icons.Default.TouchApp)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeader(
                icon = Icons.Default.Grain,
                headline = "Analisando a Estrutura",
                subhead = "A forma como o solo se quebra revela sua qualidade estrutural. Siga estes passos para analisar corretamente os agregados e as camadas."
            )
        }

        itemsIndexed(fragmentationSteps) { index, step ->
            InfoCard(index = index + 1, item = step)
        }

        item {
            GoldenTipCard(
                tipText = "Dica de Ouro: Deixe o solo falar por si. A força que você precisa para quebrar os agregados é um dos melhores indicadores da compactação."
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            ScreenHeader(
                icon = Icons.Default.Videocam,
                headline = "Tutorial em Vídeo",
                subhead = "Veja o processo de fragmentação em ação."
            )
        }

        item {
            VideoPlayer(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.medium),
                videoResourceId = "fragmentation"
            )
        }
    }
}