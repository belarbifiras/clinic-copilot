package com.clinic.copilot.feature.auth.ui

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.clinic.copilot.R
import com.clinic.copilot.ui.theme.ChatColors

/**
 * Écran d'inscription – Membre 1.
 *
 * Champs : Prénom, Nom, E-mail, Mot de passe (avec œil), bouton primaire,
 * onglets partagés avec LoginScreen, même footer.
 *
 * @param onInscrit       Callback après inscription réussie, reçoit le userId.
 * @param onAllerConnexion Navigation retour vers LoginScreen.
 * @param viewModel       ViewModel injecté par Hilt.
 */
@Composable
fun RegisterScreen(
    onInscrit: (String, String) -> Unit,
    onAllerConnexion: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.utilisateurConnecteId) {
        uiState.utilisateurConnecteId?.let { onInscrit(it, uiState.utilisateurRole) }
    }

    var role by rememberSaveable { mutableStateOf("PATIENT") }
    var prenom by rememberSaveable { mutableStateOf("") }
    var nom by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var dateNaissance by rememberSaveable { mutableStateOf("1995-01-01") }
    var motDePasse by rememberSaveable { mutableStateOf("") }
    var mdpVisible by rememberSaveable { mutableStateOf(false) }

    var licenseNumber by rememberSaveable { mutableStateOf("") }
    var specialtyCode by rememberSaveable { mutableStateOf("GENERAL_MEDICINE") }
    var phone by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    var addressLine by rememberSaveable { mutableStateOf("") }
    var latitude by rememberSaveable { mutableStateOf<Double?>(null) }
    var longitude by rememberSaveable { mutableStateOf<Double?>(null) }
    var diplomaTitle by rememberSaveable { mutableStateOf("") }
    var diplomaUri by remember { mutableStateOf<Uri?>(null) }
    var diplomaFileName by rememberSaveable { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val fileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            diplomaUri = uri
            diplomaFileName = runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
                }
            }.getOrNull() ?: uri.lastPathSegment ?: "document_diplome"
            viewModel.effacerErreur()
        }
    }

    if (uiState.medecinInscriptionTerminee) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ChatColors.medicalBackground)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(ChatColors.validationSucces.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = ChatColors.validationSucces,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                    Text(
                        text = "Compte médecin créé !",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChatColors.primaryNavy,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Votre profil professionnel et votre diplôme ont bien été enregistrés.",
                        fontSize = 13.sp,
                        color = ChatColors.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Votre compte est en attente de validation du diplôme par un administrateur avant votre première connexion.",
                                fontSize = 12.sp,
                                color = ChatColors.primaryNavy,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = {
                            viewModel.reinitialiserInscriptionMedecin()
                            onAllerConnexion()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChatColors.primaryBlue,
                            contentColor = Color.White,
                        ),
                    ) {
                        Text("Aller à la connexion", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                }
            }
        }
        return
    }
    val gpsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        val granted = grants.values.any { it }
        if (granted) {
            val lm = context.getSystemService(android.content.Context.LOCATION_SERVICE) as? android.location.LocationManager
            @Suppress("MissingPermission")
            val loc = lm?.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER)
                ?: lm?.getLastKnownLocation(android.location.LocationManager.NETWORK_PROVIDER)
            latitude = loc?.latitude ?: 36.8065
            longitude = loc?.longitude ?: 10.1815
        } else {
            latitude = 36.8065
            longitude = 10.1815
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ChatColors.medicalBackground),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))

            // ── Logo ────────────────────────────────────────────────────────
            Image(
                painter = painterResource(id = R.drawable.ic_copilot_mascot),
                contentDescription = "Clinic Copilot",
                modifier = Modifier.size(80.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Clinic Copilot",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = ChatColors.primaryNavy,
            )
            Text(
                text = "Votre santé, guidée intelligemment",
                fontSize = 13.sp,
                color = ChatColors.textSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(28.dp))

            // ── Onglets ─────────────────────────────────────────────────────
            AuthTabs(selected = 1, onLoginClick = onAllerConnexion, onRegisterClick = {})

            Spacer(Modifier.height(16.dp))

            // ── Sélecteur Patient / Médecin ─────────────────────────────────
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("PATIENT" to "Patient", "DOCTOR" to "Médecin").forEach { (rCode, rLabel) ->
                    val actif = role == rCode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (actif) ChatColors.primaryBlue else Color(0xFFEAF0FB))
                            .clickable { role = rCode; viewModel.effacerErreur() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            rLabel,
                            color = if (actif) Color.White else ChatColors.primaryNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Prénom ──────────────────────────────────────────────────────
            OutlinedTextField(
                value = prenom,
                onValueChange = { prenom = it; viewModel.effacerErreur() },
                label = { Text("Prénom") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = ChatColors.primaryBlue) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors(),
            )

            Spacer(Modifier.height(12.dp))

            // ── Nom ─────────────────────────────────────────────────────────
            OutlinedTextField(
                value = nom,
                onValueChange = { nom = it; viewModel.effacerErreur() },
                label = { Text("Nom") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = ChatColors.primaryBlue) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors(),
            )

            Spacer(Modifier.height(12.dp))

            // ── E-mail ──────────────────────────────────────────────────────
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; viewModel.effacerErreur() },
                label = { Text("Adresse e-mail") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = ChatColors.primaryBlue) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors(),
            )

            Spacer(Modifier.height(12.dp))

            // ── Date de naissance ───────────────────────────────────────────
            OutlinedTextField(
                value = dateNaissance,
                onValueChange = { dateNaissance = it; viewModel.effacerErreur() },
                label = { Text("Date de naissance (AAAA-MM-JJ)") },
                leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = ChatColors.primaryBlue) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors(),
            )

            Spacer(Modifier.height(12.dp))

            // ── Mot de passe ────────────────────────────────────────────────
            OutlinedTextField(
                value = motDePasse,
                onValueChange = { motDePasse = it; viewModel.effacerErreur() },
                label = { Text("Mot de passe (min. 8 caractères)") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = ChatColors.primaryBlue) },
                trailingIcon = {
                    IconButton(onClick = { mdpVisible = !mdpVisible }) {
                        Icon(
                            imageVector = if (mdpVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = ChatColors.textSecondary,
                        )
                    }
                },
                visualTransformation = if (mdpVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors(),
            )

            if (role == "DOCTOR") {
                Spacer(Modifier.height(14.dp))
                Text("Spécialité", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = ChatColors.primaryNavy, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    items(uiState.specialties) { (code, name) ->
                        val sel = code == specialtyCode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (sel) ChatColors.primaryBlue else Color(0xFFEAF0FB))
                                .clickable { specialtyCode = code }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(name, color = if (sel) Color.White else ChatColors.primaryNavy, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = licenseNumber,
                    onValueChange = { licenseNumber = it ; viewModel.effacerErreur()},
                    label = { Text("Numéro d'ordre *") },
                    leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = ChatColors.primaryBlue) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = authFieldColors(),
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it ; viewModel.effacerErreur()},
                    label = { Text("Téléphone") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = ChatColors.primaryBlue) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = authFieldColors(),
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it ; viewModel.effacerErreur()},
                    label = { Text("Ville *") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = ChatColors.primaryBlue) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = authFieldColors(),
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = addressLine,
                    onValueChange = { addressLine = it ; viewModel.effacerErreur()},
                    label = { Text("Adresse du cabinet *") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = ChatColors.primaryBlue) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = authFieldColors(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        gpsLauncher.launch(
                            arrayOf(
                                android.Manifest.permission.ACCESS_FINE_LOCATION,
                                android.Manifest.permission.ACCESS_COARSE_LOCATION,
                            ),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (latitude != null) "GPS enregistré (${String.format("%.4f", latitude)}, ${String.format("%.4f", longitude)})"
                        else "Enregistrer ma localisation GPS",
                        fontSize = 12.sp,
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = diplomaTitle,
                    onValueChange = { diplomaTitle = it ; viewModel.effacerErreur()},
                    label = { Text("Intitulé du diplôme *") },
                    leadingIcon = { Icon(Icons.Default.School, contentDescription = null, tint = ChatColors.primaryBlue) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = authFieldColors(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { fileLauncher.launch("*/*") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (diplomaUri != null) ChatColors.validationSucces else Color(0xFFE2E8F0),
                    ),
                ) {
                    Icon(
                        Icons.Default.UploadFile,
                        contentDescription = null,
                        tint = if (diplomaUri != null) ChatColors.validationSucces else ChatColors.primaryBlue,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (diplomaUri != null) {
                            "Diplôme joint : ${diplomaFileName ?: "sélectionné"} ✓"
                        } else {
                            "Joindre diplôme (PDF / JPG / PNG) *"
                        },
                        color = if (diplomaUri != null) ChatColors.validationSucces else ChatColors.primaryNavy,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ChatColors.lightBlueSurface)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = ChatColors.primaryBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Votre compte sera activé après validation de votre diplôme par un administrateur (5 Mo max).",
                        fontSize = 11.sp,
                        color = ChatColors.primaryNavy,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // ── Erreur ──────────────────────────────────────────────────────
            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage!!,
                    color = ChatColors.urgenceCritique,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                )
            }

            Spacer(Modifier.height(16.dp))

            // ── Bouton S'inscrire ───────────────────────────────────────────
            Button(
                onClick = {
                    if (role == "DOCTOR") {
                        viewModel.sInscrireMedecin(
                            prenom = prenom,
                            nom = nom,
                            email = email,
                            motDePasse = motDePasse,
                            dateNaissance = dateNaissance,
                            licenseNumber = licenseNumber,
                            specialtyCode = specialtyCode,
                            phone = phone,
                            city = city,
                            addressLine = addressLine,
                            latitude = latitude,
                            longitude = longitude,
                            diplomaTitle = diplomaTitle,
                            diplomaUri = diplomaUri,
                        )
                    } else {
                        viewModel.sInscrire(prenom, nom, email, motDePasse, dateNaissance)
                    }
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChatColors.primaryBlue,
                    contentColor = Color.White,
                ),
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("S'inscrire", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }
            }

            Spacer(Modifier.height(24.dp))

            AuthFooter()
        }
    }
}
