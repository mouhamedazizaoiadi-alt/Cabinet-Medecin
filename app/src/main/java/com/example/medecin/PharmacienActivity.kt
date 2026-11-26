package com.example.medecin

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class PharmacienActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(Intent(this, PharmacieStockActivity::class.java))
        finish()
    }
}
