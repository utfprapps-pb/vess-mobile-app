package org.example.project.util

import org.example.project.data.model.LayerData

object ScoreCalculator {

    fun calcular(camadas: List<LayerData>): Double {
        if (camadas.isEmpty()) return 0.0

        var sum = 0.0
        var profundidadeTotal = 0.0

        for (camada in camadas) {
            val length = camada.length.toFloatOrNull() ?: 0f
            val score = camada.score.toDoubleOrNull() ?: 0.0

            if (length > 0) {
                sum += (length * score)
                profundidadeTotal += length
            }
        }

        return if (profundidadeTotal > 0) {
            sum / profundidadeTotal
        } else {
            0.0
        }
    }
}
