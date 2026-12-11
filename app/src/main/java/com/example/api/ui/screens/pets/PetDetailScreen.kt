package com.example.api.ui.screens.pets

import androidx.compose.runtime.Composable
import com.example.api.data.model.PetKind
import com.example.api.ui.components.PendingScreen

@Composable
fun PetDetailScreen(
    kind: PetKind,
    id: Int,
    onBack: () -> Unit,
    onEdit: (PetKind, Int) -> Unit,
    onOwnerClick: (Int) -> Unit
){
    PendingScreen("Detalle de ${kind.label} id")

}