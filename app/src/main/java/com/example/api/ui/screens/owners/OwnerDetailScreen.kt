package com.example.api.ui.screens.owners

import androidx.compose.runtime.Composable
import com.example.api.data.model.PetKind
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.getValue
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
import com.example.api.ui.components.conteoMascotas
import com.example.api.ui.components.edadTexto
import com.example.api.ui.components.plural

@Composable
fun OwnerDetailScreen(id: Int, onBack: () -> Unit, onPetClick: (PetKind, Int) -> Unit, onEditProfile: () -> Unit, vm: OwnerDetailViewModel = viewModel(factory = OwnerDetailViewModel.factory(id)))
{
    val state by vm.uiState.collectAsStateWithLifecycle()
    val isMe by vm.isMe.collectAsStateWithLifecycle()

    OwnerDetailContent(
        state = state,
        isMe = isMe,
        onBack = onBack,
        onPetClick = onPetClick,
        onEditProfile = onEditProfile,
        onRetry = vm::load
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerDetailContent(
    state: UiState<OwnerDto>,
    isMe: Boolean,
    onBack: () -> Unit,
    onPetClick: (PetKind, Int) -> Unit,
    onEditProfile: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dueño") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar") }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            when (state)
            {
                is UiState.Loading -> LoadingBox()
                is UiState.Error -> ErrorBox(state.message, onRetry)
                is UiState.Succes -> {
                    val owner = state.data
                    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp))
                    {
                        item(key = "encabezado") { OwnerHeader(owner, isMe, onEditProfile) }
                        petSection(PetKind.DOG, owner.dogs.orEmpty(), onPetClick)
                        petSection(PetKind.CAT, owner.cats.orEmpty(), onPetClick)
                    }
                }
            }
        }
    }
}


@Composable
private fun OwnerHeader(owner: OwnerDto, isMe: Boolean, onEditProfile: () -> Unit)
{
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp))
    {
        OwnerAvatar(owner.name, 88.dp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp))
        {
            Text(owner.name, style = MaterialTheme.typography.headlineSmall)
            if (isMe) YouBadge()
        }

        Text(owner.email, style = MaterialTheme.typography.bodyMedium)
        owner.phone?.let { Text("Tel. $it", style = MaterialTheme.typography.bodyMedium) }
        Text(
            conteoMascotas(
                owner.dogs_count ?: owner.dogs.orEmpty().size,
                owner.cats_count ?: owner.cats.orEmpty().size
            ),
            style = MaterialTheme.typography.bodySmall
        )

        if (isMe) { OutlinedButton(onClick = onEditProfile) { Text("Editar perfil") } }
    }
}


private fun LazyListScope.petSection(
    kind: PetKind,
    pets: List<PetDto>,
    onPetClick: (PetKind, Int) -> Unit
) {
    item(key = "titulo-${kind.path}")
    {
        Text(kind.plural(), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
    }
    if (pets.isEmpty())
    {
        item(key = "vacio-${kind.path}") {
            Text("Sin ${kind.plural().lowercase()}", style = MaterialTheme.typography.bodyMedium)
        }
    } else {
        items(pets, key = { "${kind.path}-${it.id}" }) { pet ->
            PetRow(pet, kind, onClick = { onPetClick(kind, pet.id) })
        }
    }
}

@Composable
private fun PetRow(pet: PetDto, kind: PetKind, onClick: () -> Unit)
{
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth())
    {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically)
        {
            PetImage(pet.foto_url, pet.nombre, 48.dp)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp))
            {
                Text(pet.nombre, style = MaterialTheme.typography.titleMedium)
                Text("${pet.raza} · ${edadTexto(pet.edad)}", style = MaterialTheme.typography.bodySmall)
            }
            KindBadge(kind)
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun OwnerDetailPreview()
{
    val owner = OwnerDto(
    id = 2,
    name = "Ana López",
    email = "ana@test.com",
    phone = "8711111111",
    dogs_count = 1,
    cats_count = 2,
    dogs = listOf(PetDto(4, 2, "Max", "Golden Retriever", 4, null, null, null)),
    cats = listOf(
        PetDto(2, 2, "Nube", "Persa", 1, null, null, null),
        PetDto(3, 2, "Tigre", "Bengalí", 3, null, null, null)
    ),
    created_at = null
    )

    OwnerDetailContent(
        state = UiState.Succes(owner),
        isMe = false,
        onBack = {}, onPetClick = { _, _ -> }, onEditProfile = {}, onRetry = {}
    )
}
