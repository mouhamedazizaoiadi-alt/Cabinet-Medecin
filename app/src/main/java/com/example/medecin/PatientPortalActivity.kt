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
import com.example.medecin.adapter.ReservationAdapter
import com.example.medecin.databinding.ActivityPatientPortalBinding
import com.example.medecin.databinding.DialogAddReservationBinding
import com.example.medecin.databinding.DialogPaiementEnLigneBinding
import com.example.medecin.db.DatabaseHelper
import com.example.medecin.model.CaisseTransaction
import com.example.medecin.model.Reservation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PatientPortalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPatientPortalBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ReservationAdapter
    private var reservationsList = listOf<Reservation>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPatientPortalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        setupRecyclerView()
        setupListeners()
        loadReservations()
    }

    private fun setupRecyclerView() {
        adapter = ReservationAdapter(
            reservations = emptyList(),
            getPatientName = { pId ->
                dbHelper.getPatientById(pId)?.nomComplet ?: "Inconnu"
            },
            onPayerClick = { res -> showOnlinePaymentDialog(res) },
            onDeleteClick = { res -> confirmDeleteReservation(res) }
        )

        binding.rvReservations.layoutManager = LinearLayoutManager(this)
        binding.rvReservations.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnBackPatientPortal.setOnClickListener { finish() }

        binding.btnNewReservation.setOnClickListener {
            showAddReservationDialog()
        }
    }

    private fun loadReservations() {
        reservationsList = dbHelper.getAllReservations()
        adapter.updateList(reservationsList)

        if (reservationsList.isEmpty()) {
            binding.layoutEmptyReservations.visibility = View.VISIBLE
            binding.rvReservations.visibility = View.GONE
        } else {
            binding.layoutEmptyReservations.visibility = View.GONE
            binding.rvReservations.visibility = View.VISIBLE
        }
    }

    private fun showAddReservationDialog() {
        val dialogBinding = DialogAddReservationBinding.inflate(LayoutInflater.from(this))

        val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        dialogBinding.etResDate.setText(currentDate)
        dialogBinding.etResHeure.setText("11:00")

        val patients = dbHelper.getAllPatients()
        if (patients.isEmpty()) {
            Toast.makeText(this, "Aucun patient inscrit. Veuillez d'abord en ajouter via l'espace Secrétaire.", Toast.LENGTH_LONG).show()
            return
        }

        val patientNames = patients.map { "${it.nomComplet} (${it.telephone})" }
        val spinnerAdapter = ArrayAdapter(
            this,
            R.layout.simple_spinner_item,
            patientNames
        ).apply {
            setDropDownViewResource(R.layout.simple_spinner_dropdown_item)
        }
        dialogBinding.spinnerResPatient.adapter = spinnerAdapter

        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setPositiveButton("Réserver", null)
            .setNegativeButton("Annuler", null)
            .create()

        dialog.setOnShowListener {
            val btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            btnSave.setOnClickListener {
                val selectedIdx = dialogBinding.spinnerResPatient.selectedItemPosition
                val date = dialogBinding.etResDate.text.toString().trim()
                val heure = dialogBinding.etResHeure.text.toString().trim()
                val motif = dialogBinding.etResMotif.text.toString().trim()
                val montantStr = dialogBinding.etResMontant.text.toString().trim()

                if (date.isEmpty() || heure.isEmpty() || motif.isEmpty() || montantStr.isEmpty()) {
                    Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val montant = montantStr.toDoubleOrNull() ?: 50.0
                val patient = patients[selectedIdx]

                val newRes = Reservation(
                    patientId = patient.id,
                    date = date,
                    heure = heure,
                    motif = motif,
                    statut = "En attente de paiement",
                    montant = montant,
                    paiementEnLigne = 0
                )

                val resId = dbHelper.addReservation(newRes)
                if (resId != -1L) {
                    Toast.makeText(this, "Réservation enregistrée avec succès", Toast.LENGTH_SHORT).show()
                    loadReservations()
                    dialog.dismiss()
                } else {
                    Toast.makeText(this, "Erreur lors de la réservation", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    private fun showOnlinePaymentDialog(reservation: Reservation) {
        val dialogBinding = DialogPaiementEnLigneBinding.inflate(LayoutInflater.from(this))
        dialogBinding.tvPaiementMontant.text = String.format(Locale.getDefault(), "Montant à régler: %.2f DT", reservation.montant)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setPositiveButton("Valider le Paiement", null)
            .setNegativeButton("Annuler", null)
            .create()

        dialog.setOnShowListener {
            val btnPay = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            btnPay.setOnClickListener {
                val cardNumber = dialogBinding.etCardNumber.text.toString().trim()
                if (cardNumber.length < 12) {
                    Toast.makeText(this, "Numéro de carte invalide", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Simulate payment success and update database
                val patient = dbHelper.getPatientById(reservation.patientId)
                val patientName = patient?.nomComplet ?: "Client"

                // Log into professional cash journal
                val transaction = CaisseTransaction(
                    patientId = reservation.patientId,
                    date = reservation.date,
                    montant = reservation.montant,
                    type = "RECETTE",
                    categorie = "Paiement en ligne",
                    libelle = "Réservation en ligne - $patientName (${reservation.motif})",
                    modePaiement = "Carte Bancaire (En ligne)"
                )
                dbHelper.addCaisseTransaction(transaction)

                Toast.makeText(this, "Paiement en ligne validé avec succès !", Toast.LENGTH_LONG).show()
                loadReservations()
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun confirmDeleteReservation(reservation: Reservation) {
        AlertDialog.Builder(this)
            .setTitle("Annuler la réservation")
            .setMessage("Voulez-vous vraiment annuler cette réservation ?")
            .setPositiveButton("Oui") { _, _ ->
                dbHelper.deleteReservation(reservation.id)
                Toast.makeText(this, "Réservation annulée", Toast.LENGTH_SHORT).show()
                loadReservations()
            }
            .setNegativeButton("Non", null)
            .show()
    }
}
