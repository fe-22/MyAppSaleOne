package com.example.myappsaleone.presentation.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myappsaleone.data.database.entities.Comprador
import com.example.myappsaleone.data.database.entities.Parcela
import com.example.myappsaleone.data.database.entities.Produto
import com.example.myappsaleone.data.database.entities.Venda
import com.example.myappsaleone.data.repository.CompradorRepository
import com.example.myappsaleone.data.repository.ProdutoRepository
import com.example.myappsaleone.data.repository.VendaRepository
import com.example.myappsaleone.domain.models.ItemVenda
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class NovaVendaViewModel(
    private val compradorRepository: CompradorRepository,
    private val produtoRepository: ProdutoRepository,
    private val vendaRepository: VendaRepository
) : ViewModel() {

    private val _compradores = MutableLiveData<List<Comprador>>()
    val compradores: LiveData<List<Comprador>> = _compradores

    private val _produtos = MutableLiveData<List<Produto>>()
    val produtos: LiveData<List<Produto>> = _produtos

    private val _itensVenda = MutableLiveData<MutableList<ItemVenda>>(mutableListOf())
    val itensVenda: LiveData<MutableList<ItemVenda>> = _itensVenda

    private val _total = MutableLiveData<Double>(0.0)
    val total: LiveData<Double> = _total

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    init {
        carregarCompradores()
        carregarProdutos()
    }

    private fun carregarCompradores() {
        viewModelScope.launch {
            compradorRepository.getAllCompradores().collectLatest { lista ->
                _compradores.value = lista
            }
        }
    }

    private fun carregarProdutos() {
        viewModelScope.launch {
            produtoRepository.getAllProdutos().collectLatest { lista ->
                _produtos.value = lista
            }
        }
    }

    fun adicionarItem(produto: Produto, quantidade: Int) {
        val itens = _itensVenda.value?.toMutableList() ?: mutableListOf()
        val index = itens.indexOfFirst { it.produto.id == produto.id }
        if (index >= 0) {
            val item = itens[index]
            itens[index] = item.copy(quantidade = item.quantidade + quantidade)
        } else {
            itens.add(ItemVenda(produto, quantidade))
        }
        _itensVenda.value = itens
        calcularTotal()
    }

    fun removerItem(position: Int) {
        val itens = _itensVenda.value?.toMutableList() ?: return
        itens.removeAt(position)
        _itensVenda.value = itens
        calcularTotal()
    }

    private fun calcularTotal() {
        val total = _itensVenda.value?.sumOf { it.subtotal } ?: 0.0
        _total.value = total
    }

    fun finalizarVenda(compradorId: Int, numeroParcelas: Int, dataPrimeira: String, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val totalValue = _total.value ?: 0.0
                if (totalValue <= 0) {
                    callback(false)
                    return@launch
                }

                // Tenta parsear a data da primeira parcela
                val dataInicio: Date = try {
                    dateFormat.parse(dataPrimeira) ?: Date()
                } catch (e: Exception) {
                    Date()
                }

                val dataAtualStr = dateFormat.format(Date())

                val venda = Venda(
                    compradorId = compradorId,
                    data = dataAtualStr,
                    total = totalValue
                )

                val valorParcela = totalValue / numeroParcelas
                val parcelas = (0 until numeroParcelas).map { i ->
                    val calendar = Calendar.getInstance()
                    calendar.time = dataInicio
                    calendar.add(Calendar.MONTH, i)
                    val dataVencimentoStr = dateFormat.format(calendar.time)

                    Parcela(
                        vendaId = 0,
                        numero = i + 1,
                        valor = valorParcela,
                        dataVencimento = dataVencimentoStr,
                        pago = false
                    )
                }

                val sucesso = vendaRepository.inserirVendaCompleta(venda, parcelas) > 0

                if (sucesso) {
                    _itensVenda.value = mutableListOf()
                    _total.value = 0.0
                    callback(true)
                } else {
                    callback(false)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                callback(false)
            }
        }
    }
}
