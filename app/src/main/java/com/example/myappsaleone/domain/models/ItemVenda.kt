package com.example.myappsaleone.domain.models

import com.example.myappsaleone.data.database.entities.Produto

data class ItemVenda(
    val produto: Produto,
    val quantidade: Int = 1
) {
    val subtotal: Double
        get() = produto.preco * quantidade
}