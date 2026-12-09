package com.example.stylematch.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ClothingDao {
    @Query("SELECT * FROM clothes ORDER BY id DESC")
    fun observeAll(): Flow<List<ClothingItem>>

    @Insert
    suspend fun insert(item: ClothingItem)

    @Delete
    suspend fun delete(item: ClothingItem)
}
