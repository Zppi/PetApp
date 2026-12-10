package com.example.api.data.repository

import com.example.api.data.ApiResult
import com.example.api.data.model.PetKind
import com.example.api.data.remote.PokeApiService
import com.example.api.data.remote.dto.PetRequest
import com.example.api.data.remote.dto.UpdatePetRequest
import com.example.api.data.safeApiCall
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface PetChange{
    data object Saved: PetChange
    data class Released(val kind: PetKind, val id: Int) : PetChange
}

class PetRepository(private val api: PokeApiService){
    private val _changes = MutableSharedFlow<PetChange>(extraBufferCapacity = 1)
    val changes: SharedFlow<PetChange> = _changes.asSharedFlow()

    suspend fun getMyPets(kind: PetKind, page: Int = 1) =
        safeApiCall { api.getMyPets(kind.path, page) }

    suspend fun getPet(kind: PetKind, id: Int) =
        safeApiCall { api.getPet(kind.path, id).data }

    suspend fun create(kind: PetKind, body: PetRequest) =
        safeApiCall { api.createPet(kind.path, body).data }
            .also { if (it is ApiResult.Success) _changes.tryEmit(PetChange.Saved) }

    suspend fun update(kind: PetKind, id: Int, body: UpdatePetRequest) =
        safeApiCall { api.updatePet(kind.path, id, body).data }
            .also { if (it is ApiResult.Success) _changes.tryEmit(PetChange.Saved) }

    suspend fun delete(kind: PetKind, id: Int) =
        safeApiCall { api.deletePet(kind.path, id) }
            .also { if (it is ApiResult.Success) _changes.tryEmit(PetChange.Released(kind, id)) }
}