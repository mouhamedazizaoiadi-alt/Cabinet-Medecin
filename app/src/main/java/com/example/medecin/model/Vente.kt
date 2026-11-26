package com.example.medecin.model

data class Vente(
    val id: Long = 0,
    val produitId: Long,
    val quantite: Int,
    val montantTotal: Double,
    val date: String,
    val pharmacienNom: String
)
