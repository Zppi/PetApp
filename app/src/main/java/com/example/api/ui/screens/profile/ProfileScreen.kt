package com.example.api.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.api.PetApp
import com.example.api.ui.components.PendingScreen
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    onSessionClosed: () -> Unit
){
    val container = (LocalContext.current.applicationContext as PetApp).container
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Perfil (pendiente)")
        Button(onClick = {
            scope.launch {
                container.authRepository.logout()   // avisa a la API y borra el token
                onSessionClosed()                   // la navegación manda al Login
            }
        }) {
            Text("Cerrar sesión")
        }
    }
}