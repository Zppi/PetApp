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


class OwnersViewModel(
    private val repository: OwnerRepository,
    private val petRepository: PetRepository,
    private val tokenManager: TokenManager
) : ViewModel()
{
    private val _uiState = MutableStateFlow<UiState<List<OwnerDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<OwnerDto>>> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _myId = MutableStateFlow<Int?>(null)
    val myId: StateFlow<Int?> = _myId.asStateFlow()

    init {
        viewModelScope.launch { _myId.value = tokenManager.getTrainerId() }
        load()
        viewModelScope.launch {
            petRepository.changes.collect { fetch(refresh = true) }
        }
    }

    fun load() = fetch(refresh = false)
    fun refresh() = fetch(refresh = true)

    private fun fetch(refresh: Boolean)
    {
        viewModelScope.launch {
            if (refresh) _isRefreshing.value = true else _uiState.value = UiState.Loading
            val todos = mutableListOf<OwnerDto>()
            var page = 1
            var error: ApiResult.Error? = null
            while (page <= 5)
            {
                when (val result = repository.getOwners(page))
                {
                    is ApiResult.Success -> {
                        todos += result.data.data
                        if (page >= result.data.meta.last_page) break
                        page++
                    }
                    is ApiResult.Error -> {
                        error = result
                        break
                    }
                }
            }
            _uiState.value = if (error != null) UiState.Error(error.message, error.code)
            else UiState.Succes(todos)
            _isRefreshing.value = false
        }
    }

    companion object
    {
        val Factory = viewModelFactory {
            initializer {
                val app =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PetApp
                OwnersViewModel(
                    app.container.ownerRepository,
                    app.container.petRepository,
                    app.container.tokenManager
                )
            }
        }
    }
}

