package com.example.medecin

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.medecin.adapter.PatientAdapter
import com.example.medecin.databinding.ActivitySecretaryBinding
import com.example.medecin.databinding.DialogAddPatientBinding
import com.example.medecin.db.DatabaseHelper
import com.example.medecin.model.Patient

class SecretaryActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySecretaryBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: PatientAdapter
    private var allPatients = mutableListOf<Patient>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySecretaryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        setupRecyclerView()
        setupListeners()
        loadPatients()
    }

    override fun onResume() {
        super.onResume()
        loadPatients()
    }

    private fun setupRecyclerView() {
        adapter = PatientAdapter(
            patients = emptyList(),
            onEditClick = { patient -> showAddOrEditPatientDialog(patient) },
            onDeleteClick = { patient -> confirmDeletePatient(patient) },
            onPrescribeClick = { patient ->
                val intent = Intent(this, DoctorActivity::class.java).apply {
                    putExtra("PATIENT_ID", patient.id)
                }
                startActivity(intent)
            }
        )

        binding.rvPatients.layoutManager = LinearLayoutManager(this)
        binding.rvPatients.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnBackSecretary.setOnClickListener { finish() }

        binding.fabAddPatient.setOnClickListener {
            showAddOrEditPatientDialog(null)
        }

        binding.etSearchPatient.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterPatients(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadPatients() {
        allPatients = dbHelper.getAllPatients().toMutableList()
        filterPatients(binding.etSearchPatient.text.toString())
    }

    private fun filterPatients(query: String) {
        val filtered = if (query.isBlank()) {
            allPatients
        } else {
            val q = query.trim().lowercase()
            allPatients.filter {
                it.nom.lowercase().contains(q) ||
                        it.prenom.lowercase().contains(q) ||
                        it.telephone.lowercase().contains(q)
            }
        }

        adapter.updateList(filtered)

        if (filtered.isEmpty()) {
            binding.layoutEmptyPatients.visibility = View.VISIBLE
            binding.rvPatients.visibility = View.GONE
        } else {
            binding.layoutEmptyPatients.visibility = View.GONE
            binding.rvPatients.visibility = View.VISIBLE
        }
    }

    private fun showAddOrEditPatientDialog(patientToEdit: Patient?) {
        val dialogBinding = DialogAddPatientBinding.inflate(LayoutInflater.from(this))

        if (patientToEdit != null) {
            dialogBinding.tvDialogTitle.text = "Modifier le Patient"
            dialogBinding.etNom.setText(patientToEdit.nom)
            dialogBinding.etPrenom.setText(patientToEdit.prenom)
            dialogBinding.etTelephone.setText(patientToEdit.telephone)
            dialogBinding.etMotDePasse.setText(patientToEdit.motDePasse)
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setPositiveButton("Enregistrer", null)
            .setNegativeButton("Annuler", null)
            .create()

        dialog.setOnShowListener {
            val btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            btnSave.setOnClickListener {
                val nom = dialogBinding.etNom.text.toString().trim()
                val prenom = dialogBinding.etPrenom.text.toString().trim()
                val tel = dialogBinding.etTelephone.text.toString().trim()
                val mdp = dialogBinding.etMotDePasse.text.toString().trim()

                if (nom.isEmpty() || prenom.isEmpty() || tel.isEmpty() || mdp.isEmpty()) {
                    Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (patientToEdit == null) {
                    val newPatient = Patient(
                        nom = nom,
                        prenom = prenom,
                        telephone = tel,
                        motDePasse = mdp
                    )
                    val result = dbHelper.addPatient(newPatient)
                    if (result != -1L) {
                        Toast.makeText(this, "Patient ajouté avec succès", Toast.LENGTH_SHORT).show()
                        loadPatients()
                        dialog.dismiss()
                    } else {
                        Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val updatedPatient = Patient(
                        id = patientToEdit.id,
                        nom = nom,
                        prenom = prenom,
                        telephone = tel,
                        motDePasse = mdp
                    )
                    val result = dbHelper.updatePatient(updatedPatient)
                    if (result > 0) {
                        Toast.makeText(this, "Patient mis à jour", Toast.LENGTH_SHORT).show()
                        loadPatients()
                        dialog.dismiss()
                    } else {
                        Toast.makeText(this, "Erreur de mise à jour", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        dialog.show()
    }

    private fun confirmDeletePatient(patient: Patient) {
        AlertDialog.Builder(this)
            .setTitle("Supprimer le patient")
            .setMessage("Voulez-vous vraiment supprimer ${patient.nomComplet} ? Toutes ses ordonnances seront également supprimées.")
            .setPositiveButton("Supprimer") { _, _ ->
                val result = dbHelper.deletePatient(patient.id)
                if (result > 0) {
                    Toast.makeText(this, "Patient supprimé", Toast.LENGTH_SHORT).show()
                    loadPatients()
                } else {
                    Toast.makeText(this, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }
}
