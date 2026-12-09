package com.settekorn.traininglogger.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.settekorn.traininglogger.data.Exercise

@Database(
    entities = [Exercise::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun exerciseDao(): ExerciseDao
}