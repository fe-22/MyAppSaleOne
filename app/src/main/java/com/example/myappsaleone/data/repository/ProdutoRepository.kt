package com.example.myappsaleone.data.repository

import com.example.myappsaleone.data.database.dao.ProdutoDao
import com.example.myappsaleone.data.database.entities.Produto
import kotlinx.coroutines.flow.Flow

class ProdutoRepository(private val dao: ProdutoDao) {
    fun getAllProdutos(): Flow<List<Produto>> = dao.getAll()

    suspend fun insert(produto: Produto): Long = dao.insert(produto)
    suspend fun update(produto: Produto) = dao.update(produto)
    suspend fun delete(produto: Produto) = dao.delete(produto)
}