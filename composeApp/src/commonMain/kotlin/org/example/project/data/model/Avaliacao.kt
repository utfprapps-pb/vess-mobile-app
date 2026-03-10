package org.example.project.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Avaliacao(
    var id: Long = 0,
    val configuracao: Configuracao?,
    val nomeAvaliacao: String?,
    val dataInicio: String?,
    val dataFim: String?,
    val dataCriacao: String?,
    val resumoAvaliacao: String?,
    val descricaoManejoLocal: String?,
    val totalAmostras: Int?,
    val escoreMedioGeral: Float?,
    val avaliador: String?,
    val informacoes: String?,
    val status: String?,
    val amostras: List<Amostra>? = null
)