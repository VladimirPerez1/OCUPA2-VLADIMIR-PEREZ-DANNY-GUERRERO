package edu.itla.ocupa2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import edu.itla.ocupa2.data.local.SessionManager
import edu.itla.ocupa2.ui.navigation.NavGraph
import edu.itla.ocupa2.ui.theme.Ocupa2Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sessionManager = SessionManager(applicationContext)
        setContent {
            Ocupa2Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NavGraph(sessionManager = sessionManager)
                }
            }
        }
    }
}