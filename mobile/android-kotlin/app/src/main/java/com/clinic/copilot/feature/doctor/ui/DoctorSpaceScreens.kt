package com.clinic.copilot.feature.doctor.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.clinic.copilot.R
import com.clinic.copilot.feature.doctor.domain.DoctorAppt
import com.clinic.copilot.feature.doctor.domain.DoctorPatientSummary
import com.clinic.copilot.feature.doctor.domain.DoctorProfile
import com.clinic.copilot.feature.notifications.ui.NotificationBellButton
import com.clinic.copilot.ui.conversations.ConversationListViewModel
import com.clinic.copilot.ui.conversations.EtatListe
import com.clinic.copilot.ui.theme.ChatColors
import com.clinic.copilot.ui.theme.ChatFormatters

/**
 * Espace Médecin aligné sur le Design System Patient :
 * TopAppBar mascotte, barre basse arrondie avec indicateur à point bleu,
 * bannières dégradées navy/turquoise, accès rapide 4 tuiles, cartes blanches élevées.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorSpaceScreen(
    onDeconnexion: () -> Unit,
    onOpenChat: (conversationId: String, nomContact: String, userId: String) -> Unit = { _, _, _ -> },
    viewModel: DoctorSpaceViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showEditDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.estDeconnecte) {
        if (uiState.estDeconnecte) onDeconnexion()
    }
    LaunchedEffect(uiState.feedback) {
        uiState.feedback?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.effacerFeedback()
        }
    }

    val tabSubtitle = when (selectedTab) {
        0 -> "Accueil Praticien"
        1 -> "Agenda & Consultations"
        2 -> "Mes Patients"
        3 -> "Messagerie"
        else -> "Mon Profil Médecin"
    }

    Scaffold(
        containerColor = ChatColors.medicalBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ic_copilot_mascot),
                            contentDescription = "Clinic Copilot",
                            modifier = Modifier.size(32.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop,
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Clinic Copilot", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
                            Text(tabSubtitle, fontSize = 11.sp, color = ChatColors.textSecondary)
                        }
                    }
                },
                actions = { NotificationBellButton() },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChatColors.cardSurface),
            )
        },
        bottomBar = {
            DoctorBottomBar(
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
            )
        },
    ) { innerPadding ->
        if (selectedTab == 3) {
            DoctorMessagesTab(
                modifier = Modifier.padding(innerPadding),
                onOpenChat = { convId, nomContact ->
                    onOpenChat(convId, nomContact, viewModel.currentUserId())
                },
            )
            return@Scaffold
        }

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ChatColors.primaryBlue)
            }
            return@Scaffold
        }

        if (uiState.error != null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(uiState.error!!, color = ChatColors.urgenceCritique, fontSize = 14.sp)
                        Button(
                            onClick = viewModel::chargerTout,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ChatColors.primaryBlue),
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Réessayer") }
                        OutlinedButton(
                            onClick = viewModel::seDeconnecter,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Se déconnecter") }
                    }
                }
            }
            return@Scaffold
        }

        val profile = uiState.profile
        when (selectedTab) {
            0 -> DoctorHomeTab(
                modifier = Modifier.padding(innerPadding),
                profile = profile,
                appointments = uiState.appointments,
                patientCount = uiState.patients.size,
                reviewCount = uiState.reviews.size,
                onGoAgenda = { selectedTab = 1 },
                onGoPatients = { selectedTab = 2 },
                onGoMessages = { selectedTab = 3 },
                onGoProfile = { selectedTab = 4 },
                onCompleteAppt = viewModel::marquerTermine,
            )
            1 -> DoctorAgendaTab(
                modifier = Modifier.padding(innerPadding),
                appointments = uiState.appointments,
                onComplete = viewModel::marquerTermine,
                onCancel = viewModel::annulerRdv,
            )
            2 -> DoctorPatientsTab(
                modifier = Modifier.padding(innerPadding),
                patients = uiState.patients,
                onMessagePatient = { patient ->
                    viewModel.ouvrirChatAvecPatient(patient, onOpenChat)
                },
            )
            else -> DoctorProfileTab(
                modifier = Modifier.padding(innerPadding),
                uiState = uiState,
                onEditClick = { showEditDialog = true },
                onChangeStatus = viewModel::changerStatutPro,
                onDeleteDiploma = viewModel::supprimerDiplome,
                onLogout = viewModel::seDeconnecter,
            )
        }
    }

    if (showEditDialog && uiState.profile != null) {
        EditDoctorProfileDialog(
            profile = uiState.profile!!,
            onDismiss = { showEditDialog = false },
            onSave = { phone, addr, city, bio ->
                showEditDialog = false
                viewModel.mettreAJourProfil(phone, addr, city, bio)
            },
        )
    }
}

/** Barre de navigation basse identique au style [HomeBottomBar] de l'espace Patient. */
@Composable
private fun DoctorBottomBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val forme = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    val elements = listOf(
        "Accueil" to Icons.Default.Home,
        "Agenda" to Icons.Default.CalendarToday,
        "Patients" to Icons.Default.People,
        "Messages" to Icons.Default.ChatBubble,
        "Profil" to Icons.Default.Person,
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 12.dp, shape = forme, ambientColor = ChatColors.primaryNavy.copy(alpha = 0.12f)),
        shape = forme,
        color = Color(0xFAFFFFFF),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            elements.forEachIndexed { index, (label, icon) ->
                val actif = index == selectedIndex
                val couleur = if (actif) ChatColors.primaryBlue else ChatColors.textSecondary
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(index) }
                        .padding(vertical = 4.dp),
                ) {
                    Icon(icon, contentDescription = label, tint = couleur, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(3.dp))
                    if (actif) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(ChatColors.primaryBlue))
                    } else {
                        Spacer(Modifier.size(6.dp))
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        color = couleur,
                        fontWeight = if (actif) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tab 0 : Accueil Praticien (Style HomeScreen Patient)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DoctorHomeTab(
    modifier: Modifier,
    profile: DoctorProfile?,
    appointments: List<DoctorAppt>,
    patientCount: Int,
    reviewCount: Int,
    onGoAgenda: () -> Unit,
    onGoPatients: () -> Unit,
    onGoMessages: () -> Unit,
    onGoProfile: () -> Unit,
    onCompleteAppt: (Long) -> Unit,
) {
    val activeAppts = appointments.filter { it.status == "BOOKED" || it.status == "RESCHEDULED" }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        // ── Salutation identique au Patient ───────────────────────────────────
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                Text(
                    text = "Bonjour, ${profile?.fullName ?: "Docteur"} 👋",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChatColors.primaryNavy,
                )
                Text(
                    text = "Voici l'activité de votre cabinet aujourd'hui",
                    fontSize = 14.sp,
                    color = ChatColors.textSecondary,
                )
            }
        }

        // ── Carte Hero Gradient Navy -> Bleu (Style CarteTriage) ─────────────
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ChatColors.primaryNavy, Color(0xFF1E4DB7)),
                            ),
                        )
                        .padding(16.dp),
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(ChatColors.turquoiseAccent),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (profile?.verificationStatus == "VERIFIED") "PRATICIEN VÉRIFIÉ" else "EN ATTENTE DE VALIDATION",
                                fontSize = 10.sp,
                                color = ChatColors.turquoiseAccent,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Votre Espace Praticien",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            text = "${activeAppts.size} consultation(s) à venir · $patientCount patient(s) suivi(s)",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onGoAgenda,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChatColors.turquoiseAccent,
                                    contentColor = Color.White,
                                ),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Ouvrir l'agenda", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            OutlinedButton(
                                onClick = onGoMessages,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            ) {
                                Text("Messages", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // ── Accès rapide (4 tuiles arrondies style Patient) ───────────────────
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text("Accès rapide", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = ChatColors.primaryNavy)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                    DoctorQuickTile("Agenda", Icons.Default.CalendarToday, ChatColors.primaryBlue, onGoAgenda)
                    DoctorQuickTile("Patients", Icons.Default.People, ChatColors.validationSucces, onGoPatients)
                    DoctorQuickTile("Messages", Icons.Default.ChatBubble, ChatColors.turquoiseAccent, onGoMessages)
                    DoctorQuickTile("Profil", Icons.Default.MedicalServices, ChatColors.primaryNavy, onGoProfile)
                }
            }
        }

        // ── Compteurs KPI ─────────────────────────────────────────────────────
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DoctorKpiCard(Modifier.weight(1f), "${activeAppts.size}", "À venir", ChatColors.primaryBlue)
                DoctorKpiCard(Modifier.weight(1f), "$patientCount", "Patients", ChatColors.validationSucces)
                DoctorKpiCard(Modifier.weight(1f), "$reviewCount", "Avis", Color(0xFFF59E0B))
            }
        }

        // ── Prochain rendez-vous (Style ProchainRdvCard Patient) ──────────────
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Prochains rendez-vous", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = ChatColors.primaryNavy)
                    Text(
                        text = "Voir l'agenda",
                        fontSize = 12.sp,
                        color = ChatColors.primaryBlue,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable(onClick = onGoAgenda),
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (activeAppts.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Aucun rendez-vous à venir pour le moment.",
                            color = ChatColors.textSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                } else {
                    activeAppts.take(4).forEach { appt ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(ChatColors.primaryBlue),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = ChatFormatters.initiale(appt.patientName),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(appt.patientName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = ChatColors.primaryNavy)
                                        Text(appt.reason, fontSize = 12.sp, color = ChatColors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ChatColors.lightBlueSurface)
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                    ) {
                                        Text("CONFIRMÉ", fontSize = 10.sp, color = ChatColors.primaryBlue, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = ChatColors.primaryBlue, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(appt.startTime.take(16).replace('T', ' '), fontSize = 12.sp, color = ChatColors.textSecondary)
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onCompleteAppt(appt.id) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ChatColors.primaryBlue),
                                        contentPadding = PaddingValues(vertical = 8.dp),
                                    ) {
                                        Text("Terminer", fontSize = 13.sp)
                                    }
                                    OutlinedButton(
                                        onClick = onGoAgenda,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(vertical = 8.dp),
                                    ) {
                                        Text("Détails", fontSize = 13.sp, color = ChatColors.primaryNavy)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DoctorQuickTile(label: String, icon: ImageVector, couleur: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(couleur.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = couleur, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, color = ChatColors.textMain, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun DoctorKpiCard(modifier: Modifier, value: String, label: String, accent: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = accent)
            Text(label, fontSize = 11.sp, color = ChatColors.textSecondary)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tab 1 : Agenda Médecin (Style AppointmentsScreen Patient)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DoctorAgendaTab(
    modifier: Modifier,
    appointments: List<DoctorAppt>,
    onComplete: (Long) -> Unit,
    onCancel: (Long) -> Unit,
) {
    var selectedFilter by rememberSaveable { mutableIntStateOf(0) } // 0 = À venir, 1 = Terminés, 2 = Annulés
    val onglets = listOf("À venir", "Terminés", "Annulés")
    val filtered = appointments.filter { appt ->
        when (selectedFilter) {
            0 -> appt.status == "BOOKED" || appt.status == "RESCHEDULED"
            1 -> appt.status == "COMPLETED"
            else -> appt.status == "CANCELLED"
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Bandeau d'onglets pilules identique à AppointmentsScreen
        Surface(color = ChatColors.cardSurface, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                onglets.forEachIndexed { idx, label ->
                    val actif = idx == selectedFilter
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (actif) ChatColors.primaryBlue else ChatColors.medicalBackground)
                            .clickable { selectedFilter = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = if (actif) Color.White else ChatColors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (actif) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (filtered.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = ChatColors.textSecondary, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Aucun rendez-vous dans cette catégorie", color = ChatColors.textSecondary, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { appt ->
                    val (statusLabel, statusBg, statusFg) = when (appt.status) {
                        "COMPLETED" -> Triple("TERMINÉ", Color(0xFFECFDF5), ChatColors.validationSucces)
                        "CANCELLED" -> Triple("ANNULÉ", Color(0xFFFEE2E2), ChatColors.urgenceCritique)
                        else -> Triple("À VENIR", ChatColors.lightBlueSurface, ChatColors.primaryBlue)
                    }
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(ChatColors.primaryBlue.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = ChatFormatters.initiale(appt.patientName),
                                        fontWeight = FontWeight.Bold,
                                        color = ChatColors.primaryBlue,
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(appt.patientName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ChatColors.primaryNavy)
                                    Text(appt.reason, fontSize = 12.sp, color = ChatColors.textSecondary)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(statusBg)
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                ) {
                                    Text(statusLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = statusFg)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = ChatColors.primaryBlue, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(appt.startTime.take(16).replace('T', ' '), fontSize = 12.sp, color = ChatColors.textSecondary)
                            }
                            if (appt.status == "BOOKED" || appt.status == "RESCHEDULED") {
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onComplete(appt.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ChatColors.validationSucces, contentColor = Color.White),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Terminer", fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { onCancel(appt.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, ChatColors.urgenceCritique.copy(alpha = 0.4f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChatColors.urgenceCritique),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Annuler", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tab 2 : Patients suivis (Style Annuaire Patient)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DoctorPatientsTab(
    modifier: Modifier,
    patients: List<DoctorPatientSummary>,
    onMessagePatient: (DoctorPatientSummary) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val list = patients.filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Rechercher un patient…", fontSize = 13.sp, color = ChatColors.textSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChatColors.primaryBlue) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = ChatColors.textMain,
                    unfocusedTextColor = ChatColors.textMain,
                    focusedBorderColor = ChatColors.primaryBlue,
                    unfocusedBorderColor = Color(0xFFE2E8F0),
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (list.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Aucun patient suivi pour le moment.",
                        color = ChatColors.textSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        } else {
            items(list, key = { it.id }) { p ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ChatColors.primaryBlue.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = ChatFormatters.initiale(p.name),
                                fontWeight = FontWeight.Bold,
                                color = ChatColors.primaryBlue,
                                fontSize = 15.sp,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ChatColors.primaryNavy)
                            Text("${p.appointmentCount} consultation(s) · Dernière : ${p.lastVisit}", fontSize = 12.sp, color = ChatColors.textSecondary)
                            p.nextVisit?.let {
                                Text("Prochain : ${it.replace('T', ' ')}", fontSize = 11.sp, color = ChatColors.primaryBlue, fontWeight = FontWeight.Medium)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onMessagePatient(p) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ChatColors.primaryBlue),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Écrire", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tab 3 : Messagerie Médecin (Style ConversationListScreen Patient)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DoctorMessagesTab(
    modifier: Modifier,
    onOpenChat: (conversationId: String, nomContact: String) -> Unit,
    chatViewModel: ConversationListViewModel = hiltViewModel(),
) {
    val state by chatViewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Messagerie patients", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ChatColors.primaryNavy)
                IconButton(onClick = chatViewModel::charger) {
                    Icon(Icons.Default.Refresh, contentDescription = "Rafraîchir", tint = ChatColors.primaryBlue)
                }
            }
        }
        item {
            OutlinedTextField(
                value = state.texteRecherche,
                onValueChange = chatViewModel::mettreAJourRecherche,
                placeholder = { Text("Rechercher une conversation…", fontSize = 13.sp, color = ChatColors.textSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChatColors.primaryBlue) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = ChatColors.textMain,
                    unfocusedTextColor = ChatColors.textMain,
                    focusedBorderColor = ChatColors.primaryBlue,
                    unfocusedBorderColor = Color(0xFFE2E8F0),
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        when (state.etat) {
            EtatListe.CHARGEMENT -> {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ChatColors.primaryBlue)
                    }
                }
            }
            EtatListe.ERREUR -> {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(state.errorMessage ?: "Impossible de charger les conversations.", color = ChatColors.urgenceCritique, fontSize = 13.sp)
                            Button(onClick = chatViewModel::charger, shape = RoundedCornerShape(10.dp)) { Text("Réessayer") }
                        }
                    }
                }
            }
            EtatListe.VIDE, EtatListe.DONNEES -> {
                if (state.conversationsFiltrees.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("Aucune conversation pour l'instant.", color = ChatColors.textSecondary, fontSize = 13.sp)
                        }
                    }
                } else {
                    items(state.conversationsFiltrees, key = { it.id }) { conv ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenChat(conv.id, conv.nomContact) },
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(ChatColors.primaryBlue),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = ChatFormatters.initiale(conv.nomContact),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(conv.nomContact, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ChatColors.primaryNavy)
                                    Text(
                                        text = conv.dernierMessage.ifBlank { "Nouvelle conversation" },
                                        fontSize = 12.sp,
                                        color = ChatColors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (conv.nombreNonLus > 0) {
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(ChatColors.urgenceCritique),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(conv.nombreNonLus.toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tab 4 : Profil Médecin (Style ProfileScreen Patient)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DoctorProfileTab(
    modifier: Modifier,
    uiState: DoctorSpaceUiState,
    onEditClick: () -> Unit,
    onChangeStatus: (String) -> Unit,
    onDeleteDiploma: (String) -> Unit,
    onLogout: () -> Unit,
) {
    val p = uiState.profile
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // ── Carte En-tête Praticien (Style PatientHeaderCard) ─────────────────
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(ChatColors.primaryBlue.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.MedicalServices, contentDescription = null, tint = ChatColors.primaryBlue, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable(onClick = onEditClick),
                            ) {
                                Text(
                                    text = p?.fullName ?: "Docteur",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = ChatColors.primaryNavy,
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Default.Edit, contentDescription = "Modifier", tint = ChatColors.primaryBlue, modifier = Modifier.size(15.dp))
                            }
                            Text(
                                text = p?.specialties?.joinToString().orEmpty().ifBlank { "Médecine" },
                                fontSize = 12.sp,
                                color = ChatColors.textSecondary,
                            )
                            Text(
                                text = "N° Ordre : ${p?.licenseNumber ?: "—"}",
                                fontSize = 11.sp,
                                color = ChatColors.textSecondary,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = ChatColors.validationSucces, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Vérification : ${p?.verificationStatus ?: "—"}",
                                    fontSize = 11.sp,
                                    color = ChatColors.validationSucces,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onEditClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Modifier mes informations", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                    ) {
                        DoctorStatCounter("${uiState.appointments.size}", "Consultations")
                        DoctorStatCounter("${uiState.patients.size}", "Patients")
                        DoctorStatCounter("${uiState.reviews.size}", "Avis reçus")
                    }
                }
            }
        }

        // ── Bannière Statut professionnel (Style AssistantCopilotBanner) ──────
        item {
            val actif = p?.professionalStatus == "ACTIVE"
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = ChatColors.primaryNavy),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ChatColors.turquoiseAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = ChatColors.turquoiseAccent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (actif) "Cabinet ouvert (Actif)" else "En congé / Indisponible",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White,
                        )
                        Text(
                            text = if (actif) "Visible aux patients pour les prises de RDV" else "Masqué des créneaux de réservation",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.7f),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ChatColors.primaryBlue)
                            .clickable { onChangeStatus(if (actif) "ON_LEAVE" else "ACTIVE") }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = if (actif) "Congé" else "Activer",
                            fontSize = 11.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // ── Section Diplômes (Style SectionCard Patient) ──────────────────────
        item {
            DoctorSectionCard(titre = "Diplômes & Justificatifs", badge = "${uiState.diplomas.size} pièce(s)") {
                if (uiState.diplomas.isEmpty()) {
                    Text(
                        text = "Aucun diplôme déposé pour le moment.",
                        fontSize = 12.sp,
                        color = ChatColors.textSecondary,
                        modifier = Modifier.padding(14.dp),
                    )
                } else {
                    uiState.diplomas.forEachIndexed { idx, d ->
                        if (idx > 0) HorizontalDivider(color = Color(0xFFF1F5F9))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.School, contentDescription = null, tint = ChatColors.primaryBlue, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(d.title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = ChatColors.primaryNavy)
                                Text("${d.type} · ${d.status}", fontSize = 11.sp, color = ChatColors.textSecondary)
                            }
                            if (d.status != "VERIFIED") {
                                IconButton(onClick = { onDeleteDiploma(d.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = ChatColors.urgenceCritique)
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── Section Avis des patients (Style SectionCard Patient) ─────────────
        item {
            DoctorSectionCard(titre = "Avis des patients", badge = "${uiState.reviews.size} avis") {
                if (uiState.reviews.isEmpty()) {
                    Text(
                        text = "Aucun avis patient reçu pour le moment.",
                        fontSize = 12.sp,
                        color = ChatColors.textSecondary,
                        modifier = Modifier.padding(14.dp),
                    )
                } else {
                    uiState.reviews.forEachIndexed { idx, r ->
                        if (idx > 0) HorizontalDivider(color = Color(0xFFF1F5F9))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Badge, contentDescription = null, tint = ChatColors.primaryBlue, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(r.authorName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = ChatColors.primaryNavy, modifier = Modifier.weight(1f))
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
                                Text(" ${r.rating}/5", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ChatColors.textMain)
                            }
                            if (r.comment.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(r.comment, fontSize = 12.sp, color = ChatColors.textSecondary)
                            }
                        }
                    }
                }
            }
        }

        // ── Bouton Déconnexion identique au Patient ───────────────────────────
        item {
            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChatColors.urgenceCritique.copy(alpha = 0.1f),
                    contentColor = ChatColors.urgenceCritique,
                ),
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Se déconnecter", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun DoctorStatCounter(nombre: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = ChatColors.primaryNavy)
        Text(label, fontSize = 11.sp, color = ChatColors.textSecondary)
    }
}

@Composable
private fun DoctorSectionCard(
    titre: String,
    badge: String,
    content: @Composable () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(titre, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ChatColors.primaryNavy)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(ChatColors.lightBlueSurface)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(badge, fontSize = 10.sp, color = ChatColors.primaryBlue, fontWeight = FontWeight.Bold)
            }
        }
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun EditDoctorProfileDialog(
    profile: DoctorProfile,
    onDismiss: () -> Unit,
    onSave: (phone: String, addressLine: String, city: String, bio: String) -> Unit,
) {
    var phone by rememberSaveable { mutableStateOf(profile.phone.orEmpty()) }
    var addressLine by rememberSaveable { mutableStateOf(profile.addressLine.orEmpty()) }
    var city by rememberSaveable { mutableStateOf(profile.city.orEmpty()) }
    var bio by rememberSaveable { mutableStateOf(profile.bio.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modifier mon profil médecin", fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Téléphone") }, singleLine = true)
                OutlinedTextField(value = addressLine, onValueChange = { addressLine = it }, label = { Text("Adresse") }, singleLine = true)
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Ville") }, singleLine = true)
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Biographie") }, maxLines = 3)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(phone, addressLine, city, bio) },
                colors = ButtonDefaults.buttonColors(containerColor = ChatColors.primaryBlue),
            ) { Text("Enregistrer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
    )
}
