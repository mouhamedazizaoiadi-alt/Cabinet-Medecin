package com.example.medecin.model

data class Ordonnance(
    val id: Long = 0,
    val patientId: Long,
    val date: String,
    val medicaments: List<Medicament>,
    val notes: String = ""
)
