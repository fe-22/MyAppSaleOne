package com.example.myappsaleone.data.database.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.myappsaleone.data.database.entities.Comprador
import com.example.myappsaleone.data.database.entities.Parcela
import com.example.myappsaleone.data.database.entities.Venda

data class VendaComCompradorEParcelas(
    @Embedded
    val venda: Venda,

    @Relation(
        parentColumn = "compradorId",
        entityColumn = "id"
    )
    val comprador: Comprador,

    @Relation(
        parentColumn = "id",
        entityColumn = "vendaId"
    )
    val parcelas: List<Parcela>
)
