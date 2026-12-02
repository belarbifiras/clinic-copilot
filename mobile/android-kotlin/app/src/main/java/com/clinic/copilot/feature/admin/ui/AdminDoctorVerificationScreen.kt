package com.clinic.copilot.feature.admin.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.clinic.copilot.feature.admin.domain.AdminDoctorDetail
import com.clinic.copilot.feature.admin.domain.AdminDoctorSummary
import com.clinic.copilot.ui.theme.ChatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDoctorVerificationScreen(
    onDeconnexion: () -> Unit,
    viewModel: AdminDoctorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHost = remember { SnackbarHostState() }
    var diplomaToReject by remember { mutableStateOf<Pair<String, String>?>(null) }
    var rejectionReason by remember { mutableStateOf("") }

    LaunchedEffect(state.feedback, state.error) {
        val message = state.feedback ?: state.error
        if (!message.isNullOrBlank()) {
            snackbarHost.showSnackbar(message)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(state.estDeconnecte) {
        if (state.estDeconnecte) onDeconnexion()
    }

    LaunchedEffect(state.downloadedDiploma) {
        val download = state.downloadedDiploma ?: return@LaunchedEffect
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            download.file,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, download.mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Ouvrir le justificatif"))
        } catch (_: ActivityNotFoundException) {
            snackbarHost.showSnackbar("Aucune application ne peut ouvrir ce document.")
        } finally {
            viewModel.clearDownloadedDiploma()
        }
    }

    Scaffold(
        containerColor = ChatColors.medicalBackground,
        snackbarHost = { SnackbarHost(snackbarHost) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Espace Administration", fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
                        Text(
                            if (state.selectedDoctor == null) "Validation des médecins" else "Dossier médecin",
                            fontSize = 12.sp,
                            color = ChatColors.textSecondary,
                        )
                    }
                },
                navigationIcon = {
                    if (state.selectedDoctor != null || state.isLoadingDetail) {
                        IconButton(onClick = viewModel::closeDoctor) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                        }
                    }
                },
                actions = {
                    if (state.selectedDoctor == null && !state.isLoadingDetail) {
                        IconButton(onClick = viewModel::refresh) {
                            Icon(Icons.Default.Refresh, contentDescription = "Actualiser")
                        }
                    }
                    IconButton(onClick = viewModel::seDeconnecter) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Déconnexion", tint = ChatColors.urgenceCritique)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChatColors.cardSurface),
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            when {
                state.isLoadingDetail -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.selectedDoctor != null -> {
                    AdminDoctorDetailContent(
                        doctor = state.selectedDoctor!!,
                        busyDiplomaId = state.busyDiplomaId,
                        onOpenDiploma = viewModel::downloadDiploma,
                        onApprove = viewModel::approveDiploma,
                        onReject = { id, filename ->
                            diplomaToReject = id to filename
                            rejectionReason = ""
                        },
                    )
                }
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.pendingDoctors.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = ChatColors.validationSucces, modifier = Modifier.size(42.dp))
                        Text("Aucune demande en attente", fontWeight = FontWeight.SemiBold, color = ChatColors.primaryNavy)
                        OutlinedButton(onClick = viewModel::refresh) { Text("Actualiser") }
                    }
                }
                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "${state.pendingDoctors.size} demande(s) à vérifier",
                            color = ChatColors.textSecondary,
                            fontSize = 13.sp,
                        )
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(state.pendingDoctors, key = { it.id }) { doctor ->
                                PendingDoctorCard(doctor, onClick = { viewModel.openDoctor(doctor.id) })
                            }
                        }
                    }
                }
            }
        }
    }

    diplomaToReject?.let { (id, filename) ->
        AlertDialog(
            onDismissRequest = { diplomaToReject = null },
            title = { Text("Refuser le justificatif") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(filename)
                    OutlinedTextField(
                        value = rejectionReason,
                        onValueChange = { rejectionReason = it },
                        label = { Text("Motif du refus") },
                        minLines = 2,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.rejectDiploma(id, rejectionReason)
                        diplomaToReject = null
                    },
                    enabled = rejectionReason.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = ChatColors.urgenceCritique),
                ) { Text("Confirmer le refus") }
            },
            dismissButton = { TextButton(onClick = { diplomaToReject = null }) { Text("Annuler") } },
        )
    }
}

@Composable
private fun PendingDoctorCard(doctor: AdminDoctorSummary, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = ChatColors.cardSurface,
        shadowElevation = 2.dp,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("${doctor.firstName} ${doctor.lastName}", fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
            Text("N° d'ordre : ${doctor.licenseNumber}", fontSize = 13.sp, color = ChatColors.textSecondary)
            Text(doctor.city ?: "Ville non renseignée", fontSize = 13.sp, color = ChatColors.textSecondary)
            Text("Ouvrir le dossier ›", fontSize = 12.sp, color = ChatColors.primaryBlue, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AdminDoctorDetailContent(
    doctor: AdminDoctorDetail,
    busyDiplomaId: String?,
    onOpenDiploma: (String, String) -> Unit,
    onApprove: (String) -> Unit,
    onReject: (String, String) -> Unit,
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = ChatColors.cardSurface,
                shadowElevation = 2.dp,
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${doctor.firstName} ${doctor.lastName}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
                    Text("N° d'ordre : ${doctor.licenseNumber}", color = ChatColors.textSecondary)
                    Text(doctor.city ?: "Ville non renseignée", color = ChatColors.textSecondary)
                    Text("État : ${doctor.verificationStatus}", fontWeight = FontWeight.SemiBold, color = ChatColors.primaryBlue)
                }
            }
        }
        item {
            Text("Diplômes et justificatifs", fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
        }
        if (doctor.diplomas.isEmpty()) {
            item { Text("Aucun justificatif n'est associé à ce compte.", color = ChatColors.urgenceCritique) }
        } else {
            items(doctor.diplomas, key = { it.id }) { diploma ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = ChatColors.cardSurface,
                    shadowElevation = 1.dp,
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = ChatColors.primaryBlue)
                            Spacer(Modifier.size(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(diploma.title.ifBlank { diploma.originalFilename }, fontWeight = FontWeight.SemiBold)
                                Text("${diploma.originalFilename} · ${diploma.status}", fontSize = 12.sp, color = ChatColors.textSecondary)
                            }
                        }
                        if (!diploma.rejectionReason.isNullOrBlank()) {
                            Text("Motif : ${diploma.rejectionReason}", color = ChatColors.urgenceCritique, fontSize = 12.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onOpenDiploma(diploma.id, diploma.originalFilename) },
                                enabled = busyDiplomaId == null,
                            ) { Text("Ouvrir") }
                            if (diploma.status == "PENDING") {
                                Button(
                                    onClick = { onApprove(diploma.id) },
                                    enabled = busyDiplomaId == null,
                                    colors = ButtonDefaults.buttonColors(containerColor = ChatColors.validationSucces),
                                ) {
                                    if (busyDiplomaId == diploma.id) {
                                        CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Text("Valider")
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onReject(diploma.id, diploma.originalFilename) },
                                    enabled = busyDiplomaId == null,
                                ) { Text("Refuser", color = ChatColors.urgenceCritique) }
                            }
                        }
                    }
                }
            }
        }
    }
}
