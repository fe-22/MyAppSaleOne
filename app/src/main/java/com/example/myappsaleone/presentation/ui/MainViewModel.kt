package com.example.myappsaleone.presentation.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myappsaleone.data.database.entities.Parcela
import com.example.myappsaleone.data.database.relations.VendaComCompradorEParcelas
import com.example.myappsaleone.data.repository.VendaRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainViewModel(private val repository: VendaRepository) : ViewModel() {

    private val _vendas = MutableLiveData<List<VendaComCompradorEParcelas>>()
    val vendas: LiveData<List<VendaComCompradorEParcelas>> = _vendas

    private val _totalVendasGeral = MutableLiveData<Double>(0.0)
    val totalVendasGeral: LiveData<Double> = _totalVendasGeral

    init {
        carregarVendas()
    }

    private fun carregarVendas() {
        viewModelScope.launch {
            repository.db.vendaDao().getVendasComCompradorEParcelas().collectLatest { lista ->
                _vendas.value = lista
                _totalVendasGeral.value = lista.sumOf { it.venda.total }
            }
        }
    }

    fun atualizarParcela(parcela: Parcela) {
        viewModelScope.launch {
            repository.atualizarParcela(parcela)
        }
    }
}
