package com.clinic.copilot.feature.admin.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.clinic.copilot.core.data.AuditKind
import com.clinic.copilot.core.data.LocalAuditEntry
import com.clinic.copilot.core.data.UserAccount
import com.clinic.copilot.feature.admin.domain.AdminAuditFilter
import com.clinic.copilot.feature.admin.domain.AdminReviewFilter
import com.clinic.copilot.feature.admin.domain.AdminReviewItem
import com.clinic.copilot.feature.admin.domain.AdminUserRoleFilter
import com.clinic.copilot.ui.theme.ChatColors

// ═════════════════════════════════════════════════════════════════════════════
// TAB 3 : GESTION DES UTILISATEURS
// ═════════════════════════════════════════════════════════════════════════════

@Composable
fun AdminUsersTab(
    state: AdminUiState,
    viewModel: AdminViewModel,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Utilisateurs", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
                    Text("Gérez les comptes patients, médecins et administrateurs.", fontSize = 12.sp, color = ChatColors.textSecondary)
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MiniStatChip("Total", state.allUsers.size, ChatColors.primaryNavy, Modifier.weight(1f))
                    MiniStatChip("Patients", state.allUsers.count { it.role == "PATIENT" }, ChatColors.primaryBlue, Modifier.weight(1f))
                    MiniStatChip("Médecins", state.allUsers.count { it.role == "DOCTOR" }, ChatColors.turquoiseAccent, Modifier.weight(1f))
                    MiniStatChip("Inactifs", state.inactiveUsersCount, ChatColors.urgenceCritique, Modifier.weight(1f))
                }
            }

            item {
                OutlinedTextField(
                    value = state.userQuery,
                    onValueChange = viewModel::setUserQuery,
                    placeholder = { Text("Rechercher un nom ou un e-mail…", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChatColors.primaryBlue) },
                    trailingIcon = {
                        if (state.userQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setUserQuery("") }) {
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
                    items(AdminUserRoleFilter.entries) { filter ->
                        FilterChip(
                            selected = state.userRoleFilter == filter,
                            onClick = { viewModel.setUserRoleFilter(filter) },
                            label = { Text(filter.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChatColors.primaryNavy,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
            }

            val users = state.filteredUsers
            if (users.isEmpty()) {
                item {
                    EmptyAdminCard("Aucun utilisateur trouvé", "Modifiez le filtre de rôle ou la recherche.")
                }
            } else {
                items(users, key = { it.id }) { user ->
                    AdminUserCard(
                        user = user,
                        isCurrentAdmin = user.id == state.adminAccount?.id,
                        onToggleClick = { viewModel.requestToggleUser(user) },
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = viewModel::openCreateUserDialog,
            containerColor = ChatColors.primaryBlue,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "Créer un compte")
        }
    }
}

@Composable
private fun MiniStatChip(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ChatColors.cardSurface,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(count.toString(), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = color)
            Text(label, fontSize = 10.sp, color = ChatColors.textSecondary)
        }
    }
}

@Composable
private fun AdminUserCard(
    user: UserAccount,
    isCurrentAdmin: Boolean,
    onToggleClick: () -> Unit,
) {
    val (roleLabel, roleColor) = when (user.role) {
        "ADMIN" -> "Admin" to ChatColors.primaryNavy
        "DOCTOR" -> "Médecin" to ChatColors.turquoiseAccent
        else -> "Patient" to ChatColors.primaryBlue
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (user.estActif) ChatColors.cardSurface else Color(0xFFF8FAFC)),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DoctorInitialsAvatar("${user.prenom} ${user.nom}", roleColor)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${user.prenom} ${user.nom}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = ChatColors.primaryNavy,
                    )
                    Text(user.email, fontSize = 12.sp, color = ChatColors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Surface(shape = RoundedCornerShape(999.dp), color = roleColor.copy(alpha = 0.14f)) {
                    Text(
                        text = roleLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = roleColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Inscrit le ${user.dateInscription}", fontSize = 11.sp, color = ChatColors.textSecondary)
                    Text(
                        text = if (user.estActif) "Actif · ${user.derniereConnexion ?: "Jamais connecté"}" else "Compte désactivé",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (user.estActif) ChatColors.validationSucces else ChatColors.urgenceCritique,
                    )
                }

                if (!isCurrentAdmin && user.role != "ADMIN") {
                    OutlinedButton(
                        onClick = onToggleClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (user.estActif) ChatColors.urgenceCritique.copy(alpha = 0.45f) else ChatColors.validationSucces.copy(alpha = 0.5f),
                        ),
                    ) {
                        Text(
                            text = if (user.estActif) "Désactiver" else "Réactiver",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (user.estActif) ChatColors.urgenceCritique else ChatColors.validationSucces,
                        )
                    }
                } else {
                    Text("Session protégée", fontSize = 11.sp, color = ChatColors.textSecondary)
                }
            }
        }
    }
}

