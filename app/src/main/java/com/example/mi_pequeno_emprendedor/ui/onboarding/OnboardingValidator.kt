package com.example.mi_pequeno_emprendedor.ui.onboarding

data class OpcionOnboarding(val texto: String, val puntos: Int)

data class PreguntaOnboarding(val texto: String, val opciones: List<OpcionOnboarding>)

val PREGUNTAS_ONBOARDING = listOf(
    PreguntaOnboarding(
        texto = "¿Cómo registras diariamente las ventas de tu negocio y el inventario disponible?",
        opciones = listOf(
            OpcionOnboarding(
                "No suelo anotar en ningún lado; al final del día cuento el efectivo y repongo mercancía cuando veo que ya se acabó.",
                1
            ),
            OpcionOnboarding(
                "Anoto mis ventas en libreta o notas del celular y hago revisiones visuales cada semana para ver qué falta.",
                2
            ),
            OpcionOnboarding(
                "Registro ventas y salidas en Excel o una app, y tengo identificado mi stock mínimo para resurtir a tiempo.",
                3
            )
        )
    ),
    PreguntaOnboarding(
        texto = "Al momento de pagar tus gastos personales (transporte, comida, casa), ¿de dónde sale el dinero?",
        opciones = listOf(
            OpcionOnboarding(
                "Tomo directamente de la caja o de la ganancia del día, a como se vaya necesitando.",
                1
            ),
            OpcionOnboarding(
                "Intento apartar lo del negocio, pero a veces tomo de la caja para emergencias personales.",
                2
            ),
            OpcionOnboarding(
                "Tengo un sueldo o asignación fija y el dinero del negocio se maneja en una cuenta o caja aparte.",
                3
            )
        )
    ),
    PreguntaOnboarding(
        texto = "¿Cómo determinas el precio de tus productos y cuánto necesitas vender al mes?",
        opciones = listOf(
            OpcionOnboarding(
                "Me baso en lo que cobra la competencia o en lo que me parece bien, y vendo lo que se pueda día a día sin una meta fija.",
                1
            ),
            OpcionOnboarding(
                "Le sumo un porcentaje fijo al costo de compra y tengo una cifra mental aproximada para cubrir gastos.",
                2
            ),
            OpcionOnboarding(
                "Calculo materia prima, insumos y costos fijos tanto para fijar precios como para definir mi meta mensual de ganancia.",
                3
            )
        )
    ),
    PreguntaOnboarding(
        texto = "¿Quiénes participan en la operación y venta diaria del negocio?",
        opciones = listOf(
            OpcionOnboarding(
                "Yo hago todo: compras, preparación, ventas y cobro.",
                1
            ),
            OpcionOnboarding(
                "Somos 2 o 3 personas (socios, familiares o ayudantes) repartiéndonos las tareas del día.",
                2
            ),
            OpcionOnboarding(
                "Tengo un equipo con funciones claras y necesito controlar ventas por persona o turno.",
                3
            )
        )
    )
)

/** 1 = Mojarra, 2 = Beluga, 3 = Tiburón (con 4 preguntas el rango es 4 a 12). */
fun clasificarPerfil(puntaje: Int): Int = when {
    puntaje <= 6 -> 1
    puntaje <= 9 -> 2
    else -> 3
}

fun nombrePerfil(clasificacion: Int): String = when (clasificacion) {
    1 -> "Mojarra"
    2 -> "Beluga"
    else -> "Tiburón"
}

fun descripcionPerfil(clasificacion: Int): String = when (clasificacion) {
    1 -> "Principiante / Informal"
    2 -> "Crecimiento / Estructurado"
    else -> "Avanzado / Consolidado"
}

private val REGEX_NOMBRE_NEGOCIO = Regex("^[\\p{L}\\p{N} .,'&\\-]+$")

fun validarNombreNegocio(nombre: String): String? {
    val limpio = nombre.trim()
    return when {
        limpio.isEmpty() -> "Ingresa el nombre de tu negocio"
        limpio.length < 2 -> "El nombre es demasiado corto"
        limpio.length > 80 -> "Máximo 80 caracteres"
        !REGEX_NOMBRE_NEGOCIO.matches(limpio) -> "Solo letras, números y signos como & . , -"
        else -> null
    }
}
