package com.example.myappsaleone

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myappsaleone.data.database.AppDatabase
import com.example.myappsaleone.data.repository.VendaRepository
import com.example.myappsaleone.presentation.adapters.ParcelaAdapter
import com.example.myappsaleone.presentation.adapters.VendaAdapter
import com.example.myappsaleone.presentation.ui.CompradoresActivity
import com.example.myappsaleone.presentation.ui.MainViewModel
import com.example.myappsaleone.presentation.ui.NovaVendaActivity
import com.example.myappsaleone.presentation.ui.ProdutosActivity
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: VendaAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvTotalGeral: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvTotalGeral = findViewById(R.id.tvTotalVendasGeral)
        val db = AppDatabase.getInstance(this)
        val repository = VendaRepository(db)
        
        viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(repository) as T
            }
        })[MainViewModel::class.java]

        recyclerView = findViewById(R.id.recyclerViewVendas)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        adapter = VendaAdapter(emptyList()) { vendaComplet ->
            mostrarDetalhesVenda(vendaComplet)
        }
        recyclerView.adapter = adapter

        viewModel.vendas.observe(this) { lista ->
            adapter.updateList(lista)
        }

        val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
        viewModel.totalVendasGeral.observe(this) { total ->
            tvTotalGeral.text = currencyFormat.format(total)
        }

        findViewById<Button>(R.id.btnCompradores).setOnClickListener {
            startActivity(Intent(this, CompradoresActivity::class.java))
        }
        findViewById<Button>(R.id.btnProdutos).setOnClickListener {
            startActivity(Intent(this, ProdutosActivity::class.java))
        }
        findViewById<Button>(R.id.btnVendas).setOnClickListener {
            startActivity(Intent(this, NovaVendaActivity::class.java))
        }
    }

    private fun mostrarDetalhesVenda(vendaCompleta: com.example.myappsaleone.data.database.relations.VendaComCompradorEParcelas) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_detalhes_venda, null)
        val rvParcelas = dialogView.findViewById<RecyclerView>(R.id.rvParcelasDetalhes)
        val btnFechar = dialogView.findViewById<Button>(R.id.btnFecharDetalhes)
        val tvTitulo = dialogView.findViewById<TextView>(R.id.tvTituloDetalhes)

        tvTitulo.text = "Venda de ${vendaCompleta.comprador.nome}"
        rvParcelas.layoutManager = LinearLayoutManager(this)
        
        val parcelaAdapter = ParcelaAdapter(vendaCompleta.parcelas) { parcela ->
            viewModel.atualizarParcela(parcela.copy(pago = true))
            // O LiveData vai atualizar a lista automaticamente, mas o diálogo precisa ser atualizado ou fechado
            Toast.makeText(this, "Parcela paga!", Toast.LENGTH_SHORT).show()
        }
        rvParcelas.adapter = parcelaAdapter

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnFechar.setOnClickListener { dialog.dismiss() }
        
        // Observa mudanças nas vendas para atualizar as parcelas no diálogo em tempo real
        viewModel.vendas.observe(this) { vendas ->
            val atualizada = vendas.find { it.venda.id == vendaCompleta.venda.id }
            atualizada?.let { parcelaAdapter.updateList(it.parcelas) }
        }

        dialog.show()
    }
}
