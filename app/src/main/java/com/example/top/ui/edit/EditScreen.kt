package com.example.top.ui.edit

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.top.data.entity.ItemEntity
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    id: Long,
    onDone: () -> Unit,
    vm: EditViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    var existing by remember { mutableStateOf<ItemEntity?>(null) }
    var categoryId by remember { mutableStateOf<Long?>(null) }
    var cats by remember { mutableStateOf<List<Pair<Long, String>>>(emptyList()) }
    var expanded by remember { mutableStateOf(false) }
    var catText by remember { mutableStateOf("Категория") }
    var photoPath by remember { mutableStateOf<String?>(null) }

    val pickFromGallery = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            vm.savePhoto(context, uri) { path -> photoPath = path }
        }
    }

    LaunchedEffect(Unit) {
        vm.categories { list -> cats = list.map { it.id to it.name } }
        if (id != 0L) vm.load(id) { item, tagNames ->
            existing = item
            categoryId = item.categoryId
            name = item.name
            desc = item.description.orEmpty()
            year = item.year?.toString().orEmpty()
            price = item.price?.toString().orEmpty()
            condition = item.condition.orEmpty()
            tags = tagNames.joinToString(", ")
            catText = cats.firstOrNull { it.first == item.categoryId }?.second ?: "Категория"
            photoPath = item.photoUri
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(if (id == 0L) "Добавить" else "Изменить") }) }
    ) { pad ->
        Column(
            Modifier
                .padding(pad)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEEEEEE))
                    .clickable { pickFromGallery.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (photoPath != null && File(photoPath!!).exists()) {
                    AsyncImage(
                        model = File(photoPath!!),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddAPhoto, null)
                        Spacer(Modifier.height(4.dp))
                        Text("Нажмите, чтобы выбрать фото")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(name, { name = it }, label = { Text("Название") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(desc, { desc = it }, label = { Text("Описание") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(year, { year = it }, label = { Text("Год") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(price, { price = it }, label = { Text("Цена") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(condition, { condition = it }, label = { Text("Состояние") }, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(8.dp))
            Box {
                OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(catText)
                }
                DropdownMenu(expanded, { expanded = false }) {
                    cats.forEach { (cid, cname) ->
                        DropdownMenuItem(
                            text = { Text(cname) },
                            onClick = { categoryId = cid; catText = cname; expanded = false }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(tags, { tags = it }, label = { Text("Теги через запятую") }, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val item = (existing ?: ItemEntity(name = name)).copy(
                        name = name,
                        description = desc.ifBlank { null },
                        categoryId = categoryId,
                        year = year.toIntOrNull(),
                        price = price.toDoubleOrNull(),
                        condition = condition.ifBlank { null },
                        photoUri = photoPath
                    )
                    vm.save(item, tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }) { onDone() }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Сохранить") }
        }
    }
}