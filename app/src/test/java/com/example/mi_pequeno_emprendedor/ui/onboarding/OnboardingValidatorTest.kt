package com.example.mi_pequeno_emprendedor.ui.onboarding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OnboardingValidatorTest {

    @Test
    fun `clasifica segun el puntaje`() {
        assertEquals(1, clasificarPerfil(4))
        assertEquals(1, clasificarPerfil(6))
        assertEquals(2, clasificarPerfil(7))
        assertEquals(2, clasificarPerfil(9))
        assertEquals(3, clasificarPerfil(10))
        assertEquals(3, clasificarPerfil(12))
    }

    @Test
    fun `valida el nombre del negocio`() {
        assertNull(validarNombreNegocio("Papelería y detalles Mayeyi"))
        assertNull(validarNombreNegocio("Abarrotes & Cía."))
        assertNull(validarNombreNegocio("Café d'Mar"))
        assertEquals("Ingresa el nombre de tu negocio", validarNombreNegocio("   "))
        assertEquals("El nombre es demasiado corto", validarNombreNegocio("A"))
        assertEquals(
            "Solo letras, números y signos como & . , -",
            validarNombreNegocio("Negocio 😀")
        )
    }

    @Test
    fun `nombres y descripciones de perfil`() {
        assertEquals("Mojarra", nombrePerfil(1))
        assertEquals("Beluga", nombrePerfil(2))
        assertEquals("Tiburón", nombrePerfil(3))
        assertEquals("Principiante / Informal", descripcionPerfil(1))
        assertEquals("Crecimiento / Estructurado", descripcionPerfil(2))
        assertEquals("Avanzado / Consolidado", descripcionPerfil(3))
    }

    @Test
    fun `preguntas y rango de puntaje`() {
        assertEquals(4, PREGUNTAS_ONBOARDING.size)
        PREGUNTAS_ONBOARDING.forEach { assertEquals(3, it.opciones.size) }

        val minimo = PREGUNTAS_ONBOARDING.sumOf { pregunta ->
            pregunta.opciones.minOf { it.puntos }
        }
        val maximo = PREGUNTAS_ONBOARDING.sumOf { pregunta ->
            pregunta.opciones.maxOf { it.puntos }
        }
        assertEquals(4, minimo)
        assertEquals(12, maximo)
    }
}
