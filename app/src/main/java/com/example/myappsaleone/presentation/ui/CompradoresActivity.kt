package com.example.myappsaleone.presentation.ui

import android.app.AlertDialog
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myappsaleone.R
import com.example.myappsaleone.data.database.AppDatabase
import com.example.myappsaleone.data.database.entities.Comprador
import com.example.myappsaleone.data.repository.CompradorRepository
import com.example.myappsaleone.presentation.adapters.CompradorAdapter

class CompradoresActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CompradorAdapter
    private lateinit var viewModel: CompradorViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_compradores)

        // Inicializa ViewModel
        val dao = AppDatabase.getInstance(this).compradorDao()
        val repository = CompradorRepository(dao)
        viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return CompradorViewModel(repository) as T
            }
        })[CompradorViewModel::class.java]

        recyclerView = findViewById(R.id.recyclerViewCompradores)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Botão adicionar
        findViewById<android.widget.Button>(R.id.btnAdicionarComprador).setOnClickListener {
            mostrarDialogoComprador(null)
        }

        // Observa lista de compradores
        viewModel.compradores.observe(this) { compradores ->
            adapter = CompradorAdapter(compradores,
                onItemClick = { comprador ->
                    mostrarDialogoComprador(comprador)
                },
                onItemLongClick = { comprador ->
                    AlertDialog.Builder(this)
                        .setTitle("Excluir")
                        .setMessage("Deseja realmente excluir ${comprador.nome}?")
                        .setPositiveButton("Sim") { _, _ ->
                            viewModel.delete(comprador)
                        }
                        .setNegativeButton("Não", null)
                        .show()
                }
            )
            recyclerView.adapter = adapter
        }
    }

    private fun mostrarDialogoComprador(comprador: Comprador?) {
        val builder = AlertDialog.Builder(this)
        val inflater = layoutInflater
        val dialogView = inflater.inflate(R.layout.dialog_comprador, null)
        val etNome = dialogView.findViewById<EditText>(R.id.etNomeComprador)
        val etTelefone = dialogView.findViewById<EditText>(R.id.etTelefoneComprador)

        if (comprador != null) {
            etNome.setText(comprador.nome)
            etTelefone.setText(comprador.telefone)
        }

        builder.setView(dialogView)
            .setTitle(if (comprador == null) "Novo Comprador" else "Editar Comprador")
            .setPositiveButton("Salvar") { _, _ ->
                val nome = etNome.text.toString()
                val telefone = etTelefone.text.toString()
                if (nome.isNotBlank() && telefone.isNotBlank()) {
                    if (comprador == null) {
                        viewModel.insert(Comprador(nome = nome, telefone = telefone))
                    } else {
                        viewModel.update(comprador.copy(nome = nome, telefone = telefone))
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}