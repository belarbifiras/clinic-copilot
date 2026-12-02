package com.clinic.copilot.feature.notifications.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.clinic.copilot.core.data.ClinicRepository
import com.clinic.copilot.core.model.LocalNotification
import com.clinic.copilot.ui.theme.ChatColors
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel partagé pour l'icône de notifications dans la barre supérieure.
 */
@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val repository: ClinicRepository,
) : ViewModel() {

    val notifications: StateFlow<List<LocalNotification>> = repository.notifications

    fun rafraichir() {
        viewModelScope.launch { repository.chargerNotifications() }
    }

    fun marquerLue(id: String) {
        viewModelScope.launch { repository.marquerNotificationLue(id) }
    }

    fun toutMarquerLu() {
        viewModelScope.launch { repository.toutMarquerNotificationsLues() }
    }
}

/**
 * Bouton cloche + badge non-lus + dialogue de notifications réutilisable sur tous les écrans.
 */
@Composable
fun NotificationBellButton(
    tint: Color = ChatColors.primaryNavy,
    viewModel: NotificationsViewModel = hiltViewModel(),
) {
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val nonLues = notifications.count { !it.estLue }
    var showDialog by remember { mutableStateOf(false) }

    IconButton(
        onClick = {
            viewModel.rafraichir()
            showDialog = true
        },
    ) {
        Box {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Notifications",
                tint = tint,
            )
            if (nonLues > 0) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(ChatColors.urgenceCritique),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "$nonLues",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }

    if (showDialog) {
        NotificationsDialog(
            notifications = notifications,
            onDismiss = { showDialog = false },
            onMarquerLue = viewModel::marquerLue,
            onToutMarquerLu = {
                viewModel.toutMarquerLu()
                showDialog = false
            },
        )
    }
}
