package com.example.myappsaleone.presentation.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myappsaleone.R
import com.example.myappsaleone.data.database.entities.Parcela
import java.text.NumberFormat
import java.util.Locale

class ParcelaAdapter(
    private var lista: List<Parcela>,
    private val onPagarClick: (Parcela) -> Unit
) : RecyclerView.Adapter<ParcelaAdapter.ParcelaViewHolder>() {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    inner class ParcelaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNumero: TextView = view.findViewById(R.id.tvNumeroParcela)
        val tvValor: TextView = view.findViewById(R.id.tvValorParcela)
        val tvVencimento: TextView = view.findViewById(R.id.tvVencimentoParcela)
        val btnPagar: Button = view.findViewById(R.id.btnPagarParcela)

        fun bind(parcela: Parcela) {
            tvNumero.text = "${parcela.numero}ª"
            tvValor.text = currencyFormat.format(parcela.valor)
            tvVencimento.text = "Vencimento: ${parcela.dataVencimento}"

            if (parcela.pago) {
                btnPagar.text = "Pago"
                btnPagar.isEnabled = false
                btnPagar.alpha = 0.5f
            } else {
                btnPagar.text = "Pagar"
                btnPagar.isEnabled = true
                btnPagar.alpha = 1.0f
                btnPagar.setOnClickListener { onPagarClick(parcela) }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ParcelaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_parcela_detalhe, parent, false)
        return ParcelaViewHolder(view)
    }

    override fun onBindViewHolder(holder: ParcelaViewHolder, position: Int) {
        holder.bind(lista[position])
    }

    override fun getItemCount() = lista.size

    fun updateList(newList: List<Parcela>) {
        lista = newList
        notifyDataSetChanged()
    }
}
