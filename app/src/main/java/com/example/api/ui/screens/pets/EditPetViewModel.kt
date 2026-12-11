package com.example.api.ui.screens.pets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.api.PetApp
import com.example.api.UiState
import com.example.api.data.ApiResult
import com.example.api.data.model.PetKind
import com.example.api.data.remote.dto.PetDto
import com.example.api.data.remote.dto.UpdatePetRequest
import com.example.api.data.repository.PetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditPetState(
    val loadState: UiState<PetDto> = UiState.Loading,
    val nombre: String = "",
    val raza: String = "",
    val edad: String = "",
    val fotoUrl: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val saved: Boolean = false
) {
    private val original: PetDto?
        get() = when (loadState) {
            is UiState.Succes -> loadState.data
            else -> null
        }
    val changes: UpdatePetRequest
        get() {
            val o = original ?: return UpdatePetRequest()
            return UpdatePetRequest(
                nombre = nombre.trim().takeIf { it != o.nombre },
                raza = raza.trim().takeIf { it != o.raza },
                edad = edad.toIntOrNull()?.takeIf { it != o.edad },
                foto_url = fotoUrl.trim().takeIf { it.isNotEmpty() && it != o.foto_url }
            )
        }
    val changesCount: Int
        get() = changes.let { listOfNotNull(it.nombre, it.raza, it.edad, it.foto_url).size }
    val hasChanges: Boolean
        get() = changesCount > 0
}

class EditPetViewModel(
    private val kind: PetKind,
    private val id: Int,
    private val repository: PetRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(EditPetState())
    val uiState: StateFlow<EditPetState> = _uiState.asStateFlow()
    init {
        load()
    }
    fun load()
    {
        viewModelScope.launch {
            _uiState.update { it.copy(loadState = UiState.Loading) }
            when (val result = repository.getPet(kind, id))
            {
                is ApiResult.Success -> {
                    val pet = result.data
                    _uiState.update {
                        it.copy(
                            loadState = UiState.Succes(pet),
                            nombre = pet.nombre,
                            raza = pet.raza,
                            edad = pet.edad.toString(),
                            fotoUrl = pet.foto_url.orEmpty()
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(loadState = UiState.Error(result.message, result.code))
                }
            }
        }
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
        if (s.isSaving || !s.hasChanges) return
        val errores = validarMascota(s.nombre, s.raza, s.edad, s.fotoUrl)
        if (errores.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errores) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = repository.update(kind, id, s.changes)) {
                is ApiResult.Success -> _uiState.update { it.copy(isSaving =
                    false, saved = true) }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = result.message,
                        fieldErrors = result.fieldError.mapValues { entry ->
                            entry.value.firstOrNull().orEmpty() }
                    )
                }
            }
        }
    }

    companion object
    {
        fun factory(kind: PetKind, id: Int) = viewModelFactory {
            initializer {
                val app =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PetApp
                EditPetViewModel(kind, id, app.container.petRepository)
            }
        }
    }
}