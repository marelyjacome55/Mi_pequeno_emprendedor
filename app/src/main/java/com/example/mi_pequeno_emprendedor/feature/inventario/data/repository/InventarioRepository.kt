
package com.example.mi_pequeno_emprendedor.feature.inventario.data.repository

import com.example.mi_pequeno_emprendedor.core.supabase.SupabaseConfig
import com.example.mi_pequeno_emprendedor.feature.inventario.domain.model.Producto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class FilaInventario(
    val id: Long,
    val nombre: String,
    val presentacion: String? = null,
    val carpeta_id: Long,
    val carpeta_nombre: String,
    val precio_compra: Int? = null,
    val precio_venta: Int? = null,
    val existencias: Int? = null,
    val fecha_actualizacion: String? = null
)

@Serializable
private data class FilaCarpeta(
    val carpeta_id: Long,
    val nombre: String
)

interface InventarioRepository {
    suspend fun obtenerProductos(): List<Producto>
    suspend fun obtenerCarpetas(): List<String>
    suspend fun crearCarpeta(nombre: String)
    suspend fun crearProducto(
        nombre: String,
        presentacion: String,
        carpeta: String,
        precioCompra: Int,
        precioVenta: Int,
        existencias: Int
    )
    suspend fun editarProducto(
        id: Int,
        nombre: String,
        presentacion: String,
        precioCompra: Int,
        precioVenta: Int
    )
    suspend fun ajustarStock(
        id: Int,
        diferencia: Int,
        motivo: String
    )
}

class InventarioRepositoryImpl(
    private val cliente: SupabaseClient = SupabaseConfig.client
) : InventarioRepository {

    override suspend fun obtenerProductos(): List<Producto> {
        val filas = cliente.postgrest
            .rpc("mi_inventario_detallado")
            .decodeList<FilaInventario>()

        return filas.map { fila ->
            require(fila.id in 1..Int.MAX_VALUE.toLong()) {
                "Identificador de producto fuera de rango"
            }

            Producto(
                id = fila.id.toInt(),
                nombre = fila.nombre,
                presentacion = fila.presentacion.orEmpty(),
                carpeta = fila.carpeta_nombre,
                precioCompra = (fila.precio_compra ?: 0).toDouble(),
                precioVenta = (fila.precio_venta ?: 0).toDouble(),
                existencias = fila.existencias ?: 0,
                ultimaEntrada = fila.fecha_actualizacion
                    ?: "Sin fecha de actualización"
            )
        }
    }

    override suspend fun obtenerCarpetas(): List<String> {
        return cliente.postgrest
            .rpc("mis_carpetas")
            .decodeList<FilaCarpeta>()
            .map { it.nombre }
    }

    override suspend fun crearCarpeta(nombre: String) {
        cliente.postgrest.rpc(
            "crear_carpeta",
            buildJsonObject {
                put("nombre_carpeta", nombre.trim())
            }
        )
    }

    override suspend fun crearProducto(
        nombre: String,
        presentacion: String,
        carpeta: String,
        precioCompra: Int,
        precioVenta: Int,
        existencias: Int
    ) {
        cliente.postgrest.rpc(
            "crear_producto",
            buildJsonObject {
                put("p_nombre", nombre.trim())
                put("p_presentacion", presentacion.trim())
                put("p_carpeta", carpeta.trim())
                put("p_precio_compra", precioCompra)
                put("p_precio_venta", precioVenta)
                put("p_existencias", existencias)
            }
        )
    }

    // NUEVO: editar información del producto.
    override suspend fun editarProducto(
        id: Int,
        nombre: String,
        presentacion: String,
        precioCompra: Int,
        precioVenta: Int
    ) {
        cliente.postgrest.rpc(
            "editar_producto",
            buildJsonObject {
                put("p_producto_id", id.toLong())
                put("p_nombre", nombre.trim())
                put("p_presentacion", presentacion.trim())
                put("p_precio_compra", precioCompra)
                put("p_precio_venta", precioVenta)
            }
        )
    }

    // NUEVO: entradas, bajas y ajustes.
    override suspend fun ajustarStock(
        id: Int,
        diferencia: Int,
        motivo: String
    ) {
        cliente.postgrest.rpc(
            "ajustar_stock",
            buildJsonObject {
                put("p_producto_id", id.toLong())
                put("p_diferencia", diferencia)
                put("p_motivo", motivo)
            }
        )
    }
}
