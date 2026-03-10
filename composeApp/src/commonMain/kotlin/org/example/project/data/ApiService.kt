package org.example.project.data

import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import org.example.project.data.model.Amostra
import org.example.project.data.model.Avaliacao
import org.example.project.data.model.Camada
import org.example.project.data.model.Configuracao
import org.example.project.data.model.LayerData
import org.example.project.data.model.User
import org.example.project.data.model.VessScoreRequest

class ApiService {

    suspend fun getAvaliacoes(): List<Avaliacao> {
        return try {
            httpClient.get("$BASE_URL/avaliacao").body()
        } catch (e: Exception) {
            println("Erro ao buscar avaliações: ${e.message}")
            emptyList()
        }
    }

    suspend fun getAvaliacaoById(id: Long): Avaliacao? {
        return try {
            httpClient.get("$BASE_URL/avaliacao/$id").body()
        } catch (e: Exception) {
            println("Erro ao buscar avaliação com ID $id: ${e.message}")
            null
        }
    }

    suspend fun getConfiguracoes(): Configuracao? {
        return try {
            httpClient.get("$BASE_URL/configuracao/1").body()
        } catch (e: Exception) {
            println("Erro ao buscar configurações: ${e.message}")
            return null
        }
    }

    suspend fun getUsers(): List<User> {
        return try {
            httpClient.get("$BASE_URL/users").body()
        } catch (e: Exception) {
            println("Erro ao buscar usuários: ${e.message}")
            emptyList()
        }
    }

    suspend fun saveConfiguracao(configuracao: Configuracao): Long? {
        return try {
            if (configuracao.id != null) {
                return updateConfiguracao(configuracao)
            } else {
                val response = httpClient.post("$BASE_URL/configuracao") {
                    contentType(ContentType.Application.Json)
                    setBody(configuracao)
                }
                response.body<Long>()
            }
        } catch (e: Exception) {
            println("Erro ao salvar configuração: ${e.message}")
            null
        }
    }

    suspend fun updateConfiguracao(configuracao: Configuracao): Long? {
        return try {
            val response = httpClient.put("$BASE_URL/configuracao/" + configuracao.id) {
                contentType(ContentType.Application.Json)
                setBody(configuracao)
            }
            response.body<Long>()
        } catch (e: Exception) {
            println("Erro ao atualizar configuração: ${e.message}")
            null
        }
    }

    suspend fun saveAvaliacao(avaliacao: Avaliacao): Long? {
        return try {
            val response = httpClient.post("$BASE_URL/avaliacao") {
                contentType(ContentType.Application.Json)
                setBody(avaliacao)
            }
            response.body<Long>()
        } catch (e: Exception) {
            println("Erro ao salvar avaliação: ${e.message}")
            null
        }
    }
    suspend fun calculateVessScore(camadas: List<LayerData>): Double? {
        return try {
            val response = httpClient.put("$BASE_URL/score/block") {
                contentType(ContentType.Application.Json)
                setBody(VessScoreRequest(camadas = camadas))
            }
            response.body<Double>()
        } catch (e: Exception) {
            println("Erro ao calcular escore VESS: ${e.message}")
            null
        }
    }
    suspend fun saveAmostra(amostra: Amostra): Long? {
        return try {
            val response = httpClient.post("$BASE_URL/amostra") {
                contentType(ContentType.Application.Json)
                setBody(amostra)
            }
            response.body<Long>()
        } catch (e: Exception) {
            println("Erro ao salvar amostra: ${e.message}")
            null
        }
    }

    suspend fun saveCamada(camada: Camada): Long? {
        return try {
            val response = httpClient.post("$BASE_URL/camada") {
                contentType(ContentType.Application.Json)
                setBody(camada)
            }
            response.body<Long>()
        } catch (e: Exception) {
            println("Erro ao salvar camada: ${e.message}")
            null
        }
    }

    suspend fun getAvaliacaoCompleta(id: Long): Avaliacao? {
        return try {
            httpClient.get("$BASE_URL/avaliacao/$id/completa").body()
        } catch (e: Exception) {
            println("Erro ao buscar avaliação completa com ID $id: ${e.message}")
            null
        }
    }
}
