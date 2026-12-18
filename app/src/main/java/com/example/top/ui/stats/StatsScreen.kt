package com.example.top.ui.stats

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(vm: StatsViewModel = hiltViewModel()) {
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Статистика") }) }
    ) { pad ->
        Column(Modifier.padding(pad).padding(16.dp).fillMaxSize()) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Общая стоимость")
                    Text("%,.2f RUB".format(state.total), style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("Всего предметов: ${state.count}")
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("По категориям", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            LazyColumn {
                items(state.byCategory) { c ->
                    Column(Modifier.padding(vertical = 6.dp)) {
                        Text("${c.categoryName}: ${c.count} шт.")
                        Text("%,.2f RUB".format(c.totalPrice), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}