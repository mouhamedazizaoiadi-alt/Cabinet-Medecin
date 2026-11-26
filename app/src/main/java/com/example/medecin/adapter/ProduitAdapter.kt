package com.example.medecin.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medecin.databinding.ItemProduitBinding
import com.example.medecin.model.Produit

class ProduitAdapter(
    private var produits: List<Produit>,
    private val onVendreClick: (Produit) -> Unit,
    private val onModifierClick: (Produit) -> Unit
) : RecyclerView.Adapter<ProduitAdapter.ProduitViewHolder>() {

    class ProduitViewHolder(val binding: ItemProduitBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProduitViewHolder {
        val binding = ItemProduitBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProduitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProduitViewHolder, position: Int) {
        val item = produits[position]
        with(holder.binding) {
            tvProduitNom.text = item.nom
            tvProduitPrix.text = String.format("%.2f DT", item.prix)
            tvProduitStock.text = "Stock: ${item.quantite} unités (Seuil min: ${item.seuilMinimal})"

            if (item.estEnRupture) {
                tvRuptureBadge.visibility = View.VISIBLE
            } else {
                tvRuptureBadge.visibility = View.GONE
            }

            btnVendreProduit.setOnClickListener { onVendreClick(item) }
            btnModifierProduit.setOnClickListener { onModifierClick(item) }
        }
    }

    override fun getItemCount(): Int = produits.size

    fun updateList(newList: List<Produit>) {
        produits = newList
        notifyDataSetChanged()
    }
}
