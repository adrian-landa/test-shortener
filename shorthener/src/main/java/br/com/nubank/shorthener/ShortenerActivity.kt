package br.com.nubank.shorthener

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import br.com.nubank.designsystem.theme.AppTheme
import br.com.nubank.designsystem.theme.NuPurpleMain
import br.com.nubank.shorthener.presentation.navigation.ShortenerNavHost
import dagger.hilt.android.AndroidEntryPoint
import androidx.compose.ui.graphics.toArgb

@AndroidEntryPoint
class ShortenerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(NuPurpleMain.toArgb())
        )
        setContent {
            AppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ShortenerNavHost()
                }
            }
        }
    }
}
