package com.settekorn.traininglogger.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.settekorn.traininglogger.data.Exercise
import com.settekorn.traininglogger.data.TrainingSession
import com.settekorn.traininglogger.data.TrainingSet
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val name = "migration_test.db"

    // Öffnet eine Datenbank im Stand von Version 1. Room prüft beim Öffnen,
    // ob das migrierte Schema exakt zu den Entities passt.
    private fun openMigratedDatabase(): AppDatabase {

        context.deleteDatabase(name)
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
            db.execSQL(
                "CREATE TABLE `exercises` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`name` TEXT NOT NULL, `description` TEXT NOT NULL)"
            )
            db.execSQL("INSERT INTO exercises VALUES (3, 'Bankdrücken', 'Flachbank')")
            db.execSQL("INSERT INTO exercises VALUES (7, 'Kniebeuge', '')")
            db.version = 1
        }

        return Room.databaseBuilder(context, AppDatabase::class.java, name)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()
    }

    @Test
    fun migration_keepsExercises() = runBlocking {

        val database = openMigratedDatabase()

        assertEquals(
            listOf(
                Exercise(3, "Bankdrücken", "Flachbank"),
                Exercise(7, "Kniebeuge", "")
            ),
            database.exerciseDao().getAll().first()
        )
        database.close()
    }

    @Test
    fun deletingExercise_keepsHistory() = runBlocking {

        val database = openMigratedDatabase()
        val dao = database.trainingDao()

        dao.startIfNoneActive(1000)
        dao.startIfNoneActive(2000)
        val session = dao.getActive().first()!!.session
        assertEquals(1000L, session.startedAt)

        dao.insertSet(
            TrainingSet(
                sessionId = session.id,
                exerciseId = 3,
                exerciseName = "Bankdrücken",
                repetitions = 8,
                weight = 62.5
            )
        )
        dao.finish(session.id, 3000)
        database.exerciseDao().delete(Exercise(3, "Bankdrücken", "Flachbank"))

        val set = dao.getFinished().first().single().sets.single()
        assertNull(set.exerciseId)
        assertEquals("Bankdrücken", set.exerciseName)
        assertEquals(62.5, set.weight!!, 0.0)
        database.close()
    }

    // Stand von Version 2: Übungen und Trainings sind schon vorhanden
    @Test
    fun migrationFromVersion2_keepsExercisesAndTrainings() = runBlocking {

        context.deleteDatabase(name)
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
            val schema = JSONObject(
                File("schemas/${AppDatabase::class.java.name}/2.json").readText()
            ).getJSONObject("database")
            val entities = schema.getJSONArray("entities")
            for (i in 0 until entities.length()) {
                val entity = entities.getJSONObject(i)
                val table = entity.getString("tableName")
                val indices = entity.optJSONArray("indices") ?: JSONArray()
                val statements = listOf(entity.getString("createSql")) +
                    (0 until indices.length()).map {
                        indices.getJSONObject(it).getString("createSql")
                    }
                statements.forEach {
                    db.execSQL(it.replace("\${TABLE_NAME}", table))
                }
            }
            db.execSQL("INSERT INTO exercises VALUES (3, 'Bankdrücken', 'Flachbank')")
            db.execSQL("INSERT INTO training_sessions VALUES (1, 1000, 3000)")
            db.execSQL(
                "INSERT INTO training_sets (id, sessionId, exerciseId, exerciseName, repetitions, weight) " +
                    "VALUES (1, 1, 3, 'Bankdrücken', 8, 62.5)"
            )
            db.version = 2
        }

        val database = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()

        assertEquals(
            listOf(Exercise(3, "Bankdrücken", "Flachbank")),
            database.exerciseDao().getAll().first()
        )
        assertEquals(
            TrainingSession(id = 1, startedAt = 1000, finishedAt = 3000),
            database.trainingDao().getFinished().first().single().session
        )
        assertEquals(
            TrainingSet(1, 1, 3, "Bankdrücken", 8, 62.5),
            database.trainingDao().getFinished().first().single().sets.single()
        )
        database.close()
    }
}
