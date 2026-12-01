
package com.example.mi_pequeno_emprendedor.feature.inventario.presentation.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mi_pequeno_emprendedor.feature.inventario.data.repository.InventarioRepository
import com.example.mi_pequeno_emprendedor.feature.inventario.domain.model.MovimientoInventario
import com.example.mi_pequeno_emprendedor.feature.inventario.domain.model.Producto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class InventarioViewModel(
    private val repository: InventarioRepository = InventarioRepository()
) : ViewModel() {

    val carpetas = mutableStateListOf<String>()
    val productos = mutableStateListOf<Producto>()
    val movimientos = mutableStateListOf<MovimientoInventario>()

    var cargando by mutableStateOf(false)
        private set

    var creandoCarpeta by mutableStateOf(false)
        private set

    var guardandoProducto by mutableStateOf(false)
        private set

    var realizandoMovimiento by mutableStateOf(false)
        private set

    var errorCarga by mutableStateOf<String?>(null)
        private set

    var errorCarpeta by mutableStateOf<String?>(null)
        private set

    var errorProducto by mutableStateOf<String?>(null)
        private set

    var errorMovimiento by mutableStateOf<String?>(null)
        private set

    // Los datos se cargan cuando el usuario
    // entra a la pantalla de Inventario.
    fun cargarInventario() {
        if (cargando) return

        viewModelScope.launch {
            cargando = true
            errorCarga = null

            var errorEnCarpetas = false
            var errorEnProductos = false

            try {
                try {
                    val nuevasCarpetas = repository.obtenerCarpetas()
                    carpetas.clear()
                    carpetas.addAll(nuevasCarpetas)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    errorEnCarpetas = true
                    Log.e(
                        "InventarioViewModel",
                        "Error cargando carpetas",
                        e
                    )
                }

                try {
                    actualizarProductos()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    errorEnProductos = true
                    Log.e(
                        "InventarioViewModel",
                        "Error cargando productos",
                        e
                    )
                }

                errorCarga = when {
                    errorEnCarpetas && errorEnProductos ->
                        "No se pudieron cargar las carpetas ni los productos."

                    errorEnCarpetas ->
                        "No se pudieron cargar las carpetas."

                    errorEnProductos ->
                        "Las carpetas se cargaron, pero no los productos."

                    else -> null
                }

            } finally {
                cargando = false
            }
        }
    }

    private suspend fun actualizarProductos() {
        val nuevosProductos = repository.obtenerProductos()

        productos.clear()
        productos.addAll(nuevosProductos)

        errorCarga = null
    }

    suspend fun agregarCarpeta(nombre: String): Boolean {
        val limpio = nombre.trim()

        if (creandoCarpeta) return false

        if (limpio.isBlank() || limpio.length > 80) {
            errorCarpeta = "Nombre de carpeta inválido."
            return false
        }

        if (
            limpio.equals("Todos los productos", true) ||
            carpetas.any { it.equals(limpio, true) }
        ) {
            errorCarpeta = "Esta carpeta ya existe."
            return false
        }

        creandoCarpeta = true
        errorCarpeta = null

        return try {
            repository.crearCarpeta(limpio)

            val nuevasCarpetas = repository.obtenerCarpetas()
            carpetas.clear()
            carpetas.addAll(nuevasCarpetas)

            val confirmada = nuevasCarpetas.any {
                it.equals(limpio, true)
            }

            if (!confirmada) {
                errorCarpeta = "No se pudo confirmar la carpeta."
            }

            confirmada

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "InventarioViewModel",
                "Error creando carpeta",
                e
            )
            errorCarpeta =
                "No se pudo guardar la carpeta en Supabase."
            false
        } finally {
            creandoCarpeta = false
        }
    }

    fun limpiarErrorCarpeta() {
        errorCarpeta = null
    }

    fun limpiarErrorProducto() {
        errorProducto = null
    }

    fun limpiarErrorMovimiento() {
        errorMovimiento = null
    }

    private fun precioEntero(valor: Double): Int? {
        if (
            !valor.isFinite() ||
            valor < 0 ||
            valor > Int.MAX_VALUE.toDouble() ||
            valor % 1.0 != 0.0
        ) {
            return null
        }

        return valor.toInt()
    }

    suspend fun crearProductoRemoto(
        nombre: String,
        presentacion: String,
        carpeta: String,
        precioCompra: Double,
        precioVenta: Double,
        existencias: Int
    ): Boolean {
        if (guardandoProducto) return false

        val compra = precioEntero(precioCompra)
        val venta = precioEntero(precioVenta)

        if (
            nombre.isBlank() ||
            nombre.trim().length > 150 ||
            presentacion.isBlank() ||
            presentacion.trim().length > 150 ||
            carpeta.isBlank() ||
            compra == null ||
            venta == null ||
            existencias < 0 ||
            carpetas.none { it.equals(carpeta, true) }
        ) {
            errorProducto =
                "Verifica los datos. Los precios deben ser pesos enteros."
            return false
        }

        guardandoProducto = true
        errorProducto = null

        return try {
            repository.crearProducto(
                nombre = nombre,
                presentacion = presentacion,
                carpeta = carpeta,
                precioCompra = compra,
                precioVenta = venta,
                existencias = existencias
            )

            recargarProductosDespuesDeGuardar()
            true

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "InventarioViewModel",
                "Error creando producto",
                e
            )
            errorProducto =
                "No se pudo guardar el producto en Supabase."
            false

        } finally {
            guardandoProducto = false
        }
    }

    // NUEVO: editar nombre, presentación y precios.
    suspend fun editarProductoRemoto(
        id: Int,
        nombre: String,
        presentacion: String,
        precioCompra: Double,
        precioVenta: Double
    ): Boolean {
        if (guardandoProducto) return false

        val compra = precioEntero(precioCompra)
        val venta = precioEntero(precioVenta)

        if (
            id <= 0 ||
            nombre.isBlank() ||
            nombre.trim().length > 150 ||
            presentacion.isBlank() ||
            presentacion.trim().length > 150 ||
            compra == null ||
            venta == null
        ) {
            errorProducto =
                "Revisa los datos. Los precios deben ser pesos enteros."
            return false
        }

        guardandoProducto = true
        errorProducto = null

        return try {
            repository.editarProducto(
                id = id,
                nombre = nombre,
                presentacion = presentacion,
                precioCompra = compra,
                precioVenta = venta
            )

            recargarProductosDespuesDeGuardar()
            true

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "InventarioViewModel",
                "Error editando producto",
                e
            )
            errorProducto =
                "No se pudo editar el producto en Supabase."
            false
        } finally {
            guardandoProducto = false
        }
    }

    // NUEVO: registrar entrada, baja o ajuste.
    suspend fun ajustarStockRemoto(
        id: Int,
        diferencia: Int,
        motivo: String
    ): Boolean {
        if (realizandoMovimiento) return false

        if (
            id <= 0 ||
            diferencia == 0 ||
            motivo !in listOf("entrada", "baja", "ajuste") ||
            (motivo == "entrada" && diferencia < 0) ||
            (motivo == "baja" && diferencia > 0) ||
            (motivo == "ajuste" &&
                    diferencia != 1 && diferencia != -1)
        ) {
            errorMovimiento = "Movimiento inválido."
            return false
        }

        realizandoMovimiento = true
        errorMovimiento = null

        return try {
            repository.ajustarStock(
                id = id,
                diferencia = diferencia,
                motivo = motivo
            )

            recargarProductosDespuesDeGuardar()
            true

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "InventarioViewModel",
                "Error ajustando existencias",
                e
            )

            errorMovimiento =
                "No se pudo actualizar el stock. Comprueba las existencias e inténtalo de nuevo."
            false

        } finally {
            realizandoMovimiento = false
        }
    }

    private suspend fun recargarProductosDespuesDeGuardar() {
        try {
            actualizarProductos()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "InventarioViewModel",
                "Guardado confirmado, pero falló la recarga",
                e
            )

            errorCarga =
                "El cambio se guardó, pero no se pudo actualizar la lista. Vuelve a Inventario y pulsa Reintentar."
        }
    }

    val productosActivos: Int
        get() = productos.count { it.existencias > 0 }

    val productosStockBajo: Int
        get() = productos.count { it.existencias in 1..3 }

    val productosAgotados: Int
        get() = productos.count { it.existencias == 0 }

    fun obtenerProducto(id: Int): Producto? {
        return productos.find { it.id == id }
    }

    fun obtenerProductosDeCarpeta(nombre: String): List<Producto> {
        return if (nombre == "Todos los productos") {
            productos.toList()
        } else {
            productos.filter {
                it.carpeta.equals(nombre, ignoreCase = true)
            }
        }
    }

    // Se conservan para que las pantallas existentes
    // continúen compilando durante la integración.
    // No simulan cambios locales.

    fun agregarProducto(
        nombre: String,
        presentacion: String,
        carpeta: String,
        precioCompra: Double,
        precioVenta: Double,
        existencias: Int
    ): Boolean = false

    fun registrarEntrada(id: Int, cantidad: Int): Boolean = false

    fun registrarBaja(id: Int, cantidad: Int): Boolean = false

    fun aumentarUnaUnidad(id: Int): Boolean = false

    fun disminuirUnaUnidad(id: Int): Boolean = false

    fun editarProducto(
        id: Int,
        nombre: String,
        presentacion: String,
        precioCompra: Double,
        precioVenta: Double
    ): Boolean = false
}
