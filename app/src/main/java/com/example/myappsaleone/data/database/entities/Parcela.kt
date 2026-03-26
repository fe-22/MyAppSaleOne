package com.example.myappsaleone.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "parcelas")
data class Parcela(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val vendaId: Int,
    val numero: Int, // Adicionado
    val valor: Double,
    val dataVencimento: String,
    val pago: Boolean = false
)
