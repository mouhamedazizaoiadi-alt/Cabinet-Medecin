package com.example.medecin.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medecin.databinding.ItemFournisseurBinding
import com.example.medecin.model.Fournisseur

class FournisseurAdapter(
    private var fournisseurs: List<Fournisseur>
) : RecyclerView.Adapter<FournisseurAdapter.FournisseurViewHolder>() {

    class FournisseurViewHolder(val binding: ItemFournisseurBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FournisseurViewHolder {
        val binding = ItemFournisseurBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FournisseurViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FournisseurViewHolder, position: Int) {
        val item = fournisseurs[position]
        with(holder.binding) {
            tvFournisseurNom.text = item.nom
            tvFournisseurSpecialite.text = "Spécialité: ${item.specialite}"
            tvFournisseurContact.text = "Tél: ${item.telephone} • ${item.email}"
        }
    }

    override fun getItemCount(): Int = fournisseurs.size

    fun updateList(newList: List<Fournisseur>) {
        fournisseurs = newList
        notifyDataSetChanged()
    }
}
