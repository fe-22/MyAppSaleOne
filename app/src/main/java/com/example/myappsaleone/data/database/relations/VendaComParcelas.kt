package com.example.myappsaleone.data.database.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.myappsaleone.data.database.entities.Venda
import com.example.myappsaleone.data.database.entities.Parcela

data class VendaComParcelas(

    @Embedded
    val venda: Venda,

    @Relation(
        parentColumn = "id",
        entityColumn = "vendaId"
    )
    val parcelas: List<Parcela>
)