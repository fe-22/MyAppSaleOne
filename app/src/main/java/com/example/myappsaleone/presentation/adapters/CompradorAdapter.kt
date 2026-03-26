package com.example.myappsaleone.presentation.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myappsaleone.R
import com.example.myappsaleone.data.database.entities.Comprador

class CompradorAdapter(
    private val compradores: List<Comprador>,
    private val onItemClick: (Comprador) -> Unit,
    private val onItemLongClick: (Comprador) -> Unit
) : RecyclerView.Adapter<CompradorAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nome: TextView = itemView.findViewById(R.id.tvNomeComprador)
        val telefone: TextView = itemView.findViewById(R.id.tvTelefoneComprador)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_comprador, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val comprador = compradores[position]
        holder.nome.text = comprador.nome
        holder.telefone.text = comprador.telefone

        holder.itemView.setOnClickListener { onItemClick(comprador) }
        holder.itemView.setOnLongClickListener {
            onItemLongClick(comprador)
            true
        }
    }

    override fun getItemCount() = compradores.size
}