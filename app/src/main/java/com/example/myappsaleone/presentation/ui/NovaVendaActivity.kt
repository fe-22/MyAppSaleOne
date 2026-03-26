package com.example.myappsaleone.presentation.ui

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myappsaleone.R
import com.example.myappsaleone.data.database.AppDatabase
import com.example.myappsaleone.data.database.entities.Comprador
import com.example.myappsaleone.data.database.entities.Produto
import com.example.myappsaleone.data.repository.CompradorRepository
import com.example.myappsaleone.data.repository.ProdutoRepository
import com.example.myappsaleone.data.repository.VendaRepository
import com.example.myappsaleone.presentation.adapters.ItemVendaAdapter
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class NovaVendaActivity : AppCompatActivity() {

    private lateinit var spinnerComprador: Spinner
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvTotal: TextView
    private lateinit var btnAdicionar: Button
    private lateinit var btnFinalizar: Button

    private lateinit var viewModel: NovaVendaViewModel
    private lateinit var adapter: ItemVendaAdapter

    private var listaCompradores: List<Comprador> = emptyList()
    private var listaProdutos: List<Produto> = emptyList()

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nova_venda)

        spinnerComprador = findViewById(R.id.spinnerComprador)
        recyclerView = findViewById(R.id.recyclerViewItensVenda)
        tvTotal = findViewById(R.id.tvTotal)
        btnAdicionar = findViewById(R.id.btnAdicionarItem)
        btnFinalizar = findViewById(R.id.btnFinalizarVenda)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ItemVendaAdapter(mutableListOf())
        recyclerView.adapter = adapter

        val db = AppDatabase.getInstance(this)
        val compradorRepository = CompradorRepository(db.compradorDao())
        val produtoRepository = ProdutoRepository(db.produtoDao())
        val vendaRepository = VendaRepository(db)

        viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return NovaVendaViewModel(
                    compradorRepository,
                    produtoRepository,
                    vendaRepository
                ) as T
            }
        })[NovaVendaViewModel::class.java]

        viewModel.compradores.observe(this) { compradores ->
            listaCompradores = compradores
            val nomes = compradores.map { it.nome }
            val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_item, nomes)
            adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerComprador.adapter = adapterSpinner
        }

        viewModel.produtos.observe(this) { produtos -> listaProdutos = produtos }
        viewModel.itensVenda.observe(this) { itens -> adapter.updateList(itens) }
        viewModel.total.observe(this) { total -> tvTotal.text = "Total: ${currencyFormat.format(total)}" }

        btnAdicionar.setOnClickListener { mostrarDialogAdicionarItem() }

        btnFinalizar.setOnClickListener {
            val pos = spinnerComprador.selectedItemPosition
            if (listaCompradores.isEmpty() || pos < 0) {
                Toast.makeText(this, "Selecione um comprador", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val comprador = listaCompradores[pos]

            mostrarDialogParcelas { parcelas, data ->
                viewModel.finalizarVenda(comprador.id.toInt(), parcelas, data) { sucesso ->
                    if (sucesso) {
                        Toast.makeText(this, "Venda finalizada!", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Erro ao finalizar venda", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun mostrarDialogAdicionarItem() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_adicionar_produto, null)
        val spinnerProduto = dialogView.findViewById<Spinner>(R.id.spinnerProduto)
        val etQuantidade = dialogView.findViewById<EditText>(R.id.etQuantidade)

        val nomes = listaProdutos.map { it.nome }
        val adapterProdutos = ArrayAdapter(this, android.R.layout.simple_spinner_item, nomes)
        adapterProdutos.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerProduto.adapter = adapterProdutos

        AlertDialog.Builder(this)
            .setTitle("Adicionar Produto")
            .setView(dialogView)
            .setPositiveButton("Adicionar") { _, _ ->
                val pos = spinnerProduto.selectedItemPosition
                if (listaProdutos.isEmpty() || pos < 0) return@setPositiveButton
                val produto = listaProdutos[pos]
                val quantidade = etQuantidade.text.toString().toIntOrNull() ?: 1
                if (quantidade > 0) viewModel.adicionarItem(produto, quantidade)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarDialogParcelas(callback: (Int, String) -> Unit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_parcelas, null)
        val etParcelas = dialogView.findViewById<EditText>(R.id.etNumeroParcelas)
        val etData = dialogView.findViewById<EditText>(R.id.etDataPrimeiraParcela)
        
        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        etData.setText(sdf.format(calendar.time))

        etData.setOnClickListener {
            DatePickerDialog(this, { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                etData.setText(sdf.format(calendar.time))
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        AlertDialog.Builder(this)
            .setTitle("Parcelamento")
            .setView(dialogView)
            .setPositiveButton("Confirmar") { _, _ ->
                val numero = etParcelas.text.toString().toIntOrNull() ?: 1
                val data = etData.text.toString()
                callback(numero, data)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
