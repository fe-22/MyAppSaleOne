package com.example.myappsaleone.presentation.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myappsaleone.R
import com.example.myappsaleone.data.database.relations.VendaComCompradorEParcelas
import java.text.NumberFormat
import java.util.Locale

class VendaAdapter(
    private var lista: List<VendaComCompradorEParcelas>,
    private val onItemClick: (VendaComCompradorEParcelas) -> Unit
) : RecyclerView.Adapter<VendaAdapter.VendaViewHolder>() {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    inner class VendaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNome: TextView = view.findViewById(R.id.tvCompradorNome)
        val tvData: TextView = view.findViewById(R.id.tvDataVenda)
        val tvTotal: TextView = view.findViewById(R.id.tvValorTotal)
        val tvStatus: TextView = view.findViewById(R.id.tvStatusParcelas)

        fun bind(item: VendaComCompradorEParcelas) {
            tvData.text = "Data: ${item.venda.data}"
            tvTotal.text = currencyFormat.format(item.venda.total)
            
            val pagas = item.parcelas.count { it.pago }
            val totalParcelas = item.parcelas.size
            
            // ✅ Mostra o valor de cada parcela na lista principal
            val valorParcela = if (totalParcelas > 0) item.parcelas[0].valor else 0.0
            tvStatus.text = "${totalParcelas}x de ${currencyFormat.format(valorParcela)} (Pagas: $pagas/$totalParcelas)"

            tvNome.text = item.comprador.nome
            
            itemView.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VendaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_venda, parent, false)
        return VendaViewHolder(view)
    }

    override fun onBindViewHolder(holder: VendaViewHolder, position: Int) {
        holder.bind(lista[position])
    }

    override fun getItemCount() = lista.size

    fun updateList(newList: List<VendaComCompradorEParcelas>) {
        lista = newList
        notifyDataSetChanged()
    }
}
