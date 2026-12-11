package com.example.api.ui.screens.pets

import androidx.compose.runtime.Composable
import com.example.api.data.model.PetKind
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.api.UiState
import com.example.api.data.remote.dto.PetDto
import com.example.api.ui.components.ErrorBox
import com.example.api.ui.components.LoadingBox

@Composable
fun EditPetScreen( kind: PetKind, id: Int, onBack: () -> Unit, vm: EditPetViewModel = viewModel(factory = EditPetViewModel.factory(kind,id))
){
    val state by vm.uiState.collectAsStateWithLifecycle()
    var confirmarSalir by remember { mutableStateOf(false) }

    fun intentarSalir()
    {
        if (state.hasChanges) {
            confirmarSalir = true
        } else {
            onBack()
        }
    }

    BackHandler(enabled = state.hasChanges && !state.saved) { confirmarSalir = true }
    LaunchedEffect(state.saved) { if (state.saved) onBack() }

    EditPetContent(
        kind = kind,
        state = state,
        onClose = { intentarSalir() },
        onNombreChange = vm::onNombreChange,
        onRazaChange = vm::onRazaChange,
        onEdadChange = vm::onEdadChange,
        onFotoUrlChange = vm::onFotoUrlChange,
        onSave = vm::save,
        onRetry = vm::load
    )

    if (confirmarSalir) {
        AlertDialog(
            onDismissRequest = { confirmarSalir = false },
            title = { Text("¿Descartar cambios?") },
            text = { Text("Los cambios que hiciste no se guardarán.") },
            confirmButton = {
                TextButton(onClick = { confirmarSalir = false; onBack() }) { Text("Descartar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarSalir = false }) { Text("Seguir editando") }
            }
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPetContent(
    kind: PetKind,
    state: EditPetState,
    onClose: () -> Unit,
    onNombreChange: (String) -> Unit,
    onRazaChange: (String) -> Unit,
    onEdadChange: (String) -> Unit,
    onFotoUrlChange: (String) -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit
){
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar ${kind.label.lowercase()}") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription =
                            "Cerrar")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            when (val load = state.loadState) {
                is UiState.Loading -> LoadingBox()
                is UiState.Error -> ErrorBox(load.message, onRetry)
                is UiState.Succes -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PetFormFields(
                        nombre = state.nombre,
                        raza = state.raza,
                        edad = state.edad,
                        fotoUrl = state.fotoUrl,
                        errors = state.fieldErrors,
                        enabled = !state.isSaving,
                        onNombreChange = onNombreChange,
                        onRazaChange = onRazaChange,
                        onEdadChange = onEdadChange,
                        onFotoUrlChange = onFotoUrlChange
                    )

                    if (state.fieldErrors.isEmpty()) {
                        state.errorMessage?.let {
                            Text(
                                it,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Button(
                        onClick = onSave,
                        enabled = state.hasChanges && !state.isSaving,
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    )
                    {
                        if (state.isSaving) {
                            CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Guardar cambios")
                        }
                    }
                    if (state.hasChanges) {
                        val n = state.changesCount
                        Text(
                            text = if (n == 1) "1 cambio sin guardar" else "$n cambios sin guardar",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EditPetPreview()
{
    EditPetContent(
        kind = PetKind.DOG,
        state = EditPetState(
            loadState = UiState.Succes(PetDto(1, 1, "Rex", "Labrador", 3, null, null, null)),
            nombre = "Rex",
            raza = "Labrador",
            edad = "4",
            fotoUrl = ""
        ),
        onClose = {}, onNombreChange = {}, onRazaChange = {}, onEdadChange = {}, onFotoUrlChange = {}, onSave = {}, onRetry = {}
    )
}


