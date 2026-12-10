package com.example.api.data.remote.dto

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val password_confirmation: String,
    val phone: String?
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class PetRequest(
    val nombre: String,
    val raza: String,
    val edad: Int,
    val foto_url: String?
)

data class UpdatePetRequest(
    val nombre: String? = null,
    val raza: String? = null,
    val edad: Int? = null,
    val foto_url: String? = null
)


data class UpdateOwnerRequest(
    val name: String? = null,
    val email: String? = null,
    val phone: String? = null
)