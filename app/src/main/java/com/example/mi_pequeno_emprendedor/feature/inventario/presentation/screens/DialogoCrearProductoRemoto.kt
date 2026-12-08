
package com.example.mi_pequeno_emprendedor.feature.inventario.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.viewmodel.InventarioViewModel
import kotlinx.coroutines.launch

@Composable
fun DialogoCrearProductoRemoto(
    carpeta: String,
    inventarioViewModel: InventarioViewModel,
    alCerrar: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var presentacion by remember { mutableStateOf("") }
    var precioCompra by remember { mutableStateOf("") }
    var precioVenta by remember { mutableStateOf("") }
    var existencias by remember { mutableStateOf("") }

    var carpetaElegida by remember(carpeta) {
        mutableStateOf(
            if (carpeta == "Todos los productos") {
                inventarioViewModel.carpetas.firstOrNull().orEmpty()
            } else {
                carpeta
            }
        )
    }

    var mostrarCarpetas by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    val compra = precioCompra.toDoubleOrNull()
    val venta = precioVenta.toDoubleOrNull()
    val cantidad = existencias.toIntOrNull()

    val valido =
        nombre.isNotBlank() &&
                presentacion.isNotBlank() &&
                nombre.trim().length <= 150 &&
                presentacion.trim().length <= 150 &&
                compra != null &&
                compra.isFinite() &&
                compra >= 0 &&
                compra <= Int.MAX_VALUE.toDouble() &&
                compra % 1.0 == 0.0 &&
                venta != null &&
                venta.isFinite() &&
                venta >= 0 &&
                venta <= Int.MAX_VALUE.toDouble() &&
                venta % 1.0 == 0.0 &&
                cantidad != null &&
                cantidad >= 0 &&
                carpetaElegida.isNotBlank()

    AlertDialog(
        properties = DialogProperties(decorFitsSystemWindows = false),
        modifier = Modifier.imePadding(),
        onDismissRequest = {
            if (!inventarioViewModel.guardandoProducto) {
                alCerrar()
            }
        },
        title = {
            Text("Nuevo producto")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                if (carpeta == "Todos los productos") {
                    Text("Carpeta")

                    Box {
                        OutlinedButton(
                            enabled =
                                !inventarioViewModel.guardandoProducto,
                            onClick = {
                                mostrarCarpetas = true
                            }
                        ) {
                            Text(
                                carpetaElegida.ifBlank {
                                    "Seleccionar carpeta"
                                }
                            )
                        }

                        DropdownMenu(
                            expanded = mostrarCarpetas,
                            onDismissRequest = {
                                mostrarCarpetas = false
                            }
                        ) {
                            inventarioViewModel.carpetas
                                .forEach { opcion ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(opcion)
                                        },
                                        onClick = {
                                            carpetaElegida = opcion
                                            mostrarCarpetas = false
                                        }
                                    )
                                }
                        }
                    }
                }

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        inventarioViewModel.limpiarErrorProducto()
                    },
                    label = { Text("Nombre") },
                    singleLine = true,
                    enabled = !inventarioViewModel.guardandoProducto
                )

                OutlinedTextField(
                    value = presentacion,
                    onValueChange = {
                        presentacion = it
                        inventarioViewModel.limpiarErrorProducto()
                    },
                    label = { Text("Presentación") },
                    singleLine = true,
                    enabled = !inventarioViewModel.guardandoProducto
                )

                OutlinedTextField(
                    value = precioCompra,
                    onValueChange = {
                        precioCompra = it
                        inventarioViewModel.limpiarErrorProducto()
                    },
                    label = { Text("Precio de compra ($)") },
                    singleLine = true,
                    enabled = !inventarioViewModel.guardandoProducto
                )

                OutlinedTextField(
                    value = precioVenta,
                    onValueChange = {
                        precioVenta = it
                        inventarioViewModel.limpiarErrorProducto()
                    },
                    label = { Text("Precio de venta ($)") },
                    singleLine = true,
                    enabled = !inventarioViewModel.guardandoProducto
                )

                OutlinedTextField(
                    value = existencias,
                    onValueChange = {
                        existencias = it
                        inventarioViewModel.limpiarErrorProducto()
                    },
                    label = { Text("Existencias iniciales") },
                    singleLine = true,
                    enabled = !inventarioViewModel.guardandoProducto
                )

                Text(
                    "Por ahora los precios deben ser cantidades enteras, sin centavos.",
                    style = MaterialTheme.typography.bodySmall
                )

                if (inventarioViewModel.guardandoProducto) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        "Guardando producto en Supabase...",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                inventarioViewModel.errorProducto?.let { error ->
                    Text(
                        text = error,
                        color = Color(0xFFB42318),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled =
                    valido &&
                            !inventarioViewModel.guardandoProducto,
                onClick = {
                    scope.launch {
                        val guardado =
                            inventarioViewModel.crearProductoRemoto(
                                nombre = nombre,
                                presentacion = presentacion,
                                carpeta = carpetaElegida,
                                precioCompra = compra!!,
                                precioVenta = venta!!,
                                existencias = cantidad!!
                            )

                        if (guardado) {
                            alCerrar()
                        }
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(
                enabled = !inventarioViewModel.guardandoProducto,
                onClick = alCerrar
            ) {
                Text("Cancelar")
            }
        }
    )
}
