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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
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

    val navItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = ChatColors.primaryBlue,
        selectedTextColor = ChatColors.primaryBlue,
        indicatorColor = ChatColors.lightBlueSurface,
        unselectedIconColor = ChatColors.textSecondary,
        unselectedTextColor = ChatColors.textSecondary,
    )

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
                            Text("Espace Médecin", fontSize = 11.sp, color = ChatColors.textSecondary)
                        }
                    }
                },
                actions = { NotificationBellButton() },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChatColors.cardSurface),
            )
        },
        bottomBar = {
            NavigationBar(containerColor = ChatColors.cardSurface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Accueil") },
                    label = { Text("Accueil", fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    colors = navItemColors,
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Agenda") },
                    label = { Text("Agenda", fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    colors = navItemColors,
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.People, contentDescription = "Patients") },
                    label = { Text("Patients", fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    colors = navItemColors,
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.ChatBubble, contentDescription = "Messages") },
                    label = { Text("Messages", fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    colors = navItemColors,
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profil") },
                    label = { Text("Profil", fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    colors = navItemColors,
                )
            }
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
                Text(uiState.error!!, color = ChatColors.urgenceCritique, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                Button(onClick = viewModel::chargerTout) { Text("Réessayer") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = viewModel::seDeconnecter) { Text("Se déconnecter") }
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
                onGoMessages = { selectedTab = 3 },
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

@Composable
private fun DoctorHomeTab(
    modifier: Modifier,
    profile: DoctorProfile?,
    appointments: List<DoctorAppt>,
    patientCount: Int,
    reviewCount: Int,
    onGoAgenda: () -> Unit,
    onGoMessages: () -> Unit,
) {
    val activeAppts = appointments.filter { it.status == "BOOKED" || it.status == "RESCHEDULED" }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ChatColors.primaryNavy),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Bonjour, ${profile?.fullName ?: "Docteur"}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${activeAppts.size} rendez-vous à venir · Statut : ${profile?.verificationStatus ?: "—"}",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onGoAgenda,
                            colors = ButtonDefaults.buttonColors(containerColor = ChatColors.turquoiseAccent, contentColor = Color.White),
                        ) { Text("Ouvrir l'agenda") }
                        OutlinedButton(
                            onClick = onGoMessages,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        ) { Text("Messagerie") }
                    }
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(Modifier.weight(1f), "${activeAppts.size}", "À venir")
                KpiCard(Modifier.weight(1f), "$patientCount", "Patients")
                KpiCard(Modifier.weight(1f), "$reviewCount", "Avis")
            }
        }
        item {
            Text("Prochains rendez-vous", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ChatColors.primaryNavy)
        }
        if (activeAppts.isEmpty()) {
            item { Text("Aucun rendez-vous à venir.", color = ChatColors.textSecondary, fontSize = 13.sp) }
        } else {
            items(activeAppts.take(5), key = { it.id }) { a ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(a.patientName, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
                        Text("${a.startTime.take(16).replace('T', ' ')} · ${a.reason}", fontSize = 12.sp, color = ChatColors.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(modifier: Modifier, value: String, label: String) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = ChatColors.primaryBlue)
            Text(label, fontSize = 11.sp, color = ChatColors.textSecondary)
        }
    }
}

@Composable
private fun DoctorAgendaTab(
    modifier: Modifier,
    appointments: List<DoctorAppt>,
    onComplete: (Long) -> Unit,
    onCancel: (Long) -> Unit,
) {
    var showCancelled by remember { mutableStateOf(false) }
    val filtered = appointments.filter { showCancelled || it.status != "CANCELLED" }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Agenda (${filtered.size})", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = ChatColors.primaryNavy, modifier = Modifier.weight(1f))
                Checkbox(checked = showCancelled, onCheckedChange = { showCancelled = it })
                Text("Annulés", fontSize = 12.sp, color = ChatColors.textMain)
            }
        }
        items(filtered, key = { it.id }) { a ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(a.patientName, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy, modifier = Modifier.weight(1f))
                        Text(a.status, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = ChatColors.primaryBlue)
                    }
                    Text("${a.startTime.take(16).replace('T', ' ')} · ${a.reason}", fontSize = 12.sp, color = ChatColors.textSecondary)
                    if (a.status == "BOOKED" || a.status == "RESCHEDULED") {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onComplete(a.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = ChatColors.validationSucces, contentColor = Color.White),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Terminer", fontSize = 12.sp)
                            }
                            OutlinedButton(onClick = { onCancel(a.id) }, modifier = Modifier.weight(1f)) {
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
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Rechercher un patient") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (list.isEmpty()) {
            item { Text("Aucun patient suivi pour le moment.", color = ChatColors.textSecondary) }
        } else {
            items(list, key = { it.id }) { p ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
                            Text("${p.appointmentCount} RDV · Dernière visite : ${p.lastVisit}", fontSize = 12.sp, color = ChatColors.textSecondary)
                            p.nextVisit?.let { Text("Prochain : ${it.replace('T', ' ')}", fontSize = 12.sp, color = ChatColors.primaryBlue) }
                        }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { onMessagePatient(p) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Écrire", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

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
                placeholder = { Text("Rechercher une conversation…", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChatColors.primaryBlue) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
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
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(state.errorMessage ?: "Impossible de charger les conversations.", color = ChatColors.urgenceCritique, fontSize = 13.sp)
                        Button(onClick = chatViewModel::charger) { Text("Réessayer") }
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
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenChat(conv.id, conv.nomContact) },
                            shape = RoundedCornerShape(14.dp),
                            color = ChatColors.cardSurface,
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(ChatColors.primaryBlue.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = ChatFormatters.initiale(conv.nomContact),
                                        color = ChatColors.primaryBlue,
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
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(p?.fullName ?: "Docteur", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ChatColors.primaryNavy)
                    Text("N° Ordre : ${p?.licenseNumber ?: "—"} · ${p?.specialties?.joinToString() ?: ""}", fontSize = 12.sp, color = ChatColors.textSecondary)
                    Text("Vérification : ${p?.verificationStatus ?: "—"} · Statut : ${p?.professionalStatus ?: "—"}", fontSize = 12.sp, color = ChatColors.primaryBlue)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onEditClick, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Modifier", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { onChangeStatus(if (p?.professionalStatus == "ACTIVE") "ON_LEAVE" else "ACTIVE") },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(if (p?.professionalStatus == "ACTIVE") "Passer en congé" else "Passer actif", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        item {
            Text("Avis reçus (${uiState.reviews.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ChatColors.primaryNavy)
        }
        if (uiState.reviews.isEmpty()) {
            item { Text("Aucun avis reçu.", fontSize = 12.sp, color = ChatColors.textSecondary) }
        } else {
            items(uiState.reviews, key = { it.id }) { r ->
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(r.authorName, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy, modifier = Modifier.weight(1f))
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
                            Text(" ${r.rating}/5", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ChatColors.textMain)
                        }
                        if (r.comment.isNotBlank()) Text(r.comment, fontSize = 12.sp, color = ChatColors.textSecondary)
                    }
                }
            }
        }
        item {
            Text("Diplômes (${uiState.diplomas.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ChatColors.primaryNavy)
        }
        if (uiState.diplomas.isEmpty()) {
            item { Text("Aucun diplôme déposé.", fontSize = 12.sp, color = ChatColors.textSecondary) }
        } else {
            items(uiState.diplomas, key = { it.id }) { d ->
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.School, contentDescription = null, tint = ChatColors.primaryBlue)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(d.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = ChatColors.primaryNavy)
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
        item {
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ChatColors.urgenceCritique.copy(alpha = 0.12f), contentColor = ChatColors.urgenceCritique),
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Se déconnecter", fontWeight = FontWeight.SemiBold)
            }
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
        confirmButton = { Button(onClick = { onSave(phone, addressLine, city, bio) }) { Text("Enregistrer") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
    )
}
