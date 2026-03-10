package org.example.project.data.model

import kotlinx.serialization.Serializable

@Serializable
data class VessScoreRequest (
    val camadas: List<LayerData>
)