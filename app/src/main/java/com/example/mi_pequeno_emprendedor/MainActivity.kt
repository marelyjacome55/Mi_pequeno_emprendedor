
package com.example.mi_pequeno_emprendedor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

import androidx.lifecycle.ViewModelProvider

import com.example.mi_pequeno_emprendedor.data.auth.AuthRepository

import com.example.mi_pequeno_emprendedor.feature.inicio.presentation.screens.InicioScreen
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.screens.InventarioScreen
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.screens.CarpetaScreen
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.screens.DetalleProductoScreen
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.viewmodel.InventarioViewModel
import com.example.mi_pequeno_emprendedor.feature.historial.presentation.screens.HistorialScreen

import com.example.mi_pequeno_emprendedor.ui.login.LoginScreen
import com.example.mi_pequeno_emprendedor.ui.registro.RegistroScreen
import com.example.mi_pequeno_emprendedor.ui.venta.VentaScreen
import com.example.mi_pequeno_emprendedor.ui.theme.Mi_pequeno_emprendedorTheme

// ==========================================
// ACTIVIDAD PRINCIPAL
// ==========================================

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val inventarioViewModel = ViewModelProvider(this)[
            InventarioViewModel::class.java
        ]

        setContent {
            Mi_pequeno_emprendedorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {
                    AplicacionPrincipal(
                        inventarioViewModel = inventarioViewModel
                    )
                }
            }
        }
    }
}

// ==========================================
// AUTENTICACION Y ACCESO A LA APP
// ==========================================

@Composable
private fun AplicacionPrincipal(
    inventarioViewModel: InventarioViewModel
) {
    val authRepository = remember {
        AuthRepository()
    }

    var pantallaAutenticacion by remember {
        mutableStateOf("cargando")
    }

    // Comprueba si ya existe una sesion de Supabase.
    LaunchedEffect(Unit) {
        pantallaAutenticacion = try {
            if (authRepository.haySesionActiva()) {
                "app"
            } else {
                "login"
            }
        } catch (e: Exception) {
            "login"
        }
    }

    BackHandler(
        enabled = pantallaAutenticacion == "registro"
    ) {
        pantallaAutenticacion = "login"
    }

    when (pantallaAutenticacion) {

        // =====================================
        // COMPROBANDO SESION
        // =====================================

        "cargando" -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color(0xFF0066E8)
                )
            }
        }

        // =====================================
        // INICIAR SESION
        // =====================================

        "login" -> {
            LoginScreen(
                onIniciado = {
                    pantallaAutenticacion = "app"
                },

                onRegistrarse = {
                    pantallaAutenticacion = "registro"
                }
            )
        }

        // =====================================
        // REGISTRARSE
        // =====================================

        "registro" -> {
            RegistroScreen(
                onRegistrado = {
                    pantallaAutenticacion = "app"
                }
            )
        }

        // =====================================
        // APLICACION AUTENTICADA
        // =====================================

        "app" -> {
            NavegacionTemporal(
                inventarioViewModel = inventarioViewModel
            )
        }
    }
}

// ==========================================
// NAVEGACION ENTRE MODULOS
// ==========================================

@Composable
private fun NavegacionTemporal(
    inventarioViewModel: InventarioViewModel
) {
    var pantallaActual by rememberSaveable {
        mutableStateOf("inicio")
    }

    var carpetaSeleccionada by rememberSaveable {
        mutableStateOf("")
    }

    var productoSeleccionadoId by rememberSaveable {
        mutableIntStateOf(0)
    }

    var origenDetalle by rememberSaveable {
        mutableStateOf("carpeta")
    }

    // =====================================
    // BOTON ATRAS
    // =====================================

    BackHandler(
        enabled = pantallaActual != "inicio"
    ) {
        pantallaActual = when (pantallaActual) {
            "venta" -> "inicio"
            "detalleProducto" -> origenDetalle
            "carpeta" -> "inventario"
            "inventario" -> "inicio"
            "historial" -> "inicio"
            else -> "inicio"
        }
    }

    // =====================================
    // PANTALLAS
    // =====================================

    when (pantallaActual) {

        // =====================================
        // INICIO
        // =====================================

        "inicio" -> {
            InicioScreen(
                alAbrirInventario = {
                    pantallaActual = "inventario"
                },

                alAbrirHistorial = {
                    pantallaActual = "historial"
                },

                alVerTodasActividades = {
                    pantallaActual = "historial"
                },

                alRealizarVenta = {
                    pantallaActual = "venta"
                },

                // Muestra el indicador de deslizamiento.
                ventasDisponibles = true,

                alCambiarSeccion = { seccion ->
                    if (seccion == "Inicio") {
                        pantallaActual = "inicio"
                    }
                }
            )
        }

        // =====================================
        // VENTAS
        // =====================================

        "venta" -> {
            VentaScreen(
                onCerrar = {
                    pantallaActual = "inicio"
                }
            )
        }

        // =====================================
        // INVENTARIO
        // =====================================

        "inventario" -> {
            InventarioScreen(
                inventarioViewModel = inventarioViewModel,

                alAbrirCarpeta = { nombre ->
                    carpetaSeleccionada = nombre
                    pantallaActual = "carpeta"
                },

                alCambiarSeccion = { seccion ->
                    if (seccion == "Inicio") {
                        pantallaActual = "inicio"
                    }
                }
            )
        }

        // =====================================
        // CARPETAS DE INVENTARIO
        // =====================================

        "carpeta" -> {
            CarpetaScreen(
                nombreCarpeta = carpetaSeleccionada,

                inventarioViewModel = inventarioViewModel,

                alVolver = {
                    pantallaActual = "inventario"
                },

                alAbrirProducto = { idProducto ->
                    productoSeleccionadoId = idProducto
                    origenDetalle = "carpeta"
                    pantallaActual = "detalleProducto"
                },

                alCambiarSeccion = { seccion ->
                    if (seccion == "Inicio") {
                        pantallaActual = "inicio"
                    }
                }
            )
        }

        // =====================================
        // HISTORIAL
        // =====================================

        "historial" -> {
            HistorialScreen(
                inventarioViewModel = inventarioViewModel,

                alVolver = {
                    pantallaActual = "inicio"
                },

                alAbrirProducto = { idProducto ->
                    productoSeleccionadoId = idProducto
                    origenDetalle = "historial"
                    pantallaActual = "detalleProducto"
                },

                alCambiarSeccion = { seccion ->
                    if (seccion == "Inicio") {
                        pantallaActual = "inicio"
                    }
                }
            )
        }

        // =====================================
        // DETALLE DE PRODUCTO
        // =====================================

        "detalleProducto" -> {
            DetalleProductoScreen(
                productoId = productoSeleccionadoId,

                inventarioViewModel = inventarioViewModel,

                alVolver = {
                    pantallaActual = origenDetalle
                },

                alCambiarSeccion = { seccion ->
                    if (seccion == "Inicio") {
                        pantallaActual = "inicio"
                    }
                }
            )
        }

        // =====================================
        // PANTALLA PREDETERMINADA
        // =====================================

        else -> {
            InicioScreen(
                alAbrirInventario = {
                    pantallaActual = "inventario"
                },

                alAbrirHistorial = {
                    pantallaActual = "historial"
                },

                alVerTodasActividades = {
                    pantallaActual = "historial"
                },

                alRealizarVenta = {
                    pantallaActual = "venta"
                },

                ventasDisponibles = true,

                alCambiarSeccion = { seccion ->
                    if (seccion == "Inicio") {
                        pantallaActual = "inicio"
                    }
                }
            )
        }
    }
}
