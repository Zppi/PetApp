package com.example.api.ui.screens.owners

import androidx.compose.runtime.Composable
import com.example.api.data.model.PetKind
import com.example.api.ui.components.PendingScreen
import com.example.api.ui.navigation.EditPet
import com.example.api.ui.navigation.PetDetail

@Composable
fun OwnerDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onPetClick: (PetKind, Int) -> Unit,
    onEditProfile: () -> Unit
){
    PendingScreen("duenio $id")
}