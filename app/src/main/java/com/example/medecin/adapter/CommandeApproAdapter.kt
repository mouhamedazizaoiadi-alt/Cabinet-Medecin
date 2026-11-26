package com.example.medecin.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medecin.databinding.ItemCommandeApproBinding
import com.example.medecin.model.CommandeFournisseur

class CommandeApproAdapter(
    private var commandes: List<CommandeFournisseur>,
    private val onLivrerClick: (CommandeFournisseur) -> Unit
) : RecyclerView.Adapter<CommandeApproAdapter.CommandeViewHolder>() {

    class CommandeViewHolder(val binding: ItemCommandeApproBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommandeViewHolder {
        val binding = ItemCommandeApproBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CommandeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CommandeViewHolder, position: Int) {
        val item = commandes[position]
        with(holder.binding) {
            tvCmdTitle.text = "Demande d'approvisionnement #${item.id}"
            tvCmdStatut.text = item.statut
            tvCmdDetails.text = "Quantité: ${item.montant.toInt()} unités • Date: ${item.date}"

            if (item.statut.equals("Livrée", ignoreCase = true)) {
                tvCmdStatut.setBackgroundColor(Color.parseColor("#E8F5E9"))
                tvCmdStatut.setTextColor(Color.parseColor("#2E7D32"))
                btnConfirmerLivraison.visibility = View.GONE
            } else {
                tvCmdStatut.setBackgroundColor(Color.parseColor("#FFF3E0"))
                tvCmdStatut.setTextColor(Color.parseColor("#EF6C00"))
                btnConfirmerLivraison.visibility = View.VISIBLE
            }

            btnConfirmerLivraison.setOnClickListener { onLivrerClick(item) }
        }
    }

    override fun getItemCount(): Int = commandes.size

    fun updateList(newList: List<CommandeFournisseur>) {
        commandes = newList
        notifyDataSetChanged()
    }
}
