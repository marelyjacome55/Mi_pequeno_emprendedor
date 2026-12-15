package com.example.mi_pequeno_emprendedor.feature.historial.presentation

import com.example.mi_pequeno_emprendedor.feature.historial.data.repository.RegistroHistorial

val RegistroHistorial.esStock: Boolean
    get() = tipo_cambio == "stock"

val RegistroHistorial.esEntrada: Boolean
    get() = esStock && motivo == "entrada"

val RegistroHistorial.esBaja: Boolean
    get() = esStock && motivo == "baja"

val RegistroHistorial.esAjuste: Boolean
    get() = esStock && !esEntrada && !esBaja

val RegistroHistorial.esCreacion: Boolean
    get() = tipo_cambio == "creacion"

val RegistroHistorial.esEdicion: Boolean
    get() = !esStock && !esCreacion

val RegistroHistorial.titulo: String
    get() = when {
        esEntrada -> "Entrada de mercancía"
        esBaja -> "Baja de mercancía"
        esAjuste -> "Ajuste de inventario"
        esCreacion -> "Producto registrado"
        tipo_cambio == "precio_venta" ->
            "Cambio de precio de venta"
        tipo_cambio == "precio_compra" ->
            "Cambio de precio de compra"
        tipo_cambio == "nombre" ->
            "Cambio de nombre"
        tipo_cambio == "cantidad" ->
            "Cambio de presentación"
        tipo_cambio == "edicion" ->
            "Edición de producto"
        else -> "Modificación de producto"
    }

val RegistroHistorial.descripcionValores: String
    get() {
        val anterior = valor_anterior ?: "Sin dato"
        val nuevo = valor_nuevo ?: "Sin dato"

        return when {
            esCreacion ->
                "Existencias iniciales: $nuevo"

            esStock ->
                "$anterior → $nuevo unidades"

            tipo_cambio == "precio_venta" ||
                    tipo_cambio == "precio_compra" ->
                "$$anterior → $$nuevo"

            else ->
                "$anterior → $nuevo"
        }
    }

val RegistroHistorial.diferenciaStock: Int?
    get() {
        if (!esStock) return null

        val anterior = valor_anterior?.toIntOrNull()
            ?: return null

        val nuevo = valor_nuevo?.toIntOrNull()
            ?: return null

        return nuevo - anterior
    }
