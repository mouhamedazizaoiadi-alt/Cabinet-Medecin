package com.example.medecin.model

data class CommandeFournisseur(
    val id: Long = 0,
    val fournisseurId: Long,
    val date: String,
    val details: String,
    val montant: Double,
    val statut: String // "Commandé", "Livré", "Payé"
)
