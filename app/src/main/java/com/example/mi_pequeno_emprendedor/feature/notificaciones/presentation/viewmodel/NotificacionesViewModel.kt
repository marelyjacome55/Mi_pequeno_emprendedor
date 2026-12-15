package com.example.mi_pequeno_emprendedor.feature.notificaciones.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mi_pequeno_emprendedor.core.di.AppContainer
import com.example.mi_pequeno_emprendedor.data.notificaciones.Notificacion
import com.example.mi_pequeno_emprendedor.data.notificaciones.NotificacionesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotificacionesUiState(
    val notificaciones: List<Notificacion> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null
)

class NotificacionesViewModel(
    private val repositorio: NotificacionesRepository = AppContainer.notificacionesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificacionesUiState())
    val uiState: StateFlow<NotificacionesUiState> = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val notificaciones = repositorio.obtenerNotificaciones()
                _uiState.update {
                    it.copy(notificaciones = notificaciones, cargando = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = "No se pudieron cargar las notificaciones."
                    )
                }
            }
        }
    }
}
