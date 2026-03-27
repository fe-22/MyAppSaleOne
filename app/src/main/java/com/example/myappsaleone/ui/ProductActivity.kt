package com.example.myappsaleone.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myappsaleone.R
import com.example.myappsaleone.data.local.AppDatabase
import com.example.myappsaleone.data.local.ProductEntity
import com.example.myappsaleone.ui.adapters.ProductAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProductActivity : AppCompatActivity() {

    private lateinit var etProductName: EditText
    private lateinit var etProductPrice: EditText
    private lateinit var etProductStock: EditText
    private lateinit var btnSaveProduct: Button
    private lateinit var rvProducts: RecyclerView
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product)

        etProductName = findViewById(R.id.et_product_name)
        etProductPrice = findViewById(R.id.et_product_price)
        etProductStock = findViewById(R.id.et_product_stock)
        btnSaveProduct = findViewById(R.id.btn_save_product)
        rvProducts = findViewById(R.id.rv_products)

        rvProducts.layoutManager = LinearLayoutManager(this)
        
        loadProducts()

        btnSaveProduct.setOnClickListener {
            saveProduct()
        }
    }

    private fun loadProducts() {
        lifecycleScope.launch(Dispatchers.IO) {
            val products = AppDatabase.getDatabase(this@ProductActivity).productDao().getAllProducts()
            withContext(Dispatchers.Main) {
                adapter = ProductAdapter(products)
                rvProducts.adapter = adapter
            }
        }
    }

    private fun saveProduct() {
        val name = etProductName.text.toString()
        val price = etProductPrice.text.toString().toDoubleOrNull() ?: 0.0
        val stock = etProductStock.text.toString().toIntOrNull() ?: 0

        if (name.isBlank()) {
            Toast.makeText(this, "Nome do produto é obrigatório", Toast.LENGTH_SHORT).show()
            return
        }

        val product = ProductEntity(name = name, price = price, stockQuantity = stock)

        lifecycleScope.launch(Dispatchers.IO) {
            AppDatabase.getDatabase(this@ProductActivity).productDao().insert(product)
            withContext(Dispatchers.Main) {
                Toast.makeText(this@ProductActivity, "Produto salvo!", Toast.LENGTH_SHORT).show()
                etProductName.text.clear()
                etProductPrice.text.clear()
                etProductStock.text.clear()
                loadProducts()
            }
        }
    }
}
