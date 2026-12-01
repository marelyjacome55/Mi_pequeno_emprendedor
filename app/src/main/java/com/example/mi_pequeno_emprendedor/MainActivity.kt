
package com.example.mi_pequeno_emprendedor

import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.ViewModelProvider

import com.example.mi_pequeno_emprendedor.data.auth.AuthRepository

import com.example.mi_pequeno_emprendedor.feature.chat.presentation.screens.ChatConversacionScreen
import com.example.mi_pequeno_emprendedor.feature.chat.presentation.screens.ColaboracionesScreen

import com.example.mi_pequeno_emprendedor.feature.configuracion.presentation.screens.*

import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.screens.InventarioScreen
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.screens.CarpetaScreen
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.screens.DetalleProductoScreen
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.viewmodel.InventarioViewModel
import com.example.mi_pequeno_emprendedor.feature.historial.presentation.screens.HistorialScreen

import com.example.mi_pequeno_emprendedor.feature.beluguia.presentation.components.BeluguiaFloatingButton
import com.example.mi_pequeno_emprendedor.feature.beluguia.presentation.screens.BeluguiaScreen
import com.example.mi_pequeno_emprendedor.feature.estadisticas.presentation.screens.EstadisticasScreen
import com.example.mi_pequeno_emprendedor.ui.components.NavegacionInferior
import com.example.mi_pequeno_emprendedor.ui.inicio.InicioScreen
import com.example.mi_pequeno_emprendedor.ui.login.LoginScreen
import com.example.mi_pequeno_emprendedor.ui.registro.RegistroScreen
import com.example.mi_pequeno_emprendedor.ui.venta.VentaScreen
import com.example.mi_pequeno_emprendedor.ui.theme.Mi_pequeno_emprendedorTheme

