package com.example.medecin.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medecin.databinding.ItemDelivranceBinding
import com.example.medecin.model.PharmacienDelivrance

class PharmacienAdapter(
    private var delivrances: List<PharmacienDelivrance>,
    private val getPatientName: (Long) -> String
) : RecyclerView.Adapter<PharmacienAdapter.PharmacienViewHolder>() {

    class PharmacienViewHolder(val binding: ItemDelivranceBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PharmacienViewHolder {
        val binding = ItemDelivranceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PharmacienViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PharmacienViewHolder, position: Int) {
        val item = delivrances[position]
        with(holder.binding) {
            tvDelivranceDate.text = item.date
            tvDelivranceStatut.text = item.statut
            tvDelivrancePatient.text = "Patient: ${getPatientName(item.patientId)}"
            tvDelivranceMeds.text = "Médicaments: ${item.medicamentsDelivres}"
            tvPharmacienNom.text = "Pharmacien: ${item.pharmacienNom}"
        }
    }

    override fun getItemCount(): Int = delivrances.size

    fun updateList(newList: List<PharmacienDelivrance>) {
        delivrances = newList
        notifyDataSetChanged()
    }
}
