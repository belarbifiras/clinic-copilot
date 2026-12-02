package com.clinic.copilot.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.clinic.copilot.feature.appointments.ui.AppointmentsScreen
import com.clinic.copilot.feature.auth.ui.AuthNavigation
import com.clinic.copilot.feature.doctors.ui.DoctorsScreen
import com.clinic.copilot.feature.home.ui.HomeScreen
import com.clinic.copilot.feature.profile.ui.ProfileScreen
import com.clinic.copilot.feature.triage.ui.TriageScreen
import com.clinic.copilot.ui.chat.ChatScreen
import com.clinic.copilot.ui.conversations.ConversationListScreen

/**
 * Routes du graphe global de l'application Clinic Copilot.
 */
object AppRoutes {
    const val AUTH = "app/auth"
    const val HOME = "app/home"
    const val ADMIN = "app/admin"
    const val TRIAGE = "app/triage"
    const val DOCTORS = "app/doctors?specialite={specialite}"
    const val DOCTORS_BASE = "app/doctors"
    const val APPOINTMENTS = "app/appointments"
    const val MESSAGES = "app/messages"
    const val CHAT = "app/chat/{conversationId}/{nomContact}/{currentUserId}"
    const val PROFILE = "app/profile"
    const val DOCTOR_SPACE = "doctor/space"

    fun doctors(specialite: String? = null) =
        if (specialite.isNullOrBlank()) DOCTORS_BASE else "app/doctors?specialite=${Uri.encode(specialite)}"

    fun chat(conversationId: String, nomContact: String, currentUserId: String) =
        "app/chat/${Uri.encode(conversationId)}/${Uri.encode(nomContact)}/${Uri.encode(currentUserId)}"
}

/**
 * Graphe de navigation unifié de Clinic Copilot.
 *
 * Orchestre les 5 briques fonctionnelles principales :
 * 1. Authentification (Membre 1 & Membre 2 : US-01, US-10, US-11)
 * 2. Accueil & Triage IA (Membre 2 : US-12, US-70)
 * 3. Annuaire & Praticiens (Membre 3 : US-20, US-22)
 * 4. Dossier Médical & RDV (Membre 4 : US-30, US-32)
 * 5. Messagerie médicale & Chat (Membre 5 / 3 : US-50, US-51)
 * 6. Profil Patient HDS & Déconnexion (Membre 2 : US-13)
 */
