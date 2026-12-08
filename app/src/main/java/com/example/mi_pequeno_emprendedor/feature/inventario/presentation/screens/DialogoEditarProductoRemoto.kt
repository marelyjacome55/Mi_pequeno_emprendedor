
package com.example.mi_pequeno_emprendedor.feature.inventario.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.mi_pequeno_emprendedor.feature.inventario.domain.model.Producto
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.viewmodel.InventarioViewModel
import kotlinx.coroutines.launch

@Composable
fun DialogoEditarProductoRemoto(
    producto: Producto,
    inventarioViewModel: InventarioViewModel,
    alCerrar: () -> Unit,
    alGuardado: () -> Unit
) {
    var nombre by remember(producto.id) {
        mutableStateOf(producto.nombre)
    }

    var presentacion by remember(producto.id) {
        mutableStateOf(producto.presentacion)
    }

    var compraTexto by remember(producto.id) {
        mutableStateOf(producto.precioCompra.toInt().toString())
    }

    var ventaTexto by remember(producto.id) {
        mutableStateOf(producto.precioVenta.toInt().toString())
    }

    val compra = compraTexto.toDoubleOrNull()
    val venta = ventaTexto.toDoubleOrNull()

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
                venta % 1.0 == 0.0

    val scope = rememberCoroutineScope()

    AlertDialog(
        properties = DialogProperties(decorFitsSystemWindows = false),
        modifier = Modifier.imePadding(),
        onDismissRequest = {
            if (!inventarioViewModel.guardandoProducto) {
                alCerrar()
            }
        },
        title = { Text("Editar producto") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                    value = compraTexto,
                    onValueChange = {
                        compraTexto = it
                        inventarioViewModel.limpiarErrorProducto()
                    },
                    label = { Text("Precio de compra") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true,
                    enabled = !inventarioViewModel.guardandoProducto
                )

                OutlinedTextField(
                    value = ventaTexto,
                    onValueChange = {
                        ventaTexto = it
                        inventarioViewModel.limpiarErrorProducto()
                    },
                    label = { Text("Precio de venta") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true,
                    enabled = !inventarioViewModel.guardandoProducto
                )

                if (inventarioViewModel.guardandoProducto) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Guardando cambios...")
                }

                inventarioViewModel.errorProducto?.let { error ->
                    Text(
                        error,
                        color = Color(0xFFB42318),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valido &&
                        !inventarioViewModel.guardandoProducto,
                onClick = {
                    scope.launch {
                        val guardado =
                            inventarioViewModel.editarProductoRemoto(
                                id = producto.id,
                                nombre = nombre,
                                presentacion = presentacion,
                                precioCompra = compra!!,
                                precioVenta = venta!!
                            )

                        if (guardado) {
                            alGuardado()
                        }
                    }
                }
            ) {
                Text("Guardar cambios")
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