@Composable
fun CreateUserDialog(
    errorMessage: String?,
    onDismiss: () -> Unit,
    onCreate: (prenom: String, nom: String, email: String, role: String, motDePasse: String) -> Unit,
) {
    var prenom by remember { mutableStateOf("") }
    var nom by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var motDePasse by remember { mutableStateOf("demo1234") }
    var selectedRole by remember { mutableStateOf("PATIENT") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Créer un compte", fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("PATIENT" to "Patient", "DOCTOR" to "Médecin", "ADMIN" to "Admin").forEach { (code, label) ->
                        FilterChip(
                            selected = selectedRole == code,
                            onClick = { selectedRole = code },
                            label = { Text(label, fontSize = 11.sp) },
                        )
                    }
                }
                OutlinedTextField(value = prenom, onValueChange = { prenom = it }, label = { Text("Prénom") }, singleLine = true)
                OutlinedTextField(value = nom, onValueChange = { nom = it }, label = { Text("Nom") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("E-mail") }, singleLine = true)
                OutlinedTextField(value = motDePasse, onValueChange = { motDePasse = it }, label = { Text("Mot de passe") }, singleLine = true)
                if (!errorMessage.isNullOrBlank()) {
                    Text(errorMessage, color = ChatColors.urgenceCritique, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(prenom, nom, email, selectedRole, motDePasse) },
                colors = ButtonDefaults.buttonColors(containerColor = ChatColors.primaryBlue),
            ) {
                Text("Créer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        },
    )
}

// ═════════════════════════════════════════════════════════════════════════════
// TAB 4 : MODÉRATION DES AVIS PATIENTS
// ═════════════════════════════════════════════════════════════════════════════

