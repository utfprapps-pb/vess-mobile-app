package org.example.project.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Configuracao(
    var id: Long? = null,
    val nome: String?,
    val email: String?,
    val pais: String?,
    val cidadeEestado: String?,
    val idioma: String?,
    val dataCriacao: String?,
    val dataAtualizacao: String?
)