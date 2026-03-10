package org.example.project.ui.screens.info

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import org.example.project.ui.components.InfoScreenLayout
import org.example.project.ui.components.ScreenHeader

object AboutScreen : Screen {
    @Composable
    override fun Content() {
        InfoScreenLayout(title = "Sobre o Aplicativo") { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    ScreenHeader(
                        icon = Icons.Outlined.Info,
                        headline = "VESS App",
                        subhead = "Avaliação Visual da Estrutura do Solo"
                    )
                }

                item {
                    InfoSection(
                        title = "Versão 2.0",
                        body = "Esta aplicação tem por objetivo a utilização do modelo de Avaliação Visual da Estrutura do Solo (Ball et al., 2007; Guimarães et al., 2011)."
                    )
                }

                item {
                    InfoSection(
                        title = "Coordenadora do projeto",
                        body = "Dr. Rachel Muylaert Locks Guimarães\nUniversidade Tecnológica Federal do Paraná"
                    )
                }

                item {
                    InfoSection(
                        title = "Desenvolvedores",
                        body = "Rafaela Carbelim Bandeira - Universidade Tecnológica Federal do Paraná\nVinicius Pegorini - Universidade Tecnológica Federal do Paraná"
                    )
                }

                item {
                    InfoSection(
                        title = "Suporte financeiro",
                        body = "Projeto financiado pelo edital Universal CNPq - Processo 428579/2016-7.\nFundação Araucária.\nCoordenação de Aperfeiçoamento de Pessoal de Nível Superior."
                    )
                }

                item {
                    InfoSection(
                        title = "Fale conosco",
                        body = "Você tem dúvidas sobre o VESS?\nContribua com melhorias para a metodologia ou deixe sua sugestão no email abaixo:\n\nrachelguimaraes@utfpr.edu.br"
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoSection(title: String, body: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}