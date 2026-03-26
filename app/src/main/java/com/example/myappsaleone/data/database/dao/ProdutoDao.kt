package com.example.myappsaleone.data.database.dao

import androidx.room.*
import com.example.myappsaleone.data.database.entities.Produto
import kotlinx.coroutines.flow.Flow

@Dao
interface ProdutoDao {

    @Insert
    suspend fun insert(produto: Produto): Long

    @Update
    suspend fun update(produto: Produto)

    @Delete
    suspend fun delete(produto: Produto)

    @Query("SELECT * FROM produtos ORDER BY nome ASC")
    fun getAll(): Flow<List<Produto>>
}