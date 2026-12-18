package com.example.top.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import java.io.File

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
        Column(
            Modifier
                .padding(pad)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            val d = data ?: return@Column

            val photo = d.item.photoUri
            if (photo != null && File(photo).exists()) {
                AsyncImage(
                    model = File(photo),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(12.dp))
            }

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