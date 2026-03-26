package com.example.myappsaleone.presentation.ui

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myappsaleone.R
import com.example.myappsaleone.data.database.AppDatabase
import com.example.myappsaleone.data.database.entities.Produto
import com.example.myappsaleone.data.repository.ProdutoRepository
import com.example.myappsaleone.presentation.adapters.ProdutoAdapter

class ProdutosActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProdutoAdapter
    private lateinit var viewModel: ProdutoViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_produtos)

        // Inicializa ViewModel
        val dao = AppDatabase.getInstance(this).produtoDao()
        val repository = ProdutoRepository(dao)
        viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return ProdutoViewModel(repository) as T
            }
        })[ProdutoViewModel::class.java]

        recyclerView = findViewById(R.id.recyclerViewProdutos)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Botão adicionar
        findViewById<Button>(R.id.btnAdicionarProduto).setOnClickListener {
            mostrarDialogoProduto(null)
        }

        // Observa lista de produtos
        viewModel.produtos.observe(this) { produtos ->
            adapter = ProdutoAdapter(produtos,
                onItemClick = { produto ->
                    mostrarDialogoProduto(produto)
                },
                onItemLongClick = { produto ->
                    AlertDialog.Builder(this)
                        .setTitle("Excluir")
                        .setMessage("Deseja realmente excluir ${produto.nome}?")
                        .setPositiveButton("Sim") { _, _ ->
                            viewModel.delete(produto)
                        }
                        .setNegativeButton("Não", null)
                        .show()
                }
            )
            recyclerView.adapter = adapter
        }
    }

    private fun mostrarDialogoProduto(produto: Produto?) {
        val builder = AlertDialog.Builder(this)
        val dialogView = layoutInflater.inflate(R.layout.dialog_produto, null)
        val etNome = dialogView.findViewById<EditText>(R.id.etNomeProduto)
        val etPreco = dialogView.findViewById<EditText>(R.id.etPrecoProduto)
        val etQuantidade = dialogView.findViewById<EditText>(R.id.etQuantidadeProduto)

        if (produto != null) {
            etNome.setText(produto.nome)
            etPreco.setText(produto.preco.toString())
            etQuantidade.setText(produto.quantidade.toString())
        }

        builder.setView(dialogView)
            .setTitle(if (produto == null) "Novo Produto" else "Editar Produto")
            .setPositiveButton("Salvar") { _, _ ->
                val nome = etNome.text.toString()
                val precoStr = etPreco.text.toString()
                val qtdStr = etQuantidade.text.toString()

                if (nome.isNotBlank() && precoStr.isNotBlank() && qtdStr.isNotBlank()) {
                    val preco = precoStr.toDoubleOrNull()
                    val quantidade = qtdStr.toIntOrNull() ?: 0

                    if (preco != null) {
                        if (produto == null) {
                            viewModel.insert(Produto(nome = nome, preco = preco, quantidade = quantidade))
                        } else {
                            viewModel.update(produto.copy(nome = nome, preco = preco, quantidade = quantidade))
                        }
                    } else {
                        Toast.makeText(this, "Preço inválido", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