@Composable
fun AdminReviewsTab(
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
                Text("Modération des avis", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
                Text("Examinez les signalements et garantissez la qualité de l'annuaire.", fontSize = 12.sp, color = ChatColors.textSecondary)
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiniStatChip("Signalés", state.flaggedReviewsCount, ChatColors.urgenceCritique, Modifier.weight(1f))
                MiniStatChip("Publiés", state.publishedReviewsCount, ChatColors.validationSucces, Modifier.weight(1f))
                MiniStatChip("Masqués", state.hiddenReviewsCount, ChatColors.consultationUrgente, Modifier.weight(1f))
            }
        }

        item {
            OutlinedTextField(
                value = state.reviewQuery,
                onValueChange = viewModel::setReviewQuery,
                placeholder = { Text("Rechercher un patient, médecin, mot-clé…", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChatColors.primaryBlue) },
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
                items(AdminReviewFilter.entries) { filter ->
                    val count = when (filter) {
                        AdminReviewFilter.SIGNALES -> state.flaggedReviewsCount
                        AdminReviewFilter.PUBLIES -> state.publishedReviewsCount
                        AdminReviewFilter.MASQUES -> state.hiddenReviewsCount
                        AdminReviewFilter.TOUS -> state.allReviews.size
                    }
                    FilterChip(
                        selected = state.reviewFilter == filter,
                        onClick = { viewModel.setReviewFilter(filter) },
                        label = { Text("${filter.label} ($count)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChatColors.primaryNavy,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
        }

        val reviews = state.filteredReviews
        if (reviews.isEmpty()) {
            item {
                EmptyAdminCard("Aucun avis dans cette vue", "Tout est en ordre pour ce filtre.")
            }
        } else {
            items(reviews, key = { "${it.doctorId}-${it.review.id}" }) { item ->
                AdminReviewCard(
                    item = item,
                    onHide = { viewModel.openHideReviewDialog(item) },
                    onRestore = { viewModel.retablirAvis(item) },
                    onIgnoreFlag = { viewModel.ignorerSignalement(item) },
                )
            }
        }
    }
}

@Composable
private fun AdminReviewCard(
    item: AdminReviewItem,
    onHide: () -> Unit,
    onRestore: () -> Unit,
    onIgnoreFlag: () -> Unit,
) {
    val r = item.review
    val borderColor = when {
        r.estMasque -> ChatColors.consultationUrgente.copy(alpha = 0.6f)
        r.estSignale -> ChatColors.urgenceCritique.copy(alpha = 0.6f)
        else -> Color(0xFFE2E8F0)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${r.auteur} → ${item.doctorName}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ChatColors.primaryNavy)
                    Text("${item.doctorSpecialite} · ${r.date}", fontSize = 11.sp, color = ChatColors.textSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(5) { idx ->
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (idx < r.note) Color(0xFFF59E0B) else Color(0xFFE2E8F0),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }

            Text(r.commentaire, fontSize = 13.sp, color = ChatColors.textMain)

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (r.estSignale && !r.estMasque) {
                    Surface(shape = RoundedCornerShape(999.dp), color = ChatColors.urgenceCritique.copy(alpha = 0.14f)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Flag, contentDescription = null, tint = ChatColors.urgenceCritique, modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Signalé", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ChatColors.urgenceCritique)
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (r.estMasque) ChatColors.consultationUrgente.copy(alpha = 0.14f) else ChatColors.validationSucces.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = if (r.estMasque) "Masqué" else "Publié",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (r.estMasque) ChatColors.consultationUrgente else ChatColors.validationSucces,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                if (!r.motifModeration.isNullOrBlank()) {
                    Text("Motif : ${r.motifModeration}", fontSize = 11.sp, color = ChatColors.textSecondary)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (r.estMasque) {
                    OutlinedButton(
                        onClick = onRestore,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Rétablir l'avis", fontSize = 12.sp)
                    }
                } else {
                    if (r.estSignale) {
                        OutlinedButton(
                            onClick = onIgnoreFlag,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Ignorer signalement", fontSize = 11.sp)
                        }
                    }
                    Button(
                        onClick = onHide,
                        colors = ButtonDefaults.buttonColors(containerColor = ChatColors.urgenceCritique),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.VisibilityOff, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Masquer", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ModerationHideReviewDialog(
    item: AdminReviewItem,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val reasons = listOf("Propos injurieux", "Publicité non sollicitée", "Hors sujet", "Données personnelles")
    var selectedReason by remember { mutableStateOf(reasons.first()) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Masquer cet avis ?", fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("L'avis de ${item.review.auteur} sur ${item.doctorName} ne sera plus visible par les patients.", fontSize = 12.sp, color = ChatColors.textSecondary)
                Text("Motif de modération", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = ChatColors.primaryNavy)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(reasons) { r ->
                        FilterChip(
                            selected = selectedReason == r,
                            onClick = { selectedReason = r },
                            label = { Text(r, fontSize = 11.sp) },
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Précision (facultatif)") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalReason = if (note.isBlank()) selectedReason else "$selectedReason · ${note.trim()}"
                    onConfirm(finalReason)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChatColors.urgenceCritique),
            ) {
                Text("Masquer l'avis")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        },
    )
}

// ═════════════════════════════════════════════════════════════════════════════
// TAB 5 : JOURNAL D'AUDIT & EXPORT CSV
// ═════════════════════════════════════════════════════════════════════════════

@Composable
fun AdminAuditTab(
    state: AdminUiState,
    viewModel: AdminViewModel,
) {
    val logs = state.filteredAuditLogs
    val grouped = remember(logs) { logs.groupBy { it.dateGroupe } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Journal d'audit", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
                    Text("Traçabilité complète des actions administratives.", fontSize = 12.sp, color = ChatColors.textSecondary)
                }
                OutlinedButton(
                    onClick = { viewModel.toggleCsvExportDialog(true) },
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("CSV", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.auditQuery,
                onValueChange = viewModel::setAuditQuery,
                placeholder = { Text("Rechercher une action, cible, acteur…", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChatColors.primaryBlue) },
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
                items(AdminAuditFilter.entries) { filter ->
                    FilterChip(
                        selected = state.auditFilter == filter,
                        onClick = { viewModel.setAuditFilter(filter) },
                        label = { Text(filter.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChatColors.primaryNavy,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
        }

        if (logs.isEmpty()) {
            item {
                EmptyAdminCard("Aucun événement", "Aucune entrée d'audit ne correspond à ce filtre.")
            }
        } else {
            grouped.forEach { (dateLabel, entries) ->
                item(key = "header-$dateLabel") {
                    Text(
                        text = dateLabel.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChatColors.textSecondary,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                items(entries, key = { it.id }) { entry ->
                    AuditEntryCard(entry)
                }
            }
        }
    }
}

@Composable
private fun AuditEntryCard(entry: LocalAuditEntry) {
    val kindColor = when (entry.kind) {
        AuditKind.AUTH -> ChatColors.primaryBlue
        AuditKind.MEDECIN -> ChatColors.turquoiseAccent
        AuditKind.AVIS -> ChatColors.consultationUrgente
        AuditKind.UTILISATEUR -> Color(0xFF7C3AED)
        AuditKind.RDV -> ChatColors.validationSucces
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(kindColor),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(entry.action, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ChatColors.primaryNavy, modifier = Modifier.weight(1f))
                    Text(entry.heure, fontSize = 11.sp, color = ChatColors.textSecondary)
                }
                Text(entry.cible, fontSize = 12.sp, color = ChatColors.textMain)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    Surface(shape = RoundedCornerShape(999.dp), color = kindColor.copy(alpha = 0.14f)) {
                        Text(
                            text = entry.kind.libelle,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = kindColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    Text("par ${entry.acteur}", fontSize = 11.sp, color = ChatColors.textSecondary)
                }
            }
        }
    }
}

@Composable
fun CsvExportDialog(
    csvContent: String,
    entriesCount: Int,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Export CSV du journal ($entriesCount lignes)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ChatColors.primaryNavy)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ChatColors.medicalBackground,
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                ) {
                    Text(
                        text = csvContent,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = ChatColors.textMain,
                        modifier = Modifier
                            .padding(10.dp)
                            .verticalScroll(rememberScrollState()),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Fermer")
                    }
                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("journal_audit.csv", csvContent))
                            Toast.makeText(context, "CSV copié dans le presse-papiers", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChatColors.primaryBlue),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copier CSV", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyAdminCard(title: String, subtitle: String) {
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
            Icon(Icons.Default.History, contentDescription = null, tint = ChatColors.textSecondary, modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
            Text(subtitle, fontSize = 12.sp, color = ChatColors.textSecondary)
        }
    }
}
