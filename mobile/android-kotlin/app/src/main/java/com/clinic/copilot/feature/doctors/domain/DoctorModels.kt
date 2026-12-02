package com.clinic.copilot.feature.doctors.domain

/** Statut de vérification administrative du diplôme d'un praticien. */
enum class StatutVerification(val libelle: String) {
    EN_ATTENTE("En attente"),
    VERIFIE("Vérifié"),
    REFUSE("Refusé"),
}

/** Modèle d'avis patient vérifié (US-80) avec état de modération admin. */
data class Review(
    val id: String,
    val auteur: String,
    val note: Int,
    val date: String,
    val commentaire: String,
    val estSignale: Boolean = false,
    val estMasque: Boolean = false,
    val motifModeration: String? = null,
)

/** Praticien complet de l'annuaire (US-20, US-22) et vérification admin. */
data class Doctor(
    val id: String,
    val nomComplet: String,
    val specialite: String,
    val secteur: String = "Secteur 1",
    val note: Double = 4.9,
    val nombreAvis: Int = 120,
    val adresse: String = "Paris 15e",
    val distanceKm: Double = 1.2,
    val disponibleAujourdhui: Boolean = true,
    val teleconsultation: Boolean = true,
    val prochainsCreneaux: List<String> = listOf("14:30", "15:15", "16:00"),
    val bio: String = "Praticien qualifié conventionné, à l'écoute des patients.",
    val diplomes: String = "Diplôme d'État de Docteur en Médecine",
    val tarif: String = "26,50 € (Conventionné secteur 1)",
    val mapX: Float = 0.5f, // Position X normalisée (0..1) pour la vue carte
    val mapY: Float = 0.5f, // Position Y normalisée (0..1) pour la vue carte
    val avis: List<Review> = emptyList(),
    val numeroOrdre: String = "RPPS-10004821",
    val diplomeFichier: String = "diplome_etat_medecine.pdf · 1,4 Mo",
    val statutVerification: StatutVerification = StatutVerification.VERIFIE,
    val estActif: Boolean = true,
    val dateSoumission: String = "Vérifié",
    val motifRefus: String? = null,
    val telephone: String = "01 45 78 90 12",
)

enum class FiltreMedecin(val label: String) {
    TOUS("Tous"),
    DISPO_AUJOURDHUI("Dispo aujourd'hui"),
    TELECONSULTATION("Téléconsultation"),
}
