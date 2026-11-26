package com.example.medecin

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.medecin.adapter.CommandeApproAdapter
import com.example.medecin.databinding.ActivityFournisseurPortalBinding
import com.example.medecin.db.DatabaseHelper
import com.example.medecin.model.CaisseTransaction
import com.example.medecin.model.CommandeFournisseur
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FournisseurPortalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFournisseurPortalBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: CommandeApproAdapter
    private var commandesList = listOf<CommandeFournisseur>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFournisseurPortalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        setupRecyclerView()
        setupListeners()
        loadCommandes()
    }

    private fun setupRecyclerView() {
        adapter = CommandeApproAdapter(
            commandes = emptyList(),
            onLivrerClick = { cmd -> confirmerLivraison(cmd) }
        )

        binding.rvCommandesAppro.layoutManager = LinearLayoutManager(this)
        binding.rvCommandesAppro.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnBackFournisseurPortal.setOnClickListener { finish() }
    }

    private fun loadCommandes() {
        commandesList = dbHelper.getAllCommandesAppro()
        adapter.updateList(commandesList)

        if (commandesList.isEmpty()) {
            binding.layoutEmptyCommandesAppro.visibility = View.VISIBLE
            binding.rvCommandesAppro.visibility = View.GONE
        } else {
            binding.layoutEmptyCommandesAppro.visibility = View.GONE
            binding.rvCommandesAppro.visibility = View.VISIBLE
        }
    }

    private fun confirmerLivraison(cmd: CommandeFournisseur) {
        dbHelper.updateCommandeStatut(cmd.id, "Livrée")

        // Restock pharmacy stock for first product
        val produits = dbHelper.getAllProduits()
        if (produits.isNotEmpty()) {
            val prod = produits[0]
            val nouvelleQte = prod.quantite + cmd.montant.toInt()
            dbHelper.updateStockProduit(prod.id, nouvelleQte)
        }

        // Log purchase expense in professional cash journal
        val dateToday = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val caisse = CaisseTransaction(
            date = dateToday,
            montant = 100.0, // Montant facture fournisseur
            type = "DEPENSE",
            categorie = "Achat Fournisseur",
            libelle = "Facture fournisseur - Réapprovisionnement stock",
            modePaiement = "Virement"
        )
        dbHelper.addCaisseTransaction(caisse)

        Toast.makeText(this, "Livraison confirmée ! Stock mis à jour et facture enregistrée en caisse.", Toast.LENGTH_LONG).show()
        loadCommandes()
    }
}
