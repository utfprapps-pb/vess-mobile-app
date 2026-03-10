package org.example.project.data.model

data class SampleData(
    val nomeAmostra: String,
    val localizacao: String,
    val camadas: List<LayerData>,
    val escoreMedio: Float?
)