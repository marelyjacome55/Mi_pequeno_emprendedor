package com.example.mi_pequeno_emprendedor.feature.configuracion.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mi_pequeno_emprendedor.core.di.AppContainer
import com.example.mi_pequeno_emprendedor.data.configuracion.ConfiguracionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ConfiguracionUiState(
    val notificacionesActivadas: Boolean = true,
    val cargando: Boolean = true,
    val guardando: Boolean = false
)

class ConfiguracionViewModel(
    private val repositorio: ConfiguracionRepository = AppContainer.configuracionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConfiguracionUiState())
    val uiState: StateFlow<ConfiguracionUiState> = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            val activadas = runCatching {
                repositorio.obtenerNotificacionesActivadas()
            }.getOrDefault(true)
            _uiState.update {
                it.copy(notificacionesActivadas = activadas, cargando = false)
            }
        }
    }

    fun cambiarNotificaciones(activa: Boolean) {
        if (_uiState.value.guardando) return
        val anterior = _uiState.value.notificacionesActivadas
        _uiState.update {
            it.copy(notificacionesActivadas = activa, guardando = true)
        }
        viewModelScope.launch {
            try {
                repositorio.actualizarNotificacionesActivadas(activa)
                _uiState.update { it.copy(guardando = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(notificacionesActivadas = anterior, guardando = false)
                }
            }
        }
    }
}
