package com.settekorn.traininglogger.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.settekorn.traininglogger.data.TrainingPlan
import com.settekorn.traininglogger.viewmodel.TrainingPlanViewModel

// Auswahl eines gespeicherten Plans, um damit ein Training zu starten
@Composable
fun TrainingPlanPickerScreen(
    viewModel: TrainingPlanViewModel,
    onPlanClick: (TrainingPlan) -> Unit,
    onManagePlansClick: () -> Unit
) {

    val plans by viewModel.plans.collectAsState()
    val exercises by viewModel.exercises.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Trainingsplan auswählen",
            style = MaterialTheme.typography.headlineMedium
        )

        if (plans.isEmpty()) {

            Text(
                "Noch keine Trainingspläne vorhanden. " +
                    "Lege zuerst einen Plan an, um ein Training zu starten."
            )

            Button(
                onClick = onManagePlansClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Trainingspläne verwalten")
            }

        } else {

            val exerciseNames = exercises.associate { it.id to it.name }

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {

                items(plans, key = { it.plan.id }) { item ->

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            // Ohne Übungen ließe sich im Training nichts eintragen
                            .clickable(enabled = item.entries.isNotEmpty()) {
                                onPlanClick(item.plan)
                            }
                            .padding(vertical = 12.dp)
                    ) {

                        Text(
                            text = item.plan.name,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            if (item.entries.isEmpty()) "Keine Übungen, daher nicht startbar"
                            else item.sortedEntries
                                .mapNotNull { exerciseNames[it.exerciseId] }
                                .joinToString()
                        )
                    }
                }
            }
        }
    }
}
