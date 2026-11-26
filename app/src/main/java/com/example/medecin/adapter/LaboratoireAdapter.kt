package com.example.medecin.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medecin.databinding.ItemAnalyseBinding
import com.example.medecin.model.LaboratoireAnalyse
import java.util.Locale

class LaboratoireAdapter(
    private var analyses: List<LaboratoireAnalyse>,
    private val getPatientName: (Long) -> String,
    private val onSaisirResultatClick: (LaboratoireAnalyse) -> Unit
) : RecyclerView.Adapter<LaboratoireAdapter.LaboratoireViewHolder>() {

    class LaboratoireViewHolder(val binding: ItemAnalyseBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LaboratoireViewHolder {
        val binding = ItemAnalyseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LaboratoireViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LaboratoireViewHolder, position: Int) {
        val item = analyses[position]
        with(holder.binding) {
            tvAnalyseType.text = item.typeAnalyse
            tvAnalyseStatut.text = item.statut
            tvAnalysePatient.text = "Patient: ${getPatientName(item.patientId)}"
            tvAnalysePrix.text = String.format(Locale.getDefault(), "%.2f DT", item.prix)
            tvAnalyseDate.text = "Date: ${item.dateDemande}"
            tvAnalyseResultats.text = "Résultats: ${item.resultats}"

            btnSaisirResultat.setOnClickListener { onSaisirResultatClick(item) }
        }
    }

    override fun getItemCount(): Int = analyses.size

    fun updateList(newList: List<LaboratoireAnalyse>) {
        analyses = newList
        notifyDataSetChanged()
    }
}
