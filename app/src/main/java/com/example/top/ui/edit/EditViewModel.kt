package com.example.top.ui.edit

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.top.data.entity.CategoryEntity
import com.example.top.data.entity.ItemEntity
import com.example.top.data.repository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditViewModel @Inject constructor(
    private val repo: CollectionRepository
) : ViewModel() {

    fun load(id: Long, cb: (ItemEntity, List<String>) -> Unit) =
        viewModelScope.launch {
            val data = repo.getItem(id) ?: return@launch
            cb(data.item, data.tags.map { it.name })
        }

    fun categories(cb: (List<CategoryEntity>) -> Unit) =
        viewModelScope.launch { cb(repo.observeCategories().first()) }

    fun save(item: ItemEntity, tags: List<String>, onDone: () -> Unit) =
        viewModelScope.launch {
            repo.saveItem(item, tags)
            onDone()
        }

    fun savePhoto(context: Context, uri: Uri, cb: (String?) -> Unit) =
        viewModelScope.launch { cb(repo.savePhoto(context, uri)) }
}