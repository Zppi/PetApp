package com.example.api.ui.screens.owners

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.api.UiState
import com.example.api.data.remote.dto.OwnerDto
import com.example.api.ui.components.ErrorBox
import com.example.api.ui.components.LoadingBox
import com.example.api.ui.components.OwnerAvatar
import com.example.api.ui.components.YouBadge
import com.example.api.ui.components.conteoMascotas

@Composable
fun OwnersScreen( onOwnerClick: (Int) -> Unit, vm: OwnersViewModel = viewModel(factory = OwnersViewModel.Factory))
{
    val state by vm.uiState.collectAsStateWithLifecycle()
    val isRefreshing by vm.isRefreshing.collectAsStateWithLifecycle()
    val myId by vm.myId.collectAsStateWithLifecycle()

    OwnersContent(
        state = state,
        isRefreshing = isRefreshing,
        myId = myId,
        onOwnerClick = onOwnerClick,
        onRefresh = vm::refresh,
        onRetry = vm::load
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnersContent(
    state: UiState<List<OwnerDto>>,
    isRefreshing: Boolean,
    myId: Int?,
    onOwnerClick: (Int) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Dueños") }) }
    ) { padding ->
        PullToRefreshBox(isRefreshing = isRefreshing, onRefresh = onRefresh, modifier = Modifier.padding(padding).fillMaxSize())
        {
            when (state)
            {
                is UiState.Loading -> LoadingBox()
                is UiState.Error -> ErrorBox(state.message, onRetry)
                is UiState.Succes -> LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.data, key = { it.id }) { owner ->
                        OwnerCard(
                            owner = owner,
                            isMe = owner.id == myId,
                            onClick = { onOwnerClick(owner.id) }
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun OwnerCard(owner: OwnerDto, isMe: Boolean, onClick: () -> Unit)
{
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth())
    {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically)
        {
            OwnerAvatar(owner.name, 48.dp)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp))
            {
                Row( verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp))
                {
                    Text(owner.name, style = MaterialTheme.typography.titleMedium)
                    if (isMe) YouBadge()
                }
                Text(conteoMascotas(owner.dogs_count ?: 0, owner.cats_count ?: 0), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun OwnersPreview()
{
    OwnersContent(
        state = UiState.Succes(
            listOf(
                OwnerDto(2, "Ana López", "ana@test.com", "8711111111", 1, 2, null, null, null),
                OwnerDto(1, "Josue", "josue@test.com", null, 2, 1, null, null, null)
            )
        ),
        isRefreshing = false,
        myId = 1,
        onOwnerClick = {}, onRefresh = {}, onRetry = {}
    )
}