package org.example.project.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class Camada(
    val id: Long = 0,
    @Transient val amostra: Amostra? = null,
    val numeroCamada: Int,
    val comprimentoCm: Float,
    val notaCamada: Int,
    val escoreCamada: Float?
)
