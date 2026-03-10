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

data class EquipmentItem(
    val name: String,
    override val description: String,
    override val icon: ImageVector
) : InfoCardItem {
    override val title: String get() = name
}

object EquipmentScreen : Screen {
    @Composable
    override fun Content() {
        InfoScreenLayout(title = "Equipamentos Necessários") { innerPadding ->
            EquipmentScreenContent(modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
fun EquipmentScreenContent(modifier: Modifier = Modifier) {
    val equipmentList = listOf(
        EquipmentItem("Pá Reta", "Para extrair um bloco de solo íntegro com o mínimo de perturbação.", Icons.Default.SquareFoot),
        EquipmentItem("Bandeja ou Lona", "Para colocar o bloco de solo e facilitar a análise e a limpeza.", Icons.Default.GridOn),
        EquipmentItem("Régua ou Fita Métrica", "Para medir o comprimento e a profundidade das camadas do solo.", Icons.Default.Straighten),
        EquipmentItem("Faca ou Espátula", "Para separar cuidadosamente os agregados e as camadas do solo.", Icons.Default.Handyman),
        EquipmentItem("Pincel ou Escova Macia", "Para limpar a superfície dos agregados e expor as raízes e poros.", Icons.Default.Brush),
        EquipmentItem("Câmera Fotográfica", "Para registar fotograficamente as amostras e os resultados.", Icons.Default.CameraAlt),
        EquipmentItem("Tabela de Escores VESS", "A folha de campo ou guia de referência para atribuir as notas.", Icons.Default.Assessment),
        EquipmentItem("GPS ou Smartphone", "Para registar as coordenadas geográficas exatas do ponto de amostragem.", Icons.Default.GpsFixed)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeader(
                icon = Icons.Default.Construction,
                headline = "Preparando para o Campo",
                subhead = "Ter as ferramentas certas à mão é essencial para uma avaliação VESS eficiente e precisa. Verifique se você tem tudo antes de ir para o campo."
            )
        }

        itemsIndexed(equipmentList) { index, equipment ->
            InfoCard(index = index + 1, item = equipment)
        }

        item {
            GoldenTipCard(
                tipText = "Dica de Ouro: Uma lona plástica é excelente para não sujar o local e para não perder pequenas partes do solo durante a análise."
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            ScreenHeader(
                icon = Icons.Default.Videocam,
                headline = "Equipamentos em Ação",
                subhead = "Veja um tutorial em vídeo sobre as ferramentas."
            )
        }

        item {
            VideoPlayer(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.medium),
                videoResourceId = "equipaments"
            )
        }
    }
}