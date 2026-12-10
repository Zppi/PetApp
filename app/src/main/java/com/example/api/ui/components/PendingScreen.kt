package com.example.api.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun PendingScreen(nombre: String){
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        Text("$nombre (pendiente)")
    }
}