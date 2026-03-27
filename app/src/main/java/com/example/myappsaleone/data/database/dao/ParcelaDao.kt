package com.example.myappsaleone.data.database.dao

import androidx.room.*
import com.example.myappsaleone.data.database.entities.Parcela

@Dao
interface ParcelaDao {

    @Insert
    suspend fun insert(parcela: Parcela): Long

    @Update
    suspend fun update(parcela: Parcela)

    @Delete
    suspend fun delete(parcela: Parcela)

    @Query("SELECT * FROM parcelas WHERE vendaId = :vendaId")
    fun getByVendaId(vendaId: Int): List<Parcela>
}