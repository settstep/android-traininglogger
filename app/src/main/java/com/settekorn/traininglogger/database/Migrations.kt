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

// Version 4: every plan entry gets its own id and settings, so that an exercise
// can appear several times in a plan. Training sets remember their entry.
val MIGRATION_3_4 = object : Migration(3, 4) {

    override fun migrate(db: SupportSQLiteDatabase) {

        // SQLite cannot change the primary key, so a new table is needed
        db.execSQL(
            """
            CREATE TABLE `training_plan_exercises_new` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `planId` INTEGER NOT NULL,
                `exerciseId` INTEGER NOT NULL,
                `position` INTEGER NOT NULL,
                `sets` INTEGER NOT NULL,
                `repetitions` INTEGER NOT NULL,
                `durationSeconds` INTEGER NOT NULL,
                `warmUpSeconds` INTEGER NOT NULL,
                `restSeconds` INTEGER NOT NULL,
                `color` INTEGER NOT NULL,
                `countdown` INTEGER NOT NULL,
                `announcement` INTEGER NOT NULL,
                `sound` INTEGER NOT NULL,
                `autoStartNext` INTEGER NOT NULL,
                `shortText` TEXT NOT NULL,
                FOREIGN KEY(`planId`) REFERENCES `training_plans`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`exerciseId`) REFERENCES `exercises`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        // -13730510 is the green of DEFAULT_PLAN_COLOR, written out because
        // a migration must never change.
        db.execSQL(
            """
            INSERT INTO `training_plan_exercises_new` (
                `planId`, `exerciseId`, `position`, `sets`, `repetitions`,
                `durationSeconds`, `warmUpSeconds`, `restSeconds`, `color`,
                `countdown`, `announcement`, `sound`, `autoStartNext`, `shortText`
            )
            SELECT `planId`, `exerciseId`, `position`, 1, 0, 0, 0, 0, -13730510, 1, 1, 1, 1, ''
            FROM `training_plan_exercises`
            ORDER BY `planId`, `position`
            """.trimIndent()
        )
        db.execSQL("DROP TABLE `training_plan_exercises`")
        db.execSQL("ALTER TABLE `training_plan_exercises_new` RENAME TO `training_plan_exercises`")
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_training_plan_exercises_planId` ON `training_plan_exercises` (`planId`)"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_training_plan_exercises_exerciseId` ON `training_plan_exercises` (`exerciseId`)"
        )

        // Until now an exercise appeared at most once per plan, so its entry is
        // unambiguous. This also lets a running training continue.
        db.execSQL("ALTER TABLE `training_sets` ADD COLUMN `planEntryId` INTEGER")
        db.execSQL(
            """
            UPDATE `training_sets` SET `planEntryId` = (
                SELECT e.`id` FROM `training_plan_exercises` e
                JOIN `training_sessions` s ON s.`planId` = e.`planId`
                WHERE s.`id` = `training_sets`.`sessionId`
                    AND e.`exerciseId` = `training_sets`.`exerciseId`
            )
            """.trimIndent()
        )
    }
}

val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
