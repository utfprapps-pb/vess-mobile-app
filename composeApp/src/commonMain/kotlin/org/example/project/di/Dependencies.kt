package org.example.project.di

import app.cash.sqldelight.db.SqlDriver
import org.example.project.data.ApiService
import org.example.project.data.EvaluationRepository
import org.example.project.database.AppDatabase
import org.example.project.database.DatabaseDriverFactory

internal expect fun createDriverFactory(): DatabaseDriverFactory

object Dependencies {

    private val sqlDriver: SqlDriver by lazy { createDriverFactory().createDriver() }

    val database: AppDatabase by lazy { AppDatabase(sqlDriver) }

    val apiService: ApiService by lazy { ApiService() }

    val evaluationRepository: EvaluationRepository by lazy {
        EvaluationRepository(database, apiService)
    }
}