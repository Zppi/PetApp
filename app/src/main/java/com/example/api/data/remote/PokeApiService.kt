package com.example.api.data.remote

import com.example.api.data.remote.dto.*
import retrofit2.http.*

interface PokeApiService {

    @POST("register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("logout")
    suspend fun logout(): MessageResponse

    // Dueños
    @GET("owners")
    suspend fun getOwners(@Query("page") page: Int = 1): PageResponse<OwnerDto>

    @GET("owners/{id}")
    suspend fun getOwner(@Path("id") id: Int): DataResponse<OwnerDto>

    @PATCH("owners/{id}")
    suspend fun updateOwner(@Path("id") id: Int, @Body body: UpdateOwnerRequest): DataResponse<OwnerDto>

    @DELETE("owners/{id}")
    suspend fun deleteOwner(@Path("id") id: Int): MessageResponse

    // Mascotas: {kind} vale "dogs" o "cats"
    @GET("{kind}")
    suspend fun getMyPets(@Path("kind") kind: String, @Query("page") page: Int = 1): PageResponse<PetDto>

    @POST("{kind}")
    suspend fun createPet(@Path("kind") kind: String, @Body body: PetRequest): DataResponse<PetDto>

    @GET("{kind}/{id}")
    suspend fun getPet(@Path("kind") kind: String, @Path("id") id: Int): DataResponse<PetDto>

    @PATCH("{kind}/{id}")
    suspend fun updatePet(
        @Path("kind") kind: String,
        @Path("id") id: Int,
        @Body body: UpdatePetRequest
    ): DataResponse<PetDto>

    @DELETE("{kind}/{id}")
    suspend fun deletePet(@Path("kind") kind: String, @Path("id") id: Int): MessageResponse
}