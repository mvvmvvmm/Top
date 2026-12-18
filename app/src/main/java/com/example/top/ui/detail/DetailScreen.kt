package com.example.top.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    id: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    vm: DetailViewModel = hiltViewModel()
) {
    LaunchedEffect(id) { vm.load(id) }
    val data by vm.item.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали") },
                navigationIcon = { TextButton(onClick = onBack) { Text("←") } }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(16.dp).fillMaxSize()) {
            val d = data ?: return@Column
            Text(d.item.name, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text("Категория: ${d.category?.name ?: "—"}")
            Text("Описание: ${d.item.description ?: "—"}")
            Text("Год: ${d.item.year ?: "—"}")
            Text("Цена: ${d.item.price ?: "—"} ${d.item.currency}")
            Text("Состояние: ${d.item.condition ?: "—"}")
            Text("Теги: ${d.tags.joinToString(", ") { it.name }}")
            Spacer(Modifier.height(16.dp))
            Row {
                Button(onClick = onEdit) { Text("Изменить") }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = { vm.delete(onBack) }) { Text("Удалить") }
            }
        }
    }
}