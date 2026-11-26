package com.example.medecin.model

data class Patient(
    val id: Long = 0,
    val nom: String,
    val prenom: String,
    val telephone: String, // Utilisé comme adresse et identifiant
    val motDePasse: String
) {
    val nomComplet: String
        get() = "$prenom $nom"
}
