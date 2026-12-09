package com.settekorn.traininglogger.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    onExercisesClick: () -> Unit = {},
    onPlansClick: () -> Unit = {},
    onExportClick: () -> Unit = {}
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Einstellungen",
            style = MaterialTheme.typography.headlineMedium
        )

        Button(
            onClick = onExercisesClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Übungen verwalten")
        }

        Button(
            onClick = onPlansClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Trainingspläne verwalten")
        }

        Button(
            onClick = onExportClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Daten exportieren")
        }
    }
}