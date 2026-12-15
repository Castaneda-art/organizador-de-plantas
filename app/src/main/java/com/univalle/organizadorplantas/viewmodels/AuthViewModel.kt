package com.univalle.organizadorplantas.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.univalle.organizadorplantas.data.local.datastore.UserPreferencesRepository
import com.univalle.organizadorplantas.domain.AuthRules
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de gestionar el registro, inicio y cierre de sesión local con DataStore.
 */
class AuthViewModel(private val preferencesRepository: UserPreferencesRepository) : ViewModel() {

    val isLoggedIn: StateFlow<Boolean?> = preferencesRepository.isLoggedIn
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val userName: StateFlow<String> = preferencesRepository.userName
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ""
        )

    val userEmail: StateFlow<String> = preferencesRepository.userEmail
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ""
        )

    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun limpiarError() {
        _error.value = null
    }

    fun iniciarSesion(correo: String, contrasena: String) {
        if (_cargando.value) return
        val errorCorreo = AuthRules.validarCorreo(correo)
        val errorPass = AuthRules.validarContrasena(contrasena)
        if (errorCorreo != null || errorPass != null) {
            _error.value = errorCorreo ?: errorPass
            return
        }

        _cargando.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val correoGuardado = preferencesRepository.userEmail.first()
                val hashGuardado = preferencesRepository.userPasswordHash.first()
                val correoNormalizado = correo.trim().lowercase()

                when {
                    correoGuardado.isBlank() || hashGuardado.isBlank() -> {
                        _error.value = "No hay ninguna cuenta registrada. Crea una cuenta primero."
                    }
                    correoNormalizado != correoGuardado ||
                        AuthRules.hashContrasena(contrasena) != hashGuardado -> {
                        _error.value = "Correo o contraseña incorrectos."
                    }
                    else -> {
                        preferencesRepository.establecerSesionIniciada(true)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Auth", "Error al iniciar sesión", e)
                _error.value = "No se pudo iniciar sesión. Inténtalo nuevamente."
            } finally {
                _cargando.value = false
            }
        }
    }

    fun registrarCuenta(nombre: String, correo: String, contrasena: String) {
        if (_cargando.value) return
        val errorNombre = AuthRules.validarNombre(nombre)
        val errorCorreo = AuthRules.validarCorreo(correo)
        val errorPass = AuthRules.validarContrasena(contrasena)
        if (errorNombre != null || errorCorreo != null || errorPass != null) {
            _error.value = errorNombre ?: errorCorreo ?: errorPass
            return
        }

        _cargando.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val hash = AuthRules.hashContrasena(contrasena)
                preferencesRepository.registrarCuenta(nombre, correo, hash)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Auth", "Error al registrar cuenta", e)
                _error.value = "No se pudo crear la cuenta. Inténtalo nuevamente."
            } finally {
                _cargando.value = false
            }
        }
    }

    fun cerrarSesion() {
        if (_cargando.value) return
        _cargando.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                preferencesRepository.establecerSesionIniciada(false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Auth", "Error al cerrar sesión", e)
                _error.value = "No se pudo cerrar sesión."
            } finally {
                _cargando.value = false
            }
        }
    }

    fun borrarCuenta() {
        if (_cargando.value) return
        _cargando.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                preferencesRepository.borrarCuenta()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Auth", "Error al borrar cuenta", e)
                _error.value = "No se pudo borrar la cuenta."
            } finally {
                _cargando.value = false
            }
        }
    }

    class Factory(private val repository: UserPreferencesRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                return AuthViewModel(repository) as T
            }
            throw IllegalArgumentException("Clase ViewModel desconocida")
        }
    }
}
