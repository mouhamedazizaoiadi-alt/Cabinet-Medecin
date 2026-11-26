package com.example.medecin

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.medecin.databinding.ActivityMainBinding
import com.example.medecin.db.DatabaseHelper
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupButtons()
        updateDashboardCounts()
    }

    override fun onResume() {
        super.onResume()
        updateDashboardCounts()
    }

    private fun setupButtons() {
        val openPortal = { startActivity(Intent(this, PatientPortalActivity::class.java)) }
        val openSecretary = { startActivity(Intent(this, SecretaryActivity::class.java)) }
        val openDoctor = { startActivity(Intent(this, DoctorActivity::class.java)) }
        val openLaboratoire = { startActivity(Intent(this, LaboratoireActivity::class.java)) }
        val openPharmacie = { startActivity(Intent(this, PharmacieStockActivity::class.java)) }
        val openFournisseur = { startActivity(Intent(this, FournisseurPortalActivity::class.java)) }
        val openCaisse = { startActivity(Intent(this, CaisseActivity::class.java)) }

        binding.btnOpenPatientPortal.setOnClickListener { openPortal() }
        binding.cardPatientPortal.setOnClickListener { openPortal() }

        binding.btnOpenSecretary.setOnClickListener { openSecretary() }
        binding.cardSecretary.setOnClickListener { openSecretary() }

        binding.btnOpenDoctor.setOnClickListener { openDoctor() }
        binding.cardDoctor.setOnClickListener { openDoctor() }

        binding.btnOpenLaboratoire.setOnClickListener { openLaboratoire() }
        binding.cardLaboratoire.setOnClickListener { openLaboratoire() }

        binding.btnOpenPharmacie.setOnClickListener { openPharmacie() }
        binding.cardPharmacie.setOnClickListener { openPharmacie() }

        binding.btnOpenFournisseur.setOnClickListener { openFournisseur() }
        binding.cardFournisseur.setOnClickListener { openFournisseur() }

        binding.btnOpenCaisse.setOnClickListener { openCaisse() }
        binding.cardCaisse.setOnClickListener { openCaisse() }
    }

    private fun updateDashboardCounts() {
        val patientCount = dbHelper.getPatientsCount()
        val reservationCount = dbHelper.getAllReservations().size
        val soldeCaisse = dbHelper.getSoldeTotal()

        binding.tvCountPatients.text = patientCount.toString()
        binding.tvCountReservations.text = reservationCount.toString()
        binding.tvSoldeCaisse.text = String.format(Locale.getDefault(), "%.2f DT", soldeCaisse)
    }
}
