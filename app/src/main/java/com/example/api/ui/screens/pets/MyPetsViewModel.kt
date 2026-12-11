package com.example.api.ui.screens.pets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.api.PetApp
import com.example.api.UiState
import com.example.api.data.ApiResult
import com.example.api.data.model.PetKind
import com.example.api.data.remote.dto.PetDto
import com.example.api.data.repository.PetChange
import com.example.api.data.repository.PetRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider

class MyPetsViewModel(private val repository: PetRepository) : ViewModel()
{
    private val _kind = MutableStateFlow(PetKind.DOG)
    val kind: StateFlow<PetKind> = _kind.asStateFlow()

    private val _uiState = MutableStateFlow<UiState<List<PetDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<PetDto>>> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        load()
        viewModelScope.launch {
            repository.changes.collect { change ->
                when (change) {
                    PetChange.Saved -> load()
                    is PetChange.Released -> {
                        val actual = _uiState.value
                        if (change.kind == _kind.value && actual is UiState.Succes) {
                            _uiState.value =
                                UiState.Succes(actual.data.filterNot { it.id == change.id })
                        }
                    }
                }
            }
        }
    }

    fun selectKind(kind: PetKind) {
        if (kind != _kind.value) {
            _kind.value = kind
            load()
        }
    }

    fun load()
    {
        viewModelScope.launch {
            val kind = _kind.value
            _uiState.value = UiState.Loading
            val result = repository.getMyPets(kind)

            if (kind != _kind.value) return@launch
            _uiState.value = when(result) {
                is ApiResult.Success -> UiState.Succes(result.data.data)
                is ApiResult.Error -> UiState.Error(result.message, result.code)
            }
        }
    }

    fun release(pet: PetDto)
    {
        viewModelScope.launch {
            when (val result = repository.delete(_kind.value, pet.id)) {
                is ApiResult.Success -> _messages.emit("${pet.nombre} fue liberado")
                is ApiResult.Error -> _messages.emit(result.message)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PetApp
                MyPetsViewModel(app.container.petRepository)
            }
        }
    }
}