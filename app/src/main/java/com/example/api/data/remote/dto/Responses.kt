package com.example.api.data.remote.dto

data class OwnerDto(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String?,
    val dogs_count: Int?,
    val cats_count: Int?,
    val dogs: List<PetDto>?,
    val cats: List<PetDto>?,
    val created_at: String?
)

data class PetDto(
    val id: Int,
    val owner_id: Int,
    val nombre: String,
    val raza: String,
    val edad: Int,
    val foto_url: String?,
    val owner: OwnerDto?,
    val created_at: String?
)

data class AuthResponse(
    val access_token: String,
    val token_type: String,
    val owner: OwnerDto
)

data class DataResponse<T>(val data: T)

data class PageResponse<T>(val data: List<T>, val meta: PageMeta)


data class PageMeta(
    val current_page: Int,
    val last_page: Int,
    val total: Int
)

data class ApiErrorResponse(
    val message: String,
    val errors: Map<String, List<String>>? = null
)

data class MessageResponse(val message: String)
