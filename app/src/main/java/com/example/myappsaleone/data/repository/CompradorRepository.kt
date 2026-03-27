package com.example.myappsaleone.data.repository

import com.example.myappsaleone.data.database.dao.CompradorDao
import com.example.myappsaleone.data.database.entities.Comprador
import kotlinx.coroutines.flow.Flow

class CompradorRepository(private val dao: CompradorDao) {

    fun getAllCompradores(): Flow<List<Comprador>> = dao.getAll()

    suspend fun insert(comprador: Comprador): Long = dao.insert(comprador)

    suspend fun update(comprador: Comprador) = dao.update(comprador)

    suspend fun delete(comprador: Comprador) = dao.delete(comprador)
}