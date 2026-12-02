package com.clinic.copilot.feature.admin.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.clinic.copilot.core.data.LocalRendezVous
import com.clinic.copilot.core.data.StatutRdv
import com.clinic.copilot.feature.admin.domain.AdminDoctorFilter
import com.clinic.copilot.feature.admin.domain.AdminReviewFilter
import com.clinic.copilot.feature.admin.domain.AdminTab
import com.clinic.copilot.feature.doctors.domain.Doctor
import com.clinic.copilot.feature.doctors.domain.StatutVerification
import com.clinic.copilot.ui.theme.ChatColors

// ═════════════════════════════════════════════════════════════════════════════
// TAB 1 : TABLEAU DE BORD ADMIN
// ═════════════════════════════════════════════════════════════════════════════

@Composable
fun AdminDashboardTab(
    state: AdminUiState,
    viewModel: AdminViewModel,
) {
    val pendingDocs = remember(state.allDoctors) {
        state.allDoctors.filter { it.statutVerification == StatutVerification.EN_ATTENTE }
    }
    val totalDocs = state.allDoctors.size.coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // ── Hero Banner Navy/Turquoise ──────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(ChatColors.primaryNavy, Color(0xFF174999)),
                        ),
                    )
                    .padding(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = ChatColors.turquoiseAccent.copy(alpha = 0.22f),
                    ) {
                        Text(
                            text = "SUPERVISION CLINIQUE",
                            color = ChatColors.turquoiseAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = "Bonjour, ${state.adminAccount?.prenom ?: "Administrateur"}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    val summaryText = buildString {
                        append(
                            if (state.pendingDoctorsCount > 0) {
                                "${state.pendingDoctorsCount} diplôme(s) en attente de validation"
                            } else {
                                "Tous les diplômes médecins sont traités"
                            },
                        )
                        if (state.flaggedReviewsCount > 0) {
                            append(" · ${state.flaggedReviewsCount} avis signalé(s)")
                        }
                    }
                    Text(
                        text = summaryText,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.82f),
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.selectDoctorsTabWithFilter(AdminDoctorFilter.EN_ATTENTE) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChatColors.turquoiseAccent,
                                contentColor = ChatColors.primaryNavy,
                            ),
                        ) {
                            Text("Vérifier les médecins", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // ── Grille KPI 2x2 interactive ──────────────────────────────────────
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AdminKpiCard(
                        modifier = Modifier.weight(1f),
                        title = "En attente",
                        value = state.pendingDoctorsCount.toString(),
                        subtitle = "diplômes à vérifier",
                        icon = Icons.Default.Schedule,
                        accent = ChatColors.consultationUrgente,
                        onClick = { viewModel.selectDoctorsTabWithFilter(AdminDoctorFilter.EN_ATTENTE) },
                    )
                    AdminKpiCard(
                        modifier = Modifier.weight(1f),
                        title = "Médecins actifs",
                        value = state.verifiedDoctorsCount.toString(),
                        subtitle = "visibles annuaire",
                        icon = Icons.Default.VerifiedUser,
                        accent = ChatColors.validationSucces,
                        onClick = { viewModel.selectDoctorsTabWithFilter(AdminDoctorFilter.VERIFIE) },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AdminKpiCard(
                        modifier = Modifier.weight(1f),
                        title = "Avis signalés",
                        value = state.flaggedReviewsCount.toString(),
                        subtitle = "${state.hiddenReviewsCount} masqué(s)",
                        icon = Icons.Default.Flag,
                        accent = ChatColors.urgenceCritique,
                        onClick = { viewModel.selectReviewsTabWithFilter(AdminReviewFilter.SIGNALES) },
                    )
                    AdminKpiCard(
                        modifier = Modifier.weight(1f),
                        title = "Utilisateurs",
                        value = state.allUsers.size.toString(),
                        subtitle = "${state.activeUsersCount} actif(s)",
                        icon = Icons.Default.People,
                        accent = ChatColors.primaryBlue,
                        onClick = { viewModel.selectTab(AdminTab.USERS) },
                    )
                }
            }
        }

        // ── Répartition des profils médecins ────────────────────────────────
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Répartition des médecins", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ChatColors.primaryNavy)
                        Text("${state.allDoctors.size} dossiers", fontSize = 12.sp, color = ChatColors.textSecondary)
                    }

                    // Barre segmentée
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFFE2E8F0)),
                    ) {
                        if (state.verifiedDoctorsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(state.verifiedDoctorsCount.toFloat() / totalDocs)
                                    .fillMaxSize()
                                    .background(ChatColors.validationSucces),
                            )
                        }
                        if (state.pendingDoctorsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(state.pendingDoctorsCount.toFloat() / totalDocs)
                                    .fillMaxSize()
                                    .background(ChatColors.consultationUrgente),
                            )
                        }
                        if (state.rejectedDoctorsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(state.rejectedDoctorsCount.toFloat() / totalDocs)
                                    .fillMaxSize()
                                    .background(ChatColors.urgenceCritique),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        LegendPill("Vérifiés", state.verifiedDoctorsCount, ChatColors.validationSucces)
                        LegendPill("En attente", state.pendingDoctorsCount, ChatColors.consultationUrgente)
                        LegendPill("Refusés", state.rejectedDoctorsCount, ChatColors.urgenceCritique)
                    }
                }
            }
        }

        // ── File prioritaire de vérification ────────────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("À vérifier en priorité", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ChatColors.primaryNavy)
                TextButton(onClick = { viewModel.selectDoctorsTabWithFilter(AdminDoctorFilter.EN_ATTENTE) }) {
                    Text("Voir tout", fontWeight = FontWeight.SemiBold, color = ChatColors.primaryBlue)
                }
            }
        }

        if (pendingDocs.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                    border = BorderStroke(1.dp, ChatColors.validationSucces.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ChatColors.validationSucces)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Aucune vérification en attente", fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy, fontSize = 14.sp)
                            Text("Tous les diplômes soumis ont été examinés.", fontSize = 12.sp, color = ChatColors.textSecondary)
                        }
                    }
                }
            }
        } else {
            items(pendingDocs.take(3), key = { it.id }) { doc ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.openDoctorVerification(doc) },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DoctorInitialsAvatar(doc.nomComplet, ChatColors.consultationUrgente)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doc.nomComplet, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ChatColors.primaryNavy)
                            Text("${doc.specialite} · ${doc.numeroOrdre}", fontSize = 12.sp, color = ChatColors.textSecondary)
                            Text(doc.dateSoumission, fontSize = 11.sp, color = ChatColors.consultationUrgente, fontWeight = FontWeight.Medium)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ChatColors.lightBlueSurface,
                        ) {
                            Text(
                                text = "Examiner",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChatColors.primaryBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }

        // ── Aperçu Supervision RDV + Journal d'audit ────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { viewModel.toggleAppointmentsDialog(true) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ChatColors.primaryBlue.copy(alpha = 0.4f)),
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = ChatColors.primaryBlue)
                    Spacer(Modifier.width(6.dp))
                    Text("RDV (${state.activeAppointmentsCount})", fontSize = 12.sp, color = ChatColors.primaryBlue, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { viewModel.selectTab(AdminTab.AUDIT) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ChatColors.primaryNavy.copy(alpha = 0.3f)),
                ) {
                    Text("Audit (${state.allAuditLogs.size})", fontSize = 12.sp, color = ChatColors.primaryNavy, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            Text(
                text = "Un médecin n'apparaît dans l'annuaire patient qu'une fois son diplôme vérifié et son compte actif.",
                fontSize = 11.sp,
                color = ChatColors.textSecondary,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ChatColors.textSecondary)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                }
            }
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = ChatColors.primaryNavy)
            Text(subtitle, fontSize = 11.sp, color = ChatColors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun LegendPill(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text("$label ($count)", fontSize = 11.sp, color = ChatColors.textMain, fontWeight = FontWeight.Medium)
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// TAB 2 : VÉRIFICATION DES MÉDECINS & DIPLÔMES
// ═════════════════════════════════════════════════════════════════════════════

@Composable
fun AdminDoctorsTab(
    state: AdminUiState,
    viewModel: AdminViewModel,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Vérification des médecins", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
                Text("Contrôlez les diplômes et gérez la visibilité dans l'annuaire.", fontSize = 12.sp, color = ChatColors.textSecondary)
            }
        }

        item {
            OutlinedTextField(
                value = state.doctorQuery,
                onValueChange = viewModel::setDoctorQuery,
                placeholder = { Text("Rechercher par nom, spécialité, N° RPPS…", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChatColors.primaryBlue) },
                trailingIcon = {
                    if (state.doctorQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setDoctorQuery("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Effacer")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = ChatColors.primaryBlue,
                    unfocusedBorderColor = Color(0xFFE2E8F0),
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AdminDoctorFilter.entries) { filter ->
                    val count = when (filter) {
                        AdminDoctorFilter.EN_ATTENTE -> state.pendingDoctorsCount
                        AdminDoctorFilter.VERIFIE -> state.verifiedDoctorsCount
                        AdminDoctorFilter.REFUSE -> state.rejectedDoctorsCount
                        AdminDoctorFilter.TOUS -> state.allDoctors.size
                    }
                    val selected = state.doctorFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setDoctorFilter(filter) },
                        label = { Text("${filter.label} ($count)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChatColors.primaryNavy,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
        }

        val list = state.filteredDoctors
        if (list.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = ChatColors.textSecondary, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Aucun médecin dans cette liste", fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
                        Text("Changez de filtre ou modifiez votre recherche.", fontSize = 12.sp, color = ChatColors.textSecondary)
                    }
                }
            }
        } else {
            items(list, key = { it.id }) { doc ->
                AdminDoctorCard(
                    doctor = doc,
                    onClick = { viewModel.openDoctorVerification(doc) },
                )
            }
        }
    }
}

