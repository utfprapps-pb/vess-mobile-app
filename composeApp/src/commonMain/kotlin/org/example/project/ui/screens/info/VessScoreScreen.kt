package org.example.project.ui.screens.info

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import org.example.project.ui.components.*

object VessScoreScreen : Screen {
    @Composable
    override fun Content() {
        InfoScreenLayout(title = "Guia de Escores VESS") { innerPadding ->
            VessScoreContent(modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
fun VessScoreContent(modifier: Modifier = Modifier) {
    val scoreCategories = listOf(
        VessScoreCategory("Sq 1", "Boa", "O solo se desfaz facilmente em agregados pequenos, porosos e arredondados. Abundância de raízes finas visíveis através dos agregados.", Icons.Default.SentimentVerySatisfied, Color(0xFF388E3C)),
        VessScoreCategory("Sq 2", "Moderada", "Agregados em blocos de tamanho médio, moderadamente resistentes. As raízes são visíveis, mas mostram alguma dificuldade em penetrar nos agregados.", Icons.Default.SentimentSatisfied, Color(0xFFFBC02D)),
        VessScoreCategory("Sq 3", "Pobre", "Agregados grandes, firmes e angulares. Poucas raízes visíveis, que crescem principalmente entre os agregados, com dificuldade de penetração.", Icons.Default.SentimentNeutral, Color(0xFFF57C00)),
        VessScoreCategory("Sq 4", "Muito Pobre", "Estrutura muito compacta, com blocos grandes, densos e muito resistentes. Quase nenhuma raiz visível, ou apenas algumas raízes grossas.", Icons.Default.SentimentDissatisfied, Color(0xFFD32F2F)),
        VessScoreCategory("Sq 5", "Extremamente Pobre", "Estrutura maciça, sem agregados visíveis. O solo é extremamente denso e resistente à quebra. Nenhuma raiz consegue penetrar.", Icons.Default.SentimentVeryDissatisfied, Color(0xFF7B1FA2))
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeader(
                icon = Icons.Default.Grading,
                headline = "Interpretando a Qualidade do Solo",
                subhead = "Cada escore VESS (Sq) representa um nível de qualidade estrutural. Observe os agregados, a resistência e a distribuição das raízes para atribuir a nota correta."
            )
        }

        items(scoreCategories) { category ->
            VessScoreCard(item = category)
        }

        item {
            GoldenTipCard(
                tipText = "Dica de Ouro: Não tenha receio de usar notas intermediárias (ex: 2,5) se a camada apresentar características de duas categorias."
            )
        }
    }
}