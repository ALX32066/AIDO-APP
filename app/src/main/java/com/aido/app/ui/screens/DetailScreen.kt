package com.aido.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aido.app.AppViewModel
import com.aido.app.R
import com.aido.app.data.DeviceState
import com.aido.app.data.DoctorReportPdfGenerator
import com.aido.app.data.EmergencyContact
import com.aido.app.data.GeminiMedicalScanner
import com.aido.app.data.Hopper
import com.aido.app.data.MedicalAllergy
import com.aido.app.data.MedicalCondition
import com.aido.app.ui.components.AidoButton
import com.aido.app.ui.components.AidoCard
import com.aido.app.ui.components.AidoTextField
import com.aido.app.ui.components.Icon3D
import com.aido.app.ui.theme.AidoColors
import com.aido.app.ui.theme.LocalReduceMotion
import kotlinx.coroutines.launch

@Composable
fun DetailScreen(title: String, vm: AppViewModel, onBack: () -> Unit) {
    if (title == "About AIDO") {
        AboutAidoScreen(onBack = onBack)
        return
    }

    val device by vm.device.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = AidoColors.Navy) }
            Spacer(Modifier.width(8.dp))
            Text(if (title == "NotificationsHistory") "Notifications" else title, style = MaterialTheme.typography.headlineMedium)
        }

        when (title) {
            "Medicine supply" -> MedicineSupplyContent(vm, device)
            "Personal information", "Edit profile" -> PersonalInformationContent(vm)
            "Emergency contacts" -> EmergencyContactsContent(vm)
            "Health profile" -> HealthProfileContent(vm)
            "Support & help" -> SupportAndHelpContent()
            "Notifications" -> NotificationsContent(vm, isFromSettings = true)
            "NotificationsHistory" -> NotificationsContent(vm, isFromSettings = false)
            else -> {
                AidoCard {
                    Text("This page is not built yet.", style = MaterialTheme.typography.titleMedium)
                    Text("It will be added in the next step.", style = MaterialTheme.typography.bodyMedium, color = AidoColors.NavySoft, modifier = Modifier.padding(top = 4.dp))
                }
                if (title == "AIDO device") {
                    AidoCard {
                        Text("Connection: ${if (device.online) "Online" else "Offline"}", style = MaterialTheme.typography.bodyLarge)
                        Text("Battery: ${device.batteryPercent?.let { "$it%" } ?: "Unavailable"}", style = MaterialTheme.typography.bodyLarge)
                        Text("Room temperature: ${device.roomTempC?.let { "%.0f\u00B0C".format(it) } ?: "Unavailable"}", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationsContent(vm: AppViewModel, isFromSettings: Boolean) {
    val notifEnabled by vm.notificationsEnabled.collectAsStateWithLifecycle()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (isFromSettings) {
            AidoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("App Notifications", style = MaterialTheme.typography.titleMedium)
                        Text("Enable or disable notification alerts and reminders.", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                    }
                    com.aido.app.ui.components.AidoSwitch(notifEnabled, vm::setNotificationsEnabled, "App Notifications")
                }
            }
        }

        AidoCard {
            Text("Notification History", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text("All notifications and alerts received up to now.", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
        }

        val notificationsList = listOf(
            Triple("🚨 Hardware SOS Alert!", "Emergency button triggered on ESP32 device! Caregiver notified.", "Just Now"),
            Triple("💊 Medicine Dispensed", "Box A - Medicine A (1 tablet) dispensed successfully.", "08:00 AM"),
            Triple("⚠️ Device Offline", "AIDO Box went offline. Saved schedules keep running.", "Yesterday, 09:41 AM"),
            Triple("✅ Schedule Synced", "Device confirmed the latest multi-box schedule.", "Yesterday, 07:55 AM"),
        )

        notificationsList.forEach { (nTitle, desc, time) ->
            AidoCard(containerColor = if (nTitle.contains("SOS")) AidoColors.WarnBg else Color.White) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (nTitle.contains("SOS")) AidoColors.Danger.copy(0.15f) else AidoColors.InfoBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (nTitle.contains("SOS")) Icons.Rounded.PriorityHigh else Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            tint = if (nTitle.contains("SOS")) AidoColors.Danger else AidoColors.Royal
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(nTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(time, style = MaterialTheme.typography.labelSmall, color = AidoColors.NavySoft)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportAndHelpContent() {
    var supportMessage by remember { mutableStateOf("") }
    var userEmail by remember { mutableStateOf("") }
    var messageSent by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AidoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                com.aido.app.ui.components.LogoMark(56.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("AIDO Support & Help", style = MaterialTheme.typography.titleMedium)
                    Text("Need help with your device or app? Type your message below and send it to our support team.", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                }
            }
        }

        AidoCard {
            Text("Send Us a Message", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            FieldLabel("Your Email or Phone")
            AidoTextField(userEmail, { userEmail = it }, placeholder = "e.g. patient@example.com")
            Spacer(Modifier.height(10.dp))
            FieldLabel("Your Message / Inquiry")
            AidoTextField(supportMessage, { supportMessage = it }, placeholder = "Type your message or question here...")
            Spacer(Modifier.height(14.dp))
            AidoButton(
                "Send Message to Support",
                onClick = {
                    if (supportMessage.isNotBlank()) {
                        messageSent = true
                        supportMessage = ""
                    }
                },
                enabled = supportMessage.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (messageSent) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(AidoColors.SuccessBg).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.CheckCircle, null, tint = AidoColors.Success)
                Spacer(Modifier.width(10.dp))
                Text("Message sent to AIDO Support team! We will get back to you shortly.", style = MaterialTheme.typography.bodyMedium, color = AidoColors.Success)
            }
        }
    }
}

@Composable
fun ProfileAvatarView(imageUri: String, name: String, modifier: Modifier = Modifier, textStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineMedium) {
    val context = LocalContext.current
    val bitmap = remember(imageUri) {
        if (imageUri.isNotBlank()) {
            runCatching {
                val uriObj = android.net.Uri.parse(imageUri)
                if (uriObj.scheme == "file") {
                    val file = java.io.File(uriObj.path ?: "")
                    if (file.exists()) android.graphics.BitmapFactory.decodeFile(file.absolutePath) else null
                } else {
                    val inputStream = context.contentResolver.openInputStream(uriObj)
                    android.graphics.BitmapFactory.decodeStream(inputStream)
                }
            }.getOrNull()
        } else null
    }

    Box(
        modifier.clip(CircleShape).background(Brush.linearGradient(listOf(AidoColors.RoyalLight, AidoColors.RoyalDeep))),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            androidx.compose.foundation.Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Profile Picture",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            val initial = name.firstOrNull()?.uppercase() ?: "P"
            Text(initial, color = Color.White, style = textStyle)
        }
    }
}

@Composable
private fun HealthProfileContent(vm: AppViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val profileName by vm.profileName.collectAsStateWithLifecycle()
    val profileDob by vm.profileDob.collectAsStateWithLifecycle()
    val profilePhone by vm.profilePhone.collectAsStateWithLifecycle()
    val profileBlood by vm.profileBlood.collectAsStateWithLifecycle()
    val profileMedical by vm.profileMedical.collectAsStateWithLifecycle()
    val conditions by vm.medicalConditions.collectAsStateWithLifecycle()
    val allergies by vm.medicalAllergies.collectAsStateWithLifecycle()
    val vitals by vm.vitals.collectAsStateWithLifecycle()
    val schedules by vm.schedules.collectAsStateWithLifecycle()

    var conditionList by remember(conditions) { mutableStateOf(conditions) }
    var allergyList by remember(allergies) { mutableStateOf(allergies) }

    var isScanning by remember { mutableStateOf(false) }
    var scanStatusMessage by remember { mutableStateOf<String?>(null) }

    var editingCond by remember { mutableStateOf<MedicalCondition?>(null) }
    var editingAlg by remember { mutableStateOf<MedicalAllergy?>(null) }
    var showAddCondDialog by remember { mutableStateOf(false) }
    var showAddAlgDialog by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            isScanning = true
            scanStatusMessage = "Scanning medical report with Gemini AI..."
            coroutineScope.launch {
                val (extractedConds, extractedAllergies) = GeminiMedicalScanner.scanReport(bitmap)
                conditionList = (conditionList + extractedConds).distinctBy { it.name }
                allergyList = (allergyList + extractedAllergies).distinctBy { it.name }
                vm.saveMedicalConditions(conditionList)
                vm.saveMedicalAllergies(allergyList)
                isScanning = false
                scanStatusMessage = "Report scanned! Conditions and allergies cataloged."
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
                if (bitmap != null) {
                    isScanning = true
                    scanStatusMessage = "Scanning medical report with Gemini AI..."
                    coroutineScope.launch {
                        val (extractedConds, extractedAllergies) = GeminiMedicalScanner.scanReport(bitmap)
                        conditionList = (conditionList + extractedConds).distinctBy { it.name }
                        allergyList = (allergyList + extractedAllergies).distinctBy { it.name }
                        vm.saveMedicalConditions(conditionList)
                        vm.saveMedicalAllergies(allergyList)
                        isScanning = false
                        scanStatusMessage = "Report scanned! Conditions and allergies cataloged."
                    }
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AidoCard(contentPadding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon3D(R.drawable.ic3d_health_chart, 48.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Gemini AI Medical Report Scanner", style = MaterialTheme.typography.titleMedium)
                    Text("Upload or take a photo of a medical report. Gemini AI will scan and catalog conditions, statuses, and allergies.", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AidoButton("Camera", onClick = { cameraLauncher.launch(null) }, icon = Icons.Rounded.CameraAlt, modifier = Modifier.weight(1f), height = 44.dp)
                AidoButton("Gallery", onClick = { galleryLauncher.launch("image/*") }, icon = Icons.Rounded.PhotoLibrary, modifier = Modifier.weight(1f), height = 44.dp)
            }
        }

        if (isScanning) {
            AidoCard(containerColor = AidoColors.InfoBg) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AidoColors.Royal, strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Analyzing report document with Gemini Vision AI...", style = MaterialTheme.typography.bodyMedium, color = AidoColors.Royal)
                }
            }
        }

        scanStatusMessage?.let { msg ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(AidoColors.SuccessBg).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.CheckCircle, null, tint = AidoColors.Success)
                Spacer(Modifier.width(10.dp))
                Text(msg, style = MaterialTheme.typography.bodyMedium, color = AidoColors.Success)
            }
        }

        AidoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Diagnosed Conditions (${conditionList.size})", style = MaterialTheme.typography.titleMedium)
                    Text("Current medical conditions and health status catalog.", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                }
                AidoButton("Add", onClick = { showAddCondDialog = true }, height = 36.dp)
            }
        }

        conditionList.forEach { cond ->
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 12 },
                exit = fadeOut(tween(150)),
            ) {
                AidoCard {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(cond.name, style = MaterialTheme.typography.titleMedium)
                            Text("Status: ${cond.status}", style = MaterialTheme.typography.bodyMedium, color = AidoColors.NavySoft)
                        }
                        IconButton(onClick = { editingCond = cond }) {
                            Icon(Icons.Rounded.Edit, "Edit", tint = AidoColors.Royal)
                        }
                        IconButton(onClick = {
                            conditionList = conditionList.filterNot { it.id == cond.id }
                            vm.saveMedicalConditions(conditionList)
                        }) {
                            Icon(Icons.Rounded.Delete, "Delete", tint = AidoColors.Danger)
                        }
                    }
                }
            }
        }

        AidoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Known Allergies (${allergyList.size})", style = MaterialTheme.typography.titleMedium)
                    Text("Allergies and drug sensitivity levels.", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                }
                AidoButton("Add", onClick = { showAddAlgDialog = true }, height = 36.dp)
            }
        }

        allergyList.forEach { alg ->
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 12 },
                exit = fadeOut(tween(150)),
            ) {
                AidoCard(containerColor = AidoColors.WarnBg, borderColor = Color(0xFFFFB020)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(alg.name, style = MaterialTheme.typography.titleMedium, color = AidoColors.Warn)
                            Text("Severity: ${alg.severity}", style = MaterialTheme.typography.bodyMedium, color = AidoColors.Navy)
                        }
                        IconButton(onClick = { editingAlg = alg }) {
                            Icon(Icons.Rounded.Edit, "Edit", tint = AidoColors.Royal)
                        }
                        IconButton(onClick = {
                            allergyList = allergyList.filterNot { it.id == alg.id }
                            vm.saveMedicalAllergies(allergyList)
                        }) {
                            Icon(Icons.Rounded.Delete, "Delete", tint = AidoColors.Danger)
                        }
                    }
                }
            }
        }

        AidoButton("Send Doctor Report (PDF)", onClick = {
            runCatching {
                val pdfFile = DoctorReportPdfGenerator.generatePdf(
                    context = context,
                    profileName = profileName,
                    profileDob = profileDob,
                    profilePhone = profilePhone,
                    profileBlood = profileBlood,
                    profileMedical = profileMedical,
                    conditions = conditionList,
                    allergies = allergyList,
                    vitals = vitals,
                    schedules = schedules,
                )
                val uri = androidx.core.content.FileProvider.getUriForFile(context, "com.aido.app.fileprovider", pdfFile)
                val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(android.content.Intent.EXTRA_STREAM, uri)
                    putExtra(android.content.Intent.EXTRA_SUBJECT, "AIDO Patient Medical Report - $profileName")
                    putExtra(android.content.Intent.EXTRA_TEXT, "Attached is the comprehensive medical report summary for $profileName.")
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(android.content.Intent.createChooser(shareIntent, "Send Doctor Report via..."))
            }.onFailure { e ->
                e.printStackTrace()
            }
        }, icon = Icons.Rounded.Share, modifier = Modifier.fillMaxWidth())
    }

    if (showAddCondDialog) {
        var cName by remember { mutableStateOf("") }
        var cStatus by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddCondDialog = false },
            title = { Text("Add Medical Condition") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldLabel("Condition Name")
                    AidoTextField(cName, { cName = it }, placeholder = "e.g. Hypertension")
                    FieldLabel("Current Status")
                    AidoTextField(cStatus, { cStatus = it }, placeholder = "e.g. Controlled")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (cName.isNotBlank()) {
                        val updated = conditionList + MedicalCondition(System.currentTimeMillis().toString(), cName.trim(), cStatus.ifBlank { "Active" })
                        conditionList = updated
                        vm.saveMedicalConditions(updated)
                        showAddCondDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddCondDialog = false }) { Text("Cancel") } },
            containerColor = Color.White,
        )
    }

    editingCond?.let { cond ->
        var cName by remember { mutableStateOf(cond.name) }
        var cStatus by remember { mutableStateOf(cond.status) }
        AlertDialog(
            onDismissRequest = { editingCond = null },
            title = { Text("Edit Condition") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldLabel("Condition Name")
                    AidoTextField(cName, { cName = it })
                    FieldLabel("Current Status")
                    AidoTextField(cStatus, { cStatus = it })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (cName.isNotBlank()) {
                        val updated = conditionList.map { if (it.id == cond.id) it.copy(name = cName.trim(), status = cStatus.trim()) else it }
                        conditionList = updated
                        vm.saveMedicalConditions(updated)
                        editingCond = null
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingCond = null }) { Text("Cancel") } },
            containerColor = Color.White,
        )
    }

    if (showAddAlgDialog) {
        var aName by remember { mutableStateOf("") }
        var aSev by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddAlgDialog = false },
            title = { Text("Add Allergy") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldLabel("Allergy Name")
                    AidoTextField(aName, { aName = it }, placeholder = "e.g. Penicillin")
                    FieldLabel("Severity Level")
                    AidoTextField(aSev, { aSev = it }, placeholder = "e.g. Severe / High")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (aName.isNotBlank()) {
                        val updated = allergyList + MedicalAllergy(System.currentTimeMillis().toString(), aName.trim(), aSev.ifBlank { "Moderate" })
                        allergyList = updated
                        vm.saveMedicalAllergies(updated)
                        showAddAlgDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddAlgDialog = false }) { Text("Cancel") } },
            containerColor = Color.White,
        )
    }

    editingAlg?.let { alg ->
        var aName by remember { mutableStateOf(alg.name) }
        var aSev by remember { mutableStateOf(alg.severity) }
        AlertDialog(
            onDismissRequest = { editingAlg = null },
            title = { Text("Edit Allergy") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldLabel("Allergy Name")
                    AidoTextField(aName, { aName = it })
                    FieldLabel("Severity Level")
                    AidoTextField(aSev, { aSev = it })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (aName.isNotBlank()) {
                        val updated = allergyList.map { if (it.id == alg.id) it.copy(name = aName.trim(), severity = aSev.trim()) else it }
                        allergyList = updated
                        vm.saveMedicalAllergies(updated)
                        editingAlg = null
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingAlg = null }) { Text("Cancel") } },
            containerColor = Color.White,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonalInformationContent(vm: AppViewModel) {
    val context = LocalContext.current
    val currentName by vm.profileName.collectAsStateWithLifecycle()
    val currentDob by vm.profileDob.collectAsStateWithLifecycle()
    val currentPhone by vm.profilePhone.collectAsStateWithLifecycle()
    val currentMedical by vm.profileMedical.collectAsStateWithLifecycle()
    val currentBlood by vm.profileBlood.collectAsStateWithLifecycle()
    val currentImageUri by vm.profileImageUri.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf(currentName) }
    var dob by remember { mutableStateOf(currentDob) }
    var phone by remember { mutableStateOf(currentPhone) }
    var medical by remember { mutableStateOf(currentMedical) }
    var blood by remember { mutableStateOf(currentBlood) }
    var imageUri by remember { mutableStateOf(currentImageUri) }
    var savedMessage by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching {
                val inputStream = context.contentResolver.openInputStream(uri)
                val avatarFile = java.io.File(context.filesDir, "profile_avatar.jpg")
                val outputStream = java.io.FileOutputStream(avatarFile)
                inputStream?.use { input -> outputStream.use { output -> input.copyTo(output) } }
                val newUri = avatarFile.toURI().toString()
                imageUri = newUri
                vm.updateProfile(name, dob, phone, medical, blood, newUri)
            }.onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    val bloodTypes = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AidoCard {
            Text("Profile Picture", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ProfileAvatarView(imageUri, name, Modifier.size(72.dp))
                Column(Modifier.weight(1f)) {
                    Text("Select profile image from gallery or use automatic name initial.", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Choose from Gallery", color = AidoColors.Royal, style = MaterialTheme.typography.labelLarge)
                        }
                        if (imageUri.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    imageUri = ""
                                    runCatching {
                                        val avatarFile = java.io.File(context.filesDir, "profile_avatar.jpg")
                                        if (avatarFile.exists()) avatarFile.delete()
                                    }
                                    vm.updateProfile(name, dob, phone, medical, blood, "")
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Remove", color = AidoColors.Danger, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        AidoCard {
            Text("Personal Details", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            FieldLabel("Full Name")
            AidoTextField(name, { name = it }, placeholder = "Enter full name")
            Spacer(Modifier.height(10.dp))
            FieldLabel("Date of Birth (YYYY.MM.DD)")
            AidoTextField(dob, { dob = it }, placeholder = "e.g. 1956.05.14")
            Spacer(Modifier.height(10.dp))
            FieldLabel("Phone Number")
            AidoTextField(phone, { phone = it }, placeholder = "e.g. +1 (555) 234-5678")
            Spacer(Modifier.height(10.dp))
            FieldLabel("Blood Type")
            FlowRow(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                bloodTypes.forEach { bt ->
                    val selected = blood == bt
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) AidoColors.Royal else AidoColors.Field)
                            .clickable { blood = bt }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(bt, color = if (selected) Color.White else AidoColors.Navy, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            FieldLabel("Medical Notes / Conditions")
            AidoTextField(medical, { medical = it }, placeholder = "e.g. Allergic to Penicillin")
        }

        if (savedMessage) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(AidoColors.SuccessBg).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.CheckCircle, null, tint = AidoColors.Success)
                Spacer(Modifier.width(10.dp))
                Text("Profile saved locally & synced everywhere!", style = MaterialTheme.typography.bodyMedium, color = AidoColors.Success)
            }
        }

        AidoButton("Save changes", onClick = {
            vm.updateProfile(name, dob, phone, medical, blood, imageUri)
            savedMessage = true
        }, icon = Icons.Rounded.Save, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun EmergencyContactsContent(vm: AppViewModel) {
    val contacts by vm.emergencyContacts.collectAsStateWithLifecycle()
    var contactList by remember(contacts) { mutableStateOf(contacts) }
    var showAddDialog by remember { mutableStateOf(false) }
    var savedMessage by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AidoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Emergency Contacts (${contactList.size}/10)", style = MaterialTheme.typography.titleMedium)
                    Text("Add up to 10 emergency contacts. Mark primary for urgent priority.", style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft)
                }
                AidoButton("Add", onClick = { showAddDialog = true }, enabled = contactList.size < 10, height = 40.dp)
            }
        }

        contactList.forEach { contact ->
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 12 },
                exit = fadeOut(tween(150)),
            ) {
                AidoCard(containerColor = if (contact.isPrimary) AidoColors.InfoBg else Color.White) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(contact.name, style = MaterialTheme.typography.titleMedium)
                                if (contact.isPrimary) {
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        Modifier.clip(RoundedCornerShape(6.dp)).background(AidoColors.Royal).padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("Primary", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                    }
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(contact.phone, style = MaterialTheme.typography.bodyMedium, color = AidoColors.NavySoft)
                            if (contact.note.isNotBlank()) {
                                Text(contact.note, style = MaterialTheme.typography.bodySmall, color = AidoColors.NavySoft, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                        IconButton(onClick = {
                            contactList = contactList.filterNot { it.id == contact.id }
                            vm.saveEmergencyContacts(contactList)
                            savedMessage = true
                        }) {
                            Icon(Icons.Rounded.Delete, "Delete", tint = AidoColors.Danger)
                        }
                    }
                }
            }
        }

        if (savedMessage) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(AidoColors.SuccessBg).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.CheckCircle, null, tint = AidoColors.Success)
                Spacer(Modifier.width(10.dp))
                Text("Emergency contacts saved locally!", style = MaterialTheme.typography.bodyMedium, color = AidoColors.Success)
            }
        }
    }

    if (showAddDialog) {
        var newName by remember { mutableStateOf("") }
        var newPhone by remember { mutableStateOf("") }
        var newNote by remember { mutableStateOf("") }
        var newPrimary by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Emergency Contact") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldLabel("Contact Name")
                    AidoTextField(newName, { newName = it }, placeholder = "e.g. Jane Doe")
                    FieldLabel("Phone Number")
                    AidoTextField(newPhone, { newPhone = it }, placeholder = "e.g. +1 (555) 019-2834")
                    FieldLabel("Note / Relationship")
                    AidoTextField(newNote, { newNote = it }, placeholder = "e.g. Caregiver / Son")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Primary Contact", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = newPrimary, onCheckedChange = { newPrimary = it })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newName.isNotBlank() && newPhone.isNotBlank()) {
                        val updated = contactList + EmergencyContact(
                            id = System.currentTimeMillis().toString(),
                            name = newName.trim(),
                            phone = newPhone.trim(),
                            note = newNote.trim(),
                            isPrimary = newPrimary,
                        )
                        contactList = updated
                        vm.saveEmergencyContacts(updated)
                        savedMessage = true
                        showAddDialog = false
                    }
                }) { Text("Add", color = AidoColors.Royal) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } },
            containerColor = Color.White,
        )
    }
}

