package org.example.project.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver {
        // AppDatabase é gerado pelo SQLDelight a partir do AppDatabase.sq
        return AndroidSqliteDriver(AppDatabase.Schema, context, "AppDatabase.db")
    }
}