package com.example.top.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.top.data.entity.CategoryStat
import com.example.top.data.entity.ItemEntity
import com.example.top.data.entity.ItemWithRelations
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {

    @Transaction
    @Query("""
        SELECT * FROM items
        WHERE (:categoryId IS NULL OR categoryId = :categoryId)
          AND (:query = '' OR name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%')
        ORDER BY
          CASE WHEN :sortBy = 'price' THEN price END DESC,
          CASE WHEN :sortBy = 'year' THEN year END DESC,
          CASE WHEN :sortBy = 'name' THEN name END ASC,
          updatedAt DESC
    """)
    fun observeFiltered(
        categoryId: Long?,
        query: String,
        sortBy: String
    ): Flow<List<ItemWithRelations>>

    @Transaction
    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getById(id: Long): ItemWithRelations?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ItemEntity): Long

    @Update suspend fun update(item: ItemEntity)
    @Delete suspend fun delete(item: ItemEntity)

    @Query("SELECT SUM(price) FROM items WHERE price IS NOT NULL")
    fun observeTotalPrice(): Flow<Double?>

    @Query("SELECT COUNT(*) FROM items")
    fun observeCount(): Flow<Int>

    @Query("""
        SELECT c.name AS categoryName,
               COUNT(i.id) AS count,
               IFNULL(SUM(i.price), 0) AS totalPrice
        FROM categories c
        LEFT JOIN items i ON i.categoryId = c.id
        GROUP BY c.id
        ORDER BY count DESC
    """)
    fun observeStatsByCategory(): Flow<List<CategoryStat>>
}