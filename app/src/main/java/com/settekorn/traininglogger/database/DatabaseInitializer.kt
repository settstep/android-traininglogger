package com.settekorn.traininglogger.database

import android.content.Context
import com.settekorn.traininglogger.data.Exercise
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object DatabaseInitializer {

    fun initialize(context: Context) {

        val database =
            DatabaseProvider.getDatabase(context)

        CoroutineScope(Dispatchers.IO).launch {

            val dao = database.exerciseDao()

            dao.insert(
                Exercise(
                    name = "Testübung",
                    description = "Room funktioniert"
                )
            )
        }
    }
}