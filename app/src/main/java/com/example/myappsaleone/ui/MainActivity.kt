package com.example.myappsaleone.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myappsaleone.R
import com.example.myappsaleone.data.local.AppDatabase
import com.example.myappsaleone.data.local.ProductEntity
import com.example.myappsaleone.data.local.SaleEntity
import com.example.myappsaleone.ui.adapters.SalesAdapter
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var etBuyerName: EditText
    private lateinit var etPhone: EditText
    private lateinit var etInstallments: EditText
    private lateinit var etValue: EditText
    private lateinit var rgPayment: RadioGroup
    private lateinit var btnRegister: Button
    private lateinit var btnAddItem: Button
    private lateinit var btnSelectDates: Button
    private lateinit var btnManageStock: Button
    private lateinit var rvSales: RecyclerView
    private lateinit var tvFooter: TextView
    private lateinit var spinnerProducts: Spinner
    private lateinit var tvSelectedItems: TextView

    private val dueDates = mutableListOf<Long>()
    private val selectedProductsNames = mutableListOf<String>()
    private var currentTotalValue = 0.0
    private var availableProducts = listOf<ProductEntity>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        bindViews()
        setupRecyclerView()
        setupListeners()
        loadSales()
    }

    override fun onResume() {
        super.onResume()
        loadProducts() // Recarrega o estoque sempre que voltar para esta tela
    }

    private fun bindViews() {
        etBuyerName = findViewById(R.id.et_buyer_name)
        etPhone = findViewById(R.id.et_phone)
        etInstallments = findViewById(R.id.et_installments)
        etValue = findViewById(R.id.et_value)
        rgPayment = findViewById(R.id.rg_payment)
        btnRegister = findViewById(R.id.btn_register)
        btnAddItem = findViewById(R.id.btn_add_item)
        btnSelectDates = findViewById(R.id.btn_select_dates)
        btnManageStock = findViewById(R.id.btn_manage_stock)
        rvSales = findViewById(R.id.rv_sales)
        tvFooter = findViewById(R.id.tv_footer)
        spinnerProducts = findViewById(R.id.spinner_products)
        tvSelectedItems = findViewById(R.id.tv_selected_items)
        
        tvFooter.text = "FTHEC Sistemas - CNPJ: 64.212.742/0001-63\nE-mail: fthec@fthec.com.br"
    }

    private fun loadProducts() {
        lifecycleScope.launch(Dispatchers.IO) {
            availableProducts = AppDatabase.getDatabase(this@MainActivity).productDao().getAllProducts()
            withContext(Dispatchers.Main) {
                if (availableProducts.isEmpty()) {
                    val adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_item, listOf("Estoque Vazio"))
                    spinnerProducts.adapter = adapter
                } else {
                    val productDisplay = availableProducts.map { "${it.name} - R$ ${String.format("%.2f", it.price)}" }
                    val adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_item, productDisplay)
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinnerProducts.adapter = adapter
                }
            }
        }
    }

    private fun setupRecyclerView() {
        rvSales.layoutManager = LinearLayoutManager(this)
    }

    private fun setupListeners() {
        // VAI PARA A TELA DE ESTOQUE
        btnManageStock.setOnClickListener {
            startActivity(Intent(this, ProductActivity::class.java))
        }

        // ADICIONA O PRODUTO SELECIONADO À VENDA ATUAL
        btnAddItem.setOnClickListener {
            if (availableProducts.isNotEmpty()) {
                val selectedIndex = spinnerProducts.selectedItemPosition
                val product = availableProducts[selectedIndex]
                
                selectedProductsNames.add(product.name)
                currentTotalValue += product.price
                
                tvSelectedItems.text = "Itens na venda: ${selectedProductsNames.joinToString(", ")}"
                etValue.setText(String.format("%.2f", currentTotalValue))
                
                Toast.makeText(this, "${product.name} adicionado!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Cadastre produtos no estoque primeiro!", Toast.LENGTH_SHORT).show()
            }
        }

        btnRegister.setOnClickListener { registerSale() }
        btnSelectDates.setOnClickListener { selectDueDates() }

        rgPayment.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rb_installment) {
                etInstallments.visibility = View.VISIBLE
                btnSelectDates.visibility = View.VISIBLE
            } else {
                etInstallments.visibility = View.GONE
                btnSelectDates.visibility = View.GONE
            }
        }
    }

    private fun loadSales() {
        lifecycleScope.launch(Dispatchers.IO) {
            val db = AppDatabase.getDatabase(applicationContext)
            val sales = db.saleDao().getAllSales()
            withContext(Dispatchers.Main) {
                rvSales.adapter = SalesAdapter(sales) { sale ->
                    if (sale.installments > 0) payNextInstallment(sale) else markAsPaid(sale)
                }
            }
        }
    }

    private fun payNextInstallment(sale: SaleEntity) {
        lifecycleScope.launch(Dispatchers.IO) {
            val newPaidInstallments = sale.paidInstallments + 1
            val updatedSale = sale.copy(
                paidInstallments = newPaidInstallments,
                isPaid = newPaidInstallments >= sale.installments
            )
            AppDatabase.getDatabase(applicationContext).saleDao().update(updatedSale)
            withContext(Dispatchers.Main) { loadSales() }
        }
    }

    private fun markAsPaid(sale: SaleEntity) {
        lifecycleScope.launch(Dispatchers.IO) {
            val updatedSale = sale.copy(isPaid = true)
            AppDatabase.getDatabase(applicationContext).saleDao().update(updatedSale)
            withContext(Dispatchers.Main) { loadSales() }
        }
    }

    private fun selectDueDates() {
        val parcelas = etInstallments.text.toString().toIntOrNull()
        if (parcelas == null || parcelas <= 0) {
            Toast.makeText(this, "Informe as parcelas", Toast.LENGTH_SHORT).show()
            return
        }
        dueDates.clear()
        showDatePicker(0, parcelas)
    }

    private fun showDatePicker(index: Int, total: Int) {
        if (index >= total) return
        val picker = MaterialDatePicker.Builder.datePicker().setTitleText("Data Parcela ${index + 1}").build()
        picker.addOnPositiveButtonClickListener { selection ->
            dueDates.add(selection)
            showDatePicker(index + 1, total)
        }
        picker.show(supportFragmentManager, "date")
    }

    private fun registerSale() {
        val buyerName = etBuyerName.text.toString()
        if (buyerName.isEmpty() || selectedProductsNames.isEmpty()) {
            Toast.makeText(this, "Preencha o cliente e adicione produtos!", Toast.LENGTH_SHORT).show()
            return
        }

        val sale = SaleEntity(
            buyerName = buyerName,
            phone = etPhone.text.toString(),
            productsList = selectedProductsNames.joinToString(", "),
            totalValue = currentTotalValue,
            paymentMethod = if (rgPayment.checkedRadioButtonId == R.id.rb_installment) "Parcelado" else "À vista",
            installments = etInstallments.text.toString().toIntOrNull() ?: 0,
            dueDates = dueDates.toList(),
            paidInstallments = 0,
            timestamp = System.currentTimeMillis(),
            isPaid = false
        )

        lifecycleScope.launch(Dispatchers.IO) {
            AppDatabase.getDatabase(applicationContext).saleDao().insert(sale)
            withContext(Dispatchers.Main) {
                Toast.makeText(this@MainActivity, "Venda Registrada!", Toast.LENGTH_SHORT).show()
                loadSales()
                clearForm()
            }
        }
    }

    private fun clearForm() {
        etBuyerName.text.clear()
        etPhone.text.clear()
        etInstallments.text.clear()
        etValue.text.clear()
        selectedProductsNames.clear()
        tvSelectedItems.text = "Itens na venda: Nenhum"
        currentTotalValue = 0.0
        dueDates.clear()
        rgPayment.clearCheck()
    }
}
