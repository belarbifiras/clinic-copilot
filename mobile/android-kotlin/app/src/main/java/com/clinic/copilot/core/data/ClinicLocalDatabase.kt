package com.clinic.copilot.core.data

import com.clinic.copilot.feature.appointments.domain.DocumentMedical
import com.clinic.copilot.feature.appointments.domain.MomentJour
import com.clinic.copilot.feature.appointments.domain.StatutPrise
import com.clinic.copilot.feature.appointments.domain.TraitementPilulier
import com.clinic.copilot.feature.auth.domain.AuthResult
import com.clinic.copilot.feature.doctors.domain.Doctor
import com.clinic.copilot.feature.doctors.domain.Review
import com.clinic.copilot.feature.doctors.domain.StatutVerification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Modèle de compte utilisateur local.
 */
data class UserAccount(
    val id: String,
    val prenom: String,
    val nom: String,
    val email: String,
    val motDePasse: String,
    val role: String = "PATIENT",
    val estActif: Boolean = true,
    val dateInscription: String = "12/10/2026",
    val derniereConnexion: String? = "Aujourd'hui",
    val numeroSecuMasque: String = "1 89 04 75 ••• •• 42",
    val medecinTraitant: String = "Dr. Marc Laurent",
    val dateNaissance: String = "14/05/1990",
    val telephone: String = "06 12 34 56 78",
    val allergies: List<String> = listOf("Pénicilline (réaction cutanée)", "Pollen de graminées"),
    val antecedents: List<String> = listOf("Appendicectomie (2018)", "Hypertension légère contrôlée"),
    val consentementTriageIA: Boolean = true,
    val rappelsRdvActifs: Boolean = true,
)

/**
 * Modèle de Rendez-vous patient (US-30, US-31, US-32, US-33).
 */
data class LocalRendezVous(
    val id: String,
    val medecinId: String,
    val nomMedecin: String,
    val specialite: String,
    val dateTexte: String,
    val heure: String,
    val lieu: String,
    val statut: StatutRdv = StatutRdv.A_VENIR,
    val motif: String = "Consultation de suivi",
    val teleconsultation: Boolean = false,
    val noteAttribuee: Int? = null,
    val avisLaisse: String? = null,
    val nomPatient: String = "Thomas Dubois",
)

enum class StatutRdv(val libelle: String) {
    A_VENIR("À venir"),
    PASSE("Passé"),
    ANNULE("Annulé"),
}

/**
 * Modèle de notification in-app (US-60, US-61).
 */
data class LocalNotification(
    val id: String,
    val titre: String,
    val message: String,
    val dateTexte: String,
    val estLue: Boolean = false,
    val type: NotificationType = NotificationType.RAPPEL_RDV,
)

enum class NotificationType {
    RAPPEL_RDV,
    PILULIER,
    TRIAGE,
    MESSAGE,
}

/**
 * Catégorie d'événement dans le journal d'audit administrateur.
 */
enum class AuditKind(val libelle: String) {
    AUTH("Connexion"),
    MEDECIN("Médecin"),
    AVIS("Avis"),
    UTILISATEUR("Compte"),
    RDV("Rendez-vous"),
}

/**
 * Entrée du journal d'audit administrateur.
 */
data class LocalAuditEntry(
    val id: String,
    val dateGroupe: String,
    val heure: String,
    val acteur: String,
    val kind: AuditKind,
    val action: String,
    val cible: String,
)

/**
 * Base de données locale réactive en mémoire.
 * Fournit l'état unifié pour l'ensemble des modules front-end (Patient & Administration)
 * sans dépendre d'un backend externe.
 */
@Singleton
class ClinicLocalDatabase @Inject constructor() {

    // ── 1. Utilisateurs & Session ───────────────────────────────────────────
    private val comptes = linkedMapOf(
        "patient@demo.fr" to UserAccount(
            id = "patient-demo",
            prenom = "Thomas",
            nom = "Dubois",
            email = "patient@demo.fr",
            motDePasse = "demo1234",
            role = "PATIENT",
            estActif = true,
            dateInscription = "12/10/2026",
            derniereConnexion = "Aujourd'hui, 08:40",
        ),
        "claire.martin@demo.fr" to UserAccount(
            id = "patient-claire",
            prenom = "Claire",
            nom = "Martin",
            email = "claire.martin@demo.fr",
            motDePasse = "demo1234",
            role = "PATIENT",
            estActif = true,
            dateInscription = "24/10/2026",
            derniereConnexion = "Hier, 18:15",
        ),
        "julien.moreau@demo.fr" to UserAccount(
            id = "patient-julien",
            prenom = "Julien",
            nom = "Moreau",
            email = "julien.moreau@demo.fr",
            motDePasse = "demo1234",
            role = "PATIENT",
            estActif = false,
            dateInscription = "02/11/2026",
            derniereConnexion = "Il y a 9 jours",
        ),
        "sophie.laurent@sante.fr" to UserAccount(
            id = "doc-sophie",
            prenom = "Sophie",
            nom = "Laurent",
            email = "sophie.laurent@sante.fr",
            motDePasse = "password",
            role = "DOCTOR",
            estActif = true,
            dateInscription = "05/09/2026",
            derniereConnexion = "Aujourd'hui, 07:55",
        ),
        "marc.laurent@sante.fr" to UserAccount(
            id = "doc-2",
            prenom = "Marc",
            nom = "Laurent",
            email = "marc.laurent@sante.fr",
            motDePasse = "password",
            role = "DOCTOR",
            estActif = true,
            dateInscription = "14/09/2026",
            derniereConnexion = "Hier, 14:20",
        ),
        "admin@clinic.fr" to UserAccount(
            id = "admin-1",
            prenom = "Alexandre",
            nom = "Mercier",
            email = "admin@clinic.fr",
            motDePasse = "admin123",
            role = "ADMIN",
            estActif = true,
            dateInscription = "01/09/2026",
            derniereConnexion = "À l'instant",
            medecinTraitant = "Administration HDS",
        ),
    )

