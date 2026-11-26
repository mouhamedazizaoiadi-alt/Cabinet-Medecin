package com.example.medecin

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.medecin.adapter.ProduitAdapter
import com.example.medecin.databinding.ActivityPharmacieStockBinding
import com.example.medecin.db.DatabaseHelper
import com.example.medecin.model.CaisseTransaction
import com.example.medecin.model.CommandeFournisseur
import com.example.medecin.model.Produit
import com.example.medecin.model.Vente
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PharmacieStockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPharmacieStockBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ProduitAdapter
    private var produitsList = listOf<Produit>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPharmacieStockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        setupRecyclerView()
        setupListeners()
        loadProduits()
    }

    private fun setupRecyclerView() {
        adapter = ProduitAdapter(
            produits = emptyList(),
            onVendreClick = { produit -> vendreProduit(produit) },
            onModifierClick = { produit -> modifierStockDialog(produit) }
        )

        binding.rvProduits.layoutManager = LinearLayoutManager(this)
        binding.rvProduits.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnBackPharmacie.setOnClickListener { finish() }

        binding.btnNewProduit.setOnClickListener {
            showAddProduitDialog()
        }

        binding.btnEnvoyerApprovisionnement.setOnClickListener {
            envoyerDemandeApprovisionnement()
        }
    }

    private fun loadProduits() {
        produitsList = dbHelper.getAllProduits()
        adapter.updateList(produitsList)

        if (produitsList.isEmpty()) {
            binding.layoutEmptyProduits.visibility = View.VISIBLE
            binding.rvProduits.visibility = View.GONE
        } else {
            binding.layoutEmptyProduits.visibility = View.GONE
            binding.rvProduits.visibility = View.VISIBLE
        }

        checkStockAlerts()
    }

    private fun checkStockAlerts() {
        val produitsEnRupture = produitsList.filter { it.estEnRupture }
        if (produitsEnRupture.isNotEmpty()) {
            binding.cardStockAlert.visibility = View.VISIBLE
            val noms = produitsEnRupture.joinToString(", ") { it.nom }
            binding.tvAlertDetails.text = "Produits en rupture ou stock critique : $noms"
        } else {
            binding.cardStockAlert.visibility = View.GONE
        }
    }

    private fun envoyerDemandeApprovisionnement() {
        val fournisseurs = dbHelper.getAllFournisseurs()
        val fournisseurId = if (fournisseurs.isNotEmpty()) fournisseurs[0].id else 1L

        val dateToday = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val cmd = CommandeFournisseur(
            fournisseurId = fournisseurId,
            date = dateToday,
            details = "Réapprovisionnement automatique suite alerte rupture",
            montant = 50.0,
            statut = "En attente"
        )
        dbHelper.addCommandeAppro(cmd)
        Toast.makeText(this, "Demande d'approvisionnement envoyée au fournisseur avec succès !", Toast.LENGTH_LONG).show()
    }

    private fun vendreProduit(produit: Produit) {
        if (produit.quantite <= 0) {
            Toast.makeText(this, "Produit en rupture totale de stock !", Toast.LENGTH_SHORT).show()
            return
        }

        val nouvelleQte = produit.quantite - 1
        dbHelper.updateStockProduit(produit.id, nouvelleQte)

        val dateToday = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val vente = Vente(
            produitId = produit.id,
            quantite = 1,
            montantTotal = produit.prix,
            date = dateToday,
            pharmacienNom = "Pharm. Sami"
        )
        dbHelper.addVente(vente)

        // Log into professional cash journal
        val caisse = CaisseTransaction(
            date = dateToday,
            montant = produit.prix,
            type = "RECETTE",
            categorie = "Pharmacie",
            libelle = "Vente pharmacie - ${produit.nom}",
            modePaiement = "Espèces"
        )
        dbHelper.addCaisseTransaction(caisse)

        Toast.makeText(this, "Vente enregistrée (-1 ${produit.nom})", Toast.LENGTH_SHORT).show()
        loadProduits()
    }

    private fun modifierStockDialog(produit: Produit) {
        val input = EditText(this).apply {
            hint = "Nouvelle quantité en stock"
            setText(produit.quantite.toString())
        }

        AlertDialog.Builder(this)
            .setTitle("Modifier le stock de ${produit.nom}")
            .setView(input)
            .setPositiveButton("Mettre à jour") { _, _ ->
                val qte = input.text.toString().toIntOrNull()
                if (qte != null && qte >= 0) {
                    dbHelper.updateStockProduit(produit.id, qte)
                    Toast.makeText(this, "Stock mis à jour", Toast.LENGTH_SHORT).show()
                    loadProduits()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun showAddProduitDialog() {
        val etNom = EditText(this).apply { hint = "Nom du produit (ex: Paracétamol)" }
        val etPrix = EditText(this).apply { hint = "Prix unitaire (DT)"; inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val etQte = EditText(this).apply { hint = "Quantité initiale"; inputType = InputType.TYPE_CLASS_NUMBER }
        val etSeuil = EditText(this).apply { hint = "Seuil minimal d'alerte"; inputType = InputType.TYPE_CLASS_NUMBER; setText("5") }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
            addView(etNom)
            addView(etPrix)
            addView(etQte)
            addView(etSeuil)
        }

        AlertDialog.Builder(this)
            .setTitle("Ajouter un Produit en Pharmacie")
            .setView(layout)
            .setPositiveButton("Ajouter") { _, _ ->
                val nom = etNom.text.toString().trim()
                val prix = etPrix.text.toString().toDoubleOrNull() ?: 0.0
                val qte = etQte.text.toString().toIntOrNull() ?: 0
                val seuil = etSeuil.text.toString().toIntOrNull() ?: 5

                if (nom.isNotEmpty()) {
                    val p = Produit(nom = nom, prix = prix, quantite = qte, seuilMinimal = seuil)
                    dbHelper.addProduit(p)
                    Toast.makeText(this, "Produit ajouté au stock", Toast.LENGTH_SHORT).show()
                    loadProduits()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }
}
