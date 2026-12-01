package com.aido.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aido.app.AppViewModel
import com.aido.app.R
import com.aido.app.data.Hopper
import com.aido.app.data.nextConfirmedDose
import com.aido.app.ui.Fmt
import com.aido.app.ui.components.*
import com.aido.app.ui.theme.AidoColors
import java.time.LocalDateTime

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onViewSchedule: () -> Unit,
    onOpenHealth: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    val schedules by vm.schedules.collectAsStateWithLifecycle()
    val device by vm.device.collectAsStateWithLifecycle()
    val vitals by vm.vitals.collectAsStateWithLifecycle()
    val profileName by vm.profileName.collectAsStateWithLifecycle()
    val profileImageUri by vm.profileImageUri.collectAsStateWithLifecycle()
    val next = remember(schedules) { nextConfirmedDose(schedules, LocalDateTime.now()) }
    var confirmEmergency by rememberSaveable { mutableStateOf(false) }

    TabScreen {
        // header
        Row(verticalAlignment = Alignment.CenterVertically) {
            LogoMark(34.dp)
            Spacer(Modifier.width(8.dp))
            Text("AIDO", style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 2.sp, fontWeight = FontWeight.ExtraBold))
            Spacer(Modifier.weight(1f))
            CircleIconButton(Icons.Rounded.NotificationsNone, "Notifications") { onOpenDetail("Notifications") }
            Spacer(Modifier.width(10.dp))
            ProfileAvatarView(
                imageUri = profileImageUri,
                name = profileName,
                modifier = Modifier.size(48.dp).clickable(onClickLabel = "Open profile", onClick = onOpenProfile),
                textStyle = MaterialTheme.typography.titleMedium,
            )
        }
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(greeting(), style = MaterialTheme.typography.headlineLarge)
                Text("Your care, at a glance.", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal), color = AidoColors.NavySoft)
            }
        }

        // device connection banner
        if (!device.online) {
            AidoCard(
                containerColor = AidoColors.WarnBg, borderColor = Color(0xFFFFE2A8), onClick = { onOpenDetail("AIDO device") },
                contentPadding = PaddingValues(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFFFB020)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.PriorityHigh, null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Device offline", style = MaterialTheme.typography.titleMedium, color = AidoColors.Warn)
                        Text("Saved schedules still run.", style = MaterialTheme.typography.bodyMedium)
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = AidoColors.Navy)
                }
            }
        } else {
            AidoCard(containerColor = AidoColors.SuccessBg, borderColor = AidoColors.SuccessBg, contentPadding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, null, tint = AidoColors.Success)
                    Spacer(Modifier.width(10.dp))
                    Text("Device online", style = MaterialTheme.typography.titleMedium, color = AidoColors.Success)
                }
            }
        }

        // upcoming dose
        val blue = RoundedCornerShape(26.dp)
        Box(
            Modifier.fillMaxWidth()
                .shadow(14.dp, blue, ambientColor = AidoColors.Royal.copy(0.3f), spotColor = AidoColors.Royal.copy(0.5f))
                .clip(blue)
                .background(Brush.linearGradient(listOf(AidoColors.RoyalLight, AidoColors.RoyalDeep)))
        ) {
            FloatingCapsule(
                size = 150.dp, baseRotation = 0f,
                modifier = Modifier.align(Alignment.CenterEnd).offset(x = (-8).dp),
            )
            Column(Modifier.padding(20.dp).fillMaxWidth(0.62f)) {
                Text("Upcoming dose", color = Color.White.copy(0.92f), style = MaterialTheme.typography.titleSmall)
                if (next != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                        Box(Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(0.25f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Schedule, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(Fmt.time(next.dateTime), color = Color.White, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp))
                    }
                    Text(
                        "${next.medicine} \u00B7 ${Fmt.tablets(next.tablets)}", color = Color.White,
                        style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp),
                    )
                    Text("Box ${next.hopper.label}", color = Color.White.copy(0.92f), style = MaterialTheme.typography.titleSmall)
                } else {
                    Text("No confirmed dose coming up", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 10.dp))
                    Text("Doses appear here once your device confirms a schedule.", color = Color.White.copy(0.9f), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                }
                Spacer(Modifier.height(14.dp))
                AidoButton("View schedule", onViewSchedule, style = AidoButtonStyle.OnBlue, height = 48.dp)
            }
        }

        // device row
        AidoCard(onClick = { onOpenDetail("AIDO device") }, contentPadding = PaddingValues(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(AidoColors.Field), contentAlignment = Alignment.Center) {
                    Icon3D(R.drawable.ic3d_device, 36.dp)
                }
                Spacer(Modifier.width(12.dp))
                Text("Device", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(12.dp))
                Text("Battery ${device.batteryPercent?.let { "$it%" } ?: "\u2014"}", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                Spacer(Modifier.width(10.dp))
                Text("Room ${device.roomTempC?.let { "%.0f\u00B0C".format(it) } ?: "\u2014"}", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                Spacer(Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = AidoColors.NavySoft)
            }
        }

        // vitals
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            VitalTile(Modifier.weight(1f), R.drawable.ic3d_heart, vitals?.latestHeart?.heartBpm?.toString(), "BPM", "Heart rate", vm.isDemo, onOpenHealth)
            VitalTile(Modifier.weight(1f), R.drawable.ic3d_lungs, vitals?.latestSpo2?.spo2?.let { "$it%" }, "", "SpO\u2082", vm.isDemo, onOpenHealth)
        }

        // supply
        val hopperMeds by vm.hopperMedicines.collectAsStateWithLifecycle()
        AidoCard(
            onClick = { onOpenDetail("Medicine supply") },
            contentPadding = PaddingValues(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon3D(R.drawable.ic3d_supply_box, 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Medicine supply",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AidoColors.Navy,
                        )
                        Text(
                            "Storage levels & capacity",
                            style = MaterialTheme.typography.bodySmall,
                            color = AidoColors.NavySoft,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onOpenDetail("Medicine supply") },
                    ) {
                        Text(
                            "Check boxes",
                            color = AidoColors.Royal,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = AidoColors.Royal,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // 3 spacious chips for Box A, Box B, Box C
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Hopper.entries.forEach { h ->
                        val level = device.supplyLevel[h]
                        val levelStr = level?.let { "$it%" } ?: "\u2014"
                        val medName = hopperMeds[h] ?: "Box ${h.label}"
                        val isLow = level != null && level < 25

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isLow) AidoColors.WarnBg else AidoColors.Field)
                                .border(
                                    1.dp,
                                    if (isLow) Color(0xFFFFB020) else AidoColors.Border,
                                    RoundedCornerShape(14.dp),
                                )
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        "Box ${h.label}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = AidoColors.NavySoft,
                                    )
                                    Text(
                                        levelStr,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                        ),
                                        color = if (isLow) AidoColors.Warn else AidoColors.Royal,
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    medName,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = AidoColors.Navy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        AidoButton(
            "Emergency help", onClick = { confirmEmergency = true }, icon = Icons.Rounded.Call,
            style = AidoButtonStyle.DangerOutline, modifier = Modifier.fillMaxWidth(),
            state = if (vm.emergencyBusy) ButtonUiState.Saving else ButtonUiState.Idle,
        )
    }

    if (confirmEmergency) {
        AlertDialog(
            onDismissRequest = { confirmEmergency = false },
            title = { Text("Emergency help", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "This sends an urgent alert to your caregiver. AIDO does not call emergency services. " +
                            "If the device is offline, the alert cannot reach the app until it reconnects.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(
                        onClick = { confirmEmergency = false; vm.sendEmergency(isTest = true) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    ) { Text("Send a test only", color = AidoColors.Royal, style = MaterialTheme.typography.labelLarge) }
                }
            },
            confirmButton = {
                TextButton(onClick = { confirmEmergency = false; vm.sendEmergency(isTest = false) }) {
                    Text("Send real alert", color = AidoColors.Danger, style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = { TextButton(onClick = { confirmEmergency = false }) { Text("Cancel", style = MaterialTheme.typography.labelLarge) } },
            containerColor = Color.White,
        )
    }
    vm.emergencyMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = vm::dismissEmergencyMessage,
            text = { Text(msg, style = MaterialTheme.typography.bodyLarge) },
            confirmButton = { TextButton(onClick = vm::dismissEmergencyMessage) { Text("OK") } },
            containerColor = Color.White,
        )
    }
}