    private val _users = MutableStateFlow(comptes.values.toList())
    val users: StateFlow<List<UserAccount>> = _users.asStateFlow()

    // Par défaut, aucun utilisateur connecté tant que le login n'a pas eu lieu
    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    fun seConnecter(email: String, motDePasse: String): AuthResult {
        val norm = email.trim().lowercase()
        val compte = comptes[norm]
        return when {
            norm.isBlank() || motDePasse.isBlank() ->
                AuthResult.Erreur("Veuillez remplir votre adresse e-mail et votre mot de passe.")
            compte == null ->
                AuthResult.Erreur("Aucun compte n'existe avec cet e-mail. Vérifiez vos identifiants ou inscrivez-vous.")
            !compte.estActif ->
                AuthResult.Erreur("Ce compte a été désactivé par l'administration. Contactez le support.")
            compte.motDePasse != motDePasse ->
                AuthResult.Erreur("Mot de passe incorrect. Veuillez vérifier votre saisie.")
            else -> {
                val maj = compte.copy(derniereConnexion = "Aujourd'hui, ${heureActuelle()}")
                comptes[norm] = maj
                _users.value = comptes.values.toList()
                _currentUser.value = maj
                ajouterAudit(
                    kind = AuditKind.AUTH,
                    action = if (maj.role == "ADMIN") "Connexion administrateur" else "Connexion utilisateur (${maj.role})",
                    cible = "${maj.prenom} ${maj.nom} (${maj.email})",
                    acteurOverride = maj.email,
                )
                AuthResult.Succes(userId = maj.id, role = maj.role)
            }
        }
    }

    fun sInscrire(prenom: String, nom: String, email: String, motDePasse: String): AuthResult {
        val norm = email.trim().lowercase()
        return when {
            prenom.isBlank() || nom.isBlank() ->
                AuthResult.Erreur("Veuillez renseigner votre nom et prénom.")
            norm.isBlank() || !norm.contains("@") ->
                AuthResult.Erreur("Adresse e-mail invalide.")
            motDePasse.length < 6 ->
                AuthResult.Erreur("Le mot de passe doit contenir au moins 6 caractères.")
            comptes.containsKey(norm) ->
                AuthResult.Erreur("Un compte existe déjà avec cette adresse e-mail.")
            else -> {
                val newAccount = UserAccount(
                    id = "user-${System.currentTimeMillis()}",
                    prenom = prenom.trim().replaceFirstChar { it.uppercase() },
                    nom = nom.trim().replaceFirstChar { it.uppercase() },
                    email = norm,
                    motDePasse = motDePasse,
                    role = "PATIENT",
                    estActif = true,
                    dateInscription = dateDuJour(),
                    derniereConnexion = "À l'instant",
                )
                comptes[norm] = newAccount
                _users.value = comptes.values.toList()
                _currentUser.value = newAccount
                ajouterAudit(
                    kind = AuditKind.UTILISATEUR,
                    action = "Nouveau compte patient",
                    cible = "${newAccount.prenom} ${newAccount.nom} (${newAccount.email})",
                    acteurOverride = "système",
                )
                AuthResult.Succes(userId = newAccount.id, role = newAccount.role)
            }
        }
    }

    fun seDeconnecter() {
        val current = _currentUser.value
        if (current != null) {
            ajouterAudit(
                kind = AuditKind.AUTH,
                action = "Déconnexion",
                cible = "${current.prenom} ${current.nom} (${current.email})",
                acteurOverride = current.email,
            )
        }
        _currentUser.value = null
    }

    // ── 2. Annuaire des Médecins ────────────────────────────────────────────
    private val _doctors = MutableStateFlow<List<Doctor>>(initialDoctors())
    val doctors: StateFlow<List<Doctor>> = _doctors.asStateFlow()

    fun ajouterAvis(medecinId: String, note: Int, commentaire: String, nomAuteur: String = "Patient vérifié") {
        _doctors.update { docs ->
            docs.map { doc ->
                if (doc.id == medecinId) {
                    val nouvelAvis = Review(
                        id = "rev-${System.currentTimeMillis()}",
                        auteur = nomAuteur,
                        note = note,
                        date = "Aujourd'hui",
                        commentaire = commentaire,
                    )
                    val nouveauxAvis = listOf(nouvelAvis) + doc.avis
                    val visibles = nouveauxAvis.filter { !it.estMasque }
                    val nouvelleNote = if (visibles.isNotEmpty()) {
                        visibles.map { it.note }.average()
                    } else {
                        note.toDouble()
                    }
                    doc.copy(
                        note = String.format(Locale.US, "%.1f", nouvelleNote).toDouble(),
                        nombreAvis = doc.nombreAvis + 1,
                        avis = nouveauxAvis,
                    )
                } else doc
            }
        }
    }

    // ── 3. Rendez-vous Patient ──────────────────────────────────────────────
    private val _rendezVous = MutableStateFlow<List<LocalRendezVous>>(initialRendezVous())
    val rendezVous: StateFlow<List<LocalRendezVous>> = _rendezVous.asStateFlow()

