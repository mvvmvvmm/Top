package com.example.top.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.top.data.entity.ItemWithRelations
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    onAdd: () -> Unit,
    onOpen: (Long) -> Unit,
    vm: ListViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Коллекция") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Text("+") }
        }
    ) { pad ->
        Column(modifier = Modifier.padding(pad).fillMaxSize()) {
            OutlinedTextField(
                value = state.query,
                onValueChange = vm::setQuery,
                label = { Text("Поиск") },
                modifier = Modifier.fillMaxWidth().padding(12.dp)
            )
            Row(Modifier.padding(horizontal = 12.dp)) {
                FilterChip(state.sortBy == "date", { vm.setSort("date") }, { Text("Дата") })
                Spacer(Modifier.width(8.dp))
                FilterChip(state.sortBy == "price", { vm.setSort("price") }, { Text("Цена") })
                Spacer(Modifier.width(8.dp))
                FilterChip(state.sortBy == "year", { vm.setSort("year") }, { Text("Год") })
                Spacer(Modifier.width(8.dp))
                FilterChip(state.sortBy == "name", { vm.setSort("name") }, { Text("Имя") })
            }

            if (state.items.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Коллекция пуста")
                }
            } else {
                LazyColumn {
                    items(state.items, key = { it.item.id }) { data ->
                        ItemCard(data, onClick = { onOpen(data.item.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemCard(data: ItemWithRelations, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val photo = data.item.photoUri
            if (photo != null && File(photo).exists()) {
                AsyncImage(
                    model = File(photo),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(data.item.name, style = MaterialTheme.typography.titleMedium)
                Text(data.category?.name ?: "Без категории", style = MaterialTheme.typography.bodySmall)
                Text("Цена: ${data.item.price ?: "—"} ${data.item.currency}")
                Text("Год: ${data.item.year ?: "—"}")
                Text("Теги: ${data.tags.joinToString(", ") { it.name }}")
            }
        }
    }
}