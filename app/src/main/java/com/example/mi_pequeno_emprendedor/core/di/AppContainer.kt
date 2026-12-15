package com.example.mi_pequeno_emprendedor.core.di

import com.example.mi_pequeno_emprendedor.data.auth.AuthRepository
import com.example.mi_pequeno_emprendedor.data.auth.AuthRepositoryImpl
import com.example.mi_pequeno_emprendedor.data.configuracion.ConfiguracionRepository
import com.example.mi_pequeno_emprendedor.data.configuracion.ConfiguracionRepositoryImpl
import com.example.mi_pequeno_emprendedor.data.inicio.ResumenInicioRepository
import com.example.mi_pequeno_emprendedor.data.inicio.ResumenInicioRepositoryImpl
import com.example.mi_pequeno_emprendedor.data.notificaciones.NotificacionesRepository
import com.example.mi_pequeno_emprendedor.data.notificaciones.NotificacionesRepositoryImpl
import com.example.mi_pequeno_emprendedor.data.onboarding.OnboardingRepository
import com.example.mi_pequeno_emprendedor.data.onboarding.OnboardingRepositoryImpl
import com.example.mi_pequeno_emprendedor.data.repository.NegocioRepository
import com.example.mi_pequeno_emprendedor.data.repository.NegocioRepositoryImpl
import com.example.mi_pequeno_emprendedor.data.repository.UsuarioRepository
import com.example.mi_pequeno_emprendedor.data.repository.UsuarioRepositoryImpl
import com.example.mi_pequeno_emprendedor.data.venta.VentaRepository
import com.example.mi_pequeno_emprendedor.data.venta.VentaRepositoryImpl
import com.example.mi_pequeno_emprendedor.feature.chat.data.ChatRepository
import com.example.mi_pequeno_emprendedor.feature.chat.data.ChatRepositoryImpl
import com.example.mi_pequeno_emprendedor.feature.historial.data.repository.HistorialRepository
import com.example.mi_pequeno_emprendedor.feature.historial.data.repository.HistorialRepositoryImpl
import com.example.mi_pequeno_emprendedor.feature.inventario.data.repository.InventarioRepository
import com.example.mi_pequeno_emprendedor.feature.inventario.data.repository.InventarioRepositoryImpl

object AppContainer {
    val authRepository: AuthRepository by lazy { AuthRepositoryImpl() }
    val onboardingRepository: OnboardingRepository by lazy { OnboardingRepositoryImpl() }
    val ventaRepository: VentaRepository by lazy { VentaRepositoryImpl() }
    val inventarioRepository: InventarioRepository by lazy { InventarioRepositoryImpl() }
    val historialRepository: HistorialRepository by lazy { HistorialRepositoryImpl() }
    val chatRepository: ChatRepository by lazy { ChatRepositoryImpl() }
    val negocioRepository: NegocioRepository by lazy { NegocioRepositoryImpl() }
    val usuarioRepository: UsuarioRepository by lazy { UsuarioRepositoryImpl() }
    val notificacionesRepository: NotificacionesRepository by lazy { NotificacionesRepositoryImpl() }
    val configuracionRepository: ConfiguracionRepository by lazy { ConfiguracionRepositoryImpl() }
    val resumenInicioRepository: ResumenInicioRepository by lazy { ResumenInicioRepositoryImpl() }
}