    fun reserverRdv(
        doctor: Doctor,
        dateTexte: String,
        heure: String,
        motif: String = "Consultation de suivi",
        teleconsultation: Boolean = false,
    ): LocalRendezVous {
        val patientNom = _currentUser.value?.let { "${it.prenom} ${it.nom}" } ?: "Thomas Dubois"
        val rdv = LocalRendezVous(
            id = "rdv-${System.currentTimeMillis()}",
            medecinId = doctor.id,
            nomMedecin = doctor.nomComplet,
            specialite = doctor.specialite,
            dateTexte = "$dateTexte à $heure",
            heure = heure,
            lieu = if (teleconsultation) "Téléconsultation en ligne sécurisée" else doctor.adresse,
            statut = StatutRdv.A_VENIR,
            motif = motif,
            teleconsultation = teleconsultation,
            nomPatient = patientNom,
        )
        _rendezVous.update { listOf(rdv) + it }

        ajouterNotification(
            titre = "Rendez-vous confirmé",
            message = "Votre consultation avec ${doctor.nomComplet} le $dateTexte à $heure a été enregistrée.",
            type = NotificationType.RAPPEL_RDV,
        )
        ajouterAudit(
            kind = AuditKind.RDV,
            action = "Rendez-vous réservé",
            cible = "$patientNom → ${doctor.nomComplet} ($dateTexte $heure)",
        )
        return rdv
    }

    fun annulerRdv(rdvId: String) {
        var nomMed = ""
        _rendezVous.update { liste ->
            liste.map { rdv ->
                if (rdv.id == rdvId) {
                    nomMed = rdv.nomMedecin
                    rdv.copy(statut = StatutRdv.ANNULE)
                } else rdv
            }
        }
        if (nomMed.isNotBlank()) {
            ajouterNotification(
                titre = "Rendez-vous annulé",
                message = "Le rendez-vous avec $nomMed a bien été annulé.",
                type = NotificationType.RAPPEL_RDV,
            )
            ajouterAudit(
                kind = AuditKind.RDV,
                action = "Rendez-vous annulé",
                cible = "$nomMed (RDV #$rdvId)",
            )
        }
    }

    fun marquerRdvTermine(rdvId: String) {
        var cible = ""
        _rendezVous.update { liste ->
            liste.map { rdv ->
                if (rdv.id == rdvId) {
                    cible = "${rdv.nomPatient} → ${rdv.nomMedecin}"
                    rdv.copy(statut = StatutRdv.PASSE)
                } else rdv
            }
        }
        if (cible.isNotBlank()) {
            ajouterAudit(kind = AuditKind.RDV, action = "Rendez-vous clôturé", cible = cible)
        }
    }

    fun noterRdv(rdvId: String, note: Int, commentaire: String) {
        var medecinId = ""
        val nomPatient = _currentUser.value?.let { "${it.prenom} ${it.nom.first()}." } ?: "Patient"
        _rendezVous.update { liste ->
            liste.map { rdv ->
                if (rdv.id == rdvId) {
                    medecinId = rdv.medecinId
                    rdv.copy(noteAttribuee = note, avisLaisse = commentaire)
                } else rdv
            }
        }
        if (medecinId.isNotBlank()) {
            ajouterAvis(medecinId, note, commentaire, nomPatient)
        }
    }

    // ── 4. Pilulier et Traitements ──────────────────────────────────────────
    private val _traitements = MutableStateFlow<List<TraitementPilulier>>(initialTraitements())
    val traitements: StateFlow<List<TraitementPilulier>> = _traitements.asStateFlow()

    fun validerPriseMedicament(id: String) {
        _traitements.update { liste ->
            liste.map {
                if (it.id == id) it.copy(statutPrise = StatutPrise.PRIS, creneauHoraire = "Pris à l'instant") else it
            }
        }
    }

    // ── 5. Documents Médicaux ───────────────────────────────────────────────
    private val _documents = MutableStateFlow<List<DocumentMedical>>(initialDocuments())
    val documents: StateFlow<List<DocumentMedical>> = _documents.asStateFlow()

    // ── 6. Notifications In-App ─────────────────────────────────────────────
    private val _notifications = MutableStateFlow<List<LocalNotification>>(initialNotifications())
    val notifications: StateFlow<List<LocalNotification>> = _notifications.asStateFlow()

    fun ajouterNotification(titre: String, message: String, type: NotificationType) {
        val notif = LocalNotification(
            id = "notif-${System.currentTimeMillis()}",
            titre = titre,
            message = message,
            dateTexte = "À l'instant",
            estLue = false,
            type = type,
        )
        _notifications.update { listOf(notif) + it }
    }

    fun marquerNotificationCommeLue(id: String) {
        _notifications.update { liste ->
            liste.map { if (it.id == id) it.copy(estLue = true) else it }
        }
    }

    fun toutMarquerNotificationsCommeLues() {
        _notifications.update { liste -> liste.map { it.copy(estLue = true) } }
    }

    // ── 7. Administration : Audit, Vérification Médecins, Utilisateurs, Avis ─
    private val _auditLogs = MutableStateFlow<List<LocalAuditEntry>>(initialAuditLogs())
    val auditLogs: StateFlow<List<LocalAuditEntry>> = _auditLogs.asStateFlow()

