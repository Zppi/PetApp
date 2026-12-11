package com.example.api.ui.screens.pets

import androidx.compose.runtime.Composable
import com.example.api.data.model.PetKind
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.api.UiState
import com.example.api.data.remote.dto.OwnerDto
import com.example.api.data.remote.dto.PetDto
import com.example.api.ui.components.ErrorBox
import com.example.api.ui.components.KindBadge
import com.example.api.ui.components.LoadingBox
import com.example.api.ui.components.OwnerAvatar
import com.example.api.ui.components.PetImage
import com.example.api.ui.components.YouBadge
import com.example.api.ui.components.edadTexto

@Composable
fun PetDetailScreen(kind: PetKind, id: Int, onBack: () -> Unit, onEdit: (PetKind, Int) -> Unit, onOwnerClick: (Int) -> Unit, vm: PetDetailViewModel = viewModel(factory =
    PetDetailViewModel.factory(kind, id)))
{
    val state by vm.uiState.collectAsStateWithLifecycle()
    val isOwner by vm.isOwner.collectAsStateWithLifecycle()
    val released by vm.released.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.messages.collect { snackbar.showSnackbar(it) } }
    LaunchedEffect(released) { if (released) onBack() }

    PetDetailContent(
        kind = kind,
        state = state,
        isOwner = isOwner,
        snackbarHostState = snackbar,
        onBack = onBack,
        onEdit = { onEdit(kind, id) },
        onOwnerClick = onOwnerClick,
        onRelease = vm::release,
        onRetry = vm::load
    )
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetDetailContent(
    kind: PetKind,
    state: UiState<PetDto>,
    isOwner: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onOwnerClick: (Int) -> Unit,
    onRelease: () -> Unit,
    onRetry: () -> Unit
) {
    var confirmarLiberar by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(kind.label) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar") }
                },
                actions = {
                    if (isOwner && state is UiState.Succes) {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar")
                        }
                        IconButton(onClick = { confirmarLiberar = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Liberar")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            when (state) {
                is UiState.Loading -> LoadingBox()
                is UiState.Error -> ErrorBox(state.message, onRetry)
                is UiState.Succes -> PetInfo(state.data, kind, isOwner,
                    onOwnerClick)
            }
        }
    }
    if (confirmarLiberar && state is UiState.Succes)
    {
        AlertDialog(
            onDismissRequest = { confirmarLiberar = false },
            title = { Text("¿Liberar a ${state.data.nombre}?") },
            text = { Text("Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = { confirmarLiberar = false; onRelease() }) { Text("Liberar") }
            },
            dismissButton = {
                    TextButton(onClick = { confirmarLiberar = false }) { Text("Cancelar") }
            })
    }
}


@Composable
private fun PetInfo(pet: PetDto, kind: PetKind, isOwner: Boolean, onOwnerClick: (Int) -> Unit)
{
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)
    ){
        PetImage(pet.foto_url, pet.nombre, 160.dp)
        Text(pet.nombre, style = MaterialTheme.typography.headlineMedium)
        KindBadge(kind)

        Card(Modifier.fillMaxWidth())
        {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp))
            {
                InfoRow("Raza", pet.raza)
                HorizontalDivider()
                InfoRow("Edad", edadTexto(pet.edad))
            }
        }

        Text("Dueño", style = MaterialTheme.typography.titleSmall, modifier = Modifier.fillMaxWidth())
        val ownerName = pet.owner?.name ?: "Dueño #${pet.owner_id}"

        Card(onClick = { onOwnerClick(pet.owner_id) }, modifier = Modifier.fillMaxWidth())
        {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically)
            {
                OwnerAvatar(ownerName, 40.dp)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp))
                {
                    Text(ownerName, style = MaterialTheme.typography.titleMedium)
                    pet.owner?.email?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                }
                if (isOwner) YouBadge()
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String)
{
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween)
    {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}


@Preview(showBackground = true)
@Composable
private fun PetDetailPreview()
{
    val owner = OwnerDto(1, "Josue", "josue@test.com", null, null, null, null, null, null)

    PetDetailContent(
        kind = PetKind.DOG,
        state = UiState.Succes(PetDto(1, 1, "Rex", "Labrador", 3, null, owner, null)),
        isOwner = true,
        snackbarHostState = remember { SnackbarHostState() },
        onBack = {}, onEdit = {}, onOwnerClick = {}, onRelease = {}, onRetry = {}
    )
}