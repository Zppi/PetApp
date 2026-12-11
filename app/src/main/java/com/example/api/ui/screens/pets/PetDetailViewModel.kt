package com.example.api.ui.screens.pets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.api.PetApp
import com.example.api.UiState
import com.example.api.data.ApiResult
import com.example.api.data.local.TokenManager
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

class PetDetailViewModel(
    private val kind: PetKind,
    private val id: Int,
    private val repository: PetRepository,
    private val tokenManager: TokenManager
) : ViewModel()
{
    private val _uiState = MutableStateFlow<UiState<PetDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<PetDto>> = _uiState.asStateFlow()
    private val _isOwner = MutableStateFlow(false)
    val isOwner: StateFlow<Boolean> = _isOwner.asStateFlow()
    private val _released = MutableStateFlow(false)
    val released: StateFlow<Boolean> = _released.asStateFlow()
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init
    {
        load()
        viewModelScope.launch {
            repository.changes.collect { change ->
                if (change == PetChange.Saved) load()
            }
        }
    }

    fun load()
    {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = repository.getPet(kind, id))
            {
                is ApiResult.Success -> {
                    _isOwner.value = result.data.owner_id == tokenManager.getTrainerId()
                    _uiState.value = UiState.Succes(result.data)
                }
                is ApiResult.Error -> {
                    _uiState.value = UiState.Error(result.message, result.code)
                }
            }
        }
    }

    fun release()
    {
        viewModelScope.launch {
            when (val result = repository.delete(kind, id))
            {
                is ApiResult.Success -> _released.value = true
                is ApiResult.Error -> _messages.emit(result.message)
            }
        }
    }

    companion object
    {
        fun factory(kind: PetKind, id: Int) = viewModelFactory {
            initializer {
                val app =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PetApp
                PetDetailViewModel(kind, id, app.container.petRepository,
                    app.container.tokenManager)
            }
        }
    }
}