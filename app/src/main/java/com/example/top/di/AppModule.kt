package com.example.top.di

import android.content.Context
import androidx.room.Room
import com.example.top.data.AppDatabase
import com.example.top.data.dao.CategoryDao
import com.example.top.data.dao.ItemDao
import com.example.top.data.dao.TagDao
import com.example.top.data.repository.CollectionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDb(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "collection.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideItemDao(db: AppDatabase): ItemDao = db.itemDao()
    @Provides fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()
    @Provides fun provideTagDao(db: AppDatabase): TagDao = db.tagDao()

    @Provides @Singleton
    fun provideRepo(
        itemDao: ItemDao,
        tagDao: TagDao,
        categoryDao: CategoryDao
    ): CollectionRepository = CollectionRepository(itemDao, tagDao, categoryDao)
}