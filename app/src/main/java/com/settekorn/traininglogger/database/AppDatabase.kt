package com.settekorn.traininglogger.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.settekorn.traininglogger.data.Exercise
import com.settekorn.traininglogger.data.TrainingSession
import com.settekorn.traininglogger.data.TrainingSet

@Database(
    entities = [
        Exercise::class,
        TrainingSession::class,
        TrainingSet::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun exerciseDao(): ExerciseDao

    abstract fun trainingDao(): TrainingDao
}