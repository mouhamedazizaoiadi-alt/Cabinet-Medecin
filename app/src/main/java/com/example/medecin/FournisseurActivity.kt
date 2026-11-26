package com.example.medecin

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.medecin.adapter.FournisseurAdapter
import com.example.medecin.databinding.ActivityFournisseurBinding
import com.example.medecin.db.DatabaseHelper
import com.example.medecin.model.Fournisseur

class FournisseurActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFournisseurBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: FournisseurAdapter
    private var fournisseursList = listOf<Fournisseur>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFournisseurBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        setupRecyclerView()
        setupListeners()
        loadFournisseurs()
    }

    private fun setupRecyclerView() {
        adapter = FournisseurAdapter(emptyList())
        binding.rvFournisseurs.layoutManager = LinearLayoutManager(this)
        binding.rvFournisseurs.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnBackFournisseur.setOnClickListener { finish() }

        binding.btnNewFournisseur.setOnClickListener {
            showAddFournisseurDialog()
        }
    }

    private fun loadFournisseurs() {
        fournisseursList = dbHelper.getAllFournisseurs()
        adapter.updateList(fournisseursList)

        if (fournisseursList.isEmpty()) {
            binding.layoutEmptyFournisseurs.visibility = View.VISIBLE
            binding.rvFournisseurs.visibility = View.GONE
        } else {
            binding.layoutEmptyFournisseurs.visibility = View.GONE
            binding.rvFournisseurs.visibility = View.VISIBLE
        }
    }

    private fun showAddFournisseurDialog() {
        val input = EditText(this).apply {
            hint = "Nom du Fournisseur (ex: PharmaLab)"
        }

        AlertDialog.Builder(this)
            .setTitle("Ajouter un Fournisseur")
            .setView(input)
            .setPositiveButton("Enregistrer") { _, _ ->
                val nom = input.text.toString().trim()
                if (nom.isNotEmpty()) {
                    val f = Fournisseur(
                        nom = nom,
                        specialite = "Matériel & Médicaments",
                        telephone = "+216 71 000 000",
                        email = "contact@fournisseur.tn"
                    )
                    dbHelper.addFournisseur(f)
                    Toast.makeText(this, "Fournisseur ajouté", Toast.LENGTH_SHORT).show()
                    loadFournisseurs()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }
}
