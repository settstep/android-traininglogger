package com.settekorn.traininglogger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.settekorn.traininglogger.navigation.AppNavigation
import com.settekorn.traininglogger.ui.theme.TrainingLoggerTheme
import com.settekorn.traininglogger.database.DatabaseInitializer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        DatabaseInitializer.initialize(this)
        setContent {
            TrainingLoggerTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    // Platz für Statusleiste, Navigationsleiste und Display-Aussparung lassen
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    AppNavigation(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TrainingLoggerTheme {
        Greeting("Android")
    }
}