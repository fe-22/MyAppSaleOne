package com.example.myappsaleone.data.repository

import androidx.room.withTransaction
import com.example.myappsaleone.data.database.AppDatabase
import com.example.myappsaleone.data.database.entities.Parcela
import com.example.myappsaleone.data.database.entities.Venda
import com.example.myappsaleone.data.database.relations.VendaComCompradorEParcelas
import com.example.myappsaleone.data.database.relations.VendaComParcelas
import kotlinx.coroutines.flow.Flow

class VendaRepository(val db: AppDatabase) {

    suspend fun inserirVendaCompleta(
        venda: Venda,
        parcelas: List<Parcela>
    ): Long {
        return db.withTransaction {
            val vendaId = db.vendaDao().insert(venda)

            parcelas.forEach { parcela ->
                db.parcelaDao().insert(
                    parcela.copy(vendaId = vendaId.toInt())
                )
            }

            vendaId
        }
    }

    suspend fun atualizarParcela(parcela: Parcela) {
        db.parcelaDao().update(parcela)
    }

    suspend fun inserirParcela(parcela: Parcela): Long =
        db.parcelaDao().insert(parcela)

    fun getVendasComParcelas(): Flow<List<VendaComParcelas>> {
        return db.vendaDao().getVendasComParcelas()
    }

    fun getVendasComCompradorEParcelas(): Flow<List<VendaComCompradorEParcelas>> {
        return db.vendaDao().getVendasComCompradorEParcelas()
    }
}
