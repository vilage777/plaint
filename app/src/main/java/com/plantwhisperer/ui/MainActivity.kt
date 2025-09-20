package com.plantwhisperer.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.plantwhisperer.ui.theme.PlantWhispererTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PlantWhispererTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    PlantWhispererApp()
                }
            }
        }
    }
}

@Composable
fun PlantWhispererApp() {
    // TODO: Implement navigation and screens
    RecognitionScreen()
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    PlantWhispererTheme {
        PlantWhispererApp()
    }
}