    fun ajouterAudit(
        kind: AuditKind,
        action: String,
        cible: String,
        acteurOverride: String? = null,
    ) {
        val acteur = acteurOverride ?: _currentUser.value?.email ?: "admin@clinic.fr"
        val entry = LocalAuditEntry(
            id = "aud-${System.nanoTime()}",
            dateGroupe = "Aujourd'hui",
            heure = heureActuelle(),
            acteur = acteur,
            kind = kind,
            action = action,
            cible = cible,
        )
        _auditLogs.update { listOf(entry) + it }
    }

    fun validerDiplomeMedecin(medecinId: String) {
        var targetName = ""
        var diplomeTitle = ""
        _doctors.update { docs ->
            docs.map { doc ->
                if (doc.id == medecinId) {
                    targetName = doc.nomComplet
                    diplomeTitle = doc.diplomes
                    doc.copy(
                        statutVerification = StatutVerification.VERIFIE,
                        estActif = true,
                        motifRefus = null,
                        dateSoumission = "Validé aujourd'hui",
                    )
                } else doc
            }
        }
        if (targetName.isNotBlank()) {
            ajouterAudit(
                kind = AuditKind.MEDECIN,
                action = "Diplôme validé · Profil publié",
                cible = "$targetName · $diplomeTitle",
            )
        }
    }

    fun refuserDiplomeMedecin(medecinId: String, motif: String) {
        var targetName = ""
        val cleanMotif = motif.trim().ifBlank { "Document non conforme" }
        _doctors.update { docs ->
            docs.map { doc ->
                if (doc.id == medecinId) {
                    targetName = doc.nomComplet
                    doc.copy(
                        statutVerification = StatutVerification.REFUSE,
                        motifRefus = cleanMotif,
                        dateSoumission = "Refusé aujourd'hui",
                    )
                } else doc
            }
        }
        if (targetName.isNotBlank()) {
            ajouterAudit(
                kind = AuditKind.MEDECIN,
                action = "Diplôme refusé",
                cible = "$targetName · $cleanMotif",
            )
        }
    }

    fun basculerStatutMedecin(medecinId: String) {
        var targetName = ""
        var nouveauStatutActif = true
        _doctors.update { docs ->
            docs.map { doc ->
                if (doc.id == medecinId) {
                    targetName = doc.nomComplet
                    nouveauStatutActif = !doc.estActif
                    doc.copy(estActif = nouveauStatutActif)
                } else doc
            }
        }
        if (targetName.isNotBlank()) {
            ajouterAudit(
                kind = AuditKind.MEDECIN,
                action = if (nouveauStatutActif) "Compte médecin réactivé" else "Compte médecin suspendu",
                cible = targetName,
            )
        }
    }

    fun basculerStatutUtilisateur(userId: String) {
        val currentId = _currentUser.value?.id
        if (userId == currentId) return

        val entry = comptes.entries.firstOrNull { it.value.id == userId } ?: return
        val u = entry.value
        val nouveauStatut = !u.estActif
        val updated = u.copy(estActif = nouveauStatut)
        comptes[entry.key] = updated
        _users.value = comptes.values.toList()

        ajouterAudit(
            kind = AuditKind.UTILISATEUR,
            action = if (nouveauStatut) "Compte réactivé" else "Compte désactivé",
            cible = "${u.prenom} ${u.nom} (${u.role})",
        )
    }

    fun creerUtilisateurAdmin(
        prenom: String,
        nom: String,
        email: String,
        role: String,
        motDePasse: String,
    ): String? {
        val norm = email.trim().lowercase()
        if (prenom.isBlank() || nom.isBlank()) return "Nom et prénom obligatoires."
        if (norm.isBlank() || !norm.contains("@")) return "Adresse e-mail invalide."
        if (motDePasse.length < 6) return "Mot de passe : 6 caractères minimum."
        if (comptes.containsKey(norm)) return "Un compte existe déjà avec cet e-mail."

        val newUser = UserAccount(
            id = "user-${System.currentTimeMillis()}",
            prenom = prenom.trim().replaceFirstChar { it.uppercase() },
            nom = nom.trim().replaceFirstChar { it.uppercase() },
            email = norm,
            motDePasse = motDePasse,
            role = role,
            estActif = true,
            dateInscription = dateDuJour(),
            derniereConnexion = null,
        )
        comptes[norm] = newUser
        _users.value = comptes.values.toList()

        ajouterAudit(
            kind = AuditKind.UTILISATEUR,
            action = "Compte créé par admin ($role)",
            cible = "${newUser.prenom} ${newUser.nom} (${newUser.email})",
        )
        return null
    }

    fun masquerAvis(medecinId: String, reviewId: String, motif: String) {
        var cible = ""
        val cleanMotif = motif.trim().ifBlank { "Non conforme à la charte" }
        _doctors.update { docs ->
            docs.map { doc ->
                if (doc.id == medecinId) {
                    val updatedAvis = doc.avis.map { rev ->
                        if (rev.id == reviewId) {
                            cible = "${rev.auteur} → ${doc.nomComplet} · $cleanMotif"
                            rev.copy(estMasque = true, estSignale = false, motifModeration = cleanMotif)
                        } else rev
                    }
                    doc.copy(avis = updatedAvis)
                } else doc
            }
        }
        if (cible.isNotBlank()) {
            ajouterAudit(kind = AuditKind.AVIS, action = "Avis masqué", cible = cible)
        }
    }

