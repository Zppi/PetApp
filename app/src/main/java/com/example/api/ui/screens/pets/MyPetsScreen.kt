package com.example.api.ui.screens.pets

import androidx.compose.runtime.Composable
import com.example.api.data.model.PetKind
import com.example.api.ui.components.PendingScreen

@Composable
fun MyPetsScreen(
    onPetClick: (PetKind, Int) -> Unit,
    onAddClick: (PetKind) -> Unit
){
    PendingScreen("Mis mascotas")
}