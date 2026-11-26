package com.example.medecin.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medecin.databinding.ItemCaisseTransactionBinding
import com.example.medecin.model.CaisseTransaction

class CaisseAdapter(
    private var transactions: List<CaisseTransaction>,
    private val getPatientName: (Long?) -> String?,
    private val onDeleteClick: (CaisseTransaction) -> Unit
) : RecyclerView.Adapter<CaisseAdapter.CaisseViewHolder>() {

    class CaisseViewHolder(val binding: ItemCaisseTransactionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CaisseViewHolder {
        val binding = ItemCaisseTransactionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CaisseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CaisseViewHolder, position: Int) {
        val item = transactions[position]
        with(holder.binding) {
            tvLibelle.text = item.libelle
            tvCategoryBadge.text = item.categorie

            val patientName = getPatientName(item.patientId)
            val subDetails = StringBuilder("${item.date} • ${item.modePaiement}")
            if (!patientName.isNullOrBlank()) {
                subDetails.append(" • Patient: $patientName")
            }
            tvSubDetails.text = subDetails.toString()

            val formattedMontant = String.format("%.2f DT", item.montant)

            if (item.isRecette) {
                tvTypeBadge.text = "+ RECETTE"
                tvTypeBadge.setBackgroundColor(Color.parseColor("#E8F5E9"))
                tvTypeBadge.setTextColor(Color.parseColor("#2E7D32"))

                tvMontant.text = "+ $formattedMontant"
                tvMontant.setTextColor(Color.parseColor("#2E7D32"))
            } else {
                tvTypeBadge.text = "- DÉPENSE"
                tvTypeBadge.setBackgroundColor(Color.parseColor("#FFEBEE"))
                tvTypeBadge.setTextColor(Color.parseColor("#D32F2F"))

                tvMontant.text = "- $formattedMontant"
                tvMontant.setTextColor(Color.parseColor("#D32F2F"))
            }

            btnDeleteTransaction.setOnClickListener { onDeleteClick(item) }
        }
    }

    override fun getItemCount(): Int = transactions.size

    fun updateList(newList: List<CaisseTransaction>) {
        transactions = newList
        notifyDataSetChanged()
    }
}
