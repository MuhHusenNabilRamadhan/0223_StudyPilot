package com.example.studypilot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.studypilot.ui.navigasi.PetaNavigasi
import com.example.studypilot.ui.theme.StudyPilotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudyPilotTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PetaNavigasi(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

