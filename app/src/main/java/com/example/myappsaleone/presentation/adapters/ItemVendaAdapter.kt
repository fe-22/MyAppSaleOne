package com.example.myappsaleone.presentation.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myappsaleone.R
import com.example.myappsaleone.domain.models.ItemVenda
import java.text.NumberFormat
import java.util.Locale

class ItemVendaAdapter(
    private val itens: MutableList<ItemVenda>
) : RecyclerView.Adapter<ItemVendaAdapter.ViewHolder>() {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNome: TextView = itemView.findViewById(R.id.tvProdutoNome)
        val tvQuantidade: TextView = itemView.findViewById(R.id.tvProdutoQuantidade)
        val tvSubtotal: TextView = itemView.findViewById(R.id.tvProdutoSubtotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_venda_produto, parent, false) // ✅ corrigido
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = itens[position]

        holder.tvNome.text = item.produto.nome
        holder.tvQuantidade.text = item.quantidade.toString()
        holder.tvSubtotal.text = currencyFormat.format(item.subtotal)
    }

    override fun getItemCount() = itens.size

    fun updateList(newList: List<ItemVenda>) {
        itens.clear()
        itens.addAll(newList)
        notifyDataSetChanged()
    }
}