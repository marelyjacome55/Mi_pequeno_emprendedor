package com.example.mi_pequeno_emprendedor.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mi_pequeno_emprendedor.core.di.AppContainer
import com.example.mi_pequeno_emprendedor.data.onboarding.OnboardingRepository
import com.example.mi_pequeno_emprendedor.ui.registro.fechaAIso
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val paso: Int = 0,
    val nombre: String = "",
    val descripcion: String = "",
    val direccion: String = "",
    val fechaCreacion: String = "",
    val puntoVenta: Boolean = false,
    val respuestas: List<Int> = List(PREGUNTAS_ONBOARDING.size) { 0 },
    val errorNombre: String? = null,
    val errorFecha: String? = null,
    val guardando: Boolean = false,
    val errorGeneral: String? = null,
    val exito: Boolean = false
) {
    val puntaje: Int get() = respuestas.sum()
    val clasificacion: Int get() = clasificarPerfil(puntaje)
}

class OnboardingViewModel(
    private val repositorio: OnboardingRepository = AppContainer.onboardingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun consumirExito() = _uiState.update { it.copy(exito = false) }

    fun onNombreChange(valor: String) = _uiState.update {
        it.copy(nombre = valor, errorNombre = null)
    }

    fun onDescripcionChange(valor: String) = _uiState.update { it.copy(descripcion = valor) }

    fun onDireccionChange(valor: String) = _uiState.update { it.copy(direccion = valor) }

    fun onFechaChange(valor: String) = _uiState.update {
        it.copy(fechaCreacion = valor, errorFecha = null)
    }

    fun alternarPuntoVenta() = _uiState.update { it.copy(puntoVenta = !it.puntoVenta) }

    fun seleccionarRespuesta(indice: Int, puntos: Int) = _uiState.update {
        it.copy(
            respuestas = it.respuestas.toMutableList().also { lista -> lista[indice] = puntos }
        )
    }

    fun siguiente() {
        val estado = _uiState.value
        when (estado.paso) {
            0 -> {
                val errorNombre = validarNombreNegocio(estado.nombre)
                val errorFecha = if (estado.fechaCreacion.isBlank()) {
                    null
                } else if (fechaAIso(estado.fechaCreacion) == null) {
                    "Usa una fecha válida dd/mm/aaaa"
                } else {
                    null
                }
                if (errorNombre != null || errorFecha != null) {
                    _uiState.update {
                        it.copy(errorNombre = errorNombre, errorFecha = errorFecha)
                    }
                    return
                }
                _uiState.update { it.copy(paso = 1) }
            }

            in 1..PREGUNTAS_ONBOARDING.size -> {
                if (estado.respuestas[estado.paso - 1] == 0) return
                _uiState.update { it.copy(paso = it.paso + 1) }
            }

            else -> completar()
        }
    }

    fun atras() {
        _uiState.update { if (it.paso > 0) it.copy(paso = it.paso - 1) else it }
    }

    fun completar() {
        val estado = _uiState.value
        if (estado.guardando) return
        val fechaIso = if (estado.fechaCreacion.isBlank()) {
            null
        } else {
            fechaAIso(estado.fechaCreacion) ?: run {
                _uiState.update { it.copy(errorFecha = "Usa una fecha válida dd/mm/aaaa") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, errorGeneral = null) }
            try {
                repositorio.completarOnboarding(
                    nombre = estado.nombre.trim(),
                    descripcion = estado.descripcion.trim(),
                    direccion = estado.direccion.trim(),
                    fechaCreacion = fechaIso,
                    puntoVenta = estado.puntoVenta,
                    clasificacion = estado.clasificacion
                )
                _uiState.update { it.copy(guardando = false, exito = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        guardando = false,
                        errorGeneral = "No se pudo guardar tu negocio. Intenta de nuevo."
                    )
                }
            }
        }
    }
}
