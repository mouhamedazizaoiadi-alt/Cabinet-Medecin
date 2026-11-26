package com.example.medecin.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medecin.databinding.ItemOrdonnanceBinding
import com.example.medecin.model.Ordonnance
import com.example.medecin.model.Patient

class OrdonnanceAdapter(
    private var ordonnances: List<Ordonnance>,
    private val getPatientName: (Long) -> String,
    private val onViewClick: (Ordonnance) -> Unit,
    private val onDeleteClick: (Ordonnance) -> Unit
) : RecyclerView.Adapter<OrdonnanceAdapter.OrdonnanceViewHolder>() {

    class OrdonnanceViewHolder(val binding: ItemOrdonnanceBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrdonnanceViewHolder {
        val binding = ItemOrdonnanceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrdonnanceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrdonnanceViewHolder, position: Int) {
        val ord = ordonnances[position]
        with(holder.binding) {
            tvOrdDate.text = ord.date
            tvPatientName.text = "Patient: ${getPatientName(ord.patientId)}"

            // Summary of medicaments
            val summaryBuilder = StringBuilder()
            ord.medicaments.forEachIndexed { index, m ->
                summaryBuilder.append("• ${m.nom}")
                if (m.dosage.isNotEmpty()) summaryBuilder.append(" ${m.dosage}")
                if (m.frequence.isNotEmpty()) summaryBuilder.append(" (${m.frequence}")
                if (m.duree.isNotEmpty()) summaryBuilder.append(", ${m.duree})") else if (m.frequence.isNotEmpty()) summaryBuilder.append(")")
                if (index < ord.medicaments.size - 1) summaryBuilder.append("\n")
            }
            tvMedicamentsSummary.text = if (summaryBuilder.isNotEmpty()) summaryBuilder.toString() else "Aucun médicament"

            if (ord.notes.isNotBlank()) {
                tvNotes.visibility = View.VISIBLE
                tvNotes.text = "Notes: ${ord.notes}"
            } else {
                tvNotes.visibility = View.GONE
            }

            btnVoirDetails.setOnClickListener { onViewClick(ord) }
            btnSupprimerOrd.setOnClickListener { onDeleteClick(ord) }
        }
    }

    override fun getItemCount(): Int = ordonnances.size

    fun updateList(newList: List<Ordonnance>) {
        ordonnances = newList
        notifyDataSetChanged()
    }
}
