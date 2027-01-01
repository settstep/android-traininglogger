package com.settekorn.traininglogger.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Version 2: Trainings und Sätze. Die Tabelle "exercises" bleibt unverändert.
val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `training_sessions` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `startedAt` INTEGER NOT NULL,
                `finishedAt` INTEGER
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `training_sets` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `sessionId` INTEGER NOT NULL,
                `exerciseId` INTEGER,
                `exerciseName` TEXT NOT NULL,
                `repetitions` INTEGER,
                `weight` REAL,
                `durationSeconds` INTEGER,
                `distanceMeters` INTEGER,
                `notes` TEXT,
                FOREIGN KEY(`sessionId`) REFERENCES `training_sessions`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`exerciseId`) REFERENCES `exercises`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_training_sets_sessionId` ON `training_sets` (`sessionId`)"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_training_sets_exerciseId` ON `training_sets` (`exerciseId`)"
        )
    }
}

// Version 3: Trainingspläne. Trainings merken sich zusätzlich ihren Plan,
// vorhandene Zeilen bleiben erhalten.
val MIGRATION_2_3 = object : Migration(2, 3) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `training_plans` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `training_plan_exercises` (
                `planId` INTEGER NOT NULL,
                `exerciseId` INTEGER NOT NULL,
                `position` INTEGER NOT NULL,
                PRIMARY KEY(`planId`, `exerciseId`),
                FOREIGN KEY(`planId`) REFERENCES `training_plans`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`exerciseId`) REFERENCES `exercises`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_training_plan_exercises_exerciseId` ON `training_plan_exercises` (`exerciseId`)"
        )

        db.execSQL(
            """
            ALTER TABLE `training_sessions` ADD COLUMN `planId` INTEGER
                REFERENCES `training_plans`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            """.trimIndent()
        )
        db.execSQL(
            "ALTER TABLE `training_sessions` ADD COLUMN `planName` TEXT"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_training_sessions_planId` ON `training_sessions` (`planId`)"
        )
    }
}
