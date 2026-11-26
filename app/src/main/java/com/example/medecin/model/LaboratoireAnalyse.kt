package com.example.medecin.model

data class LaboratoireAnalyse(
    val id: Long = 0,
    val patientId: Long,
    val typeAnalyse: String, // ex: "NFS", "Glycémie", "Bilan Lipidique"
    val dateDemande: String,
    val resultats: String,
    val statut: String, // "En cours", "Terminé"
    val prix: Double = 30.0
)
