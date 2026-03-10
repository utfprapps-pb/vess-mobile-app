package org.example.project.ui.screens.info

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import org.example.project.ui.components.InfoScreenLayout
import org.example.project.ui.components.ScreenHeader
import org.example.project.ui.components.SharedAsyncImage

private data class ScoreCharacteristic(
    val description: String,
    val imageUrl: String
)

private data class ScoreData(
    val title: String,
    val mainDescription: String,
    val image1: String,
    val image2: String,
    val characteristics: List<ScoreCharacteristic>
)

object VessScoreAttributionScreen : Screen {
    @Composable
    override fun Content() {
        val scoreDataList = loadScores()

        InfoScreenLayout(title = "Atribuição dos Escores VESS") { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    ScreenHeader(
                        icon = Icons.Default.Rule,
                        headline = "Escores de Qualidade Estrutural (Qe)",
                        subhead = "Compare o solo com as fotos, categoria por categoria, e determine o que mais se assemelhe. A escala varia de Qe1 (boa) a Qe5 (pobre)."
                    )
                }
                items(scoreDataList) { scoreData ->
                    ScoreInfoCard(data = scoreData)
                }
            }
        }
    }

    @Composable
    private fun loadScores(): List<ScoreData> {
        val pUrl = "https://i.ibb.co/tTQ01Wfg/IC-09.jpg"

        return listOf(
            ScoreData(
                title = "Qe1: Friável",
                mainDescription = "Qualidade Estrutural: Agregados quebram facilmente com os dedos.\n\nTamanho e aparência: Maioria < 6 mm após a quebra.\n\nPorosidade e raízes: Alta porosidade. Raízes por todo solo.",
                image1 = "https://i.ibb.co/Ps3yv9YR/VESS-1-1.png",
                image2 = "https://i.ibb.co/ym84bnpb/VESS-1-2.png",
                characteristics = listOf(
                    ScoreCharacteristic(
                        description = "Agregados pequenos.",
                        imageUrl = "https://i.ibb.co/cKwpr8jm/VESS-1-3.png"
                    ),
                    ScoreCharacteristic(
                        description = "A ação de quebrar o bloco é suficiente para revelá-los. Agregados grandes são compostos por agregados menores, presos pelas raízes.",
                        imageUrl = "https://i.ibb.co/jvVbg3Fr/VESS-1-4.png"
                    ),
                    ScoreCharacteristic(
                        description = "",
                        imageUrl = "https://i.ibb.co/qLysyx5q/Qe-VESS-1-argiloso-2.jpg"
                    ),
                    ScoreCharacteristic(
                        description = "Solo Argiloso",
                        imageUrl = "https://i.ibb.co/JwFVVQYq/Qe-VESS-1-argiloso.jpg"
                    ),
                    ScoreCharacteristic(
                        description = "Solo Arenoso",
                        imageUrl = "https://i.ibb.co/2YSFvVMW/Qe-VESS-1-arenoso.jpg"
                    )
                )
            ),
            ScoreData(
                title = "Qe2: Intacto",
                mainDescription = "Qualidade Estrutural: Agregados quebram facilmente com uma mão.\n\nTamanho e aparência: Uma mistura de agregados porosos e redondos entre 2 mm-7 cm. Sem presença de torrões.\n\nPorosidade e raízes: Maioria dos agregados são porosos. Raízes por todo solo.",
                image1 = "https://i.ibb.co/b5Jj5sMX/VESS-2-1.png",
                image2 = "https://i.ibb.co/Fb848fSt/VESS-2-2.png",
                characteristics = listOf(
                    ScoreCharacteristic(
                        description = "Agregados altamente porosos.",
                        imageUrl = "https://i.ibb.co/XZ3F8RHQ/VESS-2-3.png"
                    ),
                    ScoreCharacteristic(
                        description = "Agregados quando obtidos são redondos, muito frágeis, despedaçam muito facilmente e são altamente porosos.",
                        imageUrl = "https://i.ibb.co/1tMT9NL1/VESS-2-4.png"
                    ),
                    ScoreCharacteristic(
                        description = "Solo Argiloso",
                        imageUrl = "https://i.ibb.co/jkBb1Xtm/Qe-VESS-2-argiloso.jpg"
                    ),
                    ScoreCharacteristic(
                        description = "Solo Arenoso",
                        imageUrl = "https://i.ibb.co/93rJCXvm/Qe-VESS-2-arenoso.jpg"
                    )
                )
            ),
            ScoreData(
                title = "Qe3: Firme",
                mainDescription = "Qualidade Estrutural: Maioria dos agregados quebram com uma mão.\n\nTamanho e aparência: Uma mistura de agregados porosos entre 2mm-10 cm; menos de 30% são < 1 cm. Alguns torrões angulares não porosos podem estar presentes.\n\nPorosidade e raízes: Macroporos e fissuras presentes. Porosidade e raízes: ambas dentro dos agregados.",
                image1 = "https://i.ibb.co/ccwcjSb4/VESS-3-1.png",
                image2 = "https://i.ibb.co/4Q67yLm/VESS-3-2.png",
                characteristics = listOf(
                    ScoreCharacteristic(
                        description = "Agregados com baixa porosidade.",
                        imageUrl = "https://i.ibb.co/qFmsg5Sd/VESS-3-3.png"
                    ),
                    ScoreCharacteristic(
                        description = "Fragmentos de agregados são razoavelmente fáceis de serem obtidos. Apresentam poucos poros e são arredondados. Raízes geralmente crescem através dos agregados",
                        imageUrl = "https://i.ibb.co/jvVbg3Fr/VESS-1-4.png"
                    ),
                    ScoreCharacteristic(
                        description = "Solo Argiloso",
                        imageUrl = "https://i.ibb.co/5xCVW2Q6/Qe-VESS-3-argiloso.jpg"
                    ),
                    ScoreCharacteristic(
                        description = "Solo Arenoso",
                        imageUrl = "https://i.ibb.co/G4qxs644/Qe-VESS-3-arenoso.jpg"
                    )
                )
            ),
            ScoreData(
                title = "Qe4: Compacto",
                mainDescription = "Qualidade Estrutural: Quebrar agregados com uma mão requer esforço considerável.\n\nTamanho e aparência: Maioria > 10 cm e são sub-angulares não porosos; possibilidade de horizontalização; menos que 30% são < 7 cm.\n\nPorosidade e raízes: Poucos macroporos e fissuras. Raízes agrupadas em macroporos e ao redor dos agregados.",
                image1 = "https://i.ibb.co/FqghxRjv/VESS-4-1.png",
                image2 = "https://i.ibb.co/PvgzVZMd/VESS-4-2.png",
                characteristics = listOf(
                    ScoreCharacteristic(
                        description = "Macroporos bem distinto.",
                        imageUrl = "https://i.ibb.co/3yGx5n4M/VESS-4-3.png"
                    ),
                    ScoreCharacteristic(
                        description = "Fragmentos de agregados são fáceis de serem obtidos quando o solo está úmido, em forma de cubo muito angulosos e pontudos e apresentam fissuras internamente.",
                        imageUrl = "https://i.ibb.co/bjWNYKrh/VESS-4-4.png"
                    ),
                    ScoreCharacteristic(
                        description = "Solo Argiloso",
                        imageUrl = "https://i.ibb.co/Zz4jdF89/Qe-VESS-4-argiloso.jpg"
                    ),
                    ScoreCharacteristic(
                        description = "Solo Arenoso",
                        imageUrl = "https://i.ibb.co/VW9TdRSS/Qe-VESS-4-arenoso.jpg"
                    )
                )
            ),
            ScoreData(
                title = "Qe5: Muito compacto",
                mainDescription = "Qualidade Estrutural: Difícil quebra.\n\nTamanho e aparência: Maioria são maiores que > 10 cm, muito poucos < 7 cm, angular e não poroso.\n\nPorosidade e raízes: Porosidade muito baixa. Macroporos podem estar presentes. Pode conter zonas anaeróbicas. Poucas raízes e restritas a fissuras.",
                image1 = "https://i.ibb.co/V0Lbx87m/VESS-5-1.png",
                image2 = "https://i.ibb.co/jnrvmM2/VESS-5-2.png",
                characteristics = listOf(
                    ScoreCharacteristic(
                        description = "Cor azul acizentada",
                        imageUrl = "https://i.ibb.co/wZhhPs8m/VESS-5-3.png"
                    ),
                    ScoreCharacteristic(
                        description = "Fragmentos de agregados são fáceis de serem obtidos quando o solo está úmido, no entanto, considerável força é necessária. Geralmente não apresentam poros ou fissuras.",
                        imageUrl = "https://i.ibb.co/sdbZPWCb/VESS-5-4.png"
                    ),
                    ScoreCharacteristic(
                        description = "Solo Argiloso",
                        imageUrl = "https://i.ibb.co/RT3wxhx6/Qe-VESS-5-argiloso.jpg"
                    ),
                    ScoreCharacteristic(
                        description = "Solo Arenoso",
                        imageUrl = "https://i.ibb.co/bM5VKqjH/Qe-VESS-5-arenoso.jpg"
                    )
                )
            )
        )
    }
}

@Composable
private fun ScoreInfoCard(data: ScoreData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = MaterialTheme.shapes.large
    ) {
        Column {
            Text(
                text = data.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SharedAsyncImage(
                    imageUrl = data.image1,
                    contentDescription = data.title + " imagem 1",
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                )
                SharedAsyncImage(
                    imageUrl = data.image2,
                    contentDescription = data.title + " imagem 2",
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                )
            }
            Spacer(Modifier.height(16.dp))

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "Visão Geral",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = data.mainDescription,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (data.characteristics.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            }

            data.characteristics.forEach { characteristic ->
                if (characteristic.description.isNotBlank()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SharedAsyncImage(
                            imageUrl = characteristic.imageUrl,
                            contentDescription = characteristic.description.take(20),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.surfaceContainer),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = characteristic.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }

            if (data.characteristics.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}