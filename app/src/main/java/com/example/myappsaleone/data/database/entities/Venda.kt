package com.example.myappsaleone.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vendas")
data class Venda(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val compradorId: Int, // Adicionado
    val data: String,
    val total: Double
)
