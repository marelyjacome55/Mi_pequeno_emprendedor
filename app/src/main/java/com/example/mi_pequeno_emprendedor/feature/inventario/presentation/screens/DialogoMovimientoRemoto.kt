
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
import com.example.mi_pequeno_emprendedor.feature.inventario.domain.model.Producto
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.viewmodel.InventarioViewModel
import kotlinx.coroutines.launch

@Composable
fun DialogoMovimientoRemoto(
    tipo: String,
    productos: List<Producto>,
    inventarioViewModel: InventarioViewModel,
    alCerrar: () -> Unit
) {
    var productoId by remember {
        mutableStateOf(productos.firstOrNull()?.id)
    }
    var cantidadTexto by remember { mutableStateOf("") }
    var desplegado by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val seleccionado = productos.find { it.id == productoId }
    val cantidad = cantidadTexto.toIntOrNull()

    val valido = seleccionado != null &&
            cantidad != null &&
            cantidad > 0 &&
            (tipo == "Entrada" || cantidad <= seleccionado.existencias)

    AlertDialog(
        properties = DialogProperties(decorFitsSystemWindows = false),
        modifier = Modifier.imePadding(),
        onDismissRequest = {
            if (!inventarioViewModel.realizandoMovimiento) {
                alCerrar()
            }
        },
        title = {
            Text(
                if (tipo == "Entrada")
                    "Entrada de mercancía"
                else
                    "Registrar baja"
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Selecciona un producto")

                Box {
                    OutlinedButton(
                        enabled = productos.isNotEmpty() &&
                                !inventarioViewModel.realizandoMovimiento,
                        onClick = { desplegado = true }
                    ) {
                        Text(seleccionado?.nombre ?: "Sin productos")
                    }

                    DropdownMenu(
                        expanded = desplegado,
                        onDismissRequest = { desplegado = false }
                    ) {
                        productos.forEach { producto ->
                            DropdownMenuItem(
                                text = { Text(producto.nombre) },
                                onClick = {
                                    productoId = producto.id
                                    desplegado = false
                                    inventarioViewModel.limpiarErrorMovimiento()
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = cantidadTexto,
                    onValueChange = {
                        cantidadTexto = it
                        inventarioViewModel.limpiarErrorMovimiento()
                    },
                    label = { Text("Cantidad de unidades") },
                    singleLine = true,
                    enabled = !inventarioViewModel.realizandoMovimiento
                )

                if (tipo == "Baja" && seleccionado != null) {
                    Text(
                        "Disponibles: ${seleccionado.existencias}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (inventarioViewModel.realizandoMovimiento) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Guardando movimiento...")
                }

                inventarioViewModel.errorMovimiento?.let { error ->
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
                        !inventarioViewModel.realizandoMovimiento,
                onClick = {
                    val id = productoId ?: return@TextButton
                    val unidades = cantidad ?: return@TextButton

                    scope.launch {
                        val guardado =
                            inventarioViewModel.ajustarStockRemoto(
                                id = id,
                                diferencia = if (tipo == "Entrada")
                                    unidades
                                else
                                    -unidades,
                                motivo = if (tipo == "Entrada")
                                    "entrada"
                                else
                                    "baja"
                            )

                        if (guardado) alCerrar()
                    }
                }
            ) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(
                enabled = !inventarioViewModel.realizandoMovimiento,
                onClick = alCerrar
            ) {
                Text("Cancelar")
            }
        }
    )
}
