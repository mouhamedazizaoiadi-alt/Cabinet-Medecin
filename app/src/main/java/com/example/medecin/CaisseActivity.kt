package com.example.medecin

import android.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.medecin.adapter.CaisseAdapter
import com.example.medecin.databinding.ActivityCaisseBinding
import com.example.medecin.databinding.DialogAddCaisseTransactionBinding
import com.example.medecin.db.DatabaseHelper
import com.example.medecin.model.CaisseTransaction
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CaisseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCaisseBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: CaisseAdapter

    private var allTransactions = mutableListOf<CaisseTransaction>()
    private var activeFilter = "ALL" // "ALL", "RECETTE", "DEPENSE"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCaisseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        setupRecyclerView()
        setupListeners()
        loadData()
    }

    private fun setupRecyclerView() {
        adapter = CaisseAdapter(
            transactions = emptyList(),
            getPatientName = { patientId ->
                patientId?.let { dbHelper.getPatientById(it)?.nomComplet }
            },
            onDeleteClick = { transaction -> confirmDeleteTransaction(transaction) }
        )

        binding.rvCaisse.layoutManager = LinearLayoutManager(this)
        binding.rvCaisse.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnBackCaisse.setOnClickListener { finish() }

        binding.btnFilterAll.setOnClickListener {
            activeFilter = "ALL"
            applyFilter()
        }

        binding.btnFilterRecettes.setOnClickListener {
            activeFilter = "RECETTE"
            applyFilter()
        }

        binding.btnFilterDepenses.setOnClickListener {
            activeFilter = "DEPENSE"
            applyFilter()
        }

        binding.fabAddTransaction.setOnClickListener {
            showAddTransactionDialog()
        }
    }

    private fun loadData() {
        allTransactions = dbHelper.getAllCaisseTransactions().toMutableList()
        updateSummaryCards()
        applyFilter()
    }

    private fun updateSummaryCards() {
        val solde = dbHelper.getSoldeTotal()
        val recettes = dbHelper.getTotalRecettes()
        val depenses = dbHelper.getTotalDepenses()

        binding.tvSoldeTotal.text = String.format(Locale.getDefault(), "%.2f DT", solde)
        binding.tvTotalRecettes.text = String.format(Locale.getDefault(), "+ %.2f", recettes)
        binding.tvTotalDepenses.text = String.format(Locale.getDefault(), "- %.2f", depenses)
    }

    private fun applyFilter() {
        val filtered = when (activeFilter) {
            "RECETTE" -> allTransactions.filter { it.isRecette }
            "DEPENSE" -> allTransactions.filter { !it.isRecette }
            else -> allTransactions
        }

        adapter.updateList(filtered)

        if (filtered.isEmpty()) {
            binding.layoutEmptyCaisse.visibility = View.VISIBLE
            binding.rvCaisse.visibility = View.GONE
        } else {
            binding.layoutEmptyCaisse.visibility = View.GONE
            binding.rvCaisse.visibility = View.VISIBLE
        }
    }

    private fun showAddTransactionDialog() {
        val dialogBinding = DialogAddCaisseTransactionBinding.inflate(LayoutInflater.from(this))

        val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        dialogBinding.etDateCaisse.setText(currentDate)

        // Populate Patients Spinner
        val patients = dbHelper.getAllPatients()
        val patientNames = mutableListOf("Aucun (Sans Patient)")
        patientNames.addAll(patients.map { "${it.nomComplet} (${it.telephone})" })

        val patientSpinnerAdapter = ArrayAdapter(
            this,
            R.layout.simple_spinner_item,
            patientNames
        ).apply {
            setDropDownViewResource(R.layout.simple_spinner_dropdown_item)
        }
        dialogBinding.spinnerPatientCaisse.adapter = patientSpinnerAdapter

        // Populate Modes de Paiement Spinner
        val paymentModes = listOf("Espèces", "Carte Bancaire", "Chèque", "Virement")
        val modeSpinnerAdapter = ArrayAdapter(
            this,
            R.layout.simple_spinner_item,
            paymentModes
        ).apply {
            setDropDownViewResource(R.layout.simple_spinner_dropdown_item)
        }
        dialogBinding.spinnerModePaiement.adapter = modeSpinnerAdapter

        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setPositiveButton("Enregistrer", null)
            .setNegativeButton("Annuler", null)
            .create()

        dialog.setOnShowListener {
            val btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            btnSave.setOnClickListener {
                val montantStr = dialogBinding.etMontant.text.toString().trim()
                val libelleStr = dialogBinding.etLibelle.text.toString().trim()
                val dateStr = dialogBinding.etDateCaisse.text.toString().trim()

                if (montantStr.isEmpty() || libelleStr.isEmpty() || dateStr.isEmpty()) {
                    Toast.makeText(this, "Veuillez remplir le montant, le libellé et la date", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val montant = montantStr.toDoubleOrNull()
                if (montant == null || montant <= 0) {
                    Toast.makeText(this, "Veuillez indiquer un montant valide supérieur à 0", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val isRecette = dialogBinding.rbRecette.isChecked
                val typeStr = if (isRecette) "RECETTE" else "DEPENSE"

                val selectedPatientIndex = dialogBinding.spinnerPatientCaisse.selectedItemPosition
                val selectedPatientId: Long? = if (selectedPatientIndex > 0 && selectedPatientIndex - 1 in patients.indices) {
                    patients[selectedPatientIndex - 1].id
                } else null

                val modePaiementStr = dialogBinding.spinnerModePaiement.selectedItem?.toString() ?: "Espèces"

                val newTransaction = CaisseTransaction(
                    patientId = selectedPatientId,
                    date = dateStr,
                    montant = montant,
                    type = typeStr,
                    libelle = libelleStr,
                    modePaiement = modePaiementStr
                )

                val result = dbHelper.addCaisseTransaction(newTransaction)
                if (result != -1L) {
                    Toast.makeText(this, "Opération enregistrée avec succès", Toast.LENGTH_SHORT).show()
                    loadData()
                    dialog.dismiss()
                } else {
                    Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    private fun confirmDeleteTransaction(transaction: CaisseTransaction) {
        AlertDialog.Builder(this)
            .setTitle("Supprimer la transaction")
            .setMessage("Voulez-vous vraiment supprimer cette opération de ${transaction.montant} DT ?")
            .setPositiveButton("Supprimer") { _, _ ->
                val result = dbHelper.deleteCaisseTransaction(transaction.id)
                if (result > 0) {
                    Toast.makeText(this, "Opération supprimée", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(this, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }
}
