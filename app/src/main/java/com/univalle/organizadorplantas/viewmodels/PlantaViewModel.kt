package com.univalle.organizadorplantas.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.univalle.organizadorplantas.data.local.room.PlantaEntity
import com.univalle.organizadorplantas.data.repository.PlantaRepository
import com.univalle.organizadorplantas.viewmodels.state.PlantasUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import com.univalle.organizadorplantas.domain.PlantaRules
import java.time.LocalDate
import android.util.Log

class PlantaViewModel(private val repository: PlantaRepository) : ViewModel() {

    // 1. Estado Reactivo (StateFlow)
    // Transformamos el Flow<List<PlantaEntity>> del repositorio en nuestro PlantasUiState, 
    // y luego lo convertimos en un StateFlow con stateIn().
    val uiState: StateFlow<PlantasUiState> = repository.todasLasPlantas
        .map { lista ->
            PlantasUiState.Success(lista) as PlantasUiState
        }
        .catch { excepcion ->
            Log.e("Plantas", "Error de lectura", excepcion)
            emit(PlantasUiState.Error("No fue posible cargar las plantas. Vuelve a abrir la aplicación."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PlantasUiState.Loading
        )

    private val _ocupado = MutableStateFlow(false)
    val ocupado = _ocupado.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _mensajes = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val mensajes = _mensajes.asSharedFlow()
    fun limpiarError() { _error.value = null }

    private fun operar(mensaje: String, onSuccess: () -> Unit = {}, accion: suspend () -> Unit) {
        if (_ocupado.value) return
        _ocupado.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                accion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Plantas", "Error de escritura", e)
                val texto = "No se pudo completar la operación. Inténtalo nuevamente."
                _error.value = texto
                _mensajes.emit(texto)
                return@launch
            } finally {
                _ocupado.value = false
            }
            _mensajes.tryEmit(mensaje)
            onSuccess()
        }
    }

    private fun validar(planta: PlantaEntity) {
        require(PlantaRules.errorNombre(planta.nombre) == null)
        require(PlantaRules.errorRiego(planta.diasRiego.toString()) == null)
        require(PlantaRules.errorLuz(planta.nivelLuz) == null)
    }

    fun agregarPlanta(planta: PlantaEntity, onSuccess: () -> Unit = {}) = operar("Planta añadida al jardín", onSuccess) {
        validar(planta)
        repository.insertarPlanta(planta)
    }
    fun actualizarPlanta(planta: PlantaEntity, onSuccess: () -> Unit = {}) = operar("Planta actualizada", onSuccess) {
        validar(planta)
        repository.actualizarPlanta(planta)
    }
    fun eliminarPlanta(planta: PlantaEntity, onSuccess: () -> Unit = {}) = operar("Planta eliminada", onSuccess) {
        repository.eliminarPlanta(planta)
    }
    fun registrarRiego(planta: PlantaEntity, hoy: LocalDate = LocalDate.now()) = operar("Riego registrado para ${planta.nombre}") {
        repository.registrarRiego(planta.id, hoy.toString())
    }

    fun obtenerPlantaPorId(id: Int): Flow<PlantaEntity?> {
        return repository.obtenerPlantaPorId(id)
    }

    fun cargarPlantasDeEjemplo() {
        operar("Plantas de ejemplo añadidas") {
            val ejemplos = listOf(
                PlantaEntity(
                    nombre = "Monstera Deliciosa",
                    especie = "Monstera deliciosa",
                    diasRiego = 7,
                    nivelLuz = "Media"
                ),
                PlantaEntity(
                    nombre = "Lengua de Suegra",
                    especie = "Sansevieria trifasciata",
                    diasRiego = 14,
                    nivelLuz = "Baja"
                ),
                PlantaEntity(
                    nombre = "Pothos Dorado",
                    especie = "Epipremnum aureum",
                    diasRiego = 4,
                    nivelLuz = "Media"
                ),
                PlantaEntity(
                    nombre = "Suculenta Echeveria",
                    especie = "Echeveria elegans",
                    diasRiego = 10,
                    nivelLuz = "Alta"
                ),
                PlantaEntity(
                    nombre = "Ficus Lyrata",
                    especie = "Ficus lyrata",
                    diasRiego = 5,
                    nivelLuz = "Alta"
                )
            )
            repository.insertarPlantas(ejemplos)
        }
    }

    // 3. Inyección del Repositorio Manual (Factory)
    class Factory(private val repository: PlantaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PlantaViewModel::class.java)) {
                return PlantaViewModel(repository) as T
            }
            throw IllegalArgumentException("Clase ViewModel desconocida")
        }
    }
}
