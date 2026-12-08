package br.edu.ifpe.entrelinhas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import br.edu.ifpe.entrelinhas.data.repository.UserPreferencesRepository
import br.edu.ifpe.entrelinhas.ui.navigation.NavGraph
import br.edu.ifpe.entrelinhas.ui.theme.EntreLinhasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val repository = UserPreferencesRepository(applicationContext)

        setContent {
            val prefs by repository.userPreferencesFlow.collectAsState(
                initial = null
            )

            prefs?.let {
                EntreLinhasTheme(
                    darkTheme = it.useDarkTheme,
                    useClassicFont = it.useClassicFont
                ) {
                    NavGraph()
                }
            }
        }
    }
}
