package com.example.medecin.model

data class CaisseTransaction(
    val id: Long = 0,
    val patientId: Long? = null,
    val fournisseurId: Long? = null,
    val date: String,
    val montant: Double,
    val type: String, // "RECETTE" ou "DEPENSE"
    val categorie: String = "Consultation", // "Consultation", "Paiement en ligne", "Laboratoire", "Pharmacie", "Achat Fournisseur", "Autre"
    val libelle: String,
    val modePaiement: String = "Espèces"
) {
    val isRecette: Boolean
        get() = type.equals("RECETTE", ignoreCase = true)
}
