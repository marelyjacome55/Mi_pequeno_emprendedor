package com.example.mi_pequeno_emprendedor.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mi_pequeno_emprendedor.core.di.AppContainer
import com.example.mi_pequeno_emprendedor.data.auth.AuthRepository
import com.example.mi_pequeno_emprendedor.data.auth.CorreoNoConfirmadoException
import com.example.mi_pequeno_emprendedor.data.auth.ResultadoInicioSesion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val nickname: String = "",
    val password: String = "",
    val mostrarPassword: Boolean = false,
    val cargando: Boolean = false,
    val errorNickname: String? = null,
    val errorPassword: String? = null,
    val error: String? = null,
    val correoNoConfirmado: String? = null,
    val correoParaVerificar: String? = null,
    val exito: Boolean = false
)

class LoginViewModel(
    private val repositorio: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onNicknameChange(valor: String) = _uiState.update {
        it.copy(
            nickname = valor.filter { c -> c.isLetterOrDigit() },
            errorNickname = null,
            error = null
        )
    }
    fun onPasswordChange(valor: String) = _uiState.update {
        it.copy(password = valor, errorPassword = null, error = null)
    }
    fun alternarPassword() = _uiState.update { it.copy(mostrarPassword = !it.mostrarPassword) }

    fun consumirExito() = _uiState.update {
        it.copy(exito = false, nickname = "", password = "", error = null)
    }

    fun consumirCorreoNoConfirmado() = _uiState.update {
        it.copy(correoNoConfirmado = null)
    }

    fun consumirCorreoParaVerificar() = _uiState.update {
        it.copy(correoParaVerificar = null)
    }

    fun iniciarSesion() {
        val estado = _uiState.value
        val errorNickname = when {
            estado.nickname.isBlank() -> "Ingresa tu nickname"
            !estado.nickname.all { it.isLetterOrDigit() } -> "Solo letras y números"
            else -> null
        }
        val errorPassword = if (estado.password.isBlank()) "Ingresa tu contraseña" else null
        if (errorNickname != null || errorPassword != null) {
            _uiState.update {
                it.copy(
                    errorNickname = errorNickname,
                    errorPassword = errorPassword,
                    error = null
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                when (
                    val resultado = repositorio.iniciarSesionConCodigo(
                        estado.nickname.trim(),
                        estado.password
                    )
                ) {
                    is ResultadoInicioSesion.SesionIniciada ->
                        _uiState.update { it.copy(cargando = false, exito = true) }

                    is ResultadoInicioSesion.CodigoEnviado ->
                        _uiState.update {
                            it.copy(
                                cargando = false,
                                correoParaVerificar = resultado.correo
                            )
                        }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: CorreoNoConfirmadoException) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = null,
                        correoNoConfirmado = e.correo
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = when (e) {
                            is IllegalArgumentException -> e.message
                                ?: "Nickname o contraseña incorrectos"
                            is IllegalStateException -> e.message
                                ?: "No se pudo iniciar sesión"
                            else -> "Nickname o contraseña incorrectos"
                        }
                    )
                }
            }
        }
    }
}
