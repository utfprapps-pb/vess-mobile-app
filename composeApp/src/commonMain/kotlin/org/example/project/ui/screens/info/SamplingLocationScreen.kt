package org.example.project.ui.screens.info

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import org.example.project.ui.components.*

data class SamplingTip(
    override val title: String,
    override val description: String,
    override val icon: ImageVector
) : InfoCardItem

object SamplingLocationScreen : Screen {
    @Composable
    override fun Content() {
        InfoScreenLayout(title = "Onde Amostrar") { innerPadding ->
            SamplingLocationContent(modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
fun SamplingLocationContent(modifier: Modifier = Modifier) {
    val samplingTips = listOf(
        SamplingTip("Área Representativa", "Escolha uma área que represente a condição média do seu talhão ou campo. Evite amostrar em locais que não são típicos da área geral.", Icons.Default.Map),
        SamplingTip("Evite Pontos Atípicos", "Não colete amostras em cabeceiras, locais de manobra de máquinas, áreas compactadas por tráfego, ou perto de cercas e árvores.", Icons.Default.WrongLocation),
        SamplingTip("Considere o Histórico", "Leve em conta o histórico de uso da terra, como culturas anteriores, aplicação de corretivos ou fertilizantes e práticas de manejo.", Icons.Default.History),
        SamplingTip("Linhas de Plantio", "Para culturas em linha, é recomendado coletar amostras tanto na linha de plantio quanto na entrelinha para comparar os efeitos do manejo.", Icons.Default.Agriculture),
        SamplingTip("Múltiplos Pontos", "Para uma avaliação completa, colete amostras de pelo menos 3 a 5 pontos diferentes dentro da área representativa para obter uma média confiável.", Icons.Default.Filter5),
        SamplingTip("Identificação Clara", "Identifique cada ponto de amostragem com uma estaca ou GPS para que você possa retornar ao mesmo local para avaliações futuras.", Icons.Default.PushPin)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeader(
                icon = Icons.Default.TravelExplore,
                headline = "Escolhendo o Local Perfeito",
                subhead = "A escolha do ponto de amostragem é o primeiro passo para uma avaliação de solo bem-sucedida. Um bom local garante que os resultados sejam verdadeiramente representativos."
            )
        }

        itemsIndexed(samplingTips) { index, tip ->
            InfoCard(index = index + 1, item = tip)
        }

        item {
            GoldenTipCard(
                tipText = "Dica de Ouro: O segredo é a representatividade. Uma boa amostra fala pela área inteira, não apenas por um ponto isolado."
            )
        }
    }
}