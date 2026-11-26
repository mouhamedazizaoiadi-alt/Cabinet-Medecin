package com.example.medecin.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.medecin.model.CaisseTransaction
import com.example.medecin.model.CommandeFournisseur
import com.example.medecin.model.Fournisseur
import com.example.medecin.model.LaboratoireAnalyse
import com.example.medecin.model.Medicament
import com.example.medecin.model.Ordonnance
import com.example.medecin.model.Patient
import com.example.medecin.model.Produit
import com.example.medecin.model.Reservation
import com.example.medecin.model.Vente
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "medecin_pharmacie_pfe.db"
        private const val DATABASE_VERSION = 6

        // Table Patients
        private const val TABLE_PATIENTS = "patients"
        private const val KEY_PATIENT_ID = "id"
        private const val KEY_PATIENT_NOM = "nom"
        private const val KEY_PATIENT_PRENOM = "prenom"
        private const val KEY_PATIENT_TELEPHONE = "telephone"
        private const val KEY_PATIENT_MOT_DE_PASSE = "mot_de_passe"

        // Table Ordonnances
        private const val TABLE_ORDONNANCES = "ordonnances"
        private const val KEY_ORD_ID = "id"
        private const val KEY_ORD_PATIENT_ID = "patient_id"
        private const val KEY_ORD_DATE = "date"
        private const val KEY_ORD_MEDICAMENTS = "medicaments_json"
        private const val KEY_ORD_NOTES = "notes"

        // Table Caisse (Professionnelle)
        private const val TABLE_CAISSE = "caisse_transactions"
        private const val KEY_CAISSE_ID = "id"
        private const val KEY_CAISSE_PATIENT_ID = "patient_id"
        private const val KEY_CAISSE_FOURNISSEUR_ID = "fournisseur_id"
        private const val KEY_CAISSE_DATE = "date"
        private const val KEY_CAISSE_MONTANT = "montant"
        private const val KEY_CAISSE_TYPE = "type"
        private const val KEY_CAISSE_CATEGORIE = "categorie"
        private const val KEY_CAISSE_LIBELLE = "libelle"
        private const val KEY_CAISSE_MODE_PAIEMENT = "mode_paiement"

        // Table Réservations & Paiement en Ligne
        private const val TABLE_RESERVATIONS = "reservations"
        private const val KEY_RES_ID = "id"
        private const val KEY_RES_PATIENT_ID = "patient_id"
        private const val KEY_RES_DATE = "date"
        private const val KEY_RES_HEURE = "heure"
        private const val KEY_RES_MOTIF = "motif"
        private const val KEY_RES_STATUT = "statut"
        private const val KEY_RES_MONTANT = "montant"
        private const val KEY_RES_PAIEMENT_EN_LIGNE = "paiement_en_ligne"

        // Table Laboratoire (Analyses)
        private const val TABLE_ANALYSES = "laboratoire_analyses"
        private const val KEY_ANA_ID = "id"
        private const val KEY_ANA_PATIENT_ID = "patient_id"
        private const val KEY_ANA_TYPE = "type_analyse"
        private const val KEY_ANA_DATE = "date_demande"
        private const val KEY_ANA_RESULTATS = "resultats"
        private const val KEY_ANA_STATUT = "statut"
        private const val KEY_ANA_PRIX = "prix"

        // Table Produits Pharmacie & Stock
        private const val TABLE_PRODUITS = "produits"
        private const val KEY_PROD_ID = "id"
        private const val KEY_PROD_NOM = "nom"
        private const val KEY_PROD_PRIX = "prix"
        private const val KEY_PROD_QTE = "quantite"
        private const val KEY_PROD_SEUIL = "seuil_minimal"

        // Table Fournisseurs
        private const val TABLE_FOURNISSEURS = "fournisseurs"
        private const val KEY_FOUR_ID = "id"
        private const val KEY_FOUR_NOM = "nom"
        private const val KEY_FOUR_SPECIALITE = "specialite"
        private const val KEY_FOUR_TEL = "telephone"
        private const val KEY_FOUR_EMAIL = "email"

        // Table Commandes Approvisionnement
        private const val TABLE_COMMANDES = "commandes_approvisionnement"
        private const val KEY_CMD_ID = "id"
        private const val KEY_CMD_PROD_ID = "produit_id"
        private const val KEY_CMD_FOUR_ID = "fournisseur_id"
        private const val KEY_CMD_QTE = "quantite_commandee"
        private const val KEY_CMD_DATE = "date"
        private const val KEY_CMD_STATUT = "statut"

        // Table Ventes Pharmacie
        private const val TABLE_VENTES = "ventes_pharmacie"
        private const val KEY_VENTE_ID = "id"
        private const val KEY_VENTE_PROD_ID = "produit_id"
        private const val KEY_VENTE_QTE = "quantite"
        private const val KEY_VENTE_MONTANT = "montant_total"
        private const val KEY_VENTE_DATE = "date"
        private const val KEY_VENTE_PHARMACIEN = "pharmacien_nom"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_PATIENTS (
                $KEY_PATIENT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_PATIENT_NOM TEXT NOT NULL,
                $KEY_PATIENT_PRENOM TEXT NOT NULL,
                $KEY_PATIENT_TELEPHONE TEXT NOT NULL,
                $KEY_PATIENT_MOT_DE_PASSE TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_ORDONNANCES (
                $KEY_ORD_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_ORD_PATIENT_ID INTEGER NOT NULL,
                $KEY_ORD_DATE TEXT NOT NULL,
                $KEY_ORD_MEDICAMENTS TEXT NOT NULL,
                $KEY_ORD_NOTES TEXT,
                FOREIGN KEY($KEY_ORD_PATIENT_ID) REFERENCES $TABLE_PATIENTS($KEY_PATIENT_ID) ON DELETE CASCADE
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_CAISSE (
                $KEY_CAISSE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_CAISSE_PATIENT_ID INTEGER,
                $KEY_CAISSE_FOURNISSEUR_ID INTEGER,
                $KEY_CAISSE_DATE TEXT NOT NULL,
                $KEY_CAISSE_MONTANT REAL NOT NULL,
                $KEY_CAISSE_TYPE TEXT NOT NULL,
                $KEY_CAISSE_CATEGORIE TEXT NOT NULL,
                $KEY_CAISSE_LIBELLE TEXT NOT NULL,
                $KEY_CAISSE_MODE_PAIEMENT TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_RESERVATIONS (
                $KEY_RES_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_RES_PATIENT_ID INTEGER NOT NULL,
                $KEY_RES_DATE TEXT NOT NULL,
                $KEY_RES_HEURE TEXT NOT NULL,
                $KEY_RES_MOTIF TEXT NOT NULL,
                $KEY_RES_STATUT TEXT NOT NULL,
                $KEY_RES_MONTANT REAL NOT NULL,
                $KEY_RES_PAIEMENT_EN_LIGNE INTEGER NOT NULL,
                FOREIGN KEY($KEY_RES_PATIENT_ID) REFERENCES $TABLE_PATIENTS($KEY_PATIENT_ID) ON DELETE CASCADE
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_ANALYSES (
                $KEY_ANA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_ANA_PATIENT_ID INTEGER NOT NULL,
                $KEY_ANA_TYPE TEXT NOT NULL,
                $KEY_ANA_DATE TEXT NOT NULL,
                $KEY_ANA_RESULTATS TEXT,
                $KEY_ANA_STATUT TEXT NOT NULL,
                $KEY_ANA_PRIX REAL NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_PRODUITS (
                $KEY_PROD_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_PROD_NOM TEXT NOT NULL,
                $KEY_PROD_PRIX REAL NOT NULL,
                $KEY_PROD_QTE INTEGER NOT NULL,
                $KEY_PROD_SEUIL INTEGER NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_FOURNISSEURS (
                $KEY_FOUR_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_FOUR_NOM TEXT NOT NULL,
                $KEY_FOUR_SPECIALITE TEXT NOT NULL,
                $KEY_FOUR_TEL TEXT NOT NULL,
                $KEY_FOUR_EMAIL TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_COMMANDES (
                $KEY_CMD_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_CMD_PROD_ID INTEGER NOT NULL,
                $KEY_CMD_FOUR_ID INTEGER NOT NULL,
                $KEY_CMD_QTE INTEGER NOT NULL,
                $KEY_CMD_DATE TEXT NOT NULL,
                $KEY_CMD_STATUT TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_VENTES (
                $KEY_VENTE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_VENTE_PROD_ID INTEGER NOT NULL,
                $KEY_VENTE_QTE INTEGER NOT NULL,
                $KEY_VENTE_MONTANT REAL NOT NULL,
                $KEY_VENTE_DATE TEXT NOT NULL,
                $KEY_VENTE_PHARMACIEN TEXT NOT NULL
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_VENTES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_COMMANDES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FOURNISSEURS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUITS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ANALYSES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RESERVATIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CAISSE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ORDONNANCES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PATIENTS")
        onCreate(db)
    }

    // --- CRUD PRODUITS & STOCK ---
    fun addProduit(p: Produit): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_PROD_NOM, p.nom)
            put(KEY_PROD_PRIX, p.prix)
            put(KEY_PROD_QTE, p.quantite)
            put(KEY_PROD_SEUIL, p.seuilMinimal)
        }
        return db.insert(TABLE_PRODUITS, null, values)
    }

    fun getAllProduits(): List<Produit> {
        val list = mutableListOf<Produit>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PRODUITS ORDER BY $KEY_PROD_NOM ASC", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Produit(
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_PROD_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROD_NOM)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_PROD_PRIX)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_PROD_QTE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_PROD_SEUIL))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateProduit(p: Produit): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_PROD_NOM, p.nom)
            put(KEY_PROD_PRIX, p.prix)
            put(KEY_PROD_QTE, p.quantite)
            put(KEY_PROD_SEUIL, p.seuilMinimal)
        }
        return db.update(TABLE_PRODUITS, values, "$KEY_PROD_ID = ?", arrayOf(p.id.toString()))
    }

    fun deleteProduit(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_PRODUITS, "$KEY_PROD_ID = ?", arrayOf(id.toString()))
    }

    fun updateStockProduit(id: Long, nouvelleQte: Int): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_PROD_QTE, nouvelleQte)
        }
        return db.update(TABLE_PRODUITS, values, "$KEY_PROD_ID = ?", arrayOf(id.toString()))
    }

    // --- CRUD FOURNISSEURS ---
    fun addFournisseur(f: Fournisseur): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_FOUR_NOM, f.nom)
            put(KEY_FOUR_SPECIALITE, f.specialite)
            put(KEY_FOUR_TEL, f.telephone)
            put(KEY_FOUR_EMAIL, f.email)
        }
        return db.insert(TABLE_FOURNISSEURS, null, values)
    }

    fun getAllFournisseurs(): List<Fournisseur> {
        val list = mutableListOf<Fournisseur>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_FOURNISSEURS ORDER BY $KEY_FOUR_NOM ASC", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Fournisseur(
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_FOUR_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_FOUR_NOM)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_FOUR_SPECIALITE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_FOUR_TEL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_FOUR_EMAIL))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun deleteFournisseur(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_FOURNISSEURS, "$KEY_FOUR_ID = ?", arrayOf(id.toString()))
    }

    // --- COMMANDES APPROVISIONNEMENT ---
    fun addCommandeAppro(c: CommandeFournisseur): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_CMD_PROD_ID, 1L)
            put(KEY_CMD_FOUR_ID, c.fournisseurId)
            put(KEY_CMD_QTE, 50)
            put(KEY_CMD_DATE, c.date)
            put(KEY_CMD_STATUT, c.statut)
        }
        return db.insert(TABLE_COMMANDES, null, values)
    }

    fun getAllCommandesAppro(): List<CommandeFournisseur> {
        val list = mutableListOf<CommandeFournisseur>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_COMMANDES ORDER BY $KEY_CMD_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    CommandeFournisseur(
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_CMD_ID)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_CMD_FOUR_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_CMD_DATE)),
                        "Approvisionnement pharmacie",
                        cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_CMD_QTE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_CMD_STATUT))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateCommandeStatut(id: Long, statut: String): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_CMD_STATUT, statut)
        }
        return db.update(TABLE_COMMANDES, values, "$KEY_CMD_ID = ?", arrayOf(id.toString()))
    }

    // --- VENTES PHARMACIE ---
    fun addVente(v: Vente): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_VENTE_PROD_ID, v.produitId)
            put(KEY_VENTE_QTE, v.quantite)
            put(KEY_VENTE_MONTANT, v.montantTotal)
            put(KEY_VENTE_DATE, v.date)
            put(KEY_VENTE_PHARMACIEN, v.pharmacienNom)
        }
        return db.insert(TABLE_VENTES, null, values)
    }

    fun getAllVentes(): List<Vente> {
        val list = mutableListOf<Vente>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_VENTES ORDER BY $KEY_VENTE_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Vente(
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_VENTE_ID)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_VENTE_PROD_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_VENTE_QTE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_VENTE_MONTANT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_VENTE_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_VENTE_PHARMACIEN))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // --- PATIENTS ---
    fun addPatient(patient: Patient): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_PATIENT_NOM, patient.nom)
            put(KEY_PATIENT_PRENOM, patient.prenom)
            put(KEY_PATIENT_TELEPHONE, patient.telephone)
            put(KEY_PATIENT_MOT_DE_PASSE, patient.motDePasse)
        }
        return db.insert(TABLE_PATIENTS, null, values)
    }

    fun getAllPatients(): List<Patient> {
        val list = mutableListOf<Patient>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PATIENTS ORDER BY $KEY_PATIENT_NOM ASC", null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_PATIENT_ID))
                val nom = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PATIENT_NOM))
                val prenom = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PATIENT_PRENOM))
                val tel = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PATIENT_TELEPHONE))
                val mdp = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PATIENT_MOT_DE_PASSE))
                list.add(Patient(id, nom, prenom, tel, mdp))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getPatientById(id: Long): Patient? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PATIENTS WHERE $KEY_PATIENT_ID = ?", arrayOf(id.toString()))
        var patient: Patient? = null
        if (cursor.moveToFirst()) {
            patient = Patient(
                cursor.getLong(cursor.getColumnIndexOrThrow(KEY_PATIENT_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_PATIENT_NOM)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_PATIENT_PRENOM)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_PATIENT_TELEPHONE)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_PATIENT_MOT_DE_PASSE))
            )
        }
        cursor.close()
        return patient
    }

    fun updatePatient(patient: Patient): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_PATIENT_NOM, patient.nom)
            put(KEY_PATIENT_PRENOM, patient.prenom)
            put(KEY_PATIENT_TELEPHONE, patient.telephone)
            put(KEY_PATIENT_MOT_DE_PASSE, patient.motDePasse)
        }
        return db.update(TABLE_PATIENTS, values, "$KEY_PATIENT_ID = ?", arrayOf(patient.id.toString()))
    }

    fun deletePatient(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_PATIENTS, "$KEY_PATIENT_ID = ?", arrayOf(id.toString()))
    }

    // --- ORDONNANCES ---
    fun addOrdonnance(ord: Ordonnance): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_ORD_PATIENT_ID, ord.patientId)
            put(KEY_ORD_DATE, ord.date)
            put(KEY_ORD_MEDICAMENTS, medicamentsToJson(ord.medicaments))
            put(KEY_ORD_NOTES, ord.notes)
        }
        return db.insert(TABLE_ORDONNANCES, null, values)
    }

    fun getOrdonnancesForPatient(patientId: Long): List<Ordonnance> {
        val list = mutableListOf<Ordonnance>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_ORDONNANCES WHERE $KEY_ORD_PATIENT_ID = ? ORDER BY $KEY_ORD_ID DESC", arrayOf(patientId.toString()))
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ORD_ID))
                val pId = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ORD_PATIENT_ID))
                val date = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ORD_DATE))
                val medJson = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ORD_MEDICAMENTS))
                val notes = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ORD_NOTES))
                list.add(Ordonnance(id, pId, date, jsonToMedicaments(medJson), notes))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun deleteOrdonnance(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_ORDONNANCES, "$KEY_ORD_ID = ?", arrayOf(id.toString()))
    }

    // --- RESERVATIONS ---
    fun addReservation(res: Reservation): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_RES_PATIENT_ID, res.patientId)
            put(KEY_RES_DATE, res.date)
            put(KEY_RES_HEURE, res.heure)
            put(KEY_RES_MOTIF, res.motif)
            put(KEY_RES_STATUT, res.statut)
            put(KEY_RES_MONTANT, res.montant)
            put(KEY_RES_PAIEMENT_EN_LIGNE, res.paiementEnLigne)
        }
        return db.insert(TABLE_RESERVATIONS, null, values)
    }

    fun getAllReservations(): List<Reservation> {
        val list = mutableListOf<Reservation>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_RESERVATIONS ORDER BY $KEY_RES_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Reservation(
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_RES_ID)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_RES_PATIENT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_RES_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_RES_HEURE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_RES_MOTIF)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_RES_STATUT)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_RES_MONTANT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_RES_PAIEMENT_EN_LIGNE))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun deleteReservation(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_RESERVATIONS, "$KEY_RES_ID = ?", arrayOf(id.toString()))
    }

    // --- LABORATOIRE ---
    fun addAnalyse(a: LaboratoireAnalyse): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_ANA_PATIENT_ID, a.patientId)
            put(KEY_ANA_TYPE, a.typeAnalyse)
            put(KEY_ANA_DATE, a.dateDemande)
            put(KEY_ANA_RESULTATS, a.resultats)
            put(KEY_ANA_STATUT, a.statut)
            put(KEY_ANA_PRIX, a.prix)
        }
        return db.insert(TABLE_ANALYSES, null, values)
    }

    fun getAllAnalyses(): List<LaboratoireAnalyse> {
        val list = mutableListOf<LaboratoireAnalyse>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_ANALYSES ORDER BY $KEY_ANA_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    LaboratoireAnalyse(
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ANA_ID)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ANA_PATIENT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_ANA_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_ANA_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_ANA_RESULTATS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_ANA_STATUT)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_ANA_PRIX))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getAnalysesForPatient(patientId: Long): List<LaboratoireAnalyse> {
        val list = mutableListOf<LaboratoireAnalyse>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_ANALYSES WHERE $KEY_ANA_PATIENT_ID = ? ORDER BY $KEY_ANA_ID DESC", arrayOf(patientId.toString()))
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    LaboratoireAnalyse(
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ANA_ID)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ANA_PATIENT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_ANA_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_ANA_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_ANA_RESULTATS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_ANA_STATUT)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_ANA_PRIX))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateAnalyseResultats(id: Long, resultats: String, statut: String): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_ANA_RESULTATS, resultats)
            put(KEY_ANA_STATUT, statut)
        }
        return db.update(TABLE_ANALYSES, values, "$KEY_ANA_ID = ?", arrayOf(id.toString()))
    }

    // --- CAISSE TRANSACTIONS ---
    fun addCaisseTransaction(t: CaisseTransaction): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            if (t.patientId != null) put(KEY_CAISSE_PATIENT_ID, t.patientId) else putNull(KEY_CAISSE_PATIENT_ID)
            if (t.fournisseurId != null) put(KEY_CAISSE_FOURNISSEUR_ID, t.fournisseurId) else putNull(KEY_CAISSE_FOURNISSEUR_ID)
            put(KEY_CAISSE_DATE, t.date)
            put(KEY_CAISSE_MONTANT, t.montant)
            put(KEY_CAISSE_TYPE, t.type)
            put(KEY_CAISSE_CATEGORIE, t.categorie)
            put(KEY_CAISSE_LIBELLE, t.libelle)
            put(KEY_CAISSE_MODE_PAIEMENT, t.modePaiement)
        }
        return db.insert(TABLE_CAISSE, null, values)
    }

    fun getAllCaisseTransactions(): List<CaisseTransaction> {
        val list = mutableListOf<CaisseTransaction>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_CAISSE ORDER BY $KEY_CAISSE_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_CAISSE_ID))
                val pIdIdx = cursor.getColumnIndexOrThrow(KEY_CAISSE_PATIENT_ID)
                val pId = if (cursor.isNull(pIdIdx)) null else cursor.getLong(pIdIdx)
                val fIdIdx = cursor.getColumnIndexOrThrow(KEY_CAISSE_FOURNISSEUR_ID)
                val fId = if (cursor.isNull(fIdIdx)) null else cursor.getLong(fIdIdx)
                val date = cursor.getString(cursor.getColumnIndexOrThrow(KEY_CAISSE_DATE))
                val montant = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_CAISSE_MONTANT))
                val type = cursor.getString(cursor.getColumnIndexOrThrow(KEY_CAISSE_TYPE))
                val categorie = cursor.getString(cursor.getColumnIndexOrThrow(KEY_CAISSE_CATEGORIE))
                val libelle = cursor.getString(cursor.getColumnIndexOrThrow(KEY_CAISSE_LIBELLE))
                val mode = cursor.getString(cursor.getColumnIndexOrThrow(KEY_CAISSE_MODE_PAIEMENT))

                list.add(CaisseTransaction(id, pId, fId, date, montant, type, categorie, libelle, mode))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun deleteCaisseTransaction(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_CAISSE, "$KEY_CAISSE_ID = ?", arrayOf(id.toString()))
    }

    fun getTotalRecettes(): Double {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT SUM($KEY_CAISSE_MONTANT) FROM $TABLE_CAISSE WHERE $KEY_CAISSE_TYPE = 'RECETTE'", null)
        var total = 0.0
        if (cursor.moveToFirst()) total = cursor.getDouble(0)
        cursor.close()
        return total
    }

    fun getTotalDepenses(): Double {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT SUM($KEY_CAISSE_MONTANT) FROM $TABLE_CAISSE WHERE $KEY_CAISSE_TYPE = 'DEPENSE'", null)
        var total = 0.0
        if (cursor.moveToFirst()) total = cursor.getDouble(0)
        cursor.close()
        return total
    }

    fun getSoldeTotal(): Double = getTotalRecettes() - getTotalDepenses()

    fun getPatientsCount(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_PATIENTS", null)
        var count = 0
        if (cursor.moveToFirst()) count = cursor.getInt(0)
        cursor.close()
        return count
    }

    fun getOrdonnancesCount(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_ORDONNANCES", null)
        var count = 0
        if (cursor.moveToFirst()) count = cursor.getInt(0)
        cursor.close()
        return count
    }

    // --- HELPERS ---
    private fun medicamentsToJson(list: List<Medicament>): String {
        val array = JSONArray()
        for (m in list) {
            val obj = JSONObject().apply {
                put("nom", m.nom)
                put("dosage", m.dosage)
                put("frequence", m.frequence)
                put("duree", m.duree)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun jsonToMedicaments(jsonStr: String): List<Medicament> {
        val list = mutableListOf<Medicament>()
        if (jsonStr.isBlank()) return list
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    Medicament(
                        obj.optString("nom", ""),
                        obj.optString("dosage", ""),
                        obj.optString("frequence", ""),
                        obj.optString("duree", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}
