package com.example.myappsaleone.domain.models

import com.example.myappsaleone.data.database.entities.Venda
import com.example.myappsaleone.data.database.entities.Parcela

data class VendaCompleta(
    val venda: Venda,
    val parcelas: List<Parcela>
)