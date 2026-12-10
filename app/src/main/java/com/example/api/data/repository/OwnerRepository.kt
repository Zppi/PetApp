package com.example.api.data.repository

import com.example.api.data.ApiResult
import com.example.api.data.local.TokenManager
import com.example.api.data.remote.PokeApiService
import com.example.api.data.remote.dto.UpdateOwnerRequest
import com.example.api.data.safeApiCall

class OwnerRepository(private val api: PokeApiService, private val session: TokenManager){

    suspend fun getOwners(page: Int = 1) = safeApiCall{api.getOwners(page)}

    suspend fun getOwner(id: Int) = safeApiCall { api.getOwner(id).data }

    suspend fun update(id: Int, body: UpdateOwnerRequest)=
        safeApiCall { api.updateOwner(id, body).data }

    suspend fun delete(id: Int)=
        safeApiCall { api.deleteOwner(id) }
            .also { if (it is ApiResult.Success) session.clear() }


}