package pe.edu.unap.ayniquest

import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pe.edu.unap.ayniquest.navigation.AyniQuestApp
import pe.edu.unap.ayniquest.ui.theme.AyniQuestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La interfaz es clara, incluso cuando Android tiene activado el modo oscuro.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.rgb(18, 59, 69))
        )
        setContent { AyniQuestTheme { AyniQuestApp() } }
    }
}