private fun greeting(): String {
    val h = LocalDateTime.now().hour
    return when {
        h in 5..11 -> "Good morning"
        h in 12..16 -> "Good afternoon"
        h in 17..20 -> "Good evening"
        else -> "Good night"
    }
}

@Composable
fun CircleIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, onClick: () -> Unit) {
    Box(
        Modifier.size(48.dp)
            .shadow(6.dp, CircleShape, ambientColor = AidoColors.Royal.copy(0.12f), spotColor = AidoColors.Royal.copy(0.2f))
            .clip(CircleShape).background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        IconButton(onClick = onClick) { Icon(icon, description, tint = AidoColors.Navy) }
    }
}

@Composable
private fun VitalTile(modifier: Modifier, image: Int, value: String?, unit: String, label: String, demo: Boolean, onClick: () -> Unit) {
    AidoCard(modifier, onClick = onClick, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon3D(image, 44.dp)
            Spacer(Modifier.width(8.dp))
            Column {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(value ?: "\u2014", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold))
                    if (unit.isNotEmpty() && value != null) Text(" $unit", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(bottom = 3.dp))
                }
                Text(label, style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
            }
        }
        if (value != null && demo) DemoChip(Modifier.padding(top = 8.dp), "Demo")
        if (value == null) Text("No reading", style = MaterialTheme.typography.labelMedium, color = AidoColors.NavySoft, modifier = Modifier.padding(top = 6.dp))
    }
}
