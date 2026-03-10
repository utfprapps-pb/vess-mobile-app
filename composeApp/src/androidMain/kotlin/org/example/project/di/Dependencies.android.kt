package org.example.project.di

import android.content.Context
import org.example.project.database.DatabaseDriverFactory

internal actual fun createDriverFactory(): DatabaseDriverFactory {
    return DatabaseDriverFactoryProvider.factory
}

internal object DatabaseDriverFactoryProvider {
    lateinit var factory: DatabaseDriverFactory
        private set

    fun initialize(context: Context) {
        if (!::factory.isInitialized) {
            factory = DatabaseDriverFactory(context.applicationContext)
        }
    }
}