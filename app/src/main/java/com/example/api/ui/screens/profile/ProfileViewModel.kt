package com.example.api.ui.screens.profile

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
import com.example.api.data.remote.dto.UpdateOwnerRequest
import com.example.api.data.repository.AuthRepository
import com.example.api.data.repository.OwnerRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class ProfileState(
    val loadState: UiState<OwnerDto> = UiState.Loading,
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val isSaving: Boolean = false,
    val sessionClosed: Boolean = false
) {
    private val original: OwnerDto?
        get() = when (loadState) {
            is UiState.Succes -> loadState.data
            else -> null
        }

    val changes: UpdateOwnerRequest
        get() {
            val o = original ?: return UpdateOwnerRequest()
            return UpdateOwnerRequest(
                name = name.trim().takeIf { it != o.name },
                email = email.trim().takeIf { it != o.email },
                phone = phone.trim().takeIf { it.isNotEmpty() && it != o.phone }
            )
        }
    val hasChanges: Boolean
        get() = changes.let { it.name != null || it.email != null || it.phone!= null }
}


class ProfileViewModel(
    private val ownerRepository: OwnerRepository,
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileState())
    val uiState: StateFlow<ProfileState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var ownerId: Int? = null
    init { load() }

    fun load()
    {
        viewModelScope.launch {
            _uiState.update { it.copy(loadState = UiState.Loading) }
            val id = tokenManager.getTrainerId()
            if (id == null) {
                _uiState.update { it.copy(sessionClosed = true) }
                return@launch
            }
            ownerId = id
            when (val result = ownerRepository.getOwner(id))
            {
                is ApiResult.Success -> fill(result.data)
                is ApiResult.Error -> _uiState.update {
                    it.copy(loadState = UiState.Error(result.message, result.code))
                }
            }
        }
    }

    private fun fill(owner: OwnerDto)
    {
        _uiState.update {
            it.copy(
                loadState = UiState.Succes(owner),
                name = owner.name,
                email = owner.email,
                phone = owner.phone.orEmpty(),
                fieldErrors = emptyMap()
            )
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, fieldErrors = it.fieldErrors - "name") }
    }
    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, fieldErrors = it.fieldErrors - "email") }
    }
    fun onPhoneChange(value: String) {
        _uiState.update { it.copy(phone = value, fieldErrors = it.fieldErrors - "phone") }
    }

    fun save()
    {
        val s = _uiState.value
        val id = ownerId ?: return
        if (s.isSaving || !s.hasChanges) return
        val errores = buildMap {
            if (s.name.isBlank()) put("name", "El nombre es obligatorio")
            else if (s.name.trim().length > 100) put("name", "Máximo 100 caracteres")
                if (s.email.isBlank() || !s.email.contains("@")) put("email", "Escribe un correo válido")
                if (s.phone.trim().length > 20) put("phone", "Máximo 20 caracteres")
        }
        if (errores.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errores) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            when (val result = ownerRepository.update(id, s.changes))
            {
                is ApiResult.Success -> {
                    fill(result.data)
                    _uiState.update { it.copy(isSaving = false) }
                    _messages.emit("Perfil actualizado")
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            fieldErrors = result.fieldError.mapValues { entry
                                -> entry.value.firstOrNull().orEmpty() }
                        )
                    }
                    if (result.fieldError.isEmpty())
                        _messages.emit(result.message)
                }
            }
        }
    }

    fun logout()
    {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            authRepository.logout()
            _uiState.update { it.copy(sessionClosed = true) }
        }
    }

    fun deleteAccount()
    {
        val id = ownerId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            when (val result = ownerRepository.delete(id))
            {
                is ApiResult.Success -> _uiState.update {
                    it.copy(sessionClosed = true) }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _messages.emit(result.message)
                }
            }
        }
    }

    companion object
    {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PetApp
                ProfileViewModel(
                    app.container.ownerRepository,
                    app.container.authRepository,
                    app.container.tokenManager
                )
            }
        }
    }
}
