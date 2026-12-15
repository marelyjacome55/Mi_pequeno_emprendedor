package com.example.mi_pequeno_emprendedor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider

import com.example.mi_pequeno_emprendedor.core.di.AppContainer
import com.example.mi_pequeno_emprendedor.data.auth.AuthRepository
import com.example.mi_pequeno_emprendedor.data.onboarding.OnboardingRepository
import com.example.mi_pequeno_emprendedor.feature.beluguia.presentation.components.BeluguiaFloatingButton
import com.example.mi_pequeno_emprendedor.feature.beluguia.presentation.screens.BeluguiaScreen
import com.example.mi_pequeno_emprendedor.feature.chat.presentation.screens.ChatConversacionScreen
import com.example.mi_pequeno_emprendedor.feature.chat.presentation.screens.ColaboracionesScreen
import com.example.mi_pequeno_emprendedor.feature.configuracion.presentation.screens.*
import com.example.mi_pequeno_emprendedor.feature.estadisticas.presentation.screens.EstadisticasScreen
import com.example.mi_pequeno_emprendedor.feature.historial.presentation.screens.HistorialScreen
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.screens.CarpetaScreen
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.screens.DetalleProductoScreen
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.screens.InventarioScreen
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.viewmodel.InventarioViewModel
import com.example.mi_pequeno_emprendedor.ui.inicio.InicioScreen
import com.example.mi_pequeno_emprendedor.ui.login.LoginScreen
import com.example.mi_pequeno_emprendedor.ui.onboarding.OnboardingScreen
import com.example.mi_pequeno_emprendedor.ui.registro.RegistroScreen
import com.example.mi_pequeno_emprendedor.ui.verificacion.VerificacionScreen
import com.example.mi_pequeno_emprendedor.ui.theme.Mi_pequeno_emprendedorTheme
import com.example.mi_pequeno_emprendedor.ui.venta.VentaScreen

