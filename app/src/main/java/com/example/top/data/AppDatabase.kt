package com.example.top.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.top.data.dao.CategoryDao
import com.example.top.data.dao.ItemDao
import com.example.top.data.dao.TagDao
import com.example.top.data.entity.CategoryEntity
import com.example.top.data.entity.ItemEntity
import com.example.top.data.entity.ItemTagCrossRef
import com.example.top.data.entity.TagEntity

@Database(
    entities = [ItemEntity::class, CategoryEntity::class, TagEntity::class, ItemTagCrossRef::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun itemDao(): ItemDao
    abstract fun categoryDao(): CategoryDao
    abstract fun tagDao(): TagDao
}