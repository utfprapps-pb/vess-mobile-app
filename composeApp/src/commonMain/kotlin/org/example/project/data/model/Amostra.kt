package org.example.project.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class Amostra(
    var id: Long = 0,
    @Transient val avaliacao: Avaliacao? = null,
    val nomeAmostra: String,
    val numeroCamadas: Int,
    val arquivoUpload: String?,
    val escoreQeVess: Float?,
    val descricaoManejo: String?,
    val notaAmostra: String?,
    val dataAvaliacao: String,
    val ordemAmostra: Int,
    val localizacao: String,
    val camadas: List<Camada>? = null
)