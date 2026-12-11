package com.example.api.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey

enum class TopLevelDestination(val key:NavKey, val label:String, val icon: ImageVector ){
    PETS(MyPets, "Mis mascotas", Icons.Filled.Favorite),
    OWNERS(Owners, "Duenios", Icons.Filled.Face),
    PROFILE(Profile, "Perfil", Icons.Filled.Person)
}