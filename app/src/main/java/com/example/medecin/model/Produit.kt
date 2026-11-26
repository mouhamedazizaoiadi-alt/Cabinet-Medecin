package com.example.medecin.model

data class Produit(
    val id: Long = 0,
    val nom: String,
    val prix: Double,
    val quantite: Int,
    val seuilMinimal: Int
) {
    val estEnRupture: Boolean
        get() = quantite <= seuilMinimal
}
