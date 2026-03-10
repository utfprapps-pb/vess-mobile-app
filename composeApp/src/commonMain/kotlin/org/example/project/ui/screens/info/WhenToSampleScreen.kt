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

data class TimingTip(
    override val title: String,
    override val description: String,
    override val icon: ImageVector
) : InfoCardItem

object WhenToSampleScreen : Screen {
    @Composable
    override fun Content() {
        InfoScreenLayout(title = "Quando Amostrar") { innerPadding ->
            WhenToSampleContent(modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
fun WhenToSampleContent(modifier: Modifier = Modifier) {
    val timingTips = listOf(
        TimingTip("Humidade Ideal do Solo", "Amostre quando o solo estiver húmido, mas não encharcado. A condição ideal é a 'capacidade de campo', geralmente de 1 a 2 dias após uma chuva moderada.", Icons.Default.WaterDrop),
        TimingTip("Evite Condições Extremas", "Não realize a avaliação com o solo muito seco (estará muito duro) ou muito molhado (se comportará como uma massa sem estrutura).", Icons.Default.Thermostat),
        TimingTip("Época do Ano", "A melhor época é durante o ciclo da cultura ou logo após a colheita, quando as raízes ainda estão presentes e a estrutura do solo reflete o manejo recente.", Icons.Default.CalendarToday),
        TimingTip("Consistência para Comparação", "Para comparar a evolução da qualidade do solo ao longo do tempo, realize as amostragens sempre na mesma época do ano e sob condições de humidade semelhantes.", Icons.Default.Sync),
        TimingTip("Antes de Mudanças no Manejo", "Para avaliar o impacto de uma nova prática (ex: plantio direto), faça uma avaliação antes da mudança para ter uma linha de base para comparação.", Icons.Default.Science)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeader(
                icon = Icons.Default.Schedule,
                headline = "O Momento Certo para a Análise",
                subhead = "A condição do solo no momento da coleta é crucial para uma avaliação VESS precisa. Siga estas dicas para obter os melhores resultados."
            )
        }

        itemsIndexed(timingTips) { index, tip ->
            InfoCard(index = index + 1, item = tip)
        }

        item {
            GoldenTipCard(
                tipText = "Dica de Ouro: A consistência é a chave. Avaliar sempre nas mesmas condições permite comparações válidas ao longo dos anos."
            )
        }
    }
}