import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val inventarioViewModel = ViewModelProvider(this)[
            InventarioViewModel::class.java
        ]

        val prefs = getSharedPreferences("mpe_prefs", android.content.Context.MODE_PRIVATE)

        setContent {
            Mi_pequeno_emprendedorTheme {

                val repositorioAuth: AuthRepository = AppContainer.authRepository
                val onboardingRepo: OnboardingRepository = AppContainer.onboardingRepository
                val scope = rememberCoroutineScope()

                // =====================================
                // AUTENTICACIÓN
                // =====================================
                var pantallaActual by remember { mutableStateOf("cargando") }
                var cargandoSesion by remember { mutableStateOf(true) }
                var correoVerificacion by remember { mutableStateOf<String?>(null) }
                var esLoginVerificacion by remember { mutableStateOf(false) }

                // =====================================
                // ESTADOS DE LA APLICACIÓN
                // =====================================
                var seccionActual by remember { mutableStateOf("Inicio") }
                var mostrandoVenta by remember { mutableStateOf(false) }
                var mostrandoBeluguia by remember { mutableStateOf(false) }
                var chatSeleccionado by remember { mutableStateOf<Pair<Long, String>?>(null) }
                var chatsFijados by remember { mutableStateOf(setOf(1L, 2L)) }
                var opcionConfiguracion by remember { mutableStateOf<String?>(null) }

                // =====================================
                // NAVEGACIÓN DE INVENTARIO
                // =====================================
                var pantallaInventario by remember { mutableStateOf<String?>(null) }
                var carpetaSeleccionada by remember { mutableStateOf("") }
                var productoSeleccionadoId by remember { mutableIntStateOf(0) }
                var origenDetalle by remember { mutableStateOf("carpeta") }

                // =====================================
                // COMPROBAR SESIÓN
                // =====================================
                LaunchedEffect(Unit) {
                    pantallaActual = try {
                        if (repositorioAuth.haySesionActiva()) {
                            val necesita = runCatching {
                                onboardingRepo.necesitaOnboarding()
                            }.getOrDefault(false)
                            if (necesita) "onboarding" else "app"
                        } else {
                            val pendiente = prefs.getString("correo_pendiente", null)
                            if (pendiente != null) {
                                correoVerificacion = pendiente
                                esLoginVerificacion = prefs.getBoolean(
                                    "verificacion_login",
                                    false
                                )
                                "verificacion"
                            } else {
                                "login"
                            }
                        }
                    } catch (e: Exception) {
                        "login"
                    }
                    cargandoSesion = false
                }

                // Botón físico Atrás de Android
                BackHandler(
                    enabled = pantallaActual == "app" && (
                            mostrandoVenta ||
                                    mostrandoBeluguia ||
                                    pantallaInventario != null ||
                                    chatSeleccionado != null ||
                                    opcionConfiguracion != null
                            )
                ) {
                    when {
                        mostrandoVenta -> mostrandoVenta = false
                        mostrandoBeluguia -> mostrandoBeluguia = false
                        pantallaInventario != null -> {
                            pantallaInventario = when (pantallaInventario) {
                                "detalle" -> origenDetalle
                                "carpeta" -> "inventario"
                                "inventario" -> null
                                "historial" -> null
                                else -> null
                            }
                        }
                        chatSeleccionado != null -> chatSeleccionado = null
                        opcionConfiguracion != null -> opcionConfiguracion = null
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {
                    when {

                        // =====================================
                        // CARGANDO SESIÓN
                        // =====================================
                        cargandoSesion -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color(0xFF0057CE))
                            }
                        }

                        // =====================================
                        // LOGIN
                        // =====================================
                        pantallaActual == "login" -> {
                            LoginScreen(
                                onIniciado = {
                                    scope.launch {
                                        cargandoSesion = true
                                        prefs.edit()
                                            .remove("correo_pendiente")
                                            .remove("verificacion_login")
                                            .apply()
                                        correoVerificacion = null
                                        esLoginVerificacion = false
                                        val necesita = runCatching {
                                            onboardingRepo.necesitaOnboarding()
                                        }.getOrDefault(false)
                                        pantallaActual =
                                            if (necesita) "onboarding" else "app"
                                        seccionActual = "Inicio"
                                        mostrandoVenta = false
                                        pantallaInventario = null
                                        mostrandoBeluguia = false
                                        cargandoSesion = false
                                    }
                                },
                                onRegistrarse = {
                                    pantallaActual = "registro"
                                },
                                onRequiereVerificacion = { correo, esLogin ->
                                    prefs.edit()
                                        .putString("correo_pendiente", correo)
                                        .putBoolean("verificacion_login", esLogin)
                                        .apply()
                                    correoVerificacion = correo
                                    esLoginVerificacion = esLogin
                                    pantallaActual = "verificacion"
                                }
                            )
                        }

                        // =====================================
                        // REGISTRO
                        // =====================================
                        pantallaActual == "registro" -> {
                            RegistroScreen(
                                onRegistrado = {
                                    prefs.edit().remove("correo_pendiente").apply()
                                    correoVerificacion = null
                                    pantallaActual = "onboarding"
                                    seccionActual = "Inicio"
                                    mostrandoVenta = false
                                    pantallaInventario = null
                                    mostrandoBeluguia = false
                                },
                                onRequiereVerificacion = { correo ->
                                    prefs.edit()
                                        .putString("correo_pendiente", correo)
                                        .putBoolean("verificacion_login", false)
                                        .apply()
                                    correoVerificacion = correo
                                    esLoginVerificacion = false
                                    pantallaActual = "verificacion"
                                }
                            )
                        }

                        // =====================================
                        // VERIFICACIÓN DE CORREO
                        // =====================================
                        pantallaActual == "verificacion" -> {

                            VerificacionScreen(
                                correo = correoVerificacion.orEmpty(),
                                esLogin = esLoginVerificacion,
                                onVerificado = {
                                    prefs.edit()
                                        .remove("correo_pendiente")
                                        .remove("verificacion_login")
                                        .apply()
                                    correoVerificacion = null
                                    scope.launch {
                                        cargandoSesion = true
                                        val necesita = runCatching {
                                            onboardingRepo.necesitaOnboarding()
                                        }.getOrDefault(false)
                                        pantallaActual =
                                            if (necesita) "onboarding" else "app"
                                        seccionActual = "Inicio"
                                        mostrandoVenta = false
                                        pantallaInventario = null
                                        mostrandoBeluguia = false
                                        cargandoSesion = false
                                    }
                                }
                            )
                        }

                        // =====================================
                        // ONBOARDING DEL NEGOCIO
                        // =====================================
                        pantallaActual == "onboarding" -> {

                            OnboardingScreen(
                                onCompletado = {
                                    pantallaActual = "app"
                                    seccionActual = "Inicio"
                                    mostrandoVenta = false
                                    pantallaInventario = null
                                    mostrandoBeluguia = false
                                }
                            )
                        }

                        // =====================================
                        // APLICACIÓN PRINCIPAL
                        // =====================================
                        pantallaActual == "app" -> {

                            val chatActual = chatSeleccionado
                            val opcionActual = opcionConfiguracion

                            Box(modifier = Modifier.fillMaxSize()) {

                                // CAPA 1 (FONDO): Pantallas de la aplicación
                                when {

                                    // CALCULADORA DE VENTAS
                                    mostrandoVenta -> {
                                        VentaScreen(
                                            onCerrar = { mostrandoVenta = false }
                                        )
                                    }

                                    // PANTALLA DE BELU-GUIA
                                    mostrandoBeluguia -> {
                                        BeluguiaScreen(
                                            onNavigateBack = { mostrandoBeluguia = false }
                                        )
                                    }

                                    // INVENTARIO
                                    pantallaInventario == "inventario" -> {
                                        InventarioScreen(
                                            inventarioViewModel = inventarioViewModel,
                                            alAbrirCarpeta = { nombre ->
                                                carpetaSeleccionada = nombre
                                                pantallaInventario = "carpeta"
                                            },
                                            alCambiarSeccion = { seccion ->
                                                pantallaInventario = null
                                                seccionActual = seccion
                                            }
                                        )
                                    }

                                    // CARPETA DE INVENTARIO
                                    pantallaInventario == "carpeta" -> {
                                        CarpetaScreen(
                                            nombreCarpeta = carpetaSeleccionada,
                                            inventarioViewModel = inventarioViewModel,
                                            alVolver = {
                                                pantallaInventario = "inventario"
                                            },
                                            alAbrirProducto = { id ->
                                                productoSeleccionadoId = id
                                                origenDetalle = "carpeta"
                                                pantallaInventario = "detalle"
                                            },
                                            alCambiarSeccion = { seccion ->
                                                pantallaInventario = null
                                                seccionActual = seccion
                                            }
                                        )
                                    }

                                    // HISTORIAL
                                    pantallaInventario == "historial" -> {
                                        HistorialScreen(
                                            inventarioViewModel = inventarioViewModel,
                                            alVolver = {
                                                pantallaInventario = null
                                                seccionActual = "Inicio"
                                            },
                                            alAbrirProducto = { id ->
                                                productoSeleccionadoId = id
                                                origenDetalle = "historial"
                                                pantallaInventario = "detalle"
                                            },
                                            alCambiarSeccion = { seccion ->
                                                pantallaInventario = null
                                                seccionActual = seccion
                                            }
                                        )
                                    }

                                    // DETALLE DE PRODUCTO
                                    pantallaInventario == "detalle" -> {
                                        DetalleProductoScreen(
                                            productoId = productoSeleccionadoId,
                                            inventarioViewModel = inventarioViewModel,
                                            alVolver = {
                                                pantallaInventario = origenDetalle
                                            },
                                            alCambiarSeccion = { seccion ->
                                                pantallaInventario = null
                                                seccionActual = seccion
                                            }
                                        )
                                    }

                                    // CONVERSACIÓN DE CHAT
                                    chatActual != null -> {
                                        ChatConversacionScreen(
                                            chatId = chatActual.first,
                                            nombreChat = chatActual.second,
                                            alVolver = { chatSeleccionado = null },
                                            alSalirGrupo = { chatSeleccionado = null },
                                            fijado = chatActual.first in chatsFijados,
                                            alCambiarAnclaje = { nuevoEstado ->
                                                chatsFijados = if (nuevoEstado) {
                                                    chatsFijados + chatActual.first
                                                } else {
                                                    chatsFijados - chatActual.first
                                                }
                                            }
                                        )
                                    }

                                    // CONFIGURACIÓN SECUNDARIA
                                    opcionActual != null -> {
                                        when (opcionActual) {
                                            "Datos personales" -> {
                                                DatosPersonalesScreen(
                                                    alVolver = { opcionConfiguracion = null },
                                                    alCambiarSeccion = { seccion ->
                                                        opcionConfiguracion = null
                                                        seccionActual = seccion
                                                    }
                                                )
                                            }
                                            "Información del negocio" -> {
                                                InformacionNegocioScreen(
                                                    alVolver = { opcionConfiguracion = null },
                                                    alCambiarSeccion = { seccion ->
                                                        opcionConfiguracion = null
                                                        seccionActual = seccion
                                                    }
                                                )
                                            }
                                            "Seguridad" -> {
                                                SeguridadScreen(
                                                    alVolver = { opcionConfiguracion = null },
                                                    alCambiarSeccion = { seccion ->
                                                        opcionConfiguracion = null
                                                        seccionActual = seccion
                                                    }
                                                )
                                            }
                                            "Notificaciones" -> {
                                                NotificacionesScreen(
                                                    alVolver = { opcionConfiguracion = null },
                                                    alCambiarSeccion = { seccion ->
                                                        opcionConfiguracion = null
                                                        seccionActual = seccion
                                                    }
                                                )
                                            }
                                            "Ayuda y soporte" -> {
                                                AyudaSoporteScreen(
                                                    alVolver = { opcionConfiguracion = null }
                                                )
                                            }
                                            "Términos y privacidad" -> {
                                                TerminosPrivacidadScreen(
                                                    alVolver = { opcionConfiguracion = null }
                                                )
                                            }
                                            else -> {
                                                PantallaOpcionConfiguracion(
                                                    titulo = opcionActual,
                                                    alVolver = { opcionConfiguracion = null }
                                                )
                                            }
                                        }
                                    }

                                    // SECCIONES PRINCIPALES
                                    else -> {
                                        when (seccionActual) {
                                            "Configuracion", "Perfil" -> {
                                                ConfiguracionScreen(
                                                    alCambiarSeccion = { seccion ->
                                                        seccionActual = seccion
                                                    },
                                                    alAbrirOpcion = { opcion ->
                                                        if (opcion == "Cerrar sesión confirmada") {
                                                            scope.launch {
                                                                val tokenServidor =
                                                                    repositorioAuth.tokenActual()
                                                                runCatching {
                                                                    repositorioAuth.cerrarSesionLocal()
                                                                }
                                                                prefs.edit()
                                                                    .remove("correo_pendiente")
                                                                    .remove("verificacion_login")
                                                                    .apply()
                                                                correoVerificacion = null
                                                                esLoginVerificacion = false
                                                                chatSeleccionado = null
                                                                opcionConfiguracion = null
                                                                mostrandoVenta = false
                                                                pantallaInventario = null
                                                                mostrandoBeluguia = false
                                                                seccionActual = "Inicio"
                                                                pantallaActual = "login"

                                                                if (tokenServidor != null) {
                                                                    scope.launch {
                                                                        repositorioAuth.cerrarSesionServidor(
                                                                            tokenServidor
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        } else {
                                                            opcionConfiguracion = opcion
                                                        }
                                                    }
                                                )
                                            }

                                            "Colaboraciones" -> {
                                                ColaboracionesScreen(
                                                    alAbrirChat = { id, nombre ->
                                                        chatSeleccionado = id to nombre
                                                    },
                                                    alAbrirNotificaciones = { opcionConfiguracion = "Notificaciones" },
                                                    chatsFijadosIniciales = chatsFijados,
                                                    alCambiarAnclaje = { id, fijado ->
                                                        chatsFijados = if (fijado) {
                                                            chatsFijados + id
                                                        } else {
                                                            chatsFijados - id
                                                        }
                                                    },
                                                    alCambiarSeccion = { seccion ->
                                                        seccionActual = seccion
                                                    }
                                                )
                                            }

                                            "Inicio" -> {
                                                InicioScreen(
                                                    alRealizarVenta = { mostrandoVenta = true },
                                                    alAbrirInventario = { pantallaInventario = "inventario" },
                                                    alAbrirHistorial = { pantallaInventario = "historial" },
                                                    alCambiarSeccion = { seccion ->
                                                        seccionActual = seccion
                                                    }
                                                )
                                            }

                                            "Estadísticas" -> {
                                                EstadisticasScreen(
                                                    alCambiarSeccion = { seccion ->
                                                        seccionActual = seccion
                                                    }
                                                )
                                            }

                                            else -> {
                                                ConfiguracionScreen(
                                                    alCambiarSeccion = { seccion ->
                                                        seccionActual = seccion
                                                    }
                                                )
                                            }
                                        }
                                    }
                                } // Fin Capa 1

                                // CAPA 2 (ENCIMA): Botón flotante de Belu-guIA
                                val enVistaPrincipal = !mostrandoVenta &&
                                        !mostrandoBeluguia &&
                                        pantallaInventario == null &&
                                        chatActual == null &&
                                        opcionActual == null

                                if (enVistaPrincipal) {
                                    BeluguiaFloatingButton(
                                        onOpenChat = { mostrandoBeluguia = true }
                                    )
                                }

                            } // Fin Box
                        }
                    }
                }
            }
        }
    }
}

// =====================================
// PANTALLA SECUNDARIA DE CONFIGURACIÓN
// =====================================

@Composable
private fun PantallaOpcionConfiguracion(
    titulo: String,
    alVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0057CE))
                .statusBarsPadding()
                .height(84.dp)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = alVolver) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Color.White
                )
            }

            Text(
                text = titulo,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Pantalla de $titulo",
                color = Color(0xFF0808AE),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}