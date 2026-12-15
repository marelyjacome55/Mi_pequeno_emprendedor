package com.example.mi_pequeno_emprendedor.feature.inventario.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InventarioValidatorTest {

    @Test
    fun precioEnteroSoloAceptaEnterosNoNegativos() {
        assertEquals(10, InventarioValidator.precioEntero(10.0))
        assertNull(InventarioValidator.precioEntero(-1.0))
        assertNull(InventarioValidator.precioEntero(1.5))
        assertNull(InventarioValidator.precioEntero(Double.NaN))
    }

    @Test
    fun validaCarpetas() {
        assertEquals("Nombre de carpeta inválido.", InventarioValidator.validarCarpeta(" ", emptyList()))
        assertEquals("Esta carpeta ya existe.", InventarioValidator.validarCarpeta("Todos los productos", emptyList()))
        assertNull(InventarioValidator.validarCarpeta("Bebidas", listOf("Snacks")))
    }

    @Test
    fun validaNuevoProducto() {
        assertNull(
            InventarioValidator.validarNuevoProducto(
                nombre = "Café",
                presentacion = "500g",
                carpeta = "Bebidas",
                compra = 100,
                venta = 150,
                existencias = 3,
                carpetas = listOf("Bebidas")
            )
        )
        assertEquals(
            "Verifica los datos. Los precios deben ser pesos enteros.",
            InventarioValidator.validarNuevoProducto(
                nombre = "Café",
                presentacion = "500g",
                carpeta = "Otra",
                compra = 100,
                venta = 150,
                existencias = 3,
                carpetas = listOf("Bebidas")
            )
        )
    }

    @Test
    fun validaMovimiento() {
        assertNull(InventarioValidator.validarMovimiento(1, 2, "entrada"))
        assertNull(InventarioValidator.validarMovimiento(1, -2, "baja"))
        assertNull(InventarioValidator.validarMovimiento(1, 1, "ajuste"))
        assertEquals("Movimiento inválido.", InventarioValidator.validarMovimiento(1, 0, "entrada"))
        assertEquals("Movimiento inválido.", InventarioValidator.validarMovimiento(1, 2, "ajuste"))
    }
}
