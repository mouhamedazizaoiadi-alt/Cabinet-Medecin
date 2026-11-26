package com.example.medecin.model

data class PharmacienDelivrance(
    val id: Long = 0,
    val patientId: Long,
    val ordonnanceId: Long,
    val medicamentsDelivres: String,
    val pharmacienNom: String,
    val date: String,
    val statut: String // "Délivré", "En attente"
)