    fun retablirAvis(medecinId: String, reviewId: String) {
        var cible = ""
        _doctors.update { docs ->
            docs.map { doc ->
                if (doc.id == medecinId) {
                    val updatedAvis = doc.avis.map { rev ->
                        if (rev.id == reviewId) {
                            cible = "${rev.auteur} → ${doc.nomComplet}"
                            rev.copy(estMasque = false, motifModeration = null)
                        } else rev
                    }
                    doc.copy(avis = updatedAvis)
                } else doc
            }
        }
        if (cible.isNotBlank()) {
            ajouterAudit(kind = AuditKind.AVIS, action = "Avis rétabli", cible = cible)
        }
    }

    fun ignorerSignalementAvis(medecinId: String, reviewId: String) {
        var cible = ""
        _doctors.update { docs ->
            docs.map { doc ->
                if (doc.id == medecinId) {
                    val updatedAvis = doc.avis.map { rev ->
                        if (rev.id == reviewId) {
                            cible = "${rev.auteur} → ${doc.nomComplet}"
                            rev.copy(estSignale = false)
                        } else rev
                    }
                    doc.copy(avis = updatedAvis)
                } else doc
            }
        }
        if (cible.isNotBlank()) {
            ajouterAudit(kind = AuditKind.AVIS, action = "Signalement ignoré", cible = cible)
        }
    }

