package com.example.top.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.top.data.entity.ItemWithRelations
import com.example.top.data.repository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ListState(
    val items: List<ItemWithRelations> = emptyList(),
    val query: String = "",
    val sortBy: String = "date"
)

@OptIn(FlowPreview::class)
@HiltViewModel
class ListViewModel @Inject constructor(
    private val repo: CollectionRepository
) : ViewModel() {

    private val filter = MutableStateFlow(ListState())

    val state: StateFlow<ListState> = filter
        .debounce(250)
        .flatMapLatest { s ->
            repo.observeItems(categoryId = null, query = s.query, sortBy = s.sortBy)
                .map { s.copy(items = it) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ListState())

    init { viewModelScope.launch { repo.ensureDefaultCategories() } }

    fun setQuery(q: String) { filter.value = filter.value.copy(query = q) }
    fun setSort(s: String) { filter.value = filter.value.copy(sortBy = s) }
}