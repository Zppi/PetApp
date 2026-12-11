package com.example.api.ui.navigation

import androidx.navigation3.runtime.NavKey
import com.example.api.data.model.PetKind
import kotlinx.serialization.Serializable

@Serializable data object Splash : NavKey
@Serializable data object Login : NavKey
@Serializable data object Register : NavKey

// Mascotas: el PetKind dice si es perro o gato
@Serializable data object MyPets : NavKey
@Serializable data class CreatePet(val kind: PetKind) : NavKey
@Serializable data class PetDetail(val kind: PetKind, val id: Int) : NavKey
@Serializable data class EditPet(val kind: PetKind, val id: Int) : NavKey

// Dueños
@Serializable data object Owners : NavKey
@Serializable data class OwnerDetail(val id: Int) : NavKey

@Serializable data object Profile : NavKey

