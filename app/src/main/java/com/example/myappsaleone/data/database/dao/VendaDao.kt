package com.example.myappsaleone.data.database.dao

import androidx.room.*
import com.example.myappsaleone.data.database.entities.Venda
import com.example.myappsaleone.data.database.relations.VendaComCompradorEParcelas
import com.example.myappsaleone.data.database.relations.VendaComParcelas
import kotlinx.coroutines.flow.Flow

@Dao
interface VendaDao {

    @Insert
    suspend fun insert(venda: Venda): Long

    @Update
    suspend fun update(venda: Venda)

    @Delete
    suspend fun delete(venda: Venda)

    @Query("SELECT * FROM vendas")
    fun getAll(): Flow<List<Venda>>

    @Transaction
    @Query("SELECT * FROM vendas")
    fun getVendasComParcelas(): Flow<List<VendaComParcelas>>

    // ✅ Nova consulta que traz o comprador junto
    @Transaction
    @Query("SELECT * FROM vendas")
    fun getVendasComCompradorEParcelas(): Flow<List<VendaComCompradorEParcelas>>
}
