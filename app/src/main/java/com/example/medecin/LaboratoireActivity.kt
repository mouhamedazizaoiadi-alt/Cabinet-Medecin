package com.example.medecin

import android.R
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.medecin.adapter.LaboratoireAdapter
import com.example.medecin.databinding.ActivityLaboratoireBinding
import com.example.medecin.db.DatabaseHelper
import com.example.medecin.model.CaisseTransaction
import com.example.medecin.model.LaboratoireAnalyse
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LaboratoireActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLaboratoireBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: LaboratoireAdapter
    private var analysesList = listOf<LaboratoireAnalyse>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLaboratoireBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        setupRecyclerView()
        setupListeners()
        loadAnalyses()
    }

    private fun setupRecyclerView() {
        adapter = LaboratoireAdapter(
            analyses = emptyList(),
            getPatientName = { pId -> dbHelper.getPatientById(pId)?.nomComplet ?: "Inconnu" },
            onSaisirResultatClick = { analyse -> showSaisirResultatDialog(analyse) }
        )

        binding.rvAnalyses.layoutManager = LinearLayoutManager(this)
        binding.rvAnalyses.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnBackLaboratoire.setOnClickListener { finish() }

        binding.btnNewAnalyse.setOnClickListener {
            showAddAnalyseDialog()
        }
    }

    private fun loadAnalyses() {
        analysesList = dbHelper.getAllAnalyses()
        adapter.updateList(analysesList)

        if (analysesList.isEmpty()) {
            binding.layoutEmptyAnalyses.visibility = View.VISIBLE
            binding.rvAnalyses.visibility = View.GONE
        } else {
            binding.layoutEmptyAnalyses.visibility = View.GONE
            binding.rvAnalyses.visibility = View.VISIBLE
        }
    }

    private fun showAddAnalyseDialog() {
        val patients = dbHelper.getAllPatients()
        if (patients.isEmpty()) {
            Toast.makeText(this, "Aucun patient disponible. Veuillez d'abord ajouter des patients dans l'espace Secrétaire.", Toast.LENGTH_LONG).show()
            return
        }

        val patientNames = patients.map { "${it.nomComplet} (${it.telephone})" }
        val spinnerPatient = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@LaboratoireActivity,
                R.layout.simple_spinner_item,
                patientNames
            ).apply {
                setDropDownViewResource(R.layout.simple_spinner_dropdown_item)
            }
        }

        val etType = EditText(this).apply { hint = "Type d'analyse (ex: Glycémie à jeun, NFS)" }
        val etPrix = EditText(this).apply {
            hint = "Prix de l'analyse (DT)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText("30.00")
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
            addView(TextView(this@LaboratoireActivity).apply {
                text = "Sélectionner le Patient :"
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
            })
            addView(spinnerPatient)
            addView(etType)
            addView(etPrix)
        }

        AlertDialog.Builder(this)
            .setTitle("Nouvelle Demande d'Analyse Labo")
            .setView(layout)
            .setPositiveButton("Enregistrer") { _, _ ->
                val selectedIdx = spinnerPatient.selectedItemPosition
                val selectedPatient = if (selectedIdx in patients.indices) patients[selectedIdx] else patients[0]

                val type = etType.text.toString().trim()
                val prix = etPrix.text.toString().toDoubleOrNull() ?: 30.0

                if (type.isNotEmpty()) {
                    val dateToday = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                    val analyse = LaboratoireAnalyse(
                        patientId = selectedPatient.id,
                        typeAnalyse = type,
                        dateDemande = dateToday,
                        resultats = "En attente de prélèvement",
                        statut = "En cours",
                        prix = prix
                    )
                    dbHelper.addAnalyse(analyse)
                    Toast.makeText(this, "Demande enregistrée pour ${selectedPatient.nomComplet}", Toast.LENGTH_SHORT).show()
                    loadAnalyses()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun showSaisirResultatDialog(analyse: LaboratoireAnalyse) {
        val input = EditText(this).apply {
            hint = "Saisir les résultats de l'analyse..."
            setText(analyse.resultats)
        }

        AlertDialog.Builder(this)
            .setTitle("Envoyer les résultats au Médecin")
            .setView(input)
            .setPositiveButton("Envoyer au Médecin") { _, _ ->
                val res = input.text.toString().trim()
                if (res.isNotEmpty()) {
                    dbHelper.updateAnalyseResultats(analyse.id, res, "Terminé")

                    // Log Revenue in Caisse Journal
                    val dateToday = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                    val patient = dbHelper.getPatientById(analyse.patientId)
                    val patientName = patient?.nomComplet ?: "Patient"

                    val caisse = CaisseTransaction(
                        patientId = analyse.patientId,
                        date = dateToday,
                        montant = analyse.prix,
                        type = "RECETTE",
                        categorie = "Laboratoire",
                        libelle = "Analyse Labo (${analyse.typeAnalyse}) - $patientName",
                        modePaiement = "Espèces"
                    )
                    dbHelper.addCaisseTransaction(caisse)

                    Toast.makeText(this, "Résultats envoyés au médecin et encaissement de ${analyse.prix} DT enregistré en caisse !", Toast.LENGTH_LONG).show()
                    loadAnalyses()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }
}
