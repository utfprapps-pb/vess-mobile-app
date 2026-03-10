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

data class ManagementPrinciple(
    override val title: String,
    override val description: String,
    override val icon: ImageVector
) : InfoCardItem

object ManagementDecisionScreen : Screen {
    @Composable
    override fun Content() {
        InfoScreenLayout(title = "Decisão de Manejo") { innerPadding ->
            ManagementDecisionContent(modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
fun ManagementDecisionContent(modifier: Modifier = Modifier) {
    val managementPrinciples = listOf(
        ManagementPrinciple("Interprete os Escores", "Escores VESS de 1 a 2 (Sq1, Sq2) indicam boa estrutura. Escores de 3 a 5 (Sq3, Sq4, Sq5) apontam para problemas de compactação que precisam de atenção.", Icons.Default.Grading),
        ManagementPrinciple("Identifique Camadas Problemáticas", "A avaliação por camadas é crucial. Se uma camada superficial está boa (Sq1) mas uma subsuperficial está pobre (Sq3), o manejo deve focar em quebrar essa camada compactada.", Icons.Default.Layers),
        ManagementPrinciple("Manejo Conservacionista", "Para solos com boa estrutura, adote práticas que a mantenham, como plantio direto, rotação de culturas e manutenção da cobertura do solo.", Icons.Default.Eco),
        ManagementPrinciple("Ações Corretivas", "Para solos com estrutura pobre, considere ações como escarificação, subsolagem ou o cultivo de plantas de cobertura com sistema radicular agressivo para descompactar o solo.", Icons.Default.Build),
        ManagementPrinciple("Monitore ao Longo do Tempo", "A avaliação VESS não é uma ação única. Repita a avaliação anualmente para monitorar o impacto das suas decisões de manejo e ajustar as estratégias conforme necessário.", Icons.Default.TrendingUp)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeader(
                icon = Icons.Default.Spa,
                headline = "Transformando Dados em Ação",
                subhead = "A avaliação VESS é uma ferramenta de diagnóstico. O verdadeiro valor está em usar os resultados para tomar decisões informadas e melhorar a saúde do seu solo."
            )
        }

        itemsIndexed(managementPrinciples) { index, principle ->
            InfoCard(index = index + 1, item = principle)
        }

        item {
            GoldenTipCard(
                tipText = "Dica de Ouro: O solo é um sistema vivo. As melhores decisões de manejo são aquelas que promovem a vida e a estrutura, não apenas a correção química."
            )
        }
    }
}