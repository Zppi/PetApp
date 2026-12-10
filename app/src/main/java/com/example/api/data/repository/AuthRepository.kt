package com.example.api.data.repository

import com.example.api.data.ApiResult
import com.example.api.data.local.TokenManager
import com.example.api.data.remote.PokeApiService
import com.example.api.data.remote.dto.LoginRequest
import com.example.api.data.remote.dto.RegisterRequest
import com.example.api.data.remote.dto.OwnerDto
import com.example.api.data.safeApiCall

class AuthRepository(private val api: PokeApiService, private val session: TokenManager) {

    suspend fun register(
        name: String,
        email: String,
        password: String,
        confirmacion: String,
        phone: String
    ): ApiResult<OwnerDto> {
        val result = safeApiCall {
            api.register(
                RegisterRequest(
                    name,
                    email,
                    password,
                    confirmacion,
                    phone.ifBlank { null })
            )
        }
        return when (result) {
            is ApiResult.Success -> {
                session.saveSession(result.data.access_token, result.data.owner.id)
                ApiResult.Success(result.data.owner)
            }

            is ApiResult.Error -> result
        }
    }

    suspend fun login(email: String, password: String): ApiResult<OwnerDto> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        return when (result) {
            is ApiResult.Success -> {
                session.saveSession(result.data.access_token, result.data.owner.id)
                ApiResult.Success(result.data.owner)
            }

            is ApiResult.Error -> result
        }
    }

    suspend fun logout(): ApiResult<Unit> {
        safeApiCall { api.logout() }
        session.clear()
        return ApiResult.Success(Unit)
    }

}