    private fun heureActuelle(): String = SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date())
    private fun dateDuJour(): String = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date())

    // ── Données initiales riches de démonstration ───────────────────────────
    private fun initialDoctors(): List<Doctor> = listOf(
        Doctor(
            id = "doc-1",
            nomComplet = "Dr. Éléonore Garnier",
            specialite = "Médecin Généraliste",
            secteur = "Secteur 1 (Sans dépassement)",
            note = 4.9,
            nombreAvis = 132,
            adresse = "14 rue de Vaugirard, Paris 15e",
            distanceKm = 0.8,
            disponibleAujourdhui = true,
            teleconsultation = true,
            prochainsCreneaux = listOf("14:30", "15:15", "16:45", "Demain 09:00"),
            bio = "Médecin généraliste d'expérience, spécialisée en suivi familial, bilans préventifs et coordination des soins.",
            diplomes = "Diplôme d'État de Docteur en Médecine (Univ. Paris Cité), D.U. Urgences Pédiatriques",
            tarif = "26,50 € (Conventionné secteur 1, tiers-payant Carte Vitale)",
            mapX = 0.48f,
            mapY = 0.38f,
            numeroOrdre = "RPPS-10114820",
            diplomeFichier = "garnier_doctorat_paris_cite.pdf · 1,6 Mo",
            statutVerification = StatutVerification.VERIFIE,
            estActif = true,
            dateSoumission = "Vérifié le 10/10/2026",
            telephone = "01 42 73 19 88",
            avis = listOf(
                Review("rev-101", "Claire M.", 5, "Il y a 3 jours", "Praticienne très à l'écoute et ponctuelle. Explications très claires."),
                Review("rev-102", "Julien D.", 5, "Il y a 1 semaine", "Consultation de qualité, cabinet moderne et accueillant."),
                Review(
                    id = "rev-103",
                    auteur = "Anonyme 4821",
                    note = 1,
                    date = "Aujourd'hui",
                    commentaire = "Cabinet catastrophique, ce sont des escrocs incompétents ! À fuir absolument !!!",
                    estSignale = true,
                ),
            ),
        ),
        Doctor(
            id = "doc-2",
            nomComplet = "Dr. Marc Laurent",
            specialite = "Cardiologie",
            secteur = "Secteur 1",
            note = 4.8,
            nombreAvis = 98,
            adresse = "Clinique Pasteur, Bât B, Paris 14e",
            distanceKm = 1.6,
            disponibleAujourdhui = true,
            teleconsultation = true,
            prochainsCreneaux = listOf("16:00", "17:30", "Demain 11:00"),
            bio = "Cardiologue clinicien, ancien chef de clinique. Prise en charge de l'hypertension, bilans coronariens et prévention cardiovasculaire.",
            diplomes = "D.E.S Cardiologie et Maladies Vasculaires, Ancien interne des Hôpitaux de Paris",
            tarif = "50,00 € (Base remboursée CPAM)",
            mapX = 0.35f,
            mapY = 0.65f,
            numeroOrdre = "RPPS-10093412",
            diplomeFichier = "laurent_des_cardiologie.pdf · 2,1 Mo",
            statutVerification = StatutVerification.VERIFIE,
            estActif = true,
            dateSoumission = "Vérifié le 14/10/2026",
            telephone = "01 45 39 22 10",
            avis = listOf(
                Review("rev-201", "Michel T.", 5, "Il y a 2 semaines", "Excellent cardiologue, examen complet avec ECG sur place."),
                Review(
                    id = "rev-202",
                    auteur = "Rim A.",
                    note = 1,
                    date = "Il y a 8 jours",
                    commentaire = "Propos injurieux envers le personnel d'accueil.",
                    estSignale = false,
                    estMasque = true,
                    motifModeration = "Propos injurieux",
                ),
            ),
        ),
        Doctor(
            id = "doc-3",
            nomComplet = "Dr. Thomas Bernard",
            specialite = "Neurologie",
            secteur = "Secteur 2",
            note = 4.9,
            nombreAvis = 85,
            adresse = "28 boulevard Raspail, Paris 6e",
            distanceKm = 2.1,
            disponibleAujourdhui = true,
            teleconsultation = false,
            prochainsCreneaux = listOf("11:30", "15:00", "Vendredi 14:00"),
            bio = "Neurologue spécialiste des céphalées chroniques, migraines rebelles, vertiges et troubles neurologiques périphériques.",
            diplomes = "D.E.S Neurologie, Praticien Attaché Hôpital Pitié-Salpêtrière",
            tarif = "65,00 € (Secteur 2 - Contrat OPTAM)",
            mapX = 0.68f,
            mapY = 0.28f,
            numeroOrdre = "RPPS-10077215",
            diplomeFichier = "bernard_des_neurologie.pdf · 1,8 Mo",
            statutVerification = StatutVerification.VERIFIE,
            estActif = true,
            dateSoumission = "Vérifié le 20/10/2026",
            telephone = "01 42 22 61 40",
            avis = listOf(
                Review("rev-301", "Nathalie B.", 5, "Il y a 4 jours", "A enfin trouvé un traitement efficace pour mes migraines. Merci docteur !"),
            ),
        ),
        Doctor(
            id = "doc-4",
            nomComplet = "Dr. Nadia Benali",
            specialite = "Dermatologie",
            secteur = "Secteur 1",
            note = 4.7,
            nombreAvis = 64,
            adresse = "45 avenue Jean Jaurès, Boulogne-Billancourt",
            distanceKm = 3.2,
            disponibleAujourdhui = false,
            teleconsultation = true,
            prochainsCreneaux = listOf("Jeudi 09:30", "Jeudi 11:15", "Vendredi 10:00"),
            bio = "Dermatologue spécialisée en dépistage des lésions cutanées, eczéma, acné de l'adulte et dermatologie générale.",
            diplomes = "Diplôme Universitaire de Dermoscopie, D.E.S Dermatologie-Vénérologie",
            tarif = "35,00 € (Secteur 1 conventionné)",
            mapX = 0.22f,
            mapY = 0.45f,
            numeroOrdre = "RPPS-10128903",
            diplomeFichier = "benali_des_dermatologie.pdf · 1,3 Mo",
            statutVerification = StatutVerification.VERIFIE,
            estActif = true,
            dateSoumission = "Vérifié le 28/10/2026",
            telephone = "01 46 04 51 12",
            avis = listOf(
                Review("rev-401", "Antoine P.", 4, "Il y a 1 mois", "Très professionnelle, diagnostic rapide et efficace."),
                Review(
                    id = "rev-402",
                    auteur = "Anonyme 7710",
                    note = 2,
                    date = "Hier",
                    commentaire = "Profitez de notre offre promo santé -50% sur www.promo-sante.example !!",
                    estSignale = true,
                ),
            ),
        ),
        Doctor(
            id = "doc-5",
            nomComplet = "Dr. Camille Roux",
            specialite = "Pédiatrie",
            secteur = "Secteur 1",
            note = 5.0,
            nombreAvis = 112,
            adresse = "8 rue Cassini, Paris 14e",
            distanceKm = 1.9,
            disponibleAujourdhui = true,
            teleconsultation = true,
            prochainsCreneaux = listOf("14:00", "15:30", "17:00"),
            bio = "Pédiatre attentionnée assurant le suivi de la naissance à l'adolescence, vaccinations et urgences pédiatriques courantes.",
            diplomes = "D.E.S Pédiatrie, Ancien Chef de Clinique Hôpital Necker-Enfants Malades",
            tarif = "35,00 € (Secteur 1 conventionné)",
            mapX = 0.55f,
            mapY = 0.72f,
            numeroOrdre = "RPPS-10144519",
            diplomeFichier = "roux_des_pediatrie.pdf · 1,9 Mo",
            statutVerification = StatutVerification.VERIFIE,
            estActif = true,
            dateSoumission = "Vérifié le 02/11/2026",
            telephone = "01 43 26 88 90",
            avis = listOf(
                Review("rev-501", "Sabrina K.", 5, "Il y a 2 jours", "La meilleure pédiatre ! Douce avec les enfants et toujours rassurante."),
            ),
        ),
        Doctor(
            id = "doc-6",
            nomComplet = "Dr. Julien Morel",
            specialite = "Ophtalmologie",
            secteur = "Secteur 2",
            note = 4.8,
            nombreAvis = 76,
            adresse = "92 rue Lecourbe, Paris 15e",
            distanceKm = 1.1,
            disponibleAujourdhui = true,
            teleconsultation = false,
            prochainsCreneaux = listOf("16:15", "17:00", "Demain 10:30"),
            bio = "Chirurgien ophtalmologiste, bilan de la vue, lentilles de contact, suivi du glaucome et pathologies de la rétine.",
            diplomes = "D.E.S Ophtalmologie, Société Française d'Ophtalmologie",
            tarif = "60,00 € (Secteur 2)",
            mapX = 0.38f,
            mapY = 0.22f,
            numeroOrdre = "RPPS-10085640",
            diplomeFichier = "morel_des_ophtalmo.pdf · 1,5 Mo",
            statutVerification = StatutVerification.VERIFIE,
            estActif = true,
            dateSoumission = "Vérifié le 05/11/2026",
            telephone = "01 47 83 14 22",
            avis = listOf(
                Review("rev-601", "Gérard L.", 5, "Il y a 3 semaines", "Matériel de pointe pour l'examen du fond d'œil."),
            ),
        ),
        // ── Médecins en attente de vérification admin ─────────────────────
        Doctor(
            id = "doc-pending-1",
            nomComplet = "Dr. Sami Khelifi",
            specialite = "Pneumologie",
            secteur = "Secteur 1",
            note = 4.8,
            nombreAvis = 0,
            adresse = "19 avenue du Maine, Paris 15e",
            distanceKm = 1.4,
            disponibleAujourdhui = true,
            teleconsultation = true,
            prochainsCreneaux = listOf("10:00", "14:00", "16:30"),
            bio = "Pneumologue spécialisé dans l'asthme, la BPCO et les troubles respiratoires du sommeil.",
            diplomes = "Doctorat en Médecine & D.E.S Pneumologie (AP-HP)",
            tarif = "45,00 € (Secteur 1)",
            mapX = 0.62f,
            mapY = 0.52f,
            numeroOrdre = "RPPS-10198324",
            diplomeFichier = "khelifi_diplome_pneumo_2024.pdf · 1,7 Mo",
            statutVerification = StatutVerification.EN_ATTENTE,
            estActif = true,
            dateSoumission = "Reçu aujourd'hui",
            telephone = "01 45 48 11 04",
        ),
        Doctor(
            id = "doc-pending-2",
            nomComplet = "Dr. Léa Fontaine",
            specialite = "Gynécologie",
            secteur = "Secteur 1",
            note = 4.9,
            nombreAvis = 0,
            adresse = "74 rue de Rennes, Paris 6e",
            distanceKm = 2.0,
            disponibleAujourdhui = false,
            teleconsultation = true,
            prochainsCreneaux = listOf("Demain 09:30", "Demain 14:15"),
            bio = "Gynécologue médicale assurant suivi annuel, contraception et accompagnement de grossesse.",
            diplomes = "D.E.S Gynécologie Médicale, Diplôme d'Échographie Gynécologique",
            tarif = "35,00 € (Secteur 1)",
            mapX = 0.44f,
            mapY = 0.78f,
            numeroOrdre = "RPPS-10204511",
            diplomeFichier = "fontaine_des_gyneco.pdf · 2,3 Mo",
            statutVerification = StatutVerification.EN_ATTENTE,
            estActif = true,
            dateSoumission = "Depuis 3 jours",
            telephone = "01 45 44 89 33",
        ),
        Doctor(
            id = "doc-pending-3",
            nomComplet = "Dr. Youssef Mansour",
            specialite = "Psychiatrie",
            secteur = "Secteur 2",
            note = 4.7,
            nombreAvis = 0,
            adresse = "112 boulevard Saint-Germain, Paris 6e",
            distanceKm = 2.4,
            disponibleAujourdhui = true,
            teleconsultation = true,
            prochainsCreneaux = listOf("15:00", "17:30"),
            bio = "Psychiatre spécialiste des troubles anxieux, burn-out et thérapies cognitivo-comportementales.",
            diplomes = "D.E.S Psychiatrie, D.U. TCC Université de Paris",
            tarif = "70,00 € (Secteur 2 OPTAM)",
            mapX = 0.74f,
            mapY = 0.42f,
            numeroOrdre = "RPPS-10187230",
            diplomeFichier = "mansour_attestation_ordre.pdf · 980 Ko",
            statutVerification = StatutVerification.EN_ATTENTE,
            estActif = true,
            dateSoumission = "Depuis 1 jour",
            telephone = "01 43 54 70 19",
        ),
        // ── Médecin refusé pour historique admin ──────────────────────────
        Doctor(
            id = "doc-rejected-1",
            nomComplet = "Dr. Henri Dupuis",
            specialite = "Médecine du sport",
            secteur = "Secteur 2",
            note = 4.5,
            nombreAvis = 0,
            adresse = "5 rue de Tolbiac, Paris 13e",
            distanceKm = 3.5,
            disponibleAujourdhui = false,
            teleconsultation = false,
            prochainsCreneaux = emptyList(),
            bio = "Médecin du sport et traumatologie articulaire.",
            diplomes = "Capacité de Médecine et Biologie du Sport",
            tarif = "55,00 €",
            mapX = 0.80f,
            mapY = 0.70f,
            numeroOrdre = "RPPS-00009912",
            diplomeFichier = "scan_attestation_flou.jpg · 410 Ko",
            statutVerification = StatutVerification.REFUSE,
            estActif = false,
            dateSoumission = "Refusé il y a 5 jours",
            motifRefus = "Document illisible et numéro RPPS expiré",
            telephone = "01 45 85 00 12",
        ),
    )

    private fun initialRendezVous(): List<LocalRendezVous> = listOf(
        LocalRendezVous(
            id = "rdv-init-1",
            medecinId = "doc-2",
            nomMedecin = "Dr. Marc Laurent",
            specialite = "Cardiologie",
            dateTexte = "Demain à 14h30",
            heure = "14h30",
            lieu = "Clinique Pasteur, Bâtiment B – Salle 204",
            statut = StatutRdv.A_VENIR,
            motif = "Contrôle annuel de tension artérielle",
            nomPatient = "Thomas Dubois",
        ),
        LocalRendezVous(
            id = "rdv-init-2",
            medecinId = "doc-1",
            nomMedecin = "Dr. Éléonore Garnier",
            specialite = "Médecine Générale",
            dateTexte = "15 Nov 2026 à 10h15",
            heure = "10h15",
            lieu = "14 rue de Vaugirard, Paris 15e",
            statut = StatutRdv.PASSE,
            motif = "Consultation générale & ordonnance",
            noteAttribuee = null,
            nomPatient = "Thomas Dubois",
        ),
        LocalRendezVous(
            id = "rdv-init-3",
            medecinId = "doc-5",
            nomMedecin = "Dr. Camille Roux",
            specialite = "Pédiatrie",
            dateTexte = "Aujourd'hui à 16h00",
            heure = "16h00",
            lieu = "8 rue Cassini, Paris 14e",
            statut = StatutRdv.A_VENIR,
            motif = "Bilan pédiatrique & vaccins",
            nomPatient = "Claire Martin",
        ),
    )

    private fun initialTraitements(): List<TraitementPilulier> = listOf(
        TraitementPilulier(
            id = "t1",
            nom = "Amoxicilline 500mg",
            posologie = "1 gélule matin et soir au cours du repas",
            creneauHoraire = "08:15",
            momentJour = MomentJour.MATIN,
            statutPrise = StatutPrise.PRIS,
            prescritPar = "Dr. Éléonore Garnier",
            progressionJours = "Jour 4 / 6",
        ),
        TraitementPilulier(
            id = "t2",
            nom = "Doliprane 1000mg",
            posologie = "Si douleur ou fièvre (espacer de 6h min)",
            creneauHoraire = "14:00",
            momentJour = MomentJour.MIDI,
            statutPrise = StatutPrise.A_PRENDRE,
            prescritPar = "Dr. Éléonore Garnier",
            progressionJours = "Si besoin",
        ),
        TraitementPilulier(
            id = "t3",
            nom = "Kardégic 75mg",
            posologie = "1 sachet par jour au dîner",
            creneauHoraire = "20:00",
            momentJour = MomentJour.SOIR,
            statutPrise = StatutPrise.A_VENIR,
            prescritPar = "Dr. Marc Laurent",
            progressionJours = "Traitement de fond",
        ),
    )

    private fun initialDocuments(): List<DocumentMedical> = listOf(
        DocumentMedical(
            id = "doc-1",
            titre = "Compte-rendu Consultation Cardiologie",
            date = "24 Oct 2026",
            medecin = "Dr. Marc Laurent",
            tailleFichier = "PDF · 1.2 Mo",
        ),
        DocumentMedical(
            id = "doc-2",
            titre = "Ordonnance Bilan Sanguin & NFS",
            date = "15 Sep 2026",
            medecin = "Laboratoire d'Eylau",
            tailleFichier = "PDF · 850 Ko",
        ),
        DocumentMedical(
            id = "doc-3",
            titre = "Bilan Triage Clinique Copilot",
            date = "12 Nov 2026",
            medecin = "Clinic Copilot IA",
            tailleFichier = "PDF · 420 Ko",
        ),
    )

    private fun initialNotifications(): List<LocalNotification> = listOf(
        LocalNotification(
            id = "notif-1",
            titre = "Rappel de consultation",
            message = "Votre rendez-vous avec le Dr. Marc Laurent a lieu demain à 14h30.",
            dateTexte = "Il y a 2h",
            estLue = false,
            type = NotificationType.RAPPEL_RDV,
        ),
        LocalNotification(
            id = "notif-2",
            titre = "Pilulier du midi",
            message = "Il est l'heure de votre prise : Doliprane 1000mg.",
            dateTexte = "Il y a 3h",
            estLue = false,
            type = NotificationType.PILULIER,
        ),
        LocalNotification(
            id = "notif-3",
            titre = "Bilan Triage IA disponible",
            message = "Votre synthèse d'orientation médicale est enregistrée dans votre dossier.",
            dateTexte = "Hier",
            estLue = true,
            type = NotificationType.TRIAGE,
        ),
    )

    private fun initialAuditLogs(): List<LocalAuditEntry> = listOf(
        LocalAuditEntry(
            id = "aud-1",
            dateGroupe = "Aujourd'hui",
            heure = "09:15",
            acteur = "système",
            kind = AuditKind.MEDECIN,
            action = "Nouvelle demande de validation",
            cible = "Dr. Sami Khelifi · Pneumologie",
        ),
        LocalAuditEntry(
            id = "aud-2",
            dateGroupe = "Aujourd'hui",
            heure = "08:42",
            acteur = "système",
            kind = AuditKind.AVIS,
            action = "Avis signalé automatiquement",
            cible = "Anonyme 4821 → Dr. Éléonore Garnier",
        ),
        LocalAuditEntry(
            id = "aud-3",
            dateGroupe = "Hier",
            heure = "17:30",
            acteur = "admin@clinic.fr",
            kind = AuditKind.MEDECIN,
            action = "Diplôme validé · Profil publié",
            cible = "Dr. Julien Morel · Ophtalmologie",
        ),
        LocalAuditEntry(
            id = "aud-4",
            dateGroupe = "Hier",
            heure = "15:10",
            acteur = "admin@clinic.fr",
            kind = AuditKind.AVIS,
            action = "Avis masqué",
            cible = "Rim A. → Dr. Marc Laurent · Propos injurieux",
        ),
        LocalAuditEntry(
            id = "aud-5",
            dateGroupe = "Il y a 5 jours",
            heure = "10:20",
            acteur = "admin@clinic.fr",
            kind = AuditKind.UTILISATEUR,
            action = "Compte désactivé",
            cible = "Julien Moreau (PATIENT)",
        ),
        LocalAuditEntry(
            id = "aud-6",
            dateGroupe = "Il y a 5 jours",
            heure = "09:45",
            acteur = "admin@clinic.fr",
            kind = AuditKind.MEDECIN,
            action = "Diplôme refusé",
            cible = "Dr. Henri Dupuis · Document illisible",
        ),
    )
}
