package org.example.project.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.example.project.data.EvaluationRepository
import org.example.project.data.ILocationService
import org.example.project.data.model.Amostra
import org.example.project.data.model.Avaliacao
import org.example.project.data.model.Camada
import org.example.project.data.model.Configuracao
import org.example.project.data.model.LayerData
import org.example.project.data.model.SampleData
import org.example.project.util.ScoreCalculator
import org.example.project.util.format

class EvaluationViewModel(
    val config: Configuracao,
    private val locationService: ILocationService,
    private val evaluationRepository: EvaluationRepository
) : ScreenModel {

    val startTime: Instant = Clock.System.now()
    var descricaoManejo by mutableStateOf("")
    var outrasInformacoes by mutableStateOf("")
    var nomeDoAvaliador by mutableStateOf(config.nome ?: "")
    var nomeDaAvaliacaoGeral by mutableStateOf(generateDefaultEvaluationName())
    var imagePath by mutableStateOf<String?>(null)
    val samples = mutableStateListOf<SampleData>()

    var score by mutableStateOf(0.0)

    var nomeAmostraAtual by mutableStateOf("Amostra 1")
    var localizacaoParaTela by mutableStateOf("")
        private set
    private var localizacaoParaSalvar by mutableStateOf("")
    var numeroDeCamadasAtual by mutableStateOf(1)
    val camadasAtuais = mutableStateListOf<LayerData>().apply {
        addAll(List(5) { LayerData("", "") })
    }
    var isFetchingLocation by mutableStateOf(false)
        private set

    fun fetchCurrentLocation() {
        screenModelScope.launch {
            isFetchingLocation = true
            try {
                val locationData = locationService.getCurrentLocation()
                if (locationData != null) {
                    val lat = locationData.latitude.format(6)
                    val lon = locationData.longitude.format(6)
                    localizacaoParaTela = "Lat: $lat, Lon: $lon"
                    localizacaoParaSalvar = "${locationData.latitude},${locationData.longitude}"
                } else {
                    localizacaoParaTela = "Falha ao obter localização"
                    localizacaoParaSalvar = "Falha"
                }
            } finally {
                isFetchingLocation = false
            }
        }
    }

    fun updateLocalizacaoManualmente(novoTexto: String) {
        localizacaoParaTela = novoTexto
        localizacaoParaSalvar = novoTexto
    }

    fun getAvaliadorNome(): String {
        return nomeDoAvaliador
    }

    fun calculateAndAddSampleLocally(): Boolean {
        val activeLayers = camadasAtuais.take(numeroDeCamadasAtual).toList()
        val calculatedScore = ScoreCalculator.calcular(activeLayers)

        samples.add(
            SampleData(
                nomeAmostra = nomeAmostraAtual,
                localizacao = localizacaoParaSalvar,
                camadas = activeLayers,
                escoreMedio = calculatedScore.toFloat()
            )
        )
        score = calculatedScore

        resetCurrentSampleFields()
        return true
    }

    private fun resetCurrentSampleFields() {
        nomeAmostraAtual = "Amostra ${samples.size + 1}"
        localizacaoParaTela = ""
        localizacaoParaSalvar = ""
        numeroDeCamadasAtual = 1
        for (i in camadasAtuais.indices) {
            camadasAtuais[i] = LayerData("", "")
        }
    }

    fun getFinalAverageScore(): Float? {
        return samples
            .mapNotNull { it.escoreMedio }
            .takeIf { it.isNotEmpty() }
            ?.average()?.toFloat()
    }

    suspend fun saveEvaluationLocally(endTime: Instant): Boolean {
        val finalAverageScore = getFinalAverageScore()
        val scoreText = (finalAverageScore ?: 0f).toDouble().format(2)

        val avaliacaoParaSalvar = Avaliacao(
            configuracao = config,
            nomeAvaliacao = nomeDaAvaliacaoGeral.ifBlank { generateDefaultEvaluationName() },
            avaliador = nomeDoAvaliador.ifBlank { config.nome ?: "N/A" },
            dataInicio = startTime.toString(),
            dataFim = endTime.toString(),
            dataCriacao = endTime.toString(),
            totalAmostras = samples.size,
            escoreMedioGeral = finalAverageScore,
            resumoAvaliacao = "Total de ${samples.size} amostras. Escore médio: $scoreText",
            descricaoManejoLocal = descricaoManejo,
            informacoes = outrasInformacoes,
            status = "PENDING"
        )

        val amostrasParaSalvar = samples.map { sampleData ->
            Amostra(
                avaliacao = avaliacaoParaSalvar,
                nomeAmostra = sampleData.nomeAmostra,
                numeroCamadas = sampleData.camadas.size,
                arquivoUpload = imagePath,
                escoreQeVess = sampleData.escoreMedio,
                descricaoManejo = descricaoManejo,
                dataAvaliacao = endTime.toString(),
                ordemAmostra = samples.indexOf(sampleData) + 1,
                localizacao = sampleData.localizacao,
                notaAmostra = null,
                camadas = sampleData.camadas.mapIndexedNotNull { index, layerData ->
                    val length = layerData.length.toFloatOrNull()
                    val scoreInt = layerData.score.toIntOrNull()
                    if (length != null && scoreInt != null) {
                        Camada(
                            amostra = null,
                            numeroCamada = index + 1,
                            comprimentoCm = length,
                            notaCamada = scoreInt,
                            escoreCamada = null
                        )
                    } else {
                        println("Warning: Invalid layer data skipped during save: $layerData")
                        null
                    }
                }
            )
        }

        val resultId = evaluationRepository.saveCompleteEvaluationLocal(
            avaliacao = avaliacaoParaSalvar,
            amostras = amostrasParaSalvar
        )

        return resultId != null
    }

    private fun generateDefaultEvaluationName(): String {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val date = "${now.dayOfMonth.toString().padStart(2, '0')}/${
            now.monthNumber.toString().padStart(2, '0')
        }/${now.year}"
        val time = "${now.hour.toString().padStart(2, '0')}h${
            now.minute.toString().padStart(2, '0')
        }"
        return "Avaliação $date - $time"
    }
}