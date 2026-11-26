package com.example.medecin.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medecin.databinding.ItemReservationBinding
import com.example.medecin.model.Reservation

class ReservationAdapter(
    private var reservations: List<Reservation>,
    private val getPatientName: (Long) -> String,
    private val onPayerClick: (Reservation) -> Unit,
    private val onDeleteClick: (Reservation) -> Unit
) : RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder>() {

    class ReservationViewHolder(val binding: ItemReservationBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReservationViewHolder {
        val binding = ItemReservationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ReservationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReservationViewHolder, position: Int) {
        val res = reservations[position]
        with(holder.binding) {
            tvResDateHeure.text = "${res.date} à ${res.heure}"
            tvResPatient.text = "Patient: ${getPatientName(res.patientId)}"
            tvResMotif.text = "Motif: ${res.motif}"
            tvResMontant.text = String.format("Montant: %.2f DT", res.montant)
            tvResStatut.text = res.statut

            if (res.paiementEnLigne == 1) {
                tvResStatut.setBackgroundColor(Color.parseColor("#E8F5E9"))
                tvResStatut.setTextColor(Color.parseColor("#2E7D32"))
                btnPayerEnLigne.visibility = View.GONE
            } else {
                tvResStatut.setBackgroundColor(Color.parseColor("#FFF8E1"))
                tvResStatut.setTextColor(Color.parseColor("#F57C00"))
                btnPayerEnLigne.visibility = View.VISIBLE
            }

            btnPayerEnLigne.setOnClickListener { onPayerClick(res) }
            btnSupprimerRes.setOnClickListener { onDeleteClick(res) }
        }
    }

    override fun getItemCount(): Int = reservations.size

    fun updateList(newList: List<Reservation>) {
        reservations = newList
        notifyDataSetChanged()
    }
}
