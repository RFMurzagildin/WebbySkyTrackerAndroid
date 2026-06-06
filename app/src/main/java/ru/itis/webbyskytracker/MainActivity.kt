package ru.itis.webbyskytracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.itis.webbyskytracker.data.storage.TokenStorage
import ru.itis.webbyskytracker.ui.navigation.AppNavGraph
import ru.itis.webbyskytracker.ui.theme.WebbySkyTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TokenStorage.init(this)
        enableEdgeToEdge()
        setContent {
            WebbySkyTrackerTheme {
                AppNavGraph()
            }
        }
    }
}
