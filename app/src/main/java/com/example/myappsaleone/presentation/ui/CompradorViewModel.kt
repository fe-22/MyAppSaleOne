package com.example.myappsaleone.presentation.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.myappsaleone.data.database.entities.Comprador
import com.example.myappsaleone.data.repository.CompradorRepository
import kotlinx.coroutines.launch

class CompradorViewModel(private val repository: CompradorRepository) : ViewModel() {

    val compradores: LiveData<List<Comprador>> = repository.getAllCompradores().asLiveData()

    fun insert(comprador: Comprador) = viewModelScope.launch {
        repository.insert(comprador)
    }

    fun update(comprador: Comprador) = viewModelScope.launch {
        repository.update(comprador)
    }

    fun delete(comprador: Comprador) = viewModelScope.launch {
        repository.delete(comprador)
    }
}