@Composable
private fun AdminDoctorCard(
    doctor: Doctor,
    onClick: () -> Unit,
) {
    val (badgeLabel, badgeColor) = when (doctor.statutVerification) {
        StatutVerification.EN_ATTENTE -> "En attente" to ChatColors.consultationUrgente
        StatutVerification.VERIFIE -> if (doctor.estActif) "Vérifié · Actif" to ChatColors.validationSucces else "Suspendu" to ChatColors.urgenceCritique
        StatutVerification.REFUSE -> "Refusé" to ChatColors.urgenceCritique
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DoctorInitialsAvatar(doctor.nomComplet, badgeColor)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(doctor.nomComplet, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ChatColors.primaryNavy)
                    Text("${doctor.specialite} · ${doctor.secteur}", fontSize = 12.sp, color = ChatColors.primaryBlue, fontWeight = FontWeight.Medium)
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeColor.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = badgeLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("${doctor.numeroOrdre} · ${doctor.adresse}", fontSize = 11.sp, color = ChatColors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text(doctor.dateSoumission, fontSize = 11.sp, color = ChatColors.textSecondary)
            }

            if (!doctor.motifRefus.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ChatColors.urgenceCritique.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Motif : ${doctor.motifRefus}",
                        fontSize = 11.sp,
                        color = ChatColors.urgenceCritique,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun DoctorVerificationDialog(
    doctor: Doctor,
    onDismiss: () -> Unit,
    onPreviewDiploma: () -> Unit,
    onValider: () -> Unit,
    onRefuser: (String) -> Unit,
    onBasculerActif: () -> Unit,
) {
    var rejectReason by remember(doctor.id) { mutableStateOf("") }
    var showRejectInput by remember(doctor.id) { mutableStateOf(false) }
    val presetReasons = listOf("Document illisible", "N° RPPS invalide", "Diplôme non reconnu", "Pièce incomplète")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        DoctorInitialsAvatar(doctor.nomComplet, ChatColors.primaryBlue)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(doctor.nomComplet, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ChatColors.primaryNavy)
                            Text(doctor.specialite, fontSize = 12.sp, color = ChatColors.primaryBlue, fontWeight = FontWeight.Medium)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                HorizontalDivider(color = Color(0xFFE2E8F0))

                // Infos professionnelles
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoRow(Icons.Default.Badge, "N° d'ordre : ${doctor.numeroOrdre}")
                    InfoRow(Icons.Default.Phone, "Téléphone : ${doctor.telephone}")
                    InfoRow(Icons.Default.LocationOn, doctor.adresse)
                }

                // Carte diplôme déposé
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ChatColors.medicalBackground,
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = ChatColors.primaryBlue)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doctor.diplomes, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = ChatColors.primaryNavy)
                                Text(doctor.diplomeFichier, fontSize = 11.sp, color = ChatColors.textSecondary)
                            }
                        }
                        OutlinedButton(
                            onClick = onPreviewDiploma,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Consulter la pièce justificative", fontSize = 12.sp)
                        }
                    }
                }

                if (!doctor.motifRefus.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ChatColors.urgenceCritique.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Motif du refus précédent : ${doctor.motifRefus}",
                            color = ChatColors.urgenceCritique,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                // Actions selon le statut
                if (doctor.statutVerification == StatutVerification.EN_ATTENTE || showRejectInput) {
                    if (showRejectInput) {
                        Text("Motif du refus (obligatoire)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = ChatColors.primaryNavy)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(presetReasons) { r ->
                                FilterChip(
                                    selected = rejectReason == r,
                                    onClick = { rejectReason = r },
                                    label = { Text(r, fontSize = 11.sp) },
                                )
                            }
                        }
                        OutlinedTextField(
                            value = rejectReason,
                            onValueChange = { rejectReason = it },
                            label = { Text("Préciser le motif") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                if (!showRejectInput) {
                                    showRejectInput = true
                                } else {
                                    onRefuser(rejectReason)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ChatColors.urgenceCritique),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(if (showRejectInput) "Confirmer refus" else "Refuser", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onValider,
                            colors = ButtonDefaults.buttonColors(containerColor = ChatColors.validationSucces),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Valider diplôme", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // Médecin déjà vérifié ou refusé : option de ré-examen ou suspension
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (doctor.statutVerification == StatutVerification.REFUSE) {
                            Button(
                                onClick = onValider,
                                colors = ButtonDefaults.buttonColors(containerColor = ChatColors.validationSucces),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Valider finalement", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = onBasculerActif,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (doctor.estActif) ChatColors.consultationUrgente else ChatColors.validationSucces,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = if (doctor.estActif) "Suspendre le compte" else "Réactiver le compte",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiplomaPreviewDialog(
    doctor: Doctor,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Description, contentDescription = null, tint = ChatColors.primaryBlue)
                Spacer(Modifier.width(8.dp))
                Text("Pièce justificative", fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
            }
        },
        text = {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ChatColors.medicalBackground,
                border = BorderStroke(1.dp, ChatColors.primaryBlue.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("RÉPUBLIQUE FRANÇAISE · ORDRE DES MÉDECINS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ChatColors.primaryBlue)
                    Text(doctor.diplomes, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ChatColors.primaryNavy)
                    HorizontalDivider(color = Color(0xFFE2E8F0))
                    Text("Titulaire : ${doctor.nomComplet}", fontSize = 12.sp, color = ChatColors.textMain)
                    Text("Spécialité : ${doctor.specialite}", fontSize = 12.sp, color = ChatColors.textMain)
                    Text("Identifiant RPPS : ${doctor.numeroOrdre}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ChatColors.primaryNavy)
                    Text("Fichier : ${doctor.diplomeFichier}", fontSize = 11.sp, color = ChatColors.textSecondary)
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Fermer l'aperçu")
            }
        },
    )
}

@Composable
fun AdminAppointmentsDialog(
    appointments: List<LocalRendezVous>,
    onDismiss: () -> Unit,
    onClore: (String) -> Unit,
    onAnnuler: (String) -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Supervision des RDV (${appointments.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ChatColors.primaryNavy)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }
                appointments.forEach { rdv ->
                    val statusColor = when (rdv.statut) {
                        StatutRdv.A_VENIR -> ChatColors.primaryBlue
                        StatutRdv.PASSE -> ChatColors.validationSucces
                        StatutRdv.ANNULE -> ChatColors.urgenceCritique
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ChatColors.medicalBackground,
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("${rdv.nomPatient} → ${rdv.nomMedecin}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ChatColors.primaryNavy, modifier = Modifier.weight(1f))
                                Surface(shape = RoundedCornerShape(6.dp), color = statusColor.copy(alpha = 0.14f)) {
                                    Text(rdv.statut.libelle, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = statusColor, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                            Text("${rdv.dateTexte} · ${rdv.specialite}", fontSize = 11.sp, color = ChatColors.textSecondary)
                            Text("Motif : ${rdv.motif}", fontSize = 11.sp, color = ChatColors.textMain)
                            if (rdv.statut == StatutRdv.A_VENIR) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                                    TextButton(onClick = { onClore(rdv.id) }) {
                                        Text("Clôturer", fontSize = 11.sp, color = ChatColors.validationSucces, fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(onClick = { onAnnuler(rdv.id) }) {
                                        Text("Annuler", fontSize = 11.sp, color = ChatColors.urgenceCritique, fontWeight = FontWeight.Bold)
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
internal fun DoctorInitialsAvatar(fullName: String, bgColor: Color) {
    val initials = remember(fullName) {
        fullName.replace("Dr.", "", ignoreCase = true)
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
            .ifBlank { "DR" }
    }
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(bgColor.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(initials, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = bgColor)
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = ChatColors.primaryBlue, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 12.sp, color = ChatColors.textMain)
    }
}