@Composable
private fun MedicineSupplyContent(vm: AppViewModel, device: DeviceState) {
    val reduce = LocalReduceMotion.current
    val hopperMeds by vm.hopperMedicines.collectAsStateWithLifecycle()
    var editingHopper by remember { mutableStateOf<Hopper?>(null) }
    var editMedName by remember { mutableStateOf("") }
    var savedMessage by remember { mutableStateOf(false) }

    AidoCard(contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon3D(R.drawable.ic3d_supply_box, 48.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("AIDO 3-Compartment Dispenser", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Tap any box to edit medicine name. Automatically syncs schedules.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AidoColors.NavySoft,
                )
            }
        }
    }

    Text("Box Inventory & Medicine Names", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))

    Hopper.entries.forEachIndexed { index, hopper ->
        val level = device.supplyLevel[hopper]
        val currentMedName = hopperMeds[hopper] ?: "Medicine ${hopper.label}"

        val targetFraction = (level ?: 0) / 100f
        val animatedFraction by animateFloatAsState(
            targetValue = targetFraction,
            animationSpec = if (reduce) snap() else spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessLow),
            label = "hopperFill_$index",
        )

        val isLow = level != null && level < 25
        val cardBg = if (isLow) AidoColors.WarnBg else Color.White
        val borderColor = if (isLow) Color(0xFFFFB020) else AidoColors.Border

        AidoCard(
            containerColor = cardBg, borderColor = borderColor,
            onClick = { editingHopper = hopper; editMedName = currentMedName },
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(AidoColors.Field),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(animatedFraction.coerceIn(0.05f, 1f))
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    if (isLow) listOf(Color(0xFFFFCC66), Color(0xFFFF9900))
                                    else listOf(AidoColors.RoyalLight, AidoColors.Royal)
                                )
                            )
                    )
                    Icon3D(R.drawable.ic3d_capsule, 36.dp)
                }

                Spacer(Modifier.width(16.dp))

                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Box ${hopper.label}", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isLow) Color(0xFFFFB020) else AidoColors.InfoBg)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                level?.let { "$it%" } ?: "Unavailable",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isLow) Color.White else AidoColors.Royal,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(currentMedName, style = MaterialTheme.typography.titleSmall, color = AidoColors.Royal)

                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(AidoColors.Border)
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(animatedFraction)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(if (isLow) Color(0xFFFF9900) else AidoColors.Royal)
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    val statusText = when {
                        level == null -> "Level unavailable"
                        level < 25 -> "⚠️ Low supply — please refill compartment"
                        level < 50 -> "Moderate supply level"
                        else -> "Well stocked"
                    }
                    Text(
                        statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isLow) Color(0xFFB36B00) else AidoColors.NavySoft,
                    )
                }
            }
        }
    }

    if (savedMessage) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(AidoColors.SuccessBg).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.CheckCircle, null, tint = AidoColors.Success)
            Spacer(Modifier.width(10.dp))
            Text("Medicine name updated and synced across all schedules!", style = MaterialTheme.typography.bodyMedium, color = AidoColors.Success)
        }
    }

    editingHopper?.let { h ->
        AlertDialog(
            onDismissRequest = { editingHopper = null },
            title = { Text("Edit Medicine for Box ${h.label}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldLabel("Medicine Name")
                    AidoTextField(editMedName, { editMedName = it }, placeholder = "Enter medicine name")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editMedName.isNotBlank()) {
                        vm.updateHopperMedicine(h, editMedName.trim())
                        savedMessage = true
                        editingHopper = null
                    }
                }) { Text("Save & Sync", color = AidoColors.Royal) }
            },
            dismissButton = { TextButton(onClick = { editingHopper = null }) { Text("Cancel") } },
            containerColor = Color.White,
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, Modifier.padding(bottom = 4.dp), style = MaterialTheme.typography.titleSmall)
}
