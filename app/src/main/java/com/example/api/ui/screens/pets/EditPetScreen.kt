package com.example.api.ui.screens.pets

import androidx.compose.runtime.Composable
import com.example.api.data.model.PetKind
import com.example.api.ui.components.PendingScreen

@Composable
fun EditPetScreen(
    kind: PetKind,
    id: Int,
    onBack: () -> Unit
){
    PendingScreen("Editar ${kind.label} id")
}