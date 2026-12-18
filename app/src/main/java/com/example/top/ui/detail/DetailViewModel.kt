package com.example.top.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.top.data.entity.ItemWithRelations
import com.example.top.data.repository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repo: CollectionRepository
) : ViewModel() {
    private val _item = MutableStateFlow<ItemWithRelations?>(null)
    val item: StateFlow<ItemWithRelations?> = _item

    fun load(id: Long) = viewModelScope.launch { _item.value = repo.getItem(id) }
    fun delete(onDone: () -> Unit) = viewModelScope.launch {
        _item.value?.let { repo.delete(it.item); onDone() }
    }
}