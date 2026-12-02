package com.clinic.copilot.feature.admin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.clinic.copilot.feature.admin.domain.AdminTab
import com.clinic.copilot.ui.theme.ChatColors

/**
 * Écran principal de l'Espace Administrateur Mobile.
 * Regroupe les 5 onglets métier (Tableau de bord, Vérification Médecins,
 * Gestion Utilisateurs, Modération Avis, Journal d'audit) avec 100 % des
 * actions fonctionnelles en local via [ClinicLocalDatabase].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSpaceScreen(
    onDeconnexion: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.estDeconnecte) {
        if (state.estDeconnecte) {
            onDeconnexion()
        }
    }

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        containerColor = ChatColors.medicalBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ChatColors.primaryNavy),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Admin",
                                tint = ChatColors.turquoiseAccent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Clinic Copilot",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChatColors.primaryNavy,
                                )
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ChatColors.primaryNavy,
                                ) {
                                    Text(
                                        text = "ADMIN",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = state.adminAccount?.let { "${it.prenom} ${it.nom}" } ?: "Espace Administration",
                                fontSize = 11.sp,
                                color = ChatColors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleAppointmentsDialog(true) }) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Supervision des rendez-vous",
                            tint = ChatColors.primaryNavy,
                        )
                    }
                    IconButton(onClick = { viewModel.toggleAdminProfileDialog(true) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Session & Déconnexion",
                            tint = ChatColors.urgenceCritique,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChatColors.cardSurface),
            )
        },
        bottomBar = {
            AdminBottomBar(
                selected = state.selectedTab,
                pendingDoctors = state.pendingDoctorsCount,
                flaggedReviews = state.flaggedReviewsCount,
                onSelect = viewModel::selectTab,
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (state.selectedTab) {
                AdminTab.DASHBOARD -> AdminDashboardTab(state = state, viewModel = viewModel)
                AdminTab.DOCTORS -> AdminDoctorsTab(state = state, viewModel = viewModel)
                AdminTab.USERS -> AdminUsersTab(state = state, viewModel = viewModel)
                AdminTab.REVIEWS -> AdminReviewsTab(state = state, viewModel = viewModel)
                AdminTab.AUDIT -> AdminAuditTab(state = state, viewModel = viewModel)
            }
        }
    }

    // ── Modales globales de l'espace Admin ───────────────────────────────────
    state.selectedDoctorForReview?.let { doc ->
        DoctorVerificationDialog(
            doctor = doc,
            onDismiss = viewModel::closeDoctorVerification,
            onPreviewDiploma = { viewModel.openDiplomaPreview(doc) },
            onValider = { viewModel.validerDiplome(doc) },
            onRefuser = { motif -> viewModel.refuserDiplome(doc, motif) },
            onBasculerActif = { viewModel.basculerStatutMedecin(doc) },
        )
    }

    state.showDiplomaPreviewFor?.let { doc ->
        DiplomaPreviewDialog(
            doctor = doc,
            onDismiss = viewModel::closeDiplomaPreview,
        )
    }

    state.userPendingToggle?.let { user ->
        val actionLabel = if (user.estActif) "Désactiver" else "Réactiver"
        AlertDialog(
            onDismissRequest = viewModel::cancelToggleUser,
            title = { Text("$actionLabel le compte ?", fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy) },
            text = {
                Text(
                    if (user.estActif) {
                        "Le compte de ${user.prenom} ${user.nom} (${user.email}) ne pourra plus se connecter tant qu'il reste désactivé."
                    } else {
                        "Le compte de ${user.prenom} ${user.nom} retrouvera immédiatement son accès à la plateforme."
                    },
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmToggleUser,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (user.estActif) ChatColors.urgenceCritique else ChatColors.validationSucces,
                    ),
                ) {
                    Text(actionLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelToggleUser) {
                    Text("Annuler")
                }
            },
        )
    }

    if (state.showCreateUserDialog) {
        CreateUserDialog(
            errorMessage = state.createUserError,
            onDismiss = viewModel::closeCreateUserDialog,
            onCreate = viewModel::creerUtilisateur,
        )
    }

    state.reviewTargetToHide?.let { item ->
        ModerationHideReviewDialog(
            item = item,
            onDismiss = viewModel::closeHideReviewDialog,
            onConfirm = viewModel::confirmHideReview,
        )
    }

    if (state.showCsvExportDialog) {
        CsvExportDialog(
            csvContent = viewModel.buildAuditCsv(),
            entriesCount = state.filteredAuditLogs.size,
            onDismiss = { viewModel.toggleCsvExportDialog(false) },
        )
    }

    if (state.showAppointmentsDialog) {
        AdminAppointmentsDialog(
            appointments = state.allAppointments,
            onDismiss = { viewModel.toggleAppointmentsDialog(false) },
            onClore = viewModel::cloreRdvAdmin,
            onAnnuler = viewModel::annulerRdvAdmin,
        )
    }

    if (state.showAdminProfileDialog) {
        AdminSessionDialog(
            state = state,
            onDismiss = { viewModel.toggleAdminProfileDialog(false) },
            onLogout = viewModel::seDeconnecter,
        )
    }
}

@Composable
private fun AdminBottomBar(
    selected: AdminTab,
    pendingDoctors: Int,
    flaggedReviews: Int,
    onSelect: (AdminTab) -> Unit,
) {
    val shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 12.dp, shape = shape, ambientColor = ChatColors.primaryNavy.copy(alpha = 0.14f)),
        shape = shape,
        color = Color(0xF5FFFFFF),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            AdminTab.entries.forEach { tab ->
                val isSelected = tab == selected
                val color = if (isSelected) ChatColors.primaryBlue else ChatColors.textSecondary
                val badge = when (tab) {
                    AdminTab.DOCTORS -> pendingDoctors
                    AdminTab.REVIEWS -> flaggedReviews
                    else -> 0
                }
                val icon: ImageVector = when (tab) {
                    AdminTab.DASHBOARD -> Icons.Default.Dashboard
                    AdminTab.DOCTORS -> Icons.Default.MedicalServices
                    AdminTab.USERS -> Icons.Default.People
                    AdminTab.REVIEWS -> Icons.Default.Flag
                    AdminTab.AUDIT -> Icons.Default.History
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(tab) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Box {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = color,
                            modifier = Modifier.size(22.dp),
                        )
                        if (badge > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(15.dp)
                                    .clip(CircleShape)
                                    .background(ChatColors.urgenceCritique),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (badge > 9) "9+" else badge.toString(),
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(ChatColors.primaryBlue),
                        )
                    } else {
                        Spacer(Modifier.size(5.dp))
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = color,
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminSessionDialog(
    state: AdminUiState,
    onDismiss: () -> Unit,
    onLogout: () -> Unit,
) {
    val admin = state.adminAccount
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = ChatColors.primaryNavy)
                Spacer(Modifier.width(8.dp))
                Text("Session Administrateur", fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ChatColors.lightBlueSurface,
                    border = BorderStroke(1.dp, ChatColors.primaryBlue.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = admin?.let { "${it.prenom} ${it.nom}" } ?: "Alexandre Mercier",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = ChatColors.primaryNavy,
                        )
                        Text(
                            text = admin?.email ?: "admin@clinic.fr",
                            fontSize = 12.sp,
                            color = ChatColors.textSecondary,
                        )
                        Text(
                            text = "Rôle : ADMIN · Environnement Démo Local HDS",
                            fontSize = 11.sp,
                            color = ChatColors.primaryBlue,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                HorizontalDivider(color = Color(0xFFE2E8F0))
                Text(
                    text = "Statistiques session : ${state.pendingDoctorsCount} diplôme(s) en attente · ${state.flaggedReviewsCount} avis signalé(s) · ${state.allAuditLogs.size} événements audit.",
                    fontSize = 12.sp,
                    color = ChatColors.textSecondary,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = ChatColors.urgenceCritique),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Se déconnecter")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Fermer")
            }
        },
    )
}
