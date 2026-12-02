package com.clinic.copilot

import com.clinic.copilot.core.data.AuditKind
import com.clinic.copilot.core.data.ClinicLocalDatabase
import com.clinic.copilot.feature.auth.domain.AuthResult
import com.clinic.copilot.feature.doctors.domain.StatutVerification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests unitaires de l'espace administrateur sur [ClinicLocalDatabase].
 */
class AdminDatabaseAndViewModelTest {

    @Test
    fun adminLogin_returnsAdminRole_andLogsAudit() {
        val db = ClinicLocalDatabase()
        val initialLogs = db.auditLogs.value.size

        val res = db.seConnecter("admin@clinic.fr", "admin123")
        assertTrue(res is AuthResult.Succes)
        val success = res as AuthResult.Succes
        assertEquals("ADMIN", success.role)
        assertEquals("ADMIN", db.currentUser.value?.role)
        assertEquals(initialLogs + 1, db.auditLogs.value.size)
        assertEquals(AuditKind.AUTH, db.auditLogs.value.first().kind)
    }

    @Test
    fun disabledAccount_cannotSignIn_andReactivatingAllowsLogin() {
        val db = ClinicLocalDatabase()
        // julien.moreau@demo.fr est initialement désactivé
        val blocked = db.seConnecter("julien.moreau@demo.fr", "demo1234")
        assertTrue(blocked is AuthResult.Erreur)

        // Réactivation par l'admin
        db.seConnecter("admin@clinic.fr", "admin123")
        db.basculerStatutUtilisateur("patient-julien")

        val allowed = db.seConnecter("julien.moreau@demo.fr", "demo1234")
        assertTrue(allowed is AuthResult.Succes)
    }

    @Test
    fun doctorDiplomaValidation_updatesStatus_andAuditLog() {
        val db = ClinicLocalDatabase()
        db.seConnecter("admin@clinic.fr", "admin123")

        val pending = db.doctors.value.first { it.id == "doc-pending-1" }
        assertEquals(StatutVerification.EN_ATTENTE, pending.statutVerification)

        db.validerDiplomeMedecin(pending.id)

        val updated = db.doctors.value.first { it.id == "doc-pending-1" }
        assertEquals(StatutVerification.VERIFIE, updated.statutVerification)
        assertTrue(updated.estActif)
        assertEquals(AuditKind.MEDECIN, db.auditLogs.value.first().kind)
    }

    @Test
    fun doctorDiplomaRejection_recordsReason() {
        val db = ClinicLocalDatabase()
        db.seConnecter("admin@clinic.fr", "admin123")

        db.refuserDiplomeMedecin("doc-pending-2", "Document illisible")

        val updated = db.doctors.value.first { it.id == "doc-pending-2" }
        assertEquals(StatutVerification.REFUSE, updated.statutVerification)
        assertEquals("Document illisible", updated.motifRefus)
    }

    @Test
    fun reviewModeration_hidesAndRestoresReview() {
        val db = ClinicLocalDatabase()
        db.seConnecter("admin@clinic.fr", "admin123")

        db.masquerAvis("doc-1", "rev-103", "Propos injurieux")
        val hidden = db.doctors.value.first { it.id == "doc-1" }.avis.first { it.id == "rev-103" }
        assertTrue(hidden.estMasque)
        assertFalse(hidden.estSignale)
        assertEquals("Propos injurieux", hidden.motifModeration)

        db.retablirAvis("doc-1", "rev-103")
        val restored = db.doctors.value.first { it.id == "doc-1" }.avis.first { it.id == "rev-103" }
        assertFalse(restored.estMasque)
        assertNull(restored.motifModeration)
    }

    @Test
    fun createUserAdmin_validatesAndPersists() {
        val db = ClinicLocalDatabase()
        db.seConnecter("admin@clinic.fr", "admin123")

        val err = db.creerUtilisateurAdmin("Nadia", "Khelil", "nadia.k@clinic.fr", "DOCTOR", "secret123")
        assertNull(err)

        val created = db.users.value.firstOrNull { it.email == "nadia.k@clinic.fr" }
        assertNotNull(created)
        assertEquals("DOCTOR", created?.role)
    }
}