@Composable
fun AppNavGraph(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    fun navigatePatientTab(route: String) {
        navController.navigate(route) {
            popUpTo(AppRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.AUTH,
        modifier = modifier,
    ) {
        // ── 1. Authentification (Membre 1) ─────────────────────────────────
        composable(AppRoutes.AUTH) {
            AuthNavigation(
                onAuthentifie = { _, role ->
                    val destination = when {
                        role.equals("DOCTOR", ignoreCase = true) -> AppRoutes.DOCTOR_SPACE
                        role.equals("ADMIN", ignoreCase = true) -> AppRoutes.ADMIN
                        else -> AppRoutes.HOME
                    }
                    navController.navigate(destination) {
                        popUpTo(AppRoutes.AUTH) { inclusive = true }
                    }
                },
            )
        }

        // ── Espace Médecin (Clean Architecture) ───────────────────────────
        composable(AppRoutes.DOCTOR_SPACE) {
            com.clinic.copilot.feature.doctor.ui.DoctorSpaceScreen(
                onDeconnexion = {
                    navController.navigate(AppRoutes.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onOpenChat = { conversationId, nomContact, userId ->
                    navController.navigate(
                        AppRoutes.chat(
                            conversationId = conversationId,
                            nomContact = nomContact,
                            currentUserId = userId,
                        ),
                    )
                },
            )
        }

        composable(AppRoutes.ADMIN) {
            com.clinic.copilot.feature.admin.ui.AdminDoctorVerificationScreen(
                onDeconnexion = {
                    navController.navigate(AppRoutes.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        // ── 2. Accueil (Membre 2) ─────────────────────────────────────────
        composable(AppRoutes.HOME) {
            HomeScreen(
                onAllerTriage = { navController.navigate(AppRoutes.TRIAGE) },
                onAllerMessages = { navigatePatientTab(AppRoutes.MESSAGES) },
                onAllerMedecins = { navigatePatientTab(AppRoutes.DOCTORS_BASE) },
                onAllerRdv = { navigatePatientTab(AppRoutes.APPOINTMENTS) },
                onAllerProfil = { navigatePatientTab(AppRoutes.PROFILE) },
            )
        }

        // ── 3. Triage IA (Membre 2) ───────────────────────────────────────
        composable(AppRoutes.TRIAGE) {
            TriageScreen(
                onRetour = { navController.popBackStack() },
                onAllerAnnuaire = { specialite ->
                    navController.navigate(AppRoutes.doctors(specialite))
                },
            )
        }

        // ── 4. Annuaire Médecins (Membre 3) ───────────────────────────────
        composable(
            route = AppRoutes.DOCTORS,
            arguments = listOf(
                navArgument("specialite") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
        ) { backStackEntry ->
            val specialite = backStackEntry.arguments?.getString("specialite")
            DoctorsScreen(
                specialiteInitiale = specialite,
                onDoctorMessageClick = { conversationId, nomContact, userId ->
                    navController.navigate(
                        AppRoutes.chat(
                            conversationId = conversationId,
                            nomContact = nomContact,
                            currentUserId = userId,
                        ),
                    )
                },
                onAccueil = { navigatePatientTab(AppRoutes.HOME) },
                onRdv = { navigatePatientTab(AppRoutes.APPOINTMENTS) },
                onMessages = { navigatePatientTab(AppRoutes.MESSAGES) },
                onProfil = { navigatePatientTab(AppRoutes.PROFILE) },
            )
        }

        // ── 5. Dossier Médical & RDV (Membre 4) ───────────────────────────
        composable(AppRoutes.APPOINTMENTS) {
            AppointmentsScreen(
                onAccueil = { navigatePatientTab(AppRoutes.HOME) },
                onMedecins = { navigatePatientTab(AppRoutes.DOCTORS_BASE) },
                onMessages = { navigatePatientTab(AppRoutes.MESSAGES) },
                onProfil = { navigatePatientTab(AppRoutes.PROFILE) },
            )
        }

        // ── 6. Messagerie - Liste conversations (Membre 5 / 3) ────────────
        composable(AppRoutes.MESSAGES) {
            val vm: com.clinic.copilot.ui.conversations.ConversationListViewModel =
                androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
            ConversationListScreen(
                onConversationClick = { conversation ->
                    navController.navigate(
                        AppRoutes.chat(
                            conversationId = conversation.id,
                            nomContact = conversation.nomContact,
                            currentUserId = vm.currentUserId(),
                        ),
                    )
                },
                onOpenChat = { conversationId, nomContact, userId ->
                    navController.navigate(
                        AppRoutes.chat(
                            conversationId = conversationId,
                            nomContact = nomContact,
                            currentUserId = userId,
                        ),
                    )
                },
                onAllerTriage = { navController.navigate(AppRoutes.TRIAGE) },
                onAccueil = { navigatePatientTab(AppRoutes.HOME) },
                onMedecins = { navigatePatientTab(AppRoutes.DOCTORS_BASE) },
                onRdv = { navigatePatientTab(AppRoutes.APPOINTMENTS) },
                onProfil = { navigatePatientTab(AppRoutes.PROFILE) },
                viewModel = vm,
            )
        }

        // ── 7. Messagerie - Chat individuel (Membre 5 / 3) ─────────────────
        composable(
            route = AppRoutes.CHAT,
            arguments = listOf(
                navArgument("conversationId") { type = NavType.StringType },
                navArgument("nomContact") { type = NavType.StringType },
                navArgument("currentUserId") { type = NavType.StringType },
            ),
        ) {
            ChatScreen(onRetour = { navController.popBackStack() })
        }

        // ── 8. Profil Patient & Paramètres (Membre 2) ─────────────────────
        composable(AppRoutes.PROFILE) {
            ProfileScreen(
                onDeconnexion = {
                    navController.navigate(AppRoutes.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onAccueil = { navigatePatientTab(AppRoutes.HOME) },
                onMedecins = { navigatePatientTab(AppRoutes.DOCTORS_BASE) },
                onRdv = { navigatePatientTab(AppRoutes.APPOINTMENTS) },
                onMessages = { navigatePatientTab(AppRoutes.MESSAGES) },
            )
        }
    }
}
