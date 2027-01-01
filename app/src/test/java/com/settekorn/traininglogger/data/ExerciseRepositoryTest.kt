package com.settekorn.traininglogger.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.settekorn.traininglogger.database.AppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Saves, changes and deletes exercises in a real Room database held in memory. */
@RunWith(AndroidJUnit4::class)
class ExerciseRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: ExerciseRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        repository = ExerciseRepository(database.exerciseDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insert_storesExerciseWithGeneratedId() = runBlocking<Unit> {
        repository.insert(Exercise(name = "Kniebeuge", description = "Langhantel"))

        val saved = repository.getAll().first().single()
        assertEquals("Kniebeuge", saved.name)
        assertEquals("Langhantel", saved.description)
        assertNotEquals(0L, saved.id)
    }

    @Test
    fun getAll_returnsExercisesOrderedByName() = runBlocking<Unit> {
        repository.insert(Exercise(name = "Kreuzheben", description = ""))
        repository.insert(Exercise(name = "Bankdrücken", description = ""))

        assertEquals(
            listOf("Bankdrücken", "Kreuzheben"),
            repository.getAll().first().map { it.name }
        )
    }

    @Test
    fun update_changesOnlyTheGivenExercise() = runBlocking<Unit> {
        repository.insert(Exercise(name = "Bankdrücken", description = "flach"))
        repository.insert(Exercise(name = "Kniebeuge", description = "tief"))
        val (bench, squat) = repository.getAll().first()

        val changed = bench.copy(name = "Bankdrücken schräg", description = "30 Grad")
        repository.update(changed)

        assertEquals(listOf(changed, squat), repository.getAll().first())
    }

    @Test
    fun delete_removesOnlyTheGivenExercise() = runBlocking<Unit> {
        repository.insert(Exercise(name = "Bankdrücken", description = ""))
        repository.insert(Exercise(name = "Kniebeuge", description = ""))
        val (bench, squat) = repository.getAll().first()

        repository.delete(bench)

        assertEquals(listOf(squat), repository.getAll().first())
    }
}
