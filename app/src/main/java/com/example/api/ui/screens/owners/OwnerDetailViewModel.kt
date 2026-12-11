package com.example.api.ui.screens.owners

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.api.PetApp
import com.example.api.UiState
import com.example.api.data.ApiResult
import com.example.api.data.local.TokenManager
import com.example.api.data.remote.dto.OwnerDto
import com.example.api.data.repository.OwnerRepository
import com.example.api.data.repository.PetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class OwnerDetailViewModel(
    private val id: Int,
    private val repository: OwnerRepository,
    private val petRepository: PetRepository,
    private val tokenManager: TokenManager
) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState<OwnerDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<OwnerDto>> = _uiState.asStateFlow()

    private val _isMe = MutableStateFlow(false)
    val isMe: StateFlow<Boolean> = _isMe.asStateFlow()

    init {
        load()
        viewModelScope.launch {
            petRepository.changes.collect { load() }
        }
    }

    fun load()
    {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = repository.getOwner(id))
            {
                is ApiResult.Success -> {
                    _isMe.value = result.data.id == tokenManager.getTrainerId()
                    _uiState.value = UiState.Succes(result.data)
                }
                is ApiResult.Error -> {
                    _uiState.value = UiState.Error(result.message, result.code)
                }
            }
        }
    }

    companion object
    {
        fun factory(id: Int) = viewModelFactory {
            initializer {
                val app =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PetApp
                OwnerDetailViewModel(
                    id,
                    app.container.ownerRepository,
                    app.container.petRepository,
                    app.container.tokenManager
                )
            }
        }
    }
}
