package com.aido.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aido.app.AppViewModel
import com.aido.app.R
import com.aido.app.ui.components.*
import com.aido.app.ui.theme.AidoColors

@Composable
fun SettingsScreen(vm: AppViewModel, onOpenDetail: (String) -> Unit) {
    val device by vm.device.collectAsStateWithLifecycle()
    val reduce by vm.reduceMotion.collectAsStateWithLifecycle()
    val larger by vm.largerText.collectAsStateWithLifecycle()
    val profileName by vm.profileName.collectAsStateWithLifecycle()
    val profileImageUri by vm.profileImageUri.collectAsStateWithLifecycle()
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    var logoutNote by rememberSaveable { mutableStateOf(false) }

    TabScreen {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Settings", style = MaterialTheme.typography.headlineLarge)
                Text("Manage account & preferences", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal), color = AidoColors.NavySoft)
            }
            Icon3D(R.drawable.ic3d_gears, 120.dp)
        }

        AidoCard(onClick = { onOpenDetail("Personal information") }, contentPadding = PaddingValues(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProfileAvatarView(
                    imageUri = profileImageUri,
                    name = profileName,
                    modifier = Modifier.size(64.dp),
                    textStyle = MaterialTheme.typography.headlineMedium,
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(profileName, style = MaterialTheme.typography.titleMedium)
                    Text("Personal information & edit profile", style = MaterialTheme.typography.bodyMedium, color = AidoColors.NavySoft)
                }
                Chevron()
            }
        }

        Group("Account") {
            SettingsRow(Icons.Rounded.PersonOutline, "Personal information") { onOpenDetail("Personal information") }
            RowDivider()
            SettingsRow(Icons.Rounded.Groups, "Emergency contacts") { onOpenDetail("Emergency contacts") }
            RowDivider()
            SettingsRow(Icons.AutoMirrored.Rounded.Article, "Health profile") { onOpenDetail("Health profile") }
        }
        Group("App & device") {
            SettingsRow(Icons.Rounded.PhoneAndroid, "AIDO device", trailing = {
                StatusBadge(if (device.online) "Online" else "Offline", if (device.online) BadgeTone.Success else BadgeTone.Warning, showDot = true)
                Spacer(Modifier.width(6.dp))
            }) { onOpenDetail("AIDO device") }
            RowDivider()
            SettingsRow(Icons.Rounded.NotificationsNone, "Notifications") { onOpenDetail("Notifications") }
            RowDivider()
            SettingsRow(Icons.AutoMirrored.Rounded.HelpOutline, "Support & help") { onOpenDetail("Support & help") }
        }
        Group("Accessibility") {
            Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Waves, null, tint = AidoColors.NavySoft)
                Spacer(Modifier.width(14.dp))
                Text("Reduce motion", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                AidoSwitch(reduce, vm::setReduceMotion, "Reduce motion")
            }
            RowDivider()
            Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Aa", Modifier.width(24.dp), style = MaterialTheme.typography.titleMedium, color = AidoColors.NavySoft)
                Spacer(Modifier.width(14.dp))
                Text("Larger text", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                AidoSwitch(larger, vm::setLargerText, "Larger text")
            }
        }

        Group("About AIDO") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDetail("About AIDO") }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LogoMark(52.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("AIDO Smart Care", style = MaterialTheme.typography.titleMedium)
                    Text("Version 0.1.0 \u00B7 Intelligent Care Assistant", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                }
                Chevron()
            }
        }

        AidoCard(onClick = { confirmLogout = true }, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
            Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Rounded.Logout, null, tint = AidoColors.Danger)
                Spacer(Modifier.width(14.dp))
                Text("Log out", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = AidoColors.Danger)
                Chevron()
            }
        }
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Log out?") },
            text = { Text("You will need to sign in again.") },
            confirmButton = { TextButton(onClick = { confirmLogout = false; logoutNote = true }) { Text("Log out", color = AidoColors.Danger) } },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Cancel") } },
            containerColor = Color.White,
        )
    }
    if (logoutNote) {
        AlertDialog(
            onDismissRequest = { logoutNote = false },
            text = { Text("Sign-in is not connected in this build yet, so nothing was changed.") },
            confirmButton = { TextButton(onClick = { logoutNote = false }) { Text("OK") } },
            containerColor = Color.White,
        )
    }
}

@Composable
private fun Group(title: String, content: @Composable () -> Unit) {
    Text(title, style = MaterialTheme.typography.titleSmall, color = AidoColors.NavySoft, modifier = Modifier.padding(start = 4.dp, top = 4.dp))
    AidoCard(contentPadding = PaddingValues(vertical = 4.dp)) { content() }
}

@Composable
private fun RowDivider() = HorizontalDivider(Modifier.padding(start = 56.dp, end = 16.dp), color = AidoColors.Border)

@Composable
private fun Chevron() = Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = AidoColors.NavySoft)

@Composable
private fun SettingsRow(icon: ImageVector, label: String, trailing: (@Composable () -> Unit)? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 60.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = AidoColors.NavySoft)
        Spacer(Modifier.width(14.dp))
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        trailing?.invoke()
        Chevron()
    }
}
