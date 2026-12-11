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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.api.UiState
import com.example.api.data.remote.dto.OwnerDto
import com.example.api.ui.components.ErrorBox
import com.example.api.ui.components.LoadingBox
import com.example.api.ui.components.OwnerAvatar
import com.example.api.ui.components.conteoMascotas

@Composable
fun ProfileScreen(onSessionClosed: () -> Unit, vm: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory))
{
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.messages.collect { snackbar.showSnackbar(it) } }
    LaunchedEffect(state.sessionClosed) { if (state.sessionClosed) onSessionClosed() }

    ProfileContent(
        state = state,
        snackbarHostState = snackbar,
        onNameChange = vm::onNameChange,
        onEmailChange = vm::onEmailChange,
        onPhoneChange = vm::onPhoneChange,
        onSave = vm::save,
        onLogout = vm::logout,
        onDeleteAccount = vm::deleteAccount,
        onRetry = vm::load
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    state: ProfileState,
    snackbarHostState: SnackbarHostState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onSave: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit,
    onRetry: () -> Unit
) {
    var confirmarSalir by remember { mutableStateOf(false) }
    var confirmarEliminar by remember { mutableStateOf(false) }
    var textoEliminar by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mi perfil") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            when (val load = state.loadState)
            {
                is UiState.Loading -> LoadingBox()
                is UiState.Error -> ErrorBox(load.message, onRetry)
                is UiState.Succes -> Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val owner = load.data

                    OwnerAvatar(owner.name, 88.dp)
                    Text(conteoMascotas(owner.dogs_count ?: 0, owner.cats_count ?: 0), style = MaterialTheme.typography.bodyMedium)
                    ProfileField(state.name, onNameChange, "Nombre", state.fieldErrors["name"], !state.isSaving)
                    ProfileField(state.email, onEmailChange, "Correo", state.fieldErrors["email"], !state.isSaving, KeyboardType.Email)
                    ProfileField(state.phone, onPhoneChange, "Teléfono(opcional)", state.fieldErrors["phone"], !state.isSaving, KeyboardType.Phone)

                    Button( onClick = onSave, enabled = state.hasChanges && !state.isSaving, modifier = Modifier.fillMaxWidth().height(52.dp))
                    {
                        if (state.isSaving) {
                            CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Guardar cambios")
                        }
                    }

                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    OutlinedButton(onClick = { confirmarSalir = true }, enabled = !state.isSaving, modifier = Modifier.fillMaxWidth())
                    {
                        Text("Cerrar sesión")
                    }

                    TextButton(onClick = { textoEliminar = ""; confirmarEliminar = true }, enabled = !state.isSaving)
                    {
                        Text("Eliminar mi cuenta", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
    if (confirmarSalir) {
        AlertDialog(
            onDismissRequest = { confirmarSalir = false },
            title = { Text("¿Cerrar sesión?") },
            confirmButton = {
                TextButton(onClick = { confirmarSalir = false; onLogout() }) { Text(text = "Cerrar sesión") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarSalir = false }) { Text(text ="Cancelar") }
            }
        )
    }
    if (confirmarEliminar) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("Eliminar cuenta") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp))
                {
                    Text(text = "Se borrarán tu cuenta y todas tus mascotas. Esta acción no se puede deshacer. Escribe ELIMINAR para confirmar.")
                    OutlinedTextField(value = textoEliminar, onValueChange = { textoEliminar = it }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { confirmarEliminar = false; onDeleteAccount() },
                    enabled = textoEliminar == "ELIMINAR"
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminar = false }) { Text("Cancelar") }
            }
        )
    }
}


@Composable
private fun ProfileField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    enabled: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth()
    )
}


@Preview(showBackground = true)
@Composable
private fun ProfilePreview()
{
    val owner = OwnerDto(1, "Josue", "josue@test.com", "8711234567", 2, 1, null, null, null)
    ProfileContent(
        state = ProfileState(
            loadState = UiState.Succes(owner),
            name = owner.name,
            email = owner.email,
            phone = "8711234567"
        ),
        snackbarHostState = remember { SnackbarHostState() },
        onNameChange = {}, onEmailChange = {}, onPhoneChange = {}, onSave = {}, onLogout = {}, onDeleteAccount = {}, onRetry = {}
    )
}
