package dev.gotik.puzzle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("gotik", MODE_PRIVATE)
        CurrentTheme = themeByName(prefs.getString("theme", "Gotik") ?: "Gotik")
        setContent {
            GameScreen(
                prefs.getInt("best", 0),
                { prefs.edit().putInt("best", it).apply() },
                { prefs.edit().putString("theme", it).apply() }
            )
        }
    }
}
