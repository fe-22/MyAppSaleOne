package com.example.myappsaleone.data.database.dao

import androidx.room.*
import com.example.myappsaleone.data.database.entities.Comprador
import kotlinx.coroutines.flow.Flow

@Dao
interface CompradorDao {
    @Insert
    suspend fun insert(comprador: Comprador): Long

    @Update
    suspend fun update(comprador: Comprador)

    @Delete
    suspend fun delete(comprador: Comprador)

    @Query("SELECT * FROM compradores ORDER BY nome ASC")
    fun getAll(): Flow<List<Comprador>>   // ← retorna Flow (não suspend)
}