package com.example.myappsaleone.presentation.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.myappsaleone.data.database.entities.Produto
import com.example.myappsaleone.data.repository.ProdutoRepository
import kotlinx.coroutines.launch

class ProdutoViewModel(private val repository: ProdutoRepository) : ViewModel() {

    val produtos: LiveData<List<Produto>> = repository.getAllProdutos().asLiveData()

    fun insert(produto: Produto) = viewModelScope.launch {
        repository.insert(produto)
    }

    fun update(produto: Produto) = viewModelScope.launch {
        repository.update(produto)
    }

    fun delete(produto: Produto) = viewModelScope.launch {
        repository.delete(produto)
    }
}