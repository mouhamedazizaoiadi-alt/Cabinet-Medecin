package com.example.medecin

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.medecin.adapter.LaboratoireAdapter
import com.example.medecin.adapter.OrdonnanceAdapter
import com.example.medecin.databinding.ActivityDoctorBinding
import com.example.medecin.databinding.DialogAddOrdonnanceBinding
import com.example.medecin.databinding.DialogViewOrdonnanceBinding
import com.example.medecin.databinding.ItemMedicamentInputBinding
import com.example.medecin.db.DatabaseHelper
import com.example.medecin.model.LaboratoireAnalyse
import com.example.medecin.model.Medicament
import com.example.medecin.model.Ordonnance
import com.example.medecin.model.Patient
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DoctorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDoctorBinding
    private lateinit var dbHelper: DatabaseHelper

    private lateinit var ordonnanceAdapter: OrdonnanceAdapter
    private lateinit var laboratoireAdapter: LaboratoireAdapter

    private var patientsList = listOf<Patient>()
    private var selectedPatient: Patient? = null
    private var preselectedPatientId: Long = -1L
    private var currentTab = "ORDONNANCES" // "ORDONNANCES" ou "LABO"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDoctorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        preselectedPatientId = intent.getLongExtra("PATIENT_ID", -1L)

        setupAdapters()
        setupListeners()
        loadPatientsSpinner()
    }

    private fun setupAdapters() {
        ordonnanceAdapter = OrdonnanceAdapter(
            ordonnances = emptyList(),
            getPatientName = { pId -> dbHelper.getPatientById(pId)?.nomComplet ?: "Inconnu" },
            onViewClick = { ord -> showViewOrdonnanceDialog(ord) },
            onDeleteClick = { ord ->
                dbHelper.deleteOrdonnance(ord.id)
                Toast.makeText(this, "Ordonnance supprimée", Toast.LENGTH_SHORT).show()
                loadContent()
            }
        )

        laboratoireAdapter = LaboratoireAdapter(
            analyses = emptyList(),
            getPatientName = { pId -> dbHelper.getPatientById(pId)?.nomComplet ?: "Inconnu" },
            onSaisirResultatClick = { analyse ->
                Toast.makeText(this, "Résultats reçus du labo: ${analyse.resultats}", Toast.LENGTH_LONG).show()
            }
        )

        binding.rvDoctorContent.layoutManager = LinearLayoutManager(this)
        binding.rvDoctorContent.adapter = ordonnanceAdapter
    }

    private fun setupListeners() {
        binding.btnBackDoctor.setOnClickListener { finish() }

        binding.btnTabOrdonnances.setOnClickListener {
            currentTab = "ORDONNANCES"
            updateTabsUI()
            loadContent()
        }

        binding.btnTabLabo.setOnClickListener {
            currentTab = "LABO"
            updateTabsUI()
            loadContent()
        }

        binding.btnNewAction.setOnClickListener {
            val patient = selectedPatient
            if (patient == null) {
                Toast.makeText(this, "Veuillez sélectionner un patient", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (currentTab == "ORDONNANCES") {
                showAddOrdonnanceDialog(patient)
            } else {
                showDemandeAnalyseLaboDialog(patient)
            }
        }
    }

    private fun updateTabsUI() {
        if (currentTab == "ORDONNANCES") {
            binding.btnTabOrdonnances.setBackgroundColor(getColor(R.color.secondary_medical))
            binding.btnTabOrdonnances.setTextColor(getColor(R.color.white))
            binding.btnTabLabo.setBackgroundColor(getColor(R.color.white))
            binding.btnTabLabo.setTextColor(getColor(R.color.text_primary))

            binding.tvSectionHeader.text = "Ordonnances du Patient"
            binding.btnNewAction.visibility = View.VISIBLE
            binding.btnNewAction.text = "+ Nouvelle Ordonnance"
            binding.rvDoctorContent.adapter = ordonnanceAdapter
        } else {
            binding.btnTabLabo.setBackgroundColor(getColor(R.color.secondary_medical))
            binding.btnTabLabo.setTextColor(getColor(R.color.white))
            binding.btnTabOrdonnances.setBackgroundColor(getColor(R.color.white))
            binding.btnTabOrdonnances.setTextColor(getColor(R.color.text_primary))

            binding.tvSectionHeader.text = "Analyses Laboratoire du Patient"
            binding.btnNewAction.visibility = View.VISIBLE
            binding.btnNewAction.text = "+ Prescrire Analyse (ex: NFS)"
            binding.rvDoctorContent.adapter = laboratoireAdapter
        }
    }

    private fun loadPatientsSpinner() {
        patientsList = dbHelper.getAllPatients()
        if (patientsList.isEmpty()) {
            Toast.makeText(this, "Aucun patient disponible", Toast.LENGTH_LONG).show()
            return
        }

        val patientNames = patientsList.map { "${it.nomComplet} (${it.telephone})" }
        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            patientNames
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerPatients.adapter = spinnerAdapter

        var selectionIndex = 0
        if (preselectedPatientId != -1L) {
            val found = patientsList.indexOfFirst { it.id == preselectedPatientId }
            if (found != -1) selectionIndex = found
        }
        binding.spinnerPatients.setSelection(selectionIndex)

        binding.spinnerPatients.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position in patientsList.indices) {
                    onPatientSelected(patientsList[position])
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedPatient = null
                binding.layoutPatientSelectedDetails.visibility = View.GONE
            }
        }
    }

    private fun onPatientSelected(patient: Patient) {
        selectedPatient = patient
        binding.layoutPatientSelectedDetails.visibility = View.VISIBLE
        binding.tvSelectedPatientName.text = "Patient: ${patient.nomComplet}"
        binding.tvSelectedPatientTel.text = "Téléphone / Adresse: ${patient.telephone}"
        loadContent()
    }

    private fun loadContent() {
        val patient = selectedPatient ?: return

        if (currentTab == "ORDONNANCES") {
            val ordonnances = dbHelper.getOrdonnancesForPatient(patient.id)
            ordonnanceAdapter.updateList(ordonnances)

            if (ordonnances.isEmpty()) {
                binding.layoutEmptyDoctorContent.visibility = View.VISIBLE
                binding.rvDoctorContent.visibility = View.GONE
                binding.tvEmptyTitle.text = "Aucune ordonnance pour ce patient"
                binding.tvEmptySubtitle.text = "Cliquez sur '+ Nouvelle Ordonnance' pour créer une prescription."
            } else {
                binding.layoutEmptyDoctorContent.visibility = View.GONE
                binding.rvDoctorContent.visibility = View.VISIBLE
            }
        } else {
            val analyses = dbHelper.getAnalysesForPatient(patient.id)
            laboratoireAdapter.updateList(analyses)

            if (analyses.isEmpty()) {
                binding.layoutEmptyDoctorContent.visibility = View.VISIBLE
                binding.rvDoctorContent.visibility = View.GONE
                binding.tvEmptyTitle.text = "Aucune analyse laboratoire prescrite"
                binding.tvEmptySubtitle.text = "Cliquez sur '+ Prescrire Analyse (ex: NFS)' pour demander un examen au labo."
            } else {
                binding.layoutEmptyDoctorContent.visibility = View.GONE
                binding.rvDoctorContent.visibility = View.VISIBLE
            }
        }
    }

    private fun showAddOrdonnanceDialog(patient: Patient) {
        val dialogBinding = DialogAddOrdonnanceBinding.inflate(LayoutInflater.from(this))
        dialogBinding.tvPatientInfoDialog.text = "Patient: ${patient.nomComplet}"
        val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        dialogBinding.etOrdDate.setText(currentDate)

        val medicationRows = mutableListOf<ItemMedicamentInputBinding>()
        fun addRow() {
            val rowBinding = ItemMedicamentInputBinding.inflate(LayoutInflater.from(this), dialogBinding.containerMedicaments, false)
            rowBinding.btnRemoveMedRow.setOnClickListener {
                dialogBinding.containerMedicaments.removeView(rowBinding.root)
                medicationRows.remove(rowBinding)
            }
            medicationRows.add(rowBinding)
            dialogBinding.containerMedicaments.addView(rowBinding.root)
        }
        addRow()

        dialogBinding.btnAddMedRow.setOnClickListener { addRow() }

        AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setPositiveButton("Enregistrer") { _, _ ->
                val dateStr = dialogBinding.etOrdDate.text.toString().trim()
                val notes = dialogBinding.etOrdNotes.text.toString().trim()
                val meds = mutableListOf<Medicament>()

                for (row in medicationRows) {
                    val nom = row.etMedNom.text.toString().trim()
                    if (nom.isNotEmpty()) {
                        meds.add(Medicament(nom, row.etMedDosage.text.toString().trim(), row.etMedFrequence.text.toString().trim(), row.etMedDuree.text.toString().trim()))
                    }
                }

                if (meds.isNotEmpty()) {
                    dbHelper.addOrdonnance(Ordonnance(patientId = patient.id, date = dateStr, medicaments = meds, notes = notes))
                    Toast.makeText(this, "Ordonnance enregistrée", Toast.LENGTH_SHORT).show()
                    loadContent()
                } else {
                    Toast.makeText(this, "Veuillez ajouter au moins un médicament", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun showDemandeAnalyseLaboDialog(patient: Patient) {
        val etType = EditText(this).apply {
            hint = "Ex: NFS, Glycémie, Bilan Lipidique"
            setText("NFS (Numération Formule Sanguine)")
        }
        val etPrix = EditText(this).apply {
            hint = "Tarif estimé de l'analyse (DT)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText("30.00")
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
            addView(etType)
            addView(etPrix)
        }

        AlertDialog.Builder(this)
            .setTitle("Prescrire une Analyse Labo pour ${patient.nomComplet}")
            .setView(layout)
            .setPositiveButton("Prescrire & Envoyer au Labo") { _, _ ->
                val type = etType.text.toString().trim()
                val prix = etPrix.text.toString().toDoubleOrNull() ?: 30.0
                if (type.isNotEmpty()) {
                    val dateToday = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                    val analyse = LaboratoireAnalyse(
                        patientId = patient.id,
                        typeAnalyse = type,
                        dateDemande = dateToday,
                        resultats = "En attente de réalisation par le laboratoire",
                        statut = "En cours",
                        prix = prix
                    )
                    dbHelper.addAnalyse(analyse)
                    Toast.makeText(this, "Analyse ($type) prescrite pour ${patient.nomComplet} !", Toast.LENGTH_SHORT).show()
                    loadContent()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun showViewOrdonnanceDialog(ordonnance: Ordonnance) {
        val patient = dbHelper.getPatientById(ordonnance.patientId) ?: selectedPatient
        val dialogBinding = DialogViewOrdonnanceBinding.inflate(LayoutInflater.from(this))
        dialogBinding.tvViewPatientNom.text = "Patient(e): ${patient?.nomComplet ?: "Inconnu"}"
        dialogBinding.tvViewPatientTel.text = "Tél / Adresse: ${patient?.telephone ?: "-"}"
        dialogBinding.tvViewDate.text = "Date: ${ordonnance.date}"

        val sb = StringBuilder()
        ordonnance.medicaments.forEachIndexed { i, m ->
            sb.append("${i + 1}. ${m.nom} (${m.dosage}) - ${m.frequence} (${m.duree})\n")
        }
        dialogBinding.tvViewMedicamentsList.text = sb.toString()
        dialogBinding.tvViewNotes.text = "Notes: ${ordonnance.notes}"

        AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setPositiveButton("Fermer", null)
            .show()
    }
}
