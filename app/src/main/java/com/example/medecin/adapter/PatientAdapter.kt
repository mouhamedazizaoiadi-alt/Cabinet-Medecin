package com.example.medecin.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medecin.databinding.ItemPatientBinding
import com.example.medecin.model.Patient

class PatientAdapter(
    private var patients: List<Patient>,
    private val onEditClick: (Patient) -> Unit,
    private val onDeleteClick: (Patient) -> Unit,
    private val onPrescribeClick: (Patient) -> Unit
) : RecyclerView.Adapter<PatientAdapter.PatientViewHolder>() {

    inner class PatientViewHolder(val binding: ItemPatientBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PatientViewHolder {
        val binding = ItemPatientBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PatientViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PatientViewHolder, position: Int) {
        val patient = patients[position]
        with(holder.binding) {
            tvNomComplet.text = patient.nomComplet
            tvTelephone.text = "Tél (Adresse): ${patient.telephone}"
            tvMotDePasse.text = "Mot de passe: ${patient.motDePasse}"
            tvAvatar.text = if (patient.nom.isNotEmpty()) patient.nom.take(1).uppercase() else "P"

            btnModifier.setOnClickListener { onEditClick(patient) }
            btnSupprimer.setOnClickListener { onDeleteClick(patient) }
            btnPrescrire.setOnClickListener { onPrescribeClick(patient) }
        }
    }

    override fun getItemCount(): Int = patients.size

    fun updateList(newList: List<Patient>) {
        patients = newList
        notifyDataSetChanged()
    }
}
