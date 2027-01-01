package com.settekorn.traininglogger.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.content.pm.PackageManager
import androidx.compose.ui.platform.LocalContext

@Composable
fun HomeScreen(
    trainingActive: Boolean,
    onTrainingClick: () -> Unit,
    onPlanTrainingClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current

    val versionName =
        try {
            context.packageManager
                .getPackageInfo(context.packageName, 0)
                .versionName
        } catch (_: PackageManager.NameNotFoundException) {
            "?"
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Button(
            onClick = onTrainingClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (trainingActive) "Training fortsetzen" else "Training starten"
            )
        }

        // Es läuft immer höchstens ein Training
        if (!trainingActive) {

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onPlanTrainingClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Trainingsplan starten")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onHistoryClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Bisherige Trainings")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onSettingsClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Einstellungen")
        }

        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Version $versionName"
        )
    }
}