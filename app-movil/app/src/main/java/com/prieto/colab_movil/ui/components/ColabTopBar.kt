package com.prieto.colab_movil.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prieto.colab_movil.ui.theme.ColabTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColabTopBar(
    onNotificaciones: () -> Unit,
    onPerfil: () -> Unit,
    colorIconoNotificaciones: Color = ColabTheme.colors.subtleText,
    notificacionesSinLeer: Int? = null
) {
    TopAppBar(
        title = { Text("Colab", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
        actions = {
            IconButton(onClick = onNotificaciones, modifier = Modifier.semantics {
                stateDescription = notificacionesSinLeer?.let { "$it notificaciones sin leer" }
                    ?: "Notificaciones sin consultar"
            }) {
                BadgedBox(badge = {
                    if (notificacionesSinLeer != null && notificacionesSinLeer > 0) Badge {
                        Text(if (notificacionesSinLeer > 99) "99+" else notificacionesSinLeer.toString())
                    }
                }) {
                    Icon(Icons.Outlined.Notifications, contentDescription = "Notificaciones", tint = colorIconoNotificaciones)
                }
            }
            Box(
                modifier = Modifier.padding(end = 16.dp).size(34.dp).clip(CircleShape)
                    .background(ColabTheme.colors.userAvatar).clickable(role = Role.Button, onClick = onPerfil),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Person, contentDescription = "Mi perfil", tint = ColabTheme.colors.onUserAvatar, modifier = Modifier.size(18.dp))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}
