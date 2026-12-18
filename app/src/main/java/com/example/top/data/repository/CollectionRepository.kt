package com.example.top.data.repository

import android.content.Context
import android.net.Uri
import com.example.top.data.dao.CategoryDao
import com.example.top.data.dao.ItemDao
import com.example.top.data.dao.TagDao
import com.example.top.data.entity.CategoryEntity
import com.example.top.data.entity.ItemEntity
import com.example.top.data.entity.ItemTagCrossRef
import com.example.top.data.entity.ItemWithRelations
import com.example.top.data.entity.TagEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

class CollectionRepository @Inject constructor(
    private val itemDao: ItemDao,
    private val tagDao: TagDao,
    private val categoryDao: CategoryDao
) {
    fun observeItems(categoryId: Long?, query: String, sortBy: String): Flow<List<ItemWithRelations>> =
        itemDao.observeFiltered(categoryId, query, sortBy)

    suspend fun getItem(id: Long) = itemDao.getById(id)
    suspend fun delete(item: ItemEntity) = itemDao.delete(item)
    fun observeCategories() = categoryDao.observeAll()
    fun observeTotalPrice() = itemDao.observeTotalPrice()
    fun observeCount() = itemDao.observeCount()
    fun observeStats() = itemDao.observeStatsByCategory()

    suspend fun ensureDefaultCategories() {
        if (categoryDao.count() == 0) {
            listOf(
                CategoryEntity(name = "Монеты", colorHex = "#FFC107"),
                CategoryEntity(name = "Марки", colorHex = "#03A9F4"),
                CategoryEntity(name = "Игры", colorHex = "#9C27B0"),
                CategoryEntity(name = "Книги", colorHex = "#4CAF50")
            ).forEach { categoryDao.insert(it) }
        }
    }

    suspend fun saveItem(item: ItemEntity, tagNames: List<String>): Long {
        val now = System.currentTimeMillis()
        val id = if (item.id == 0L) {
            itemDao.insert(item.copy(createdAt = now, updatedAt = now))
        } else {
            itemDao.update(item.copy(updatedAt = now))
            item.id
        }
        tagDao.clearTagsForItem(id)
        tagNames.map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .distinct()
            .forEach { name ->
                val tag = tagDao.findByName(name) ?: run {
                    val newId = tagDao.insert(TagEntity(name = name))
                    TagEntity(newId, name)
                }
                tagDao.insertCrossRef(ItemTagCrossRef(id, tag.id))
            }
        return id
    }

    suspend fun savePhoto(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.filesDir, "photos").apply { mkdirs() }
            val target = File(dir, "img_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
            target.absolutePath
        } catch (e: Exception) {
            null
        }
    }
}