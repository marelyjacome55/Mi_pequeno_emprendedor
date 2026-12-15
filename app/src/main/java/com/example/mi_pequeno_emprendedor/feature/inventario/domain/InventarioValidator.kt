package com.example.mi_pequeno_emprendedor.feature.inventario.domain

object InventarioValidator {
    private val MOTIVOS_VALIDOS = listOf("entrada", "baja", "ajuste")

    fun precioEntero(valor: Double): Int? {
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

    fun validarCarpeta(nombre: String, carpetas: List<String>): String? {
        val limpio = nombre.trim()

        return when {
            limpio.isBlank() || limpio.length > 80 ->
                "Nombre de carpeta inválido."

            limpio.equals("Todos los productos", true) ||
                    carpetas.any { it.equals(limpio, true) } ->
                "Esta carpeta ya existe."

            else -> null
        }
    }

    fun validarNuevoProducto(
        nombre: String,
        presentacion: String,
        carpeta: String,
        compra: Int?,
        venta: Int?,
        existencias: Int,
        carpetas: List<String>
    ): String? {
        val invalido =
            nombre.isBlank() ||
                    nombre.trim().length > 150 ||
                    presentacion.isBlank() ||
                    presentacion.trim().length > 150 ||
                    carpeta.isBlank() ||
                    compra == null ||
                    venta == null ||
                    existencias < 0 ||
                    carpetas.none { it.equals(carpeta, true) }

        return if (invalido) {
            "Verifica los datos. Los precios deben ser pesos enteros."
        } else {
            null
        }
    }

    fun validarEdicionProducto(
        id: Int,
        nombre: String,
        presentacion: String,
        compra: Int?,
        venta: Int?
    ): String? {
        val invalido =
            id <= 0 ||
                    nombre.isBlank() ||
                    nombre.trim().length > 150 ||
                    presentacion.isBlank() ||
                    presentacion.trim().length > 150 ||
                    compra == null ||
                    venta == null

        return if (invalido) {
            "Revisa los datos. Los precios deben ser pesos enteros."
        } else {
            null
        }
    }

    fun validarMovimiento(id: Int, diferencia: Int, motivo: String): String? {
        val invalido =
            id <= 0 ||
                    diferencia == 0 ||
                    motivo !in MOTIVOS_VALIDOS ||
                    (motivo == "entrada" && diferencia < 0) ||
                    (motivo == "baja" && diferencia > 0) ||
                    (motivo == "ajuste" &&
                            diferencia != 1 && diferencia != -1)

        return if (invalido) "Movimiento inválido." else null
    }
}
