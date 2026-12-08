package com.dogo.klotinecommercemvvm.presentation

import android.annotation.SuppressLint
import android.content.Intent
import com.dogo.klotinecommercemvvm.notification.AppDeepLinks
import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.dogo.klotinecommercemvvm.presentation.components.AppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.AppSnackbarHost
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.navigation.Graph
import com.dogo.klotinecommercemvvm.presentation.navigation.graph.root.RootNavGraph
import com.dogo.klotinecommercemvvm.ui.theme.KlotinEcommerceMVVMTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.dogo.klotinecommercemvvm.ui.theme.ThemeMode
import com.dogo.klotinecommercemvvm.ui.theme.ThemePreferences
import com.dogo.klotinecommercemvvm.ui.theme.isDark

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var themePreferences: ThemePreferences
    @Inject lateinit var authDataStore: com.dogo.klotinecommercemvvm.data.dataSource.local.dataStore.AuthDataStore

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // regreso de Mercado Pago o notificación tocada con la app cerrada
        if (savedInstanceState == null) AppDeepLinks.handle(intent)
        applySystemBars(dark = false)
        setContent {
            // tema guardado en Ajustes (automático, claro u oscuro)
            val mode by themePreferences.mode.collectAsState(initial = ThemeMode.SYSTEM)
            val dark = mode.isDark(isSystemInDarkTheme())
            LaunchedEffect(dark) { applySystemBars(dark) }
            // sesión invalidada en el servidor: se borra y se vuelve al inicio de sesión
            LaunchedEffect(Unit) {
                com.dogo.klotinecommercemvvm.core.SessionEvents.expired.collect { message ->
                    authDataStore.delete()
                    android.widget.Toast.makeText(this@MainActivity, message ?: "Tu sesión se cerró. Vuelve a iniciar sesión", android.widget.Toast.LENGTH_LONG).show()
                    finish()
                    startActivity(Intent(this@MainActivity, MainActivity::class.java))
                }
            }
            KlotinEcommerceMVVMTheme(mode = mode) {
                val navController = rememberNavController()
                val startRoute = if (intent.getBooleanExtra(EXTRA_ROLE_SWITCH, false)) Graph.ROLE_SWITCH else Graph.SPLASH
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val messenger = remember { AppMessenger(snackbarHostState, scope) }

                CompositionLocalProvider(LocalAppMessenger provides messenger) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Scaffold(modifier = Modifier.fillMaxSize()) {
                            RootNavGraph(navController = navController, startRoute = startRoute)
                        }
                        AppSnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .statusBarsPadding()
                        )
                    }
                }
            }
        }
    }

    // iconos de las barras del sistema acordes al tema de la app, no al del teléfono
    private fun applySystemBars(dark: Boolean) {
        if (dark) {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.dark(NAV_BAR_DARK_SCRIM)
            )
        } else {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.light(NAV_BAR_LIGHT_SCRIM, NAV_BAR_DARK_SCRIM)
            )
        }
    }

    // singleTask: con la app abierta el enlace llega aquí y cierra la pestaña de pago
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        AppDeepLinks.handle(intent)
    }

    companion object {
        const val EXTRA_ROLE_SWITCH = "role_switch"

        //mismos valores que usa enableEdgeToEdge() por defecto para la barra de navegación en modo claro
        private val NAV_BAR_LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        private val NAV_BAR_DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}
