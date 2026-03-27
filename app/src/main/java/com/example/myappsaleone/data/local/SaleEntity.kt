package com.example.myappsaleone.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "sales")
@TypeConverters(Converters::class)
data class SaleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val buyerName: String,
    val phone: String,
    val productsList: String, // Lista de produtos formatada: "Arroz (2x), Feijão (1x)"
    val totalValue: Double,
    val paymentMethod: String,
    val installments: Int,
    val dueDates: List<Long>,
    val paidInstallments: Int = 0,
    val timestamp: Long,
    val isPaid: Boolean = false
)
