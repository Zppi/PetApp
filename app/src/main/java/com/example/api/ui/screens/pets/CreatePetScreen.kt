package com.example.api.ui.screens.pets

import androidx.compose.runtime.Composable
import com.example.api.data.model.PetKind
import com.example.api.ui.components.PendingScreen

@Composable
fun CreatePetScreen(
    kind: PetKind,
    onBack:() -> Unit,
    onSaved: (PetKind, Int) -> Unit
){
    PendingScreen("Capturar ${kind.label}")
}