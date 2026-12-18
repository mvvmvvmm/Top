package com.example.top.ui.edit

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.top.data.entity.ItemEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    id: Long,
    onDone: () -> Unit,
    vm: EditViewModel = hiltViewModel()
) {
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
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(if (id == 0L) "Добавить" else "Изменить") }) }
    ) { pad ->
        Column(Modifier.padding(pad).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(name, { name = it }, label = { Text("Название") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(desc, { desc = it }, label = { Text("Описание") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(year, { year = it }, label = { Text("Год") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(price, { price = it }, label = { Text("Цена") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(condition, { condition = it }, label = { Text("Состояние") }, modifier = Modifier.fillMaxWidth())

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
                        condition = condition.ifBlank { null }
                    )
                    vm.save(item, tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }) { onDone() }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Сохранить") }
        }
    }
}