package com.example.medecin.model

data class Reservation(
    val id: Long = 0,
    val patientId: Long,
    val date: String,
    val heure: String,
    val motif: String,
    val statut: String, // "En attente", "Confirmée", "Payée en ligne", "Annulée"
    val montant: Double,
    val paiementEnLigne: Int // 0 = Non, 1 = Oui
)
