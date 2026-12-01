package com.aido.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aido.app.R
import com.aido.app.ui.components.Icon3D

private object AboutColors {
    val DeepSpaceTop = Color(0xFF070B14)
    val DeepSpaceBottom = Color(0xFF0F172A)
    val CardBg = Color(0x1AFFFFFF)
    val CardBorder = Color(0x3300F2FE)
    val CyanAccent = Color(0xFF00F2FE)
    val WarningAmber = Color(0xFFF59E0B)
    val TextMuted = Color(0xFF94A3B8)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutAidoScreen(onBack: () -> Unit) {
    val scrollState = rememberScrollState()
    val infiniteTransition = rememberInfiniteTransition(label = "hero3d")
    val floatAnim by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heroFloat"
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AboutColors.DeepSpaceTop,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(AboutColors.DeepSpaceTop, AboutColors.DeepSpaceBottom)))
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Header Bar
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(Modifier.width(8.dp))
                Text("About AIDO", style = MaterialTheme.typography.headlineMedium.copy(color = Color.White))
            }

            // SECTION 1: 3D HERO SHOWCASE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(AboutColors.CardBg)
                    .border(1.dp, AboutColors.CardBorder, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(AboutColors.CyanAccent.copy(0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "SMART ELDERLY CARE SYSTEM",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                color = AboutColors.CyanAccent
                            )
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // Floating 3D Dispenser Visual
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .graphicsLayer { translationY = floatAnim },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon3D(R.drawable.ic3d_supply_box, 120.dp)
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "AIDO",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp,
                            letterSpacing = 4.sp,
                            color = Color.White
                        )
                    )

                    Text(
                        "Automated Medication Scheduling & Dispensing System for Older Adult Care",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = AboutColors.CyanAccent
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "In today's busy world, elderly individuals often forget the correct dosage and time to take their medicine, putting their health at risk. Even when family members call to remind them, there is no way to know if the medicine was actually taken. AIDO bridges this gap—automatically dispensing scheduled tablets, guiding users with voice alerts, and updating remote caregivers in real time.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = AboutColors.TextMuted)
                    )
                }
            }

            // SECTION 2: CORE VALUE PILLARS
            Text("Core Value Pillars", style = MaterialTheme.typography.titleLarge.copy(color = Color.White))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PillarCard("Automated 3-Hopper Dispensing", "Stores different medicines in 3 separate hoppers (A, B, C) and automatically releases the exact scheduled dosage onto a shared tray.", Icons.Rounded.DeveloperBoard, Modifier.fillMaxWidth())
                PillarCard("Audio-Visual Guidance", "Alerts the elderly user with a 20x4 LCD screen and clear voice reminders via a built-in speaker when it is time to take medicine.", Icons.Rounded.Mic, Modifier.fillMaxWidth())
                PillarCard("Real-Time Caregiver Sync", "Allows children and caregivers to schedule doses, monitor medicine-taking status, and view sensor logs from anywhere.", Icons.Rounded.PhoneAndroid, Modifier.fillMaxWidth())
                PillarCard("Emergency SOS & Health Records", "Includes a physical SOS button for instant emergency alerts, 15-minute room temperature monitoring, and medical record scanning for diseases and allergies.", Icons.Rounded.Shield, Modifier.fillMaxWidth())
            }

            // SECTION 3: HOW AIDO WORKS (5-Stage Scrollytelling Pipeline)
            Text("How AIDO Works", style = MaterialTheme.typography.titleLarge.copy(color = Color.White))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PipelineStage(1, "Cloud Scheduling & Hardware ACK", "Caregivers select Hopper A, B, or C, enter the tablet name, and set the schedule in the app. Data is synced via Google Firebase Realtime Database with a version number. A schedule is marked 'Active' in the app ONLY after the AIDO Box receives it, saves it locally in ESP32 NVS storage, and sends back an acknowledgment (ACK).")
                PipelineStage(2, "Jam-Free Rotor Dispensing & Smart Retry", "Tracked by a DS3231 RTC clock, the ESP32 activates vibration motors to prevent tablet jamming and rotates a 3D-printed dual-pocket rotor 180° using SG90 servos. An IR sensor pair verifies the falling tablet. If no drop pulse is detected on the first attempt, AIDO automatically performs 1 smart retry before logging 'Incomplete' and alerting the caregiver.")
                PipelineStage(3, "Smart Approach & Automated Tray Extension", "Once tablets reach the tray, voice and LCD reminders start. An HC-SR04 ultrasonic sensor checks if the user has approached. After verifying the front safety IR beam is clear of obstacles, a 28BYJ-48 stepper motor with a GT2 belt smoothly extends the tray 10 cm forward to the OUT limit switch and keeps it open for 30 seconds.")
                PipelineStage(4, "Safe Retraction & Status Verification", "After 30 seconds (only when the opening IR beam is clear), the tray retracts to the HOME limit switch. The tray IR sensor checks if the tablets were taken and updates the caregiver app log as 'Dispensed', 'Likely Removed', 'Remains in Tray', 'Not Collected', or 'Incomplete'.")
                PipelineStage(5, "Offline Resilience & Power Recovery", "If Wi-Fi disconnects, the ESP32 continues dispensing on time using the last acknowledged schedule stored locally and the DS3231 backup clock, queuing logs for later sync. After a power outage, it safely inspects unfinished events without blindly restarting mid-process.")
            }

            // SECTION 4: HARDWARE ARCHITECTURE (Bento Grid)
            Text("Hardware Architecture", style = MaterialTheme.typography.titleLarge.copy(color = Color.White))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BentoTile("Main Controller", "ESP32 (Wi-Fi + Local NVS Storage) & MCP23017 I/O Expander", Icons.Rounded.DeveloperBoard)
                BentoTile("Timekeeping", "DS3231 High-Precision RTC with Backup Battery Cell", Icons.Rounded.Speed)
                BentoTile("Mechanical Actuators", "3x SG90 Micro Servos (3D-Printed Dual-Pocket Rotors), 3x Hopper Vibration Motors, 28BYJ-48 5V Stepper Motor + ULN2003 Driver + GT2 Belt", Icons.Rounded.DeveloperBoard)
                BentoTile("Sensor Array", "4x IR Sensor Pairs (3 Drop Counters + 1 Tray/Obstacle Beam), HC-SR04 Ultrasonic Approach Sensor, DHT22 Temperature Sensor (15-min intervals), HOME & OUT Limit Switches", Icons.Rounded.Sensors)
                BentoTile("User Interface & Safety", "20x4 LCD Display, DFPlayer Mini + Speaker, Hardware SOS Button, 5V/3A Power Supply with 5V-to-3.3V Logic Level Matching", Icons.Rounded.Memory)
            }

            // SECTION 5: PROTOTYPE SCOPE & SAFETY TRANSPARENCY
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(AboutColors.CardBg)
                    .border(1.dp, AboutColors.WarningAmber.copy(0.4f), RoundedCornerShape(20.dp))
                    .padding(18.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.PriorityHigh, null, tint = AboutColors.WarningAmber)
                        Spacer(Modifier.width(10.dp))
                        Text("Prototype Scope & Safety Transparency", style = MaterialTheme.typography.titleMedium.copy(color = AboutColors.WarningAmber))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "AIDO is an assistive medication scheduling and dispensing prototype. While the tray IR sensor confirms that tablets have been physically removed from the tray ('Likely Removed'), it cannot medically confirm that the user has swallowed the tablet. Additionally, if a drop sensor misses a pulse, the single-retry safety mechanism logs that the exact tablet count is unverified. Emergency SOS alerts require an active Wi-Fi connection to reach the caregiver app immediately.",
                        style = MaterialTheme.typography.bodySmall.copy(color = AboutColors.TextMuted)
                    )
                }
            }

            // SECTION 6: MEET THE CREATORS – GROUP WD18
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(AboutColors.CardBg)
                    .border(1.dp, AboutColors.CardBorder, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(AboutColors.CyanAccent.copy(0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.School, null, tint = AboutColors.CyanAccent)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Developed at SLIIT", style = MaterialTheme.typography.titleMedium.copy(color = Color.White))
                            Text("Sri Lanka Institute of Information Technology", style = MaterialTheme.typography.bodySmall.copy(color = AboutColors.CyanAccent))
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text("IT1140 - Fundamentals of Computing | Year 1, Semester 1 (2026) | Group ID: WD18", style = MaterialTheme.typography.bodySmall.copy(color = AboutColors.TextMuted))

                    Spacer(Modifier.height(16.dp))
                    Text("Group Members:", style = MaterialTheme.typography.titleSmall.copy(color = Color.White))
                    Spacer(Modifier.height(8.dp))

                    val members = listOf(
                        "D.T.R. Dasanayaka" to "IT26102606",
                        "C. Thananjeyan" to "IT26102524",
                        "M.D. Hansana" to "IT26102737",
                        "J. Mathuranki" to "IT26102479",
                        "W.M.D.N. Wanninayake" to "IT26102686",
                        "D.R.D. Dissanayake" to "IT26102061"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        members.forEach { (name, itNo) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0x10FFFFFF))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(AboutColors.CyanAccent.copy(0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(name.first().toString(), style = MaterialTheme.typography.titleSmall.copy(color = AboutColors.CyanAccent))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(name, style = MaterialTheme.typography.titleSmall.copy(color = Color.White))
                                    Text(itNo, style = MaterialTheme.typography.labelSmall.copy(color = AboutColors.TextMuted))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PillarCard(title: String, desc: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(AboutColors.CardBg)
            .border(1.dp, AboutColors.CardBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AboutColors.CyanAccent.copy(0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = AboutColors.CyanAccent, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleMedium.copy(color = Color.White), modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Text(desc, style = MaterialTheme.typography.bodySmall.copy(color = AboutColors.TextMuted))
        }
    }
}

@Composable
private fun PipelineStage(step: Int, title: String, text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(AboutColors.CardBg)
            .border(1.dp, AboutColors.CardBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(AboutColors.CyanAccent),
                contentAlignment = Alignment.Center
            ) {
                Text(step.toString(), style = MaterialTheme.typography.titleSmall.copy(color = AboutColors.DeepSpaceTop, fontWeight = FontWeight.Bold))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(color = AboutColors.CyanAccent, fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(4.dp))
                Text(text, style = MaterialTheme.typography.bodySmall.copy(color = AboutColors.TextMuted))
            }
        }
    }
}

@Composable
private fun BentoTile(title: String, text: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AboutColors.CardBg)
            .border(1.dp, AboutColors.CardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = AboutColors.CyanAccent, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
                Text(text, style = MaterialTheme.typography.bodySmall.copy(color = AboutColors.TextMuted))
            }
        }
    }
}
