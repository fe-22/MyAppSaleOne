package com.example.myappsaleone.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myappsaleone.R
import com.example.myappsaleone.data.local.SaleEntity
import java.text.SimpleDateFormat
import java.util.*

class SalesAdapter(
    private val sales: List<SaleEntity>,
    private val onPayClick: (SaleEntity) -> Unit
) : RecyclerView.Adapter<SalesAdapter.ViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_sale, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val sale = sales[position]
        
        holder.tvName.text = sale.buyerName
        
        // Exibe o valor total e os produtos selecionados
        holder.tvValue.text = "R$ ${String.format("%.2f", sale.totalValue)}\nItens: ${sale.productsList}"
        
        // Lógica de parcelas
        if (sale.installments > 0) {
            val valorParcela = sale.totalValue / sale.installments
            val statusParcelas = "Parcelas: ${sale.paidInstallments}/${sale.installments} (R$ ${String.format("%.2f", valorParcela)} cada)"
            holder.tvStatus.text = "Pagamento: ${sale.paymentMethod}\n$statusParcelas"
            
            // Exibindo as datas das parcelas de forma mais legível (uma por linha ou com quebra)
            if (sale.dueDates.isNotEmpty()) {
                val datesText = StringBuilder("Vencimentos:\n")
                sale.dueDates.forEachIndexed { index, timestamp ->
                    val dateStr = dateFormat.format(Date(timestamp))
                    val status = if (index < sale.paidInstallments) " [PAGO]" else ""
                    datesText.append("• Parcela ${index + 1}: $dateStr$status\n")
                }
                holder.tvDueDates.text = datesText.toString().trim()
                holder.tvDueDates.visibility = View.VISIBLE
            } else {
                holder.tvDueDates.visibility = View.GONE
            }
            
            holder.btnPay.text = if (sale.paidInstallments < sale.installments) "Pagar Próxima Parcela" else "Venda Quitada"
            holder.btnPay.isEnabled = sale.paidInstallments < sale.installments
        } else {
            val status = if (sale.isPaid) "PAGO" else "PENDENTE"
            holder.tvStatus.text = "Pagamento: ${sale.paymentMethod} ($status)"
            holder.tvDueDates.visibility = View.GONE
            holder.btnPay.text = "Marcar como Pago"
            holder.btnPay.isEnabled = !sale.isPaid
        }
        
        holder.btnPay.setOnClickListener { onPayClick(sale) }
    }

    override fun getItemCount() = sales.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tv_name)
        val tvValue: TextView = itemView.findViewById(R.id.tv_value)
        val tvStatus: TextView = itemView.findViewById(R.id.tv_status)
        val tvDueDates: TextView = itemView.findViewById(R.id.tv_due_dates)
        val btnPay: Button = itemView.findViewById(R.id.btn_pay)
    }
}
