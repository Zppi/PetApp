package com.example.api.ui.screens.pets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.api.PetApp
import com.example.api.data.ApiResult
import com.example.api.data.model.PetKind
import com.example.api.data.remote.dto.PetRequest
import com.example.api.data.repository.PetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class PetFormState(
    val kind: PetKind,
    val nombre: String = "",
    val raza: String = "",
    val edad: String = "",
    val fotoUrl: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val savedId: Int? = null
)

class PetFormViewModel(initialKind: PetKind, private val repository: PetRepository): ViewModel()
{
    private val _uiState = MutableStateFlow(PetFormState(kind = initialKind))
    val uiState: StateFlow<PetFormState> = _uiState.asStateFlow()

    fun onKindChange(value: PetKind)
    {
        _uiState.update { it.copy(kind = value) }
    }

    fun onNombreChange(value: String) {
        _uiState.update { it.copy(nombre = value, fieldErrors = it.fieldErrors - "nombre") }
    }

    fun onRazaChange(value: String) {
        _uiState.update { it.copy(raza = value, fieldErrors = it.fieldErrors - "raza") }
    }

    fun onEdadChange(value: String) {
        val limpio = value.filter { c -> c.isDigit() }.take(2)
        _uiState.update { it.copy(edad = limpio, fieldErrors = it.fieldErrors - "edad") }
    }

    fun onFotoUrlChange(value: String) {
        _uiState.update { it.copy(fotoUrl = value, fieldErrors = it.fieldErrors - "foto_url") }
    }

    fun save()
    {
        val s = _uiState.value
        if (s.isLoading) return
        val errores = validarMascota(s.nombre, s.raza, s.edad, s.fotoUrl)
        if (errores.isNotEmpty())
        {
            _uiState.update { it.copy(fieldErrors = errores) }
            return
        }

        viewModelScope.launch{
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val body = PetRequest(
                nombre = s.nombre.trim(),
                raza = s.raza.trim(),
                edad = s.edad.toInt(),
                foto_url = s.fotoUrl.trim().ifBlank { null }
            )
            when (val result = repository.create(s.kind, body)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, savedId = result.data.id) }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.message,
                        fieldErrors = result.fieldError.mapValues { entry -> entry.value.firstOrNull().orEmpty() }
                    )
                }
            }
        }
    }

    companion object {
        fun factory(kind: PetKind) = viewModelFactory {
            initializer {
                val app =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PetApp
                PetFormViewModel(kind, app.container.petRepository)
            }
        }
    }
}

fun validarMascota(nombre: String, raza: String, edad: String, fotoUrl: String) : Map<String, String> = buildMap {
        if (nombre.isBlank()) put("nombre", "El nombre es obligatorio")
        else if (nombre.trim().length > 50) put("nombre", "Máximo 50 caracteres")
        if (raza.isBlank()) put("raza", "La raza es obligatoria")
        else if (raza.trim().length > 50) put("raza", "Máximo 50 caracteres")
        val e = edad.toIntOrNull()
        if (e == null || e !in 0..30) put("edad", "Escribe una edad entre 0 y 30")
        if (fotoUrl.isNotBlank() && !fotoUrl.trim().startsWith("http")) {
            put("foto_url", "Debe ser una URL que empiece con http")
        }
}








