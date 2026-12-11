package com.example.api.ui.screens.pets

import androidx.compose.runtime.Composable
import com.example.api.data.model.PetKind
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel


@Composable
fun CreatePetScreen(kind: PetKind, onBack:() -> Unit, onSaved: (PetKind, Int) -> Unit, vm: PetFormViewModel = viewModel(factory = PetFormViewModel.factory(kind)))
{
    val state by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.savedId)
    {
        state.savedId?.let { id -> onSaved(state.kind, id) }
    }

    CreatePetContent(
        state = state,
        onBack = onBack,
        onKindChange = vm::onKindChange,
        onNombreChange = vm::onNombreChange,
        onRazaChange = vm::onRazaChange,
        onEdadChange = vm::onEdadChange,
        onFotoUrlChange = vm::onFotoUrlChange,
        onSave = vm::save
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePetContent(
    state: PetFormState,
    onBack: () -> Unit,
    onKindChange: (PetKind) -> Unit,
    onNombreChange: (String) -> Unit,
    onRazaChange: (String) -> Unit,
    onEdadChange: (String) -> Unit,
    onFotoUrlChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Capturar mascota") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Filled.Close, contentDescription =
                                "Cerrar"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Tipo", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PetKind.entries.forEach { k ->
                    FilterChip(
                        selected = k == state.kind,
                        onClick = { onKindChange(k) },
                        label = { Text(k.label) },
                        enabled = !state.isLoading
                    )
                }
            }

            PetFormFields(
                nombre = state.nombre,
                raza = state.raza,
                edad = state.edad,
                fotoUrl = state.fotoUrl,
                errors = state.fieldErrors,
                enabled = !state.isLoading,
                onNombreChange = onNombreChange,
                onRazaChange = onRazaChange,
                onEdadChange = onEdadChange,
                onFotoUrlChange = onFotoUrlChange
            )

            if (state.fieldErrors.isEmpty()) {
                state.errorMessage?.let {
                    Text(
                        it, color =
                            MaterialTheme.colorScheme.error
                    )
                }
            }

            Button(
                onClick = onSave,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            )
            {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Guardar ${state.kind.label.lowercase()}")
                }
            }
        }
    }
}


@Composable
fun PetFormFields(
    nombre: String,
    raza: String,
    edad: String,
    fotoUrl: String,
    errors: Map<String, String>,
    enabled: Boolean,
    onNombreChange: (String) -> Unit,
    onRazaChange: (String) -> Unit,
    onEdadChange: (String) -> Unit,
    onFotoUrlChange: (String) -> Unit
) {
    FormField(nombre, onNombreChange, "Nombre", errors["nombre"], enabled)
    FormField(raza, onRazaChange, "Raza", errors["raza"], enabled)
    FormField(edad, onEdadChange, "Edad (años)", errors["edad"], enabled, KeyboardType.Number)
    FormField(fotoUrl, onFotoUrlChange, "URL de la foto (opcional)", errors["foto_url"], enabled, KeyboardType.Uri)
}


@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    enabled: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text
){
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
private fun CreatePetPreview()
{
    CreatePetContent(
        state = PetFormState(kind = PetKind.CAT, nombre = "Nube", fieldErrors = mapOf("raza" to "La raza es obligatoria")),
        onBack = {}, onKindChange = {}, onNombreChange = {}, onRazaChange = {}, onEdadChange = {}, onFotoUrlChange = {}, onSave = {}
    )
}








































