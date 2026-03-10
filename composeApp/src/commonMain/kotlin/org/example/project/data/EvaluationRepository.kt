package org.example.project.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import org.example.project.data.model.Amostra
import org.example.project.data.model.Avaliacao
import org.example.project.data.model.Camada
import org.example.project.data.model.Configuracao
import org.example.project.database.AmostraEntity
import org.example.project.database.AppDatabase
import org.example.project.database.AppDatabaseQueries
import org.example.project.database.AvaliacaoEntity
import org.example.project.database.CamadaEntity
import org.example.project.database.ConfiguracaoEntity
import org.example.project.util.ScoreCalculator

class EvaluationRepository(
    database: AppDatabase,
    private val apiService: ApiService
) {
    private val queries = database.appDatabaseQueries
    private val dbDispatcher = Dispatchers.Default

    fun getConfig(): Flow<Configuracao?> {
        return queries.selectConfiguracao { id, nome, email, pais, cidadeEestado, idioma, dataCriacao, dataAtualizacao, status, serverId ->
            ConfiguracaoEntity(id, nome, email, pais, cidadeEestado, idioma, dataCriacao, dataAtualizacao, status, serverId)
        }
            .asFlow()
            .mapToOneOrNull(dbDispatcher)
            .mapNotNull(::mapConfiguracaoEntityToModel)
    }

    suspend fun saveConfig(config: Configuracao) = withContext(dbDispatcher) {
        val now = Clock.System.now().toString()
        val currentConfig = queries.selectConfiguracaoById(config.id ?: 0).executeAsOneOrNull()

        queries.insertConfiguracao(
            id = config.id,
            nome = config.nome,
            email = config.email,
            pais = config.pais,
            cidadeEestado = config.cidadeEestado,
            idioma = config.idioma,
            dataCriacao = config.dataCriacao ?: now,
            dataAtualizacao = now,
            status = "PENDING",
            serverId = currentConfig?.serverId
        )
    }

    suspend fun saveCompleteEvaluationLocal(
        avaliacao: Avaliacao,
        amostras: List<Amostra>
    ): Long? = withContext(dbDispatcher) {
        var savedAvaliacaoId: Long? = null
        try {
            queries.transaction {
                val config = queries.selectConfiguracao().executeAsOneOrNull()

                queries.insertAvaliacao(
                    configuracao_id = config?.id,
                    nomeAvaliacao = avaliacao.nomeAvaliacao,
                    dataInicio = avaliacao.dataInicio,
                    dataFim = avaliacao.dataFim,
                    dataCriacao = avaliacao.dataCriacao,
                    resumoAvaliacao = avaliacao.resumoAvaliacao,
                    descricaoManejoLocal = avaliacao.descricaoManejoLocal,
                    totalAmostras = avaliacao.totalAmostras?.toLong(),
                    escoreMedioGeral = avaliacao.escoreMedioGeral?.toDouble(),
                    avaliador = avaliacao.avaliador,
                    informacoes = avaliacao.informacoes,
                    status = "PENDING",
                    serverId = null
                )
                savedAvaliacaoId = queries.getLastInsertId().executeAsOne()

                amostras.forEach { amostra ->
                    queries.insertAmostra(
                        avaliacao_id = savedAvaliacaoId!!,
                        nomeAmostra = amostra.nomeAmostra,
                        numeroCamadas = amostra.numeroCamadas.toLong(),
                        arquivoUpload = amostra.arquivoUpload,
                        escoreQeVess = amostra.escoreQeVess?.toDouble(),
                        descricaoManejo = amostra.descricaoManejo,
                        dataAvaliacao = amostra.dataAvaliacao,
                        ordemAmostra = amostra.ordemAmostra.toLong(),
                        localizacao = amostra.localizacao
                    )
                    val savedAmostraId = queries.getLastInsertId().executeAsOne()

                    amostra.camadas?.forEach { camada ->
                        queries.insertCamada(
                            amostra_id = savedAmostraId,
                            numeroCamada = camada.numeroCamada.toLong(),
                            comprimentoCm = camada.comprimentoCm.toDouble(),
                            notaCamada = camada.notaCamada.toLong()
                        )
                    }
                }
            }
        } catch (e: Exception) {
            println("Erro ao salvar avaliação localmente: ${e.message}")
            savedAvaliacaoId = null
        }
        savedAvaliacaoId
    }

    fun getAllEvaluations(): Flow<List<Avaliacao>> {
        return queries.selectAllAvaliacoes { id, configuracao_id, nomeAvaliacao, dataInicio, dataFim, dataCriacao, resumoAvaliacao, descricaoManejoLocal, totalAmostras, escoreMedioGeral, avaliador, informacoes, status, serverId ->
            mapAvaliacaoEntityToModel(id, configuracao_id, nomeAvaliacao, dataInicio, dataFim, dataCriacao, resumoAvaliacao, descricaoManejoLocal, totalAmostras, escoreMedioGeral, avaliador, informacoes, status, serverId)
        }
            .asFlow()
            .mapToList(dbDispatcher)
    }

    suspend fun getEvaluationWithDetails(localId: Long): Avaliacao? = withContext(dbDispatcher) {
        val avaliacaoEntity = queries.selectAvaliacaoById(localId) { id, configuracao_id, nomeAvaliacao, dataInicio, dataFim, dataCriacao, resumoAvaliacao, descricaoManejoLocal, totalAmostras, escoreMedioGeral, avaliador, informacoes, status, serverId ->
            AvaliacaoEntity(id, configuracao_id, nomeAvaliacao, dataInicio, dataFim, dataCriacao, resumoAvaliacao, descricaoManejoLocal, totalAmostras, escoreMedioGeral, avaliador, informacoes, status, serverId)
        }.executeAsOneOrNull() ?: return@withContext null

        val configModel: Configuracao? = avaliacaoEntity.configuracao_id?.let { configId ->
            queries.selectConfiguracaoById(configId) { id, nome, email, pais, cidadeEestado, idioma, dataCriacao, dataAtualizacao, status, serverId ->
                ConfiguracaoEntity(id, nome, email, pais, cidadeEestado, idioma, dataCriacao, dataAtualizacao, status, serverId)
            }.executeAsOneOrNull()?.let {
                mapConfiguracaoEntityToModel(it)
            }
        }

        val avaliacaoModel = mapAvaliacaoEntityToModel(
            id = avaliacaoEntity.id,
            configuracao_id = avaliacaoEntity.configuracao_id,
            nomeAvaliacao = avaliacaoEntity.nomeAvaliacao,
            dataInicio = avaliacaoEntity.dataInicio,
            dataFim = avaliacaoEntity.dataFim,
            dataCriacao = avaliacaoEntity.dataCriacao,
            resumoAvaliacao = avaliacaoEntity.resumoAvaliacao,
            descricaoManejoLocal = avaliacaoEntity.descricaoManejoLocal,
            totalAmostras = avaliacaoEntity.totalAmostras,
            escoreMedioGeral = avaliacaoEntity.escoreMedioGeral,
            avaliador = avaliacaoEntity.avaliador,
            informacoes = avaliacaoEntity.informacoes,
            status = avaliacaoEntity.status,
            serverId = avaliacaoEntity.serverId
        ).copy(configuracao = configModel)

        val amostrasEntities = queries.selectAmostrasByAvaliacaoId(localId) { id, avaliacao_id, nomeAmostra, numeroCamadas, arquivoUpload, escoreQeVess, descricaoManejo, dataAvaliacao, ordemAmostra, localizacao ->
            AmostraEntity(id, avaliacao_id, nomeAmostra, numeroCamadas, arquivoUpload, escoreQeVess, descricaoManejo, dataAvaliacao, ordemAmostra, localizacao)
        }.executeAsList()

        val amostrasComCamadas = amostrasEntities.map { amostraEntity ->
            val amostraModel = mapAmostraEntityToModel(
                id = amostraEntity.id,
                avaliacao_id = amostraEntity.avaliacao_id,
                nomeAmostra = amostraEntity.nomeAmostra,
                numeroCamadas = amostraEntity.numeroCamadas,
                arquivoUpload = amostraEntity.arquivoUpload,
                escoreQeVess = amostraEntity.escoreQeVess,
                descricaoManejo = amostraEntity.descricaoManejo,
                dataAvaliacao = amostraEntity.dataAvaliacao,
                ordemAmostra = amostraEntity.ordemAmostra,
                localizacao = amostraEntity.localizacao,
                avaliacao = avaliacaoModel
            )

            val camadasEntities = queries.selectCamadasByAmostraId(amostraEntity.id) { id, amostra_id, numeroCamada, comprimentoCm, notaCamada ->
                CamadaEntity(id, amostra_id, numeroCamada, comprimentoCm, notaCamada)
            }.executeAsList()
            val camadasModels = camadasEntities.map { camadaEntity ->
                mapCamadaEntityToModel(
                    id = camadaEntity.id,
                    amostra_id = camadaEntity.amostra_id,
                    numeroCamada = camadaEntity.numeroCamada,
                    comprimentoCm = camadaEntity.comprimentoCm,
                    notaCamada = camadaEntity.notaCamada,
                    amostra = amostraModel
                )
            }
            amostraModel.copy(camadas = camadasModels)
        }

        return@withContext avaliacaoModel.copy(amostras = amostrasComCamadas)
    }

    private suspend fun syncConfiguracaoLocal(): Configuracao? = withContext(dbDispatcher) {
        val localConfigEntity = queries.selectConfiguracao().executeAsOneOrNull()
            ?: return@withContext null

        if (localConfigEntity.status == "SYNCED") {
            return@withContext mapConfiguracaoEntityToModel(localConfigEntity)
        }

        try {
            val localConfigModel = mapConfiguracaoEntityToModel(localConfigEntity)!!
            val configParaApi = localConfigModel.copy(id = localConfigEntity.serverId)

            val savedId = apiService.saveConfiguracao(configParaApi)
            if (savedId != null) {
                queries.updateConfiguracaoStatus(
                    status = "SYNCED",
                    serverId = savedId,
                    id = localConfigEntity.id
                )
                return@withContext localConfigModel.copy(id = savedId)
            } else {
                queries.updateConfiguracaoStatus(status = "ERROR", serverId = localConfigEntity.serverId, id = localConfigEntity.id)
                return@withContext null
            }
        } catch (e: Exception) {
            println("Erro ao sincronizar configuração: ${e.message}")
            queries.updateConfiguracaoStatus(status = "ERROR", serverId = localConfigEntity.serverId, id = localConfigEntity.id)
            return@withContext null
        }
    }

    suspend fun syncAllDataToServer(): Boolean = withContext(dbDispatcher) {
        var overallSuccess = true

        val configSincronizada = syncConfiguracaoLocal()
        if (configSincronizada == null) {
            println("Falha ao sincronizar configuração. Sincronização de avaliações abortada.")
            return@withContext false
        }

        val avaliacoesParaSincronizar = queries.selectAllAvaliacoesForSync { id, configuracao_id, nomeAvaliacao, dataInicio, dataFim, dataCriacao, resumoAvaliacao, descricaoManejoLocal, totalAmostras, escoreMedioGeral, avaliador, informacoes, status, serverId ->
            AvaliacaoEntity(id, configuracao_id, nomeAvaliacao, dataInicio, dataFim, dataCriacao, resumoAvaliacao, descricaoManejoLocal, totalAmostras, escoreMedioGeral, avaliador, informacoes, status, serverId)
        }.executeAsList()

        if (avaliacoesParaSincronizar.isEmpty()){
            println("Nenhuma avaliação pendente para sincronizar.")
            return@withContext true
        }

        for (avaliacaoEntity in avaliacoesParaSincronizar) {
            val avaliacaoCompletaLocal = getEvaluationWithDetails(avaliacaoEntity.id)
            if (avaliacaoCompletaLocal == null) {
                println("Erro: Não foi possível carregar detalhes locais para Avaliacao ID ${avaliacaoEntity.id}")
                overallSuccess = false
                continue
            }

            val avaliacaoParaApi = avaliacaoCompletaLocal.copy(
                id = 0,
                configuracao = configSincronizada.copy(id = configSincronizada.id),
                amostras = avaliacaoCompletaLocal.amostras?.map { amostra ->
                    amostra.copy(
                        id = 0,
                        camadas = amostra.camadas?.map { camada ->
                            camada.copy(
                                id = 0
                            )
                        }
                    )
                }
            )

            try {
                val avaliacaoSalvaId = apiService.saveAvaliacao(avaliacaoParaApi)
                if (avaliacaoSalvaId != null) {
                    println("Avaliação local ${avaliacaoEntity.id} sincronizada com sucesso. Server ID: $avaliacaoSalvaId")
                    queries.updateAvaliacaoStatus(
                        status = "SYNCED",
                        serverId = avaliacaoSalvaId,
                        id = avaliacaoEntity.id
                    )
                } else {
                    println("Falha ao sincronizar avaliação local ${avaliacaoEntity.id}. API não retornou ID.")
                    queries.updateAvaliacaoStatus(status = "ERROR", serverId = null, id = avaliacaoEntity.id)
                    overallSuccess = false
                }
            } catch (e: Exception) {
                println("Erro durante a sincronização da avaliação local ${avaliacaoEntity.id}: ${e.message}")
                queries.updateAvaliacaoStatus(status = "ERROR", serverId = null, id = avaliacaoEntity.id)
                overallSuccess = false
            }
        }
        overallSuccess
    }

    private fun mapConfiguracaoEntityToModel(entity: ConfiguracaoEntity?): Configuracao? {
        if (entity == null) return null
        return Configuracao(
            id = entity.id,
            nome = entity.nome,
            email = entity.email,
            pais = entity.pais,
            cidadeEestado = entity.cidadeEestado,
            idioma = entity.idioma,
            dataCriacao = entity.dataCriacao,
            dataAtualizacao = entity.dataAtualizacao
        )
    }

    private fun mapAvaliacaoEntityToModel(
        id: Long, configuracao_id: Long?, nomeAvaliacao: String?, dataInicio: String?, dataFim: String?, dataCriacao: String?,
        resumoAvaliacao: String?, descricaoManejoLocal: String?, totalAmostras: Long?, escoreMedioGeral: Double?, avaliador: String?,
        informacoes: String?, status: String?, serverId: Long?
    ): Avaliacao {
        val config = null
        return Avaliacao(
            id = id,
            configuracao = config,
            nomeAvaliacao = nomeAvaliacao,
            dataInicio = dataInicio,
            dataFim = dataFim,
            dataCriacao = dataCriacao,
            resumoAvaliacao = resumoAvaliacao,
            descricaoManejoLocal = descricaoManejoLocal,
            totalAmostras = totalAmostras?.toInt(),
            escoreMedioGeral = escoreMedioGeral?.toFloat(),
            avaliador = avaliador,
            informacoes = informacoes,
            status = status,
            amostras = null
        )
    }

    private fun mapAmostraEntityToModel(
        id: Long, avaliacao_id: Long, nomeAmostra: String, numeroCamadas: Long, arquivoUpload: String?,
        escoreQeVess: Double?, descricaoManejo: String?, dataAvaliacao: String, ordemAmostra: Long, localizacao: String,
        avaliacao: Avaliacao
    ): Amostra {
        return Amostra(
            id = id,
            avaliacao = avaliacao,
            nomeAmostra = nomeAmostra,
            numeroCamadas = numeroCamadas.toInt(),
            arquivoUpload = arquivoUpload,
            escoreQeVess = escoreQeVess?.toFloat(),
            notaAmostra = null,
            dataAvaliacao = dataAvaliacao,
            ordemAmostra = ordemAmostra.toInt(),
            localizacao = localizacao,
            descricaoManejo = descricaoManejo,
            camadas = null
        )
    }

    private fun mapCamadaEntityToModel(
        id: Long, amostra_id: Long, numeroCamada: Long, comprimentoCm: Double, notaCamada: Long,
        amostra: Amostra
    ): Camada {
        return Camada(
            id = id,
            amostra = amostra,
            numeroCamada = numeroCamada.toInt(),
            comprimentoCm = comprimentoCm.toFloat(),
            notaCamada = notaCamada.toInt(),
            escoreCamada = null
        )
    }

    private fun AppDatabaseQueries.lastInsertRowIdQuery() = this.getLastInsertId()
}