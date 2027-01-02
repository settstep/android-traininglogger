package com.settekorn.traininglogger.database

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(
        context: Context
    ): AppDatabase {

        return INSTANCE ?: synchronized(this) {

            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "training_logger.db"
            )
                .addMigrations(*ALL_MIGRATIONS)
                .build()

            INSTANCE = instance

            instance
        }
    }
}