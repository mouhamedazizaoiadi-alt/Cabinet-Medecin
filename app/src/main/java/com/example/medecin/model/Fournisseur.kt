package com.example.medecin.model

data class Fournisseur(
    val id: Long = 0,
    val nom: String,
    val specialite: String, // ex: "Matériel Médical", "Produits Pharmaceutiques"
    val telephone: String,
    val email: String
)
