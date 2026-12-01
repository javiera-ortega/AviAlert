package com.avialert

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.avialert.domain.repository.AuthRepository
import com.avialert.presentation.navigation.AppNavHost
import com.avialert.presentation.navigation.Rutas
import com.avialert.ui.theme.AviAlertTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var authRepository: AuthRepository

    /** Android 13+: el usuario debe permitir las notificaciones. Si las rechaza, la app funciona igual. */
    private val permisoNotificaciones = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        // Si ya hay una sesion guardada, se entra directo a la lista de galpones.
        val destinoInicial = if (authRepository.sesionActual() != null) Rutas.GALPONES else Rutas.LOGIN
        setContent {
            AviAlertTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavHost(navController = rememberNavController(), destinoInicial = destinoInicial)
                }
            }
        }
    }
}