import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Un mismo ViewModel para Inventario,
        // Carpetas, Detalle e Historial.
        val inventarioViewModel = ViewModelProvider(this)[
            InventarioViewModel::class.java
        ]

        setContent {
            Mi_pequeno_emprendedorTheme {

                val repositorioAuth = remember {
                    AuthRepository()
                }

                val scope = rememberCoroutineScope()

                // =====================================
                // AUTENTICACIÓN
                // =====================================

                var pantallaActual by remember {
                    mutableStateOf("cargando")
                }

                var cargandoSesion by remember {
                    mutableStateOf(true)
                }

                // =====================================
                // ESTADOS DE LA APLICACIÓN EXISTENTE
                // =====================================

                var seccionActual by remember {
                    mutableStateOf("Inicio")
                }

                var mostrandoVenta by remember {
                    mutableStateOf(false)
                }

                var mostrandoBeluguia by remember {
                    mutableStateOf(false)
                }

                var chatSeleccionado by remember {
                    mutableStateOf<Pair<Long, String>?>(null)
                }

                var chatsFijados by remember {
                    mutableStateOf(setOf(1L, 2L))
                }

                var opcionConfiguracion by remember {
                    mutableStateOf<String?>(null)
                }

                // =====================================
                // NUEVA NAVEGACIÓN DE INVENTARIO
                // =====================================

                // null significa que no se está
                // mostrando una pantalla de inventario.
                var pantallaInventario by remember {
                    mutableStateOf<String?>(null)
                }

                var carpetaSeleccionada by remember {
                    mutableStateOf("")
                }

                var productoSeleccionadoId by remember {
                    mutableIntStateOf(0)
                }

                // Permite volver al lugar correcto
                // desde el detalle de un producto.
                var origenDetalle by remember {
                    mutableStateOf("carpeta")
                }

                // =====================================
                // COMPROBAR SESIÓN
                // =====================================

                LaunchedEffect(Unit) {
                    pantallaActual = try {
                        if (repositorioAuth.haySesionActiva()) {
                            "app"
                        } else {
                            "login"
                        }
                    } catch (e: Exception) {
                        "login"
                    }

                    cargandoSesion = false
                }

                // Botón físico Atrás de Android.
                BackHandler(
                    enabled =
                        pantallaActual == "app" &&
                                pantallaInventario != null
                ) {
                    pantallaInventario = when (pantallaInventario) {
                        "detalle" -> origenDetalle
                        "carpeta" -> "inventario"
                        "inventario" -> null
                        "historial" -> null
                        else -> null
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
                                CircularProgressIndicator(
                                    color = Color(0xFF0057CE)
                                )
                            }
                        }

                        // =====================================
                        // LOGIN
                        // =====================================

                        pantallaActual == "login" -> {
                            LoginScreen(
                                onIniciado = {
                                    pantallaActual = "app"
                                    seccionActual = "Inicio"
                                    mostrandoVenta = false
                                    pantallaInventario = null
                                    mostrandoBeluguia = false
                                },
                                onRegistrarse = {
                                    pantallaActual = "registro"
                                }
                            )
                        }

                        // =====================================
                        // REGISTRO
                        // =====================================

                        pantallaActual == "registro" -> {
                            RegistroScreen(
                                onRegistrado = {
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

                        // =====================================
                        // APLICACIÓN PRINCIPAL
                        // =====================================

                        pantallaActual == "app" -> {

                            val chatActual = chatSeleccionado
                            val opcionActual = opcionConfiguracion

                            // AQUÍ EMPIEZA EL BOX QUE APILA LAS CAPAS
                            Box(modifier = Modifier.fillMaxSize()) {

                                // CAPA 1 (FONDO): Todas las pantallas normales de la app
                                when {

                                // =====================================
                                // VENTAS DE FERNANDO
                                // =====================================
                                    // =====================================
                                    // CALCULADORA DE VENTAS
                                    // =====================================

                                mostrandoVenta -> {
                                    VentaScreen(
                                        onCerrar = {
                                            mostrandoVenta = false
                                        }
                                    )
                                }
                                    mostrandoVenta -> {

                                        VentaScreen(
                                            onCerrar = {
                                                mostrandoVenta = false
                                            }
                                        )
                                    }

                                    // =====================================
                                    // PANTALLA DE BELU-GUIA
                                    // =====================================

                                    mostrandoBeluguia -> {

                                        BeluguiaScreen(
                                            onNavigateBack = {
                                                mostrandoBeluguia = false
                                            }
                                        )
                                    }

                                // =====================================
                                // NUEVO: INVENTARIO
                                // =====================================

                                pantallaInventario == "inventario" -> {
                                    InventarioScreen(
                                        inventarioViewModel =
                                            inventarioViewModel,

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

                                // =====================================
                                // NUEVO: CARPETA
                                // =====================================

                                pantallaInventario == "carpeta" -> {
                                    CarpetaScreen(
                                        nombreCarpeta = carpetaSeleccionada,

                                        inventarioViewModel =
                                            inventarioViewModel,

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

                                // =====================================
                                // NUEVO: HISTORIAL
                                // =====================================

                                pantallaInventario == "historial" -> {
                                    HistorialScreen(
                                        inventarioViewModel =
                                            inventarioViewModel,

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

                                // =====================================
                                // NUEVO: DETALLE DE PRODUCTO
                                // =====================================

                                pantallaInventario == "detalle" -> {
                                    DetalleProductoScreen(
                                        productoId = productoSeleccionadoId,

                                        inventarioViewModel =
                                            inventarioViewModel,

                                        alVolver = {
                                            pantallaInventario = origenDetalle
                                        },

                                        alCambiarSeccion = { seccion ->
                                            pantallaInventario = null
                                            seccionActual = seccion
                                        }
                                    )
                                }

                                // =====================================
                                // CHATS DE LYN
                                // =====================================
                                    // =====================================
                                    // CONVERSACIÓN
                                    // =====================================

                                chatActual != null -> {
                                    ChatConversacionScreen(
                                        chatId = chatActual.first,
                                        nombreChat = chatActual.second,
                                    chatActual != null -> {

                                        ChatConversacionScreen(
                                            chatId = chatActual.first,
                                            nombreChat = chatActual.second,

                                            alVolver = {
                                                chatSeleccionado = null
                                            },

                                            alSalirGrupo = {
                                                chatSeleccionado = null
                                            },

                                        fijado =
                                            chatActual.first in chatsFijados,
                                            fijado = chatActual.first in chatsFijados,

                                        alCambiarAnclaje = { nuevoEstado ->
                                            chatsFijados =
                                                if (nuevoEstado) {
                                                    chatsFijados +
                                                            chatActual.first
                                                } else {
                                                    chatsFijados -
                                                            chatActual.first
                                                }
                                        }
                                    )
                                }
                                            alCambiarAnclaje = { nuevoEstado ->

                                                chatsFijados =
                                                    if (nuevoEstado) {
                                                        chatsFijados + chatActual.first
                                                    } else {
                                                        chatsFijados - chatActual.first
                                                    }
                                            }
                                        )
                                    }

                                // =====================================
                                // CONFIGURACIÓN SECUNDARIA
                                // =====================================
                                    // =====================================
                                    // PANTALLAS SECUNDARIAS DE CONFIGURACIÓN
                                    // =====================================

                                opcionActual != null -> {
                                    when (opcionActual) {
                                    opcionActual != null -> {

                                        when (opcionActual) {

                                        "Datos personales" -> {
                                            DatosPersonalesScreen(
                                                alVolver = {
                                                    opcionConfiguracion = null
                                                },
                                                alCambiarSeccion = { seccion ->
                                                    opcionConfiguracion = null
                                                    seccionActual = seccion
                                                }
                                            )
                                        }
                                            "Datos personales" -> {

                                                DatosPersonalesScreen(
                                                    alVolver = {
                                                        opcionConfiguracion = null
                                                    },
                                                    alCambiarSeccion = { seccion ->
                                                        opcionConfiguracion = null
                                                        seccionActual = seccion
                                                    }
                                                )
                                            }

                                        "Información del negocio" -> {
                                            InformacionNegocioScreen(
                                                alVolver = {
                                                    opcionConfiguracion = null
                                                },
                                                alCambiarSeccion = { seccion ->
                                                    opcionConfiguracion = null
                                                    seccionActual = seccion
                                                }
                                            )
                                        }
                                            "Información del negocio" -> {

                                                InformacionNegocioScreen(
                                                    alVolver = {
                                                        opcionConfiguracion = null
                                                    },
                                                    alCambiarSeccion = { seccion ->
                                                        opcionConfiguracion = null
                                                        seccionActual = seccion
                                                    }
                                                )
                                            }

                                        "Seguridad" -> {
                                            SeguridadScreen(
                                                alVolver = {
                                                    opcionConfiguracion = null
                                                },
                                                alCambiarSeccion = { seccion ->
                                                    opcionConfiguracion = null
                                                    seccionActual = seccion
                                                }
                                            )
                                        }
                                            "Seguridad" -> {

                                                SeguridadScreen(
                                                    alVolver = {
                                                        opcionConfiguracion = null
                                                    },
                                                    alCambiarSeccion = { seccion ->
                                                        opcionConfiguracion = null
                                                        seccionActual = seccion
                                                    }
                                                )
                                            }

                                        "Notificaciones" -> {
                                            NotificacionesScreen(
                                                alVolver = {
                                                    opcionConfiguracion = null
                                                },
                                                alCambiarSeccion = { seccion ->
                                                    opcionConfiguracion = null
                                                    seccionActual = seccion
                                                }
                                            )
                                        }
                                            "Notificaciones" -> {

                                                NotificacionesScreen(
                                                    alVolver = {
                                                        opcionConfiguracion = null
                                                    },
                                                    alCambiarSeccion = { seccion ->
                                                        opcionConfiguracion = null
                                                        seccionActual = seccion
                                                    }
                                                )
                                            }

                                        "Ayuda y soporte" -> {
                                            AyudaSoporteScreen(
                                                alVolver = {
                                                    opcionConfiguracion = null
                                                }
                                            )
                                        }
                                            "Ayuda y soporte" -> {

                                                AyudaSoporteScreen(
                                                    alVolver = {
                                                        opcionConfiguracion = null
                                                    }
                                                )
                                            }

                                        "Términos y privacidad" -> {
                                            TerminosPrivacidadScreen(
                                                alVolver = {
                                                    opcionConfiguracion = null
                                                }
                                            )
                                        }
                                            "Términos y privacidad" -> {

                                                TerminosPrivacidadScreen(
                                                    alVolver = {
                                                        opcionConfiguracion = null
                                                    }
                                                )
                                            }

                                        else -> {
                                            PantallaOpcionConfiguracion(
                                                titulo = opcionActual,
                                                alVolver = {
                                                    opcionConfiguracion = null
                                                }
                                            )
                                        }
                                    }
                                }
                                            else -> {

                                                PantallaOpcionConfiguracion(
                                                    titulo = opcionActual,
                                                    alVolver = {
                                                        opcionConfiguracion = null
                                                    }
                                                )
                                            }
                                        }
                                    }

                                // =====================================
                                // SECCIONES PRINCIPALES DEL EQUIPO
                                // =====================================
                                    // =====================================
                                    // SECCIONES PRINCIPALES
                                    // =====================================

                                else -> {
                                    when (seccionActual) {
                                    else -> {

                                        when (seccionActual) {

                                        "Configuracion", "Perfil" -> {
                                            ConfiguracionScreen(
                                                alCambiarSeccion = { seccion ->
                                                    seccionActual = seccion
                                                },
                                            "Configuracion", "Perfil" -> {

                                                ConfiguracionScreen(
                                                    alCambiarSeccion = { seccion ->
                                                        seccionActual = seccion
                                                    },

                                                alAbrirOpcion = { opcion ->
                                                    if (
                                                        opcion ==
                                                        "Cerrar sesión confirmada"
                                                    ) {
                                                        scope.launch {
                                                            try {
                                                                repositorioAuth
                                                                    .cerrarSesion()
                                                    alAbrirOpcion = { opcion ->

                                                        if (opcion == "Cerrar sesión confirmada") {

                                                            scope.launch {
                                                                try {
                                                                    repositorioAuth.cerrarSesion()

                                                                chatSeleccionado =
                                                                    null
                                                                opcionConfiguracion =
                                                                    null
                                                                mostrandoVenta =
                                                                    false
                                                                pantallaInventario =
                                                                    null
                                                                seccionActual =
                                                                    "Inicio"
                                                                    chatSeleccionado = null
                                                                    opcionConfiguracion = null
                                                                    mostrandoVenta = false
                                                                    mostrandoBeluguia = false
                                                                    seccionActual = "Inicio"

                                                                pantallaActual =
                                                                    "login"
                                                                    pantallaActual = "login"

                                                            } catch (
                                                                e: Exception
                                                            ) {
                                                                // Permanecer en la app
                                                                // si falla el cierre.
                                                            }
                                                        }
                                                    } else {
                                                        opcionConfiguracion =
                                                            opcion
                                                    }
                                                }
                                            )
                                        }
                                                                } catch (e: Exception) {
                                                                    // Si falla el cierre de sesión,
                                                                    // permanecemos en la aplicación.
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
                                                    chatSeleccionado =
                                                        id to nombre
                                                },
                                            "Colaboraciones" -> {

                                                ColaboracionesScreen(

                                                    alAbrirChat = { id, nombre ->
                                                        chatSeleccionado = id to nombre
                                                    },

                                                chatsFijadosIniciales =
                                                    chatsFijados,
                                                    chatsFijadosIniciales = chatsFijados,

                                                alCambiarAnclaje = {
                                                        id, fijado ->
                                                    alCambiarAnclaje = { id, fijado ->

                                                        chatsFijados =
                                                            if (fijado) {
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
                                                alRealizarVenta = {
                                                    mostrandoVenta = true
                                                },

                                                alAbrirInventario = {
                                                    pantallaInventario =
                                                        "inventario"
                                                },

                                                alAbrirHistorial = {
                                                    pantallaInventario =
                                                        "historial"
                                                },

                                                alCambiarSeccion = { seccion ->
                                                    seccionActual = seccion
                                                }
                                            )
                                        }
                                            "Inicio" -> {

                                                InicioScreen(
                                                    alRealizarVenta = {
                                                        mostrandoVenta = true
                                                    },
                                                    alCambiarSeccion = { seccion ->
                                                        seccionActual = seccion
                                                    }
                                                )
                                            }

                                        "Estadísticas" -> {
                                            PantallaProvisional(
                                                titulo =
                                                    "Estadísticas avanzadas",
                                                seccion = "Estadísticas",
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
                            }
                        }
                    }
                }
            }
        }
    }
}

// =====================================
// PANTALLA PROVISIONAL ORIGINAL
// =====================================

@Composable
private fun PantallaProvisional(
    titulo: String,
    seccion: String,
    alCambiarSeccion: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = titulo,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0057CE)
            )
        }

        NavegacionInferior(
            seccionSeleccionada = seccion,
            alCambiarSeccion = alCambiarSeccion
        )
    }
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
                                } // <--- AQUÍ TERMINA EL WHEN DE LA CAPA 1

                                // CAPA 2 (ENCIMA): El botón flotante de Belu-guIA
                                // Solo se dibuja si estamos en las pestañas principales
                                val enVistaPrincipal = !mostrandoVenta &&
                                        !mostrandoBeluguia &&
                                        chatActual == null &&
                                        opcionActual == null

                                if (enVistaPrincipal) {
                                    BeluguiaFloatingButton(
                                        onOpenChat = {
                                            mostrandoBeluguia = true
                                        }
                                    )
                                }

                            } // <--- Cierra el box
                        } // <--- Cierra el when exterior
                    } // <--- Cierra Surface
                } // <--- Cierra Mi_pequeno_emprendedorTheme
            } // <--- Cierra setContent
        } // <--- Cierra onCreate
    } // <--- Cierra class MainActivity

// =====================================
// PANTALLA SECUNDARIA ORIGINAL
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
                .padding(
                    horizontal = 12.dp,
                    vertical = 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = alVolver) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Color.White
                )
            }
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
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(onClick = alVolver) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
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
}
