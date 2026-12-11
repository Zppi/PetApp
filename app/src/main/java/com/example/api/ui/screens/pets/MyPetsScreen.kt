package com.example.api.ui.screens.pets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import com.example.api.data.model.PetKind
import com.example.api.data.remote.dto.PetDto
import com.example.api.ui.components.ErrorBox
import com.example.api.ui.components.LoadingBox
import com.example.api.ui.components.PetImage
import com.example.api.ui.components.edadTexto
import com.example.api.ui.components.plural


@Composable
fun MyPetsScreen(onPetClick: (PetKind, Int) -> Unit, onAddClick: (PetKind) -> Unit,
                 vm: MyPetsViewModel = viewModel(factory = MyPetsViewModel.Factory)
){
    val state by vm.uiState.collectAsStateWithLifecycle()
    val kind by vm.kind.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit)
    {
        vm.messages.collect { snackbar.showSnackbar(it) }
    }

    MyPetsContent(
        state = state,
        kind = kind,
        snackbarHostState = snackbar,
        onKindChange = vm::selectKind,
        onPetClick = { pet -> onPetClick(kind, pet.id) },
        onAddClick = { onAddClick(kind) },
        onRelease = vm::release,
        onRetry = vm::load
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPetsContent(
    state: UiState<List<PetDto>>,
    kind: PetKind,
    snackbarHostState: SnackbarHostState,
    onKindChange: (PetKind) -> Unit,
    onPetClick: (PetDto) -> Unit,
    onAddClick: () -> Unit,
    onRelease: (PetDto) -> Unit,
    onRetry: () -> Unit
) {
    var porLiberar by remember { mutableStateOf<PetDto?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mis mascotas") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar${kind.label}")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize())
        {
            PrimaryTabRow(selectedTabIndex = kind.ordinal)
            {
                PetKind.entries.forEach { k ->
                    Tab(
                        selected = k == kind,
                        onClick = { onKindChange(k) },
                        text = { Text(k.plural()) }
                    )
                }
            }
            when (state)
            {
                is UiState.Loading -> LoadingBox()
                is UiState.Error -> ErrorBox(state.message, onRetry)
                is UiState.Succes -> if (state.data.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center)
                    {
                        Text("Aún no tienes ${kind.plural().lowercase()}. Toca + para agregar uno.")
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp))
                    {
                        items(state.data, key = { it.id }) { pet ->
                            PetCard(
                                pet = pet,
                                onClick = { onPetClick(pet) },
                                onRelease = { porLiberar = pet }
                            )
                        }
                    }
                }
            }

        }
    }
    porLiberar?.let { pet ->
        AlertDialog(
            onDismissRequest = { porLiberar = null },
            title = { Text("¿Liberar a ${pet.nombre}?") },
            text = { Text("Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = { porLiberar = null; onRelease(pet) }) { Text("Liberar") }
            },
            dismissButton = {
                TextButton(onClick = { porLiberar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun PetCard(pet: PetDto, onClick: () -> Unit, onRelease: () -> Unit)
{
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth())
    {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically)
        {
            PetImage(pet.foto_url, pet.nombre, 64.dp)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp))
            {
                Text(pet.nombre, style = MaterialTheme.typography.titleMedium)
                Text(pet.raza, style = MaterialTheme.typography.bodyMedium)
                Text(edadTexto(pet.edad), style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onRelease) { Text("Liberar") }
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun MyPetsPreview()
{
    MyPetsContent(
        state = UiState.Succes(
            listOf(
                PetDto(1, 1, "Rex", "Labrador", 3, null, null, null),
                PetDto(2, 1, "Luna", "Pastor Alemán", 5, null, null, null)
            )
        ),
        kind = PetKind.DOG,
        snackbarHostState = remember { SnackbarHostState() },
        onKindChange = {}, onPetClick = {}, onAddClick = {}, onRelease = {},
        onRetry = {}
    )
}
