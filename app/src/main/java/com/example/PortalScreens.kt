package com.example

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import java.text.SimpleDateFormat
import java.util.*

/**
 * Top Header Component featuring Redesigned Compact App Bar & Language Switcher
 */
@Composable
fun SystemPortalHeader(
    activePortal: String,
    onPortalSelected: (String) -> Unit,
    currentUser: User,
    onUserChanged: (User) -> Unit,
    selectedLanguage: String = "EN",
    onLanguageSelected: (String) -> Unit = {},
    onLogout: (() -> Unit)? = null
) {
    var showUserMenu by remember { mutableStateOf(false) }

    val sampleUsers = remember {
        listOf(
            User(uid = "E101", employeeId = "E101", name = "Ramesh Jena", role = "Regular Employee", designation = "Senior Operator", department = "Panchpatmali Bauxite Mines"),
            User(uid = "M201", employeeId = "M201", name = "Arun Sharma", role = "Shift Manager", designation = "Operations Lead", department = "Refinery Division"),
            User(uid = "A301", employeeId = "A301", name = "Vikram Das", role = "Master Admin", designation = "Chief Enterprise Admin", department = "Executive Command")
        )
    }

    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
        // App Bar Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Enterprise Brand Logo & Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_nalco_emblem),
                    contentDescription = "NALCO Logo",
                    modifier = Modifier.size(38.dp)
                )

                Column {
                    Text(
                        "NALCO CONNECT",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0A2540),
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        "LOGISTICS & INDUSTRIAL SAFETY",
                        fontSize = 9.sp,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // Right: Optional Logout Button & Header Actions
            if (onLogout != null) {
                IconButton(
                    onClick = { onLogout() },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        Icons.Default.ExitToApp,
                        contentDescription = "Sign Out",
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
}

/**
 * Floating Emergency SOS Banner
 */
@Composable
fun FloatingSosBanner(
    activeSosAlerts: List<SosIncidentAlert>,
    currentUser: User,
    onAcknowledge: (String) -> Unit
) {
    var isDismissed by remember { mutableStateOf(false) }
    val activeIncident = activeSosAlerts.firstOrNull { it.status == "ACTIVE" }

    if (activeIncident == null || isDismissed) return

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        color = Color(0xFFFEE2E2),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.3f)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = "SOS Alert",
                tint = Color(0xFFDC2626),
                modifier = Modifier.size(20.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (activeIncident != null)
                        "CRITICAL SOS: ${activeIncident.userName} (${activeIncident.locationName})"
                    else
                        "SOS Signal Dispatched to Command Control!",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF991B1B)
                )
                if (activeIncident != null) {
                    Text(
                        "GPS: ${activeIncident.gpsCoordinates}",
                        fontSize = 10.sp,
                        color = Color(0xFFB91C1C)
                    )
                }
            }

            if (activeIncident != null && (currentUser.role.contains("Manager", true) && !currentUser.role.contains("Admin", true))) {
                Button(
                    onClick = { onAcknowledge(activeIncident.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Acknowledge & Dispatch", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            } else {
                IconButton(
                    onClick = { isDismissed = true },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close Banner",
                        tint = Color(0xFF991B1B),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * User Profile Hero Card
 */
@Composable
fun UserProfileHeroCard(
    currentUser: User,
    onUserChanged: (User) -> Unit = {},
    activePortal: String = "",
    onPortalSelected: (String) -> Unit = {},
    onLogout: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F7FF)),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color(0xFFDBEAFE)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    currentUser.role.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E40AF),
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "${currentUser.employeeId} - ${currentUser.name.uppercase()}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0A2540)
                )
            }

            // Metadata Rows
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("📍", fontSize = 12.sp)
                    Text(
                        "Location: ${if (currentUser.department.contains("Mines", true)) currentUser.department else "Panchpatmali Bauxite Mines"}",
                        fontSize = 12.sp,
                        color = Color(0xFF334155),
                        fontWeight = FontWeight.Medium
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("⏰", fontSize = 12.sp)
                    Text(
                        "Shift: Shift A • 06:00 AM - 02:00 PM",
                        fontSize = 12.sp,
                        color = Color(0xFF334155),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Geofence Badge
            Surface(
                color = Color(0xFFECFDF5),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
                    )
                    Text(
                        "Geofence Verified",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF047857)
                    )
                }
            }
        }
    }
}

/**
 * Operational Hub (2x2 Grid Hub Cards)
 */
@Composable
fun OperationalHubGrid(
    onNavigate: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "OPERATIONAL HUB",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B),
            letterSpacing = 0.5.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Attendance Tracker
            HubCard(
                modifier = Modifier.weight(1f),
                title = "Attendance Tracker",
                subtitle = "Clock-In / Out logs",
                icon = Icons.Default.DateRange,
                iconTint = Color(0xFF2563EB),
                iconBg = Color(0xFFEFF6FF),
                onClick = { onNavigate("ATTENDANCE") }
            )

            // 2. Leave Portal
            HubCard(
                modifier = Modifier.weight(1f),
                title = "Leave Portal",
                subtitle = "Leave History & Form",
                icon = Icons.Default.EventNote,
                iconTint = Color(0xFF2563EB),
                iconBg = Color(0xFFEFF6FF),
                onClick = { onNavigate("LEAVE") }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 3. Township & Grievances
            HubCard(
                modifier = Modifier.weight(1f),
                title = "Township & Grievances",
                subtitle = "Quarters & Maintenance",
                icon = Icons.Default.HomeWork,
                iconTint = Color(0xFF2563EB),
                iconBg = Color(0xFFEFF6FF),
                onClick = { onNavigate("QUARTERS_GRIEVANCE") }
            )

            // 4. Emergency SOS
            HubCard(
                modifier = Modifier.weight(1f),
                title = "Emergency SOS ●",
                subtitle = "Broadcast rescue tag",
                icon = Icons.Default.Warning,
                iconTint = Color(0xFFDC2626),
                iconBg = Color(0xFFFEE2E2),
                titleColor = Color(0xFFDC2626),
                borderColor = Color(0xFFEF4444),
                cardBg = Color(0xFFFEF2F2),
                onClick = { onNavigate("SOS") }
            )
        }
    }
}

@Composable
private fun HubCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    iconBg: Color,
    titleColor: Color = Color(0xFF0A2540),
    borderColor: Color = Color(0xFFE2E8F0),
    cardBg: Color = Color.White,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = iconBg,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
                Text(
                    subtitle,
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
    }
}

data class LogFeedItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val timestamp: String,
    val tag: String, // "BROADCAST", "ALERT", "LOG"
    val category: String // "Broadcasts", "Alerts", "Logs"
)

/**
 * Real-Time Logs & Broadcasts Feed Section
 */
@Composable
fun LogsAndBroadcastsFeedSection() {
    var selectedFilter by remember { mutableStateOf("All") }
    var showAllItems by remember { mutableStateOf(false) }

    val liveNotices by CentralHubRepository.broadcasts.collectAsState()

    val liveBroadcastItems = remember(liveNotices) {
        liveNotices.map { notice ->
            LogFeedItem(
                id = notice.noticeId,
                title = notice.title.ifBlank { "Announcement" },
                subtitle = "${notice.messageContent}\n— Published by ${notice.publisherName}",
                timestamp = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(notice.timestamp)),
                tag = notice.priorityTag.uppercase().replace(" ", "_"),
                category = "Broadcasts"
            )
        }
    }

    val defaultFeedItems = remember {
        listOf(
            LogFeedItem(
                id = "2",
                title = "SOS Signal Dispatched",
                subtitle = "Emergency panic trigger logged at Sector C3. Acknowledged by Command Desk.",
                timestamp = "1 hour ago",
                tag = "ALERT",
                category = "Alerts"
            ),
            LogFeedItem(
                id = "3",
                title = "Attendance Punch In",
                subtitle = "Punched In at Angul Sector 1 - Gate A (Geofence Verified).",
                timestamp = "08:15 AM",
                tag = "LOG",
                category = "Logs"
            ),
            LogFeedItem(
                id = "5",
                title = "Geofence Perimeter Alert",
                subtitle = "Buffer zone perimeter warning triggered near Panchpatmali Bauxite Mines Gate 3.",
                timestamp = "3 hours ago",
                tag = "ALERT",
                category = "Alerts"
            ),
            LogFeedItem(
                id = "6",
                title = "Leave Request Approved",
                subtitle = "Casual Leave application #LV-2026-88 approved by Shift Manager.",
                timestamp = "Yesterday",
                tag = "LOG",
                category = "Logs"
            )
        )
    }

    val allFeedItems = remember(liveBroadcastItems, defaultFeedItems) {
        liveBroadcastItems + defaultFeedItems
    }

    val filteredItems = remember(selectedFilter, allFeedItems) {
        if (selectedFilter.equals("All", ignoreCase = true)) allFeedItems
        else allFeedItems.filter { it.category.equals(selectedFilter, ignoreCase = true) || it.tag.equals(selectedFilter, ignoreCase = true) }
    }

    val displayItems = if (showAllItems) filteredItems else filteredItems.take(4)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "LOGS & BROADCASTS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B),
                letterSpacing = 0.5.sp
            )

            TextButton(
                onClick = { showAllItems = !showAllItems },
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
            ) {
                Text(
                    if (showAllItems) "Show Less" else "View All",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2563EB)
                )
            }
        }

        // Sub-Filter Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Alerts", "Logs", "Broadcasts").forEach { filter ->
                val isSelected = selectedFilter.equals(filter, ignoreCase = true)
                Surface(
                    modifier = Modifier.clickable { selectedFilter = filter },
                    color = if (isSelected) Color(0xFF0A2540) else Color(0xFFF1F5F9),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, if (isSelected) Color(0xFF0A2540) else Color(0xFFE2E8F0))
                ) {
                    Text(
                        text = filter,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else Color(0xFF64748B),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Log Feed Card Items
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (displayItems.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Text(
                        "No items found for filter \"$selectedFilter\"",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                displayItems.forEach { item ->
                    LogFeedCardItem(item = item)
                }
            }
        }
    }
}

@Composable
private fun LogFeedCardItem(item: LogFeedItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Icon Badge
            val (icon, iconBg, iconTint) = when (item.tag) {
                "BROADCAST" -> Triple(Icons.Default.Campaign, Color(0xFFEFF6FF), Color(0xFF2563EB))
                "ALERT" -> Triple(Icons.Default.Warning, Color(0xFFFEE2E2), Color(0xFFDC2626))
                else -> Triple(Icons.Default.CheckCircle, Color(0xFFECFDF5), Color(0xFF10B981))
            }

            Surface(
                shape = CircleShape,
                color = iconBg,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = item.tag,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        item.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0A2540)
                    )

                    // Tag Badge
                    val (tagBg, tagText) = when (item.tag) {
                        "BROADCAST" -> Pair(Color(0xFFEFF6FF), Color(0xFF2563EB))
                        "ALERT" -> Pair(Color(0xFFFEE2E2), Color(0xFFDC2626))
                        else -> Pair(Color(0xFFECFDF5), Color(0xFF047857))
                    }

                    Surface(
                        color = tagBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, tagText.copy(alpha = 0.3f))
                    ) {
                        Text(
                            item.tag,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = tagText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    item.subtitle,
                    fontSize = 11.sp,
                    color = Color(0xFF475569),
                    lineHeight = 15.sp
                )

                Text(
                    item.timestamp,
                    fontSize = 10.sp,
                    color = Color(0xFF94A3B8),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

/**
 * Main Home Dashboard Screen Composable
 */
@Composable
fun DashboardHomeScreen(
    currentUser: User,
    onUserChanged: (User) -> Unit,
    activePortal: String,
    onPortalSelected: (String) -> Unit,
    activeSosAlerts: List<SosIncidentAlert>,
    onAcknowledgeSos: (String) -> Unit,
    onNavigateTab: (String) -> Unit,
    onLogout: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Floating SOS Banner (Renders ONLY when live active SOS exists)
        FloatingSosBanner(
            activeSosAlerts = activeSosAlerts,
            currentUser = currentUser,
            onAcknowledge = onAcknowledgeSos
        )

        // User Profile Hero Card
        UserProfileHeroCard(
            currentUser = currentUser,
            onUserChanged = onUserChanged,
            activePortal = activePortal,
            onPortalSelected = onPortalSelected,
            onLogout = onLogout
        )

        when (activePortal) {
            "ADMIN" -> {
                // Executive Control Panel for Master Admin (VIKRAM DAS)
                // Operational Hub 2x2 Grid and Logs/Broadcasts Feed REMOVED as requested
                MasterAdminExecutiveAnalyticsView(activeSosAlerts = activeSosAlerts)
            }
            "MANAGER" -> {
                // Upper Manager Portal
                PublishBroadcastCardSection(currentUser = currentUser)
                OperationalHubGrid(onNavigate = onNavigateTab)
                LogsAndBroadcastsFeedSection()
            }
            else -> {
                // Regular Employee Portal
                OperationalHubGrid(onNavigate = onNavigateTab)
                LogsAndBroadcastsFeedSection()
            }
        }
    }
}

/**
 * Upper Manager Broadcast Announcement Card Component
 */
@Composable
fun PublishBroadcastCardSection(currentUser: User) {
    val context = LocalContext.current
    var titleInput by remember { mutableStateOf("") }
    var messageInput by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf("General Info") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Campaign,
                    contentDescription = null,
                    tint = Color(0xFF2563EB),
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "PUBLISH BROADCAST ANNOUNCEMENT",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    letterSpacing = 0.5.sp
                )
            }

            OutlinedTextField(
                value = titleInput,
                onValueChange = { titleInput = it },
                label = { Text("Announcement Title", fontSize = 12.sp) },
                placeholder = { Text("e.g. Shift B Maintenance Notice", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF8FAFC),
                    unfocusedContainerColor = Color(0xFFF8FAFC)
                )
            )

            OutlinedTextField(
                value = messageInput,
                onValueChange = { messageInput = it },
                label = { Text("Message Body", fontSize = 12.sp) },
                placeholder = { Text("Type announcement details for active workforce devices...", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF8FAFC),
                    unfocusedContainerColor = Color(0xFFF8FAFC)
                )
            )

            Text("Priority Tag", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("General Info", "Maintenance", "Emergency Urgent").forEach { tag ->
                    val isSelected = selectedPriority == tag
                    val chipBg = if (isSelected) {
                        when (tag) {
                            "Emergency Urgent" -> Color(0xFFEF4444)
                            "Maintenance" -> Color(0xFFF59E0B)
                            else -> Color(0xFF2563EB)
                        }
                    } else Color(0xFFF1F5F9)

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedPriority = tag },
                        color = chipBg,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = tag,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color(0xFF64748B),
                            modifier = Modifier.padding(vertical = 8.dp),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (titleInput.isBlank() || messageInput.isBlank()) {
                        Toast.makeText(context, "Please enter title and message body.", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    CentralHubRepository.publishBroadcast(
                        title = titleInput.trim(),
                        messageContent = messageInput.trim(),
                        priorityTag = selectedPriority,
                        publisherName = currentUser.name,
                        context = context
                    ) { _, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        titleInput = ""
                        messageInput = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A2540)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Publish Broadcast", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Master Admin Executive Control Panel with Real-Time Visual Charts and KPI Metrics
 */
@Composable
fun MasterAdminExecutiveAnalyticsView(
    activeSosAlerts: List<SosIncidentAlert>
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "EXECUTIVE COMMAND & ANALYTICS DESK",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B),
            letterSpacing = 0.5.sp
        )

        // A. Top KPI Metric Summary Cards (2x2 Grid Layout)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 1: Total Active Strength
                ExecutiveKpiCard(
                    modifier = Modifier.weight(1f),
                    title = "ACTIVE STRENGTH",
                    value = "1,420 / 1,500",
                    subtitle = "94% Attendance Today",
                    accentColor = Color(0xFF10B981),
                    icon = Icons.Default.People
                )

                // Card 2: Workers on Leave
                ExecutiveKpiCard(
                    modifier = Modifier.weight(1f),
                    title = "WORKERS ON LEAVE",
                    value = "48 Approved",
                    subtitle = "48 Approved Leaves Today",
                    accentColor = Color(0xFFF59E0B),
                    icon = Icons.Default.DateRange
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 3: Active Township Requests
                ExecutiveKpiCard(
                    modifier = Modifier.weight(1f),
                    title = "TOWNSHIP REQUESTS",
                    value = "12 Pending",
                    subtitle = "12 Pending Allotments",
                    accentColor = Color(0xFF3B82F6),
                    icon = Icons.Default.Home
                )

                // Card 4: Unresolved Grievances
                ExecutiveKpiCard(
                    modifier = Modifier.weight(1f),
                    title = "GRIEVANCES",
                    value = "3 Escalations",
                    subtitle = "3 Unresolved Escalations",
                    accentColor = Color(0xFFEF4444),
                    icon = Icons.Default.ReportProblem
                )
            }
        }

        // B. Visual Progress & Analytics Charts

        // Chart 1: Daily Attendance & Workforce Strength Chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "DAILY ATTENDANCE & WORKFORCE DISTRIBUTION",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text("1,500 TOTAL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                }

                // Stacked Multi-Segment Progress Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(0.94f)
                            .background(Color(0xFF10B981))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(0.032f)
                            .background(Color(0xFFF59E0B))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(0.028f)
                            .background(Color(0xFFEF4444))
                    )
                }

                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegendItem(color = Color(0xFF10B981), label = "Present (94%)")
                    LegendItem(color = Color(0xFFF59E0B), label = "On Leave (3%)")
                    LegendItem(color = Color(0xFFEF4444), label = "Absent (3%)")
                }
            }
        }

        // Chart 2: Shift Distribution & Plant Sector Analytics
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "SHIFT DISTRIBUTION & PLANT SECTOR ANALYTICS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )

                SectorHeadcountBar("Smelter Plant", 620, 1500, Color(0xFF2563EB))
                SectorHeadcountBar("Bauxite Mines", 500, 1500, Color(0xFF0D9488))
                SectorHeadcountBar("Refinery", 300, 1500, Color(0xFF8B5CF6))
                SectorHeadcountBar("Corporate & Logistics", 80, 1500, Color(0xFF64748B))
            }
        }

        // Chart 3: Live Safety & Escalation Status Gauge
        val activeSosCount = activeSosAlerts.count { it.status == "ACTIVE" }
        val activeSos = activeSosAlerts.firstOrNull { it.status == "ACTIVE" }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (activeSosCount > 0) Color(0xFFFEF2F2) else Color(0xFFF0FDF4)
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            border = BorderStroke(
                1.dp,
                if (activeSosCount > 0) Color(0xFFFCA5A5) else Color(0xFFBBF7D0)
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (activeSosCount > 0) Color(0xFFDC2626) else Color(0xFF10B981)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (activeSosCount > 0) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (activeSosCount > 0) "$activeSosCount ACTIVE SOS SIGNALS LOGGED" else "0 Active SOS Signals",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = if (activeSosCount > 0) Color(0xFF991B1B) else Color(0xFF065F46)
                    )
                    Text(
                        text = if (activeSos != null)
                            "Distress: ${activeSos.userName} (${activeSos.locationName})"
                        else
                            "Green Shield State • All Systems Safe & Clear",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (activeSosCount > 0) Color(0xFFB91C1C) else Color(0xFF047857)
                    )
                }
            }
        }
    }
}

@Composable
fun ExecutiveKpiCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    icon: ImageVector
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }

            Text(
                title,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B),
                letterSpacing = 0.5.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF0F172A),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                subtitle,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = accentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SectorHeadcountBar(
    sectorName: String,
    count: Int,
    total: Int,
    barColor: Color
) {
    val fraction = count.toFloat() / total.toFloat()
    val percentage = (fraction * 100).toInt()

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(sectorName, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF334155))
            Text("$count headcount ($percentage%)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = barColor)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFF1F5F9))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .clip(RoundedCornerShape(4.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Color(0xFF64748B))
    }
}

/**
 * Reusable Status Pill Badge Component
 */
@Composable
fun StatusBadge(status: String) {
    val displayStatus = when (status.uppercase()) {
        "PENDING_MANAGER_APPROVAL" -> "PENDING MANAGER APPROVAL"
        "PENDING_ADMIN_APPROVAL" -> "PENDING ADMIN APPROVAL"
        "UNDER_MASTER_ADMIN_REVIEW" -> "UNDER MASTER ADMIN REVIEW"
        "PENDING_MASTER_ADMIN_APPROVAL" -> "UNDER MASTER ADMIN REVIEW"
        "APPROVED_AND_ALLOTTED", "ALLOTTED" -> "APPROVED - Unit Allotted"
        "REJECTED" -> "REJECTED"
        else -> status.replace("_", " ")
    }
    val (bgColor, textColor) = when (status.uppercase()) {
        "PRESENT", "APPROVED", "RESOLVED", "ALLOTTED", "APPROVED_AND_ALLOTTED" -> Color(0xFFECFDF5) to Color(0xFF047857)
        "PENDING", "IN_REVIEW", "IN REVIEW", "RESPONDING", "UNDER_MASTER_ADMIN_REVIEW", "PENDING_MASTER_ADMIN_APPROVAL", "PENDING_MANAGER_APPROVAL", "PENDING_ADMIN_APPROVAL" -> Color(0xFFFFFBEB) to Color(0xFFB45309)
        "SUBMITTED" -> Color(0xFFE0F2FE) to Color(0xFF0369A1)
        "IN_PROGRESS", "IN PROGRESS" -> Color(0xFFEFF6FF) to Color(0xFF1D4ED8)
        "ACTIVE", "REJECTED", "ABSENT", "DISMISSED" -> Color(0xFFFEF2F2) to Color(0xFFB91C1C)
        else -> Color(0xFFF1F5F9) to Color(0xFF475569)
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.2f))
    ) {
        Text(
            text = displayStatus,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

// ==========================================
// A. ATTENDANCE MODULE COMPOSABLES
// ==========================================

@Composable
fun AttendanceModuleView(
    activePortal: String,
    currentUser: User,
    attendanceLogs: List<AttendanceLog>,
    systemPolicy: SystemPolicyConfig
) {
    val context = LocalContext.current
    var isProcessing by remember { mutableStateOf(false) }
    var showRegularizationDialog by remember { mutableStateOf<AttendanceLog?>(null) }
    var regReasonInput by remember { mutableStateOf("") }

    // Regularization Dialog
    showRegularizationDialog?.let { log ->
        AlertDialog(
            onDismissRequest = { showRegularizationDialog = null },
            title = { Text("Apply for Attendance Regularization", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Record: ${log.type} on ${SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(log.timestamp))}",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                    OutlinedTextField(
                        value = regReasonInput,
                        onValueChange = { regReasonInput = it },
                        label = { Text("Reason for Missed/Erroneous Punch") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = Color(0xFF2563EB),
                            unfocusedBorderColor = Color(0xFFCBD5E1)
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = regReasonInput.isNotBlank() && !isProcessing,
                    onClick = {
                        isProcessing = true
                        CentralHubRepository.submitRegularization(log.id, regReasonInput) { success, msg ->
                            isProcessing = false
                            showRegularizationDialog = null
                            regReasonInput = ""
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (isProcessing) CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Submit Request", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRegularizationDialog = null }) { Text("Cancel", color = Color(0xFF64748B)) }
            }
        )
    }

    when (activePortal) {
        "EMPLOYEE" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. One-Tap Punch In / Out Interactive Card with Subtle Gradient
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFF0F9FF), Color(0xFFF8FAFC))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "EMPLOYEE ATTENDANCE CLOCK",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E3A8A),
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Punch In Button (Emerald Gradient)
                                Button(
                                    enabled = !isProcessing,
                                    onClick = {
                                        isProcessing = true
                                        CentralHubRepository.punchAttendance(currentUser.uid, currentUser.name, currentUser.department, "PUNCH_IN") { success, msg ->
                                            isProcessing = false
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(Color(0xFF10B981), Color(0xFF059669))
                                            )
                                        ),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("PUNCH IN", fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 13.sp)
                                    }
                                }

                                // Punch Out Button (Coral Red Gradient)
                                Button(
                                    enabled = !isProcessing,
                                    onClick = {
                                        isProcessing = true
                                        CentralHubRepository.punchAttendance(currentUser.uid, currentUser.name, currentUser.department, "PUNCH_OUT") { success, msg ->
                                            isProcessing = false
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(Color(0xFFEF4444), Color(0xFFDC2626))
                                            )
                                        ),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Default.Cancel, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("PUNCH OUT", fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 13.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Geofence Badge Tag with Green Pulse Indicator
                            Surface(
                                color = Color(0xFFECFDF5),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, Color(0xFFA7F3D0))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF10B981))
                                    )
                                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = Color(0xFF047857), modifier = Modifier.size(14.dp))
                                    Text("GPS Geofence Verified: Angul Sector 1 - Gate A", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF047857))
                                }
                            }
                        }
                    }
                }

                // 2. Daily Punch Logs & History
                Text("DAILY HOURS LOG & PUNCH HISTORY", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 0.5.sp)

                val myLogs = attendanceLogs.filter { it.uid == currentUser.uid || it.uid == "E101" }
                if (myLogs.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Text("No punch records found for today.", fontSize = 12.sp, color = Color(0xFF64748B), modifier = Modifier.padding(16.dp))
                    }
                } else {
                    myLogs.forEach { log ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(log.type, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
                                        StatusBadge(status = log.status)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(SimpleDateFormat("MMM dd, yyyy • HH:mm:ss", Locale.getDefault()).format(Date(log.timestamp)), fontSize = 11.sp, color = Color(0xFF64748B))
                                    Text(log.geofenceLocation, fontSize = 10.sp, color = Color(0xFF94A3B8))
                                }

                                if (!log.regularizationRequested) {
                                    OutlinedButton(
                                        onClick = { showRegularizationDialog = log },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        border = BorderStroke(1.dp, Color(0xFF2563EB))
                                    ) {
                                        Text("Regularize", fontSize = 11.sp, color = Color(0xFF2563EB), fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    StatusBadge(status = "Reg: ${log.regularizationStatus}")
                                }
                            }
                        }
                    }
                }
            }
        }

        "MANAGER" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("UPPER MANAGER - TEAM ATTENDANCE FEED", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))

                // Regularization Review Inbox
                val pendingRegs = attendanceLogs.filter { it.regularizationRequested && it.regularizationStatus == "PENDING" }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, Color(0xFFFCD34D))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pending Regularization Reviews (${pendingRegs.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF92400E))
                        }

                        if (pendingRegs.isEmpty()) {
                            Text("No pending regularization requests from team.", fontSize = 12.sp, color = Color(0xFF78350F))
                        } else {
                            pendingRegs.forEach { log ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.White, RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${log.userName} (${log.department})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
                                        Text("Reason: ${log.regularizationReason}", fontSize = 11.sp, color = Color(0xFF64748B))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = {
                                                CentralHubRepository.reviewRegularization(log.id, true, "Approved by Manager") { _, msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("Approve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Button(
                                            onClick = {
                                                CentralHubRepository.reviewRegularization(log.id, false, "Rejected by Manager") { _, msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("Reject", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Live Team Status Feed
                Text("LIVE TEAM STATUS FEED", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 0.5.sp)

                attendanceLogs.forEach { log ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(log.userName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
                                Text("${log.department} • ${log.type}", fontSize = 11.sp, color = Color(0xFF64748B))
                                Text(SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(log.timestamp)), fontSize = 10.sp, color = Color(0xFF94A3B8))
                            }
                            StatusBadge(status = log.status)
                        }
                    }
                }
            }
        }

        "ADMIN" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("MASTER ADMIN - COMPANY ATTENDANCE DASHBOARD", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))

                // Macro KPIs
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Active Workforce", fontSize = 10.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
                            Text("94.2%", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFF1D4ED8))
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Late Punch Rate", fontSize = 10.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
                            Text("2.8%", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFFB91C1C))
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Total On-site", fontSize = 10.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
                            Text("${attendanceLogs.size + 1420}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFF047857))
                        }
                    }
                }

                // Shift Policy Configuration Card
                var graceMin by remember { mutableStateOf(systemPolicy.gracePeriodMinutes.toString()) }
                var lateCutoff by remember { mutableStateOf(systemPolicy.lateThresholdTime) }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("SHIFT POLICY CONFIGURATION", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1E293B), letterSpacing = 0.5.sp)

                        OutlinedTextField(
                            value = graceMin,
                            onValueChange = { graceMin = it },
                            label = { Text("Grace Period (Minutes)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null, tint = Color(0xFF2563EB)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFF8FAFC),
                                unfocusedContainerColor = Color(0xFFF8FAFC),
                                focusedBorderColor = Color(0xFF2563EB),
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )

                        OutlinedTextField(
                            value = lateCutoff,
                            onValueChange = { lateCutoff = it },
                            label = { Text("Late Threshold Cutoff Time") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFF2563EB)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFF8FAFC),
                                unfocusedContainerColor = Color(0xFFF8FAFC),
                                focusedBorderColor = Color(0xFF2563EB),
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )

                        Button(
                            onClick = {
                                CentralHubRepository.updateShiftPolicy(graceMin.toIntOrNull() ?: 15, lateCutoff, 8) { _, msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Save Policy Rules", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// B. LEAVE PORTAL COMPOSABLES
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeavePortalView(
    activePortal: String,
    currentUser: User,
    leaveRequests: List<LeaveRequest>
) {
    val context = LocalContext.current
    val enterpriseLeaveCategories = remember {
        listOf(
            "Casual Leave (CL)",
            "Sick / Medical Leave (SL)",
            "Earned / Privilege Leave (EL/PL)",
            "Duty Leave / On Official Duty (OD)",
            "Maternity / Paternity Leave",
            "Compensatory Off (Comp-Off)",
            "Bereavement Leave"
        )
    }
    var leaveType by remember { mutableStateOf(enterpriseLeaveCategories.first()) }
    var leaveTypeExpanded by remember { mutableStateOf(false) }

    // Date Picker States
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    var startDateMillis by remember { mutableStateOf<Long?>(System.currentTimeMillis() + 86400000L) }
    var endDateMillis by remember { mutableStateOf<Long?>(System.currentTimeMillis() + 86400000L * 3) }

    val dateSdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply { timeZone = TimeZone.getTimeZone("UTC") } }
    val startDateStr = remember(startDateMillis) { startDateMillis?.let { dateSdf.format(Date(it)) } ?: "2026-07-28" }
    val endDateStr = remember(endDateMillis) { endDateMillis?.let { dateSdf.format(Date(it)) } ?: "2026-07-30" }

    val totalDays = remember(startDateMillis, endDateMillis) {
        if (startDateMillis != null && endDateMillis != null) {
            val diff = endDateMillis!! - startDateMillis!!
            val days = (diff / (1000 * 60 * 60 * 24)).toInt() + 1
            if (days < 1) 1 else days
        } else 1
    }

    var reason by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    var managerSelectedTab by remember { mutableIntStateOf(0) } // 0: Apply for Leave, 1: Team Approval Inbox

    // Calendar Modal Dialogs
    if (showStartDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = startDateMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        startDateMillis = millis
                        if (endDateMillis == null || endDateMillis!! < millis) {
                            endDateMillis = millis
                        }
                    }
                    showStartDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showEndDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = endDateMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        endDateMillis = millis
                        if (startDateMillis == null || startDateMillis!! > millis) {
                            startDateMillis = millis
                        }
                    }
                    showEndDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        when (activePortal) {
            "ADMIN" -> {
                // ==========================================
                // MASTER ADMIN PORTAL LEAVE SCREEN
                // NO quota cards, NO application forms
                // Full-width vertical layout
                // ==========================================

                // 1. SECTION 1 (TOP): MASTER ADMIN - LEAVE APPROVAL INBOX
                Text(
                    "MASTER ADMIN - LEAVE APPROVAL INBOX",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                val pendingForAdmin = leaveRequests.filter { it.status == "PENDING_ADMIN_APPROVAL" }
                if (pendingForAdmin.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(36.dp))
                            Text("No Pending Manager Leave Requests", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B), textAlign = TextAlign.Center)
                            Text("All upper manager leave applications have been reviewed.", fontSize = 12.sp, color = Color(0xFF64748B), textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    pendingForAdmin.forEach { req ->
                        var comment by remember { mutableStateOf("") }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("${req.userName} (${req.uid})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
                                    StatusBadge(status = req.status)
                                }
                                Surface(color = Color(0xFFEFF6FF), shape = RoundedCornerShape(8.dp)) {
                                    Text("Role: Upper Manager (${req.department})", fontSize = 10.sp, color = Color(0xFF1D4ED8), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                                Text("${req.leaveType}: ${req.startDate} to ${req.endDate} (${req.totalDays} Days)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2563EB))
                                Text("Reason: ${req.reason}", fontSize = 12.sp, color = Color(0xFF334155))

                                OutlinedTextField(
                                    value = comment,
                                    onValueChange = { comment = it },
                                    label = { Text("Master Admin Approval Note / Justification") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFFF8FAFC),
                                        unfocusedContainerColor = Color(0xFFF8FAFC),
                                        focusedBorderColor = Color(0xFF2563EB),
                                        unfocusedBorderColor = Color(0xFFCBD5E1)
                                    )
                                )

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            CentralHubRepository.reviewLeaveRequest(req.id, true, comment, reviewerRole = "Master Admin", executiveOverride = true) { _, msg ->
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Approve", fontWeight = FontWeight.Bold) }

                                    Button(
                                        onClick = {
                                            CentralHubRepository.reviewLeaveRequest(req.id, false, comment, reviewerRole = "Master Admin", executiveOverride = true) { _, msg ->
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Reject", fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // 2. SECTION 2 (BOTTOM): ENTERPRISE LEAVE AUDIT LOG
                Text(
                    "ENTERPRISE LEAVE AUDIT LOG",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B),
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                val processedLeaves = leaveRequests.filter { it.status == "APPROVED" || it.status == "REJECTED" }
                if (processedLeaves.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Text("No processed enterprise leave records in system database.", fontSize = 12.sp, color = Color(0xFF64748B), modifier = Modifier.padding(16.dp))
                    }
                } else {
                    processedLeaves.forEach { req ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("${req.userName} (${req.uid})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
                                    StatusBadge(status = req.status)
                                }
                                Text("${req.leaveType} | ${req.startDate} to ${req.endDate} (${req.totalDays} Days)", fontSize = 11.sp, color = Color(0xFF64748B))
                                Text("Reason: ${req.reason}", fontSize = 11.sp, color = Color(0xFF334155))
                                if (req.managerComment.isNotBlank()) {
                                    Text("Note: ${req.managerComment}", fontSize = 11.sp, color = Color(0xFF2563EB), fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }

            "MANAGER" -> {
                // ==========================================
                // UPPER MANAGER PORTAL LEAVE SCREEN
                // Tab 1: "Apply for Leave" (Manager personal leaves)
                // Tab 2: "Team Approval Inbox" (Direct reports)
                // ==========================================
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFFF1F5F9),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = { managerSelectedTab = 0 },
                            color = if (managerSelectedTab == 0) Color(0xFF2563EB) else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.AddCircleOutline,
                                    contentDescription = null,
                                    tint = if (managerSelectedTab == 0) Color.White else Color(0xFF64748B),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Apply for Leave",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (managerSelectedTab == 0) Color.White else Color(0xFF64748B)
                                )
                            }
                        }

                        Surface(
                            onClick = { managerSelectedTab = 1 },
                            color = if (managerSelectedTab == 1) Color(0xFF2563EB) else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Inbox,
                                    contentDescription = null,
                                    tint = if (managerSelectedTab == 1) Color.White else Color(0xFF64748B),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Team Approval Inbox",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (managerSelectedTab == 1) Color.White else Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }

                when (managerSelectedTab) {
                    0 -> {
                        // TAB 1: APPLY FOR LEAVE (Manager Personal Leave -> Routes to Master Admin)
                        LeaveQuotaHeaderCards()
                        ApplyForLeaveFormCard(
                            leaveType = leaveType,
                            onLeaveTypeChange = { leaveType = it },
                            leaveTypeExpanded = leaveTypeExpanded,
                            onExpandedChange = { leaveTypeExpanded = it },
                            enterpriseLeaveCategories = enterpriseLeaveCategories,
                            startDateStr = startDateStr,
                            endDateStr = endDateStr,
                            totalDays = totalDays,
                            reason = reason,
                            onReasonChange = { reason = it },
                            isSubmitting = isSubmitting,
                            isUpperManagerSubmission = true,
                            onShowStartDatePicker = { showStartDatePicker = true },
                            onShowEndDatePicker = { showEndDatePicker = true },
                            onSubmit = {
                                isSubmitting = true
                                CentralHubRepository.submitLeaveRequest(
                                    uid = currentUser.uid,
                                    userName = currentUser.name,
                                    department = currentUser.department,
                                    leaveType = leaveType,
                                    startDate = startDateStr,
                                    endDate = endDateStr,
                                    totalDays = totalDays,
                                    reason = reason,
                                    isUpperManager = true,
                                    employeeManagerId = "M201"
                                ) { _, msg ->
                                    isSubmitting = false
                                    reason = ""
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            }
                        )

                        // Manager Personal Leave Applications Tracker
                        Text("MY MANAGER LEAVE APPLICATIONS & TRACKER", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 0.5.sp)
                        val myManagerRequests = leaveRequests.filter { it.uid == currentUser.uid || it.applicantRole == "MANAGER" }
                        if (myManagerRequests.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Text("No manager leave applications submitted.", fontSize = 12.sp, color = Color(0xFF64748B), modifier = Modifier.padding(16.dp))
                            }
                        } else {
                            myManagerRequests.forEach { req ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(req.leaveType, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
                                            StatusBadge(status = req.status)
                                        }
                                        Text("Dates: ${req.startDate} to ${req.endDate} (${req.totalDays} Days)", fontSize = 11.sp, color = Color(0xFF64748B))
                                        Text("Reason: ${req.reason}", fontSize = 11.sp, color = Color(0xFF334155))
                                        
                                        Surface(color = Color(0xFFECFDF5), shape = RoundedCornerShape(8.dp)) {
                                            Text("Route: Master Admin Portal", fontSize = 10.sp, color = Color(0xFF047857), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                        }

                                        if (req.managerComment.isNotBlank()) {
                                            Surface(
                                                color = if (req.status == "APPROVED") Color(0xFFECFDF5) else Color(0xFFFEF2F2),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.padding(top = 4.dp)
                                            ) {
                                                Text(
                                                    "Master Admin Note: ${req.managerComment}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (req.status == "APPROVED") Color(0xFF047857) else Color(0xFFB91C1C),
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // TAB 2: TEAM APPROVAL INBOX (Direct reports)
                        Text("UPPER MANAGER - TEAM APPROVAL INBOX", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B), letterSpacing = 0.5.sp)
                        val pendingForManager = leaveRequests.filter { it.status == "PENDING_MANAGER_APPROVAL" }
                        if (pendingForManager.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Inbox, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(36.dp))
                                    Text("No Pending Employee Leave Requests", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B), textAlign = TextAlign.Center)
                                    Text("All employee leave applications assigned to your manager desk have been reviewed.", fontSize = 12.sp, color = Color(0xFF64748B), textAlign = TextAlign.Center)
                                }
                            }
                        } else {
                            pendingForManager.forEach { req ->
                                var comment by remember { mutableStateOf("") }
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("${req.userName} (${req.uid})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
                                            StatusBadge(status = req.status)
                                        }
                                        Text("Department: ${req.department}", fontSize = 11.sp, color = Color(0xFF64748B))
                                        Text("${req.leaveType}: ${req.startDate} to ${req.endDate} (${req.totalDays} Days)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2563EB))
                                        Text("Reason: ${req.reason}", fontSize = 12.sp, color = Color(0xFF334155))

                                        OutlinedTextField(
                                            value = comment,
                                            onValueChange = { comment = it },
                                            label = { Text("Manager Approval Note / Justification") },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedContainerColor = Color(0xFFF8FAFC),
                                                unfocusedContainerColor = Color(0xFFF8FAFC),
                                                focusedBorderColor = Color(0xFF2563EB),
                                                unfocusedBorderColor = Color(0xFFCBD5E1)
                                            )
                                        )

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = {
                                                    CentralHubRepository.reviewLeaveRequest(req.id, true, comment, reviewerRole = "Upper Manager") { _, msg ->
                                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Approve", fontWeight = FontWeight.Bold) }

                                            Button(
                                                onClick = {
                                                    CentralHubRepository.reviewLeaveRequest(req.id, false, comment, reviewerRole = "Upper Manager") { _, msg ->
                                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Reject", fontWeight = FontWeight.Bold) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                // ==========================================
                // EMPLOYEE PORTAL LEAVE SCREEN (DEFAULT)
                // 1. Quota Balances
                // 2. Apply for Leave Form
                // 3. My Leave Status Tracker
                // ==========================================
                LeaveQuotaHeaderCards()
                ApplyForLeaveFormCard(
                    leaveType = leaveType,
                    onLeaveTypeChange = { leaveType = it },
                    leaveTypeExpanded = leaveTypeExpanded,
                    onExpandedChange = { leaveTypeExpanded = it },
                    enterpriseLeaveCategories = enterpriseLeaveCategories,
                    startDateStr = startDateStr,
                    endDateStr = endDateStr,
                    totalDays = totalDays,
                    reason = reason,
                    onReasonChange = { reason = it },
                    isSubmitting = isSubmitting,
                    isUpperManagerSubmission = false,
                    onShowStartDatePicker = { showStartDatePicker = true },
                    onShowEndDatePicker = { showEndDatePicker = true },
                    onSubmit = {
                        isSubmitting = true
                        CentralHubRepository.submitLeaveRequest(
                            uid = currentUser.uid,
                            userName = currentUser.name,
                            department = currentUser.department,
                            leaveType = leaveType,
                            startDate = startDateStr,
                            endDate = endDateStr,
                            totalDays = totalDays,
                            reason = reason,
                            isUpperManager = false,
                            employeeManagerId = "M201"
                        ) { _, msg ->
                            isSubmitting = false
                            reason = ""
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                    }
                )

                // 3. My Leave Status Tracker
                Text("MY LEAVE STATUS TRACKER", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 0.5.sp)
                val myRequests = leaveRequests.filter { it.uid == currentUser.uid }
                if (myRequests.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Text("No leave applications submitted yet.", fontSize = 12.sp, color = Color(0xFF64748B), modifier = Modifier.padding(16.dp))
                    }
                } else {
                    myRequests.forEach { req ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(req.leaveType, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
                                    StatusBadge(status = req.status)
                                }
                                Text("Dates: ${req.startDate} to ${req.endDate} (${req.totalDays} Days)", fontSize = 11.sp, color = Color(0xFF64748B))
                                Text("Reason: ${req.reason}", fontSize = 11.sp, color = Color(0xFF334155))
                                
                                Surface(color = Color(0xFFEFF6FF), shape = RoundedCornerShape(8.dp)) {
                                    Text("Route: Upper Manager Inbox", fontSize = 10.sp, color = Color(0xFF1D4ED8), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }

                                if (req.managerComment.isNotBlank()) {
                                    Surface(
                                        color = if (req.status == "APPROVED") Color(0xFFECFDF5) else Color(0xFFFEF2F2),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        Text(
                                            "Approver Note: ${req.managerComment}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (req.status == "APPROVED") Color(0xFF047857) else Color(0xFFB91C1C),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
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
private fun LeaveQuotaHeaderCards() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Text("LEAVE QUOTA BALANCES", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 0.5.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, Color(0xFFA7F3D0))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Casual Leave", fontSize = 10.sp, color = Color(0xFF047857), fontWeight = FontWeight.Bold)
                    Text("10 / 12 Left", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF065F46))
                    LinearProgressIndicator(
                        progress = { 10f / 12f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFF10B981),
                        trackColor = Color(0xFFD1FAE5)
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, Color(0xFFFDE68A))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Sick Leave", fontSize = 10.sp, color = Color(0xFFB45309), fontWeight = FontWeight.Bold)
                    Text("8 / 10 Left", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF92400E))
                    LinearProgressIndicator(
                        progress = { 8f / 10f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFFF59E0B),
                        trackColor = Color(0xFFFEF3C7)
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, Color(0xFFBFDBFE))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Earned Leave", fontSize = 10.sp, color = Color(0xFF1D4ED8), fontWeight = FontWeight.Bold)
                    Text("20 / 20 Left", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E40AF))
                    LinearProgressIndicator(
                        progress = { 1f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFF2563EB),
                        trackColor = Color(0xFFDBEAFE)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ApplyForLeaveFormCard(
    leaveType: String,
    onLeaveTypeChange: (String) -> Unit,
    leaveTypeExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    enterpriseLeaveCategories: List<String>,
    startDateStr: String,
    endDateStr: String,
    totalDays: Int,
    reason: String,
    onReasonChange: (String) -> Unit,
    isSubmitting: Boolean,
    isUpperManagerSubmission: Boolean,
    onShowStartDatePicker: () -> Unit,
    onShowEndDatePicker: () -> Unit,
    onSubmit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("APPLY FOR LEAVE", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B), letterSpacing = 0.5.sp)

            Surface(
                color = if (isUpperManagerSubmission) Color(0xFFF0FDF4) else Color(0xFFEFF6FF),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, if (isUpperManagerSubmission) Color(0xFFBBF7D0) else Color(0xFFBFDBFE))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        if (isUpperManagerSubmission) Icons.Default.AdminPanelSettings else Icons.Default.Badge,
                        contentDescription = null,
                        tint = if (isUpperManagerSubmission) Color(0xFF16A34A) else Color(0xFF2563EB),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isUpperManagerSubmission) "Executive / Manager Application (Routes to Admin)" else "Employee Leave Application (Routes to Manager)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isUpperManagerSubmission) Color(0xFF15803D) else Color(0xFF1D4ED8)
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = leaveType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Leave Category") },
                    leadingIcon = { Icon(Icons.Default.Category, contentDescription = null, tint = Color(0xFF2563EB)) },
                    trailingIcon = {
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            modifier = Modifier.clickable { onExpandedChange(true) }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onExpandedChange(true) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF8FAFC),
                        unfocusedContainerColor = Color(0xFFF8FAFC),
                        focusedBorderColor = Color(0xFF2563EB),
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    )
                )
                DropdownMenu(
                    expanded = leaveTypeExpanded,
                    onDismissRequest = { onExpandedChange(false) }
                ) {
                    enterpriseLeaveCategories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category, fontSize = 13.sp) },
                            onClick = {
                                onLeaveTypeChange(category)
                                onExpandedChange(false)
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                enterpriseLeaveCategories.take(3).forEach { cat ->
                    val isSelected = leaveType == cat
                    Surface(
                        onClick = { onLeaveTypeChange(cat) },
                        color = if (isSelected) Color(0xFF2563EB) else Color(0xFFF1F5F9),
                        shape = RoundedCornerShape(16.dp),
                        border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFCBD5E1))
                    ) {
                        Text(
                            text = cat.split(" ").first(),
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else Color(0xFF475569),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = startDateStr,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Start Date") },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = Color(0xFF2563EB)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onShowStartDatePicker() },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = Color(0xFF2563EB),
                            unfocusedBorderColor = Color(0xFFCBD5E1)
                        )
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { onShowStartDatePicker() }
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = endDateStr,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("End Date") },
                        leadingIcon = { Icon(Icons.Default.Event, contentDescription = null, tint = Color(0xFF2563EB)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onShowEndDatePicker() },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = Color(0xFF2563EB),
                            unfocusedBorderColor = Color(0xFFCBD5E1)
                        )
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { onShowEndDatePicker() }
                    )
                }
            }

            Surface(
                color = Color(0xFFEFF6FF),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFBFDBFE))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(16.dp))
                        Text("Calculated Leave Duration", fontSize = 11.sp, color = Color(0xFF1E293B), fontWeight = FontWeight.Medium)
                    }
                    Text(
                        text = "Duration: $totalDays Day${if (totalDays > 1) "s" else ""}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D4ED8)
                    )
                }
            }

            OutlinedTextField(
                value = reason,
                onValueChange = onReasonChange,
                label = { Text("Reason for Leave") },
                placeholder = { Text("Specify business or personal reason...") },
                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF2563EB)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF8FAFC),
                    unfocusedContainerColor = Color(0xFFF8FAFC),
                    focusedBorderColor = Color(0xFF2563EB),
                    unfocusedBorderColor = Color(0xFFCBD5E1)
                )
            )

            Button(
                enabled = reason.isNotBlank() && !isSubmitting,
                onClick = onSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("Submit Leave Application", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

// ==========================================
// C. EMERGENCY SOS PORTAL COMPOSABLES
// ==========================================

@Composable
fun LocationTrackerMapCard(
    locationName: String = "Bauxite Refinery - Sector C3",
    gpsCoordinates: String = "20.8415° N, 85.1524° E"
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0F172A))
            .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = Math.min(size.width, size.height) / 2.2f

            drawCircle(
                color = Color(0xFF334155),
                radius = maxRadius * 0.35f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = Color(0xFF334155),
                radius = maxRadius * 0.7f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = Color(0xFF334155),
                radius = maxRadius,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            drawLine(
                color = Color(0xFF1E293B),
                start = Offset(0f, center.y),
                end = Offset(size.width, center.y),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = Color(0xFF1E293B),
                start = Offset(center.x, 0f),
                end = Offset(center.x, size.height),
                strokeWidth = 1.dp.toPx()
            )

            drawCircle(
                color = Color(0xFFEF4444).copy(alpha = 0.25f),
                radius = 24.dp.toPx(),
                center = center
            )
            drawCircle(
                color = Color(0xFFEF4444).copy(alpha = 0.5f),
                radius = 12.dp.toPx(),
                center = center
            )
            drawCircle(
                color = Color(0xFFEF4444),
                radius = 6.dp.toPx(),
                center = center
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .background(Color(0xFF1E293B).copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF10B981))
            )
            Text(
                "LIVE SATELLITE BEACON FEED",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8),
                letterSpacing = 0.5.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xFF0F172A).copy(alpha = 0.9f))
                    )
                )
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = locationName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "GPS COORDINATES: $gpsCoordinates",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF38BDF8),
                modifier = Modifier.padding(start = 22.dp),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EmergencySosPortalView(
    activePortal: String,
    currentUser: User,
    sosAlerts: List<SosIncidentAlert>
) {
    val context = LocalContext.current

    when (activePortal) {
        "EMPLOYEE" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    "EMERGENCY PANIC SYSTEM",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFDC2626),
                    letterSpacing = 1.sp
                )

                // High-Impact SOS Pulse Button
                val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                val pulseScale by infiniteTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = 1.22f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "pulseScale"
                )
                val pulseAlpha by infiniteTransition.animateFloat(
                    initialValue = 0.6f,
                    targetValue = 0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "pulseAlpha"
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    // Pulse Ring 2
                    Box(
                        modifier = Modifier
                            .size(190.dp)
                            .scale(pulseScale)
                            .alpha(pulseAlpha)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                    )

                    // Pulse Ring 1
                    Box(
                        modifier = Modifier
                            .size(170.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDC2626).copy(alpha = 0.3f))
                    )

                    // Main SOS Emergency Button
                    Surface(
                        onClick = {
                            CentralHubRepository.triggerSosAlert(
                                uid = currentUser.uid,
                                userName = currentUser.name,
                                department = currentUser.department,
                                locationName = "Bauxite Refinery - Sector C3",
                                context = context
                            ) { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier
                            .size(150.dp)
                            .shadow(12.dp, CircleShape),
                        shape = CircleShape,
                        color = Color.Transparent
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(Color(0xFFEF4444), Color(0xFF991B1B))
                                    )
                                )
                                .border(4.dp, Color(0xFFFCA5A5), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.NotificationsActive,
                                    contentDescription = "SOS Trigger",
                                    tint = Color.White,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("TAP TO SOS", fontWeight = FontWeight.Black, color = Color.White, fontSize = 15.sp, letterSpacing = 1.sp)
                            }
                        }
                    }
                }

                Text(
                    "Transmits high-priority emergency packet with live GPS position (Bauxite Refinery - Sector C3 | 20.8415° N, 85.1524° E) directly to Upper Manager & Master Admin devices.",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                // EMERGENCY CONTACT HELPLINES LIST CARDS
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("FACILITY EMERGENCY HELPLINES", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF64748B), letterSpacing = 0.5.sp)

                        listOf(
                            "Plant Security Desk" to "+91 6764 220100",
                            "NALCO Medical Hospital" to "+91 6764 220108",
                            "Fire Safety Command" to "+91 6764 220101"
                        ).forEach { (name, phone) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
                                    Text(phone, fontSize = 12.sp, color = Color(0xFF2563EB), fontWeight = FontWeight.SemiBold)
                                }
                                Surface(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                        context.startActivity(intent)
                                    },
                                    color = Color(0xFF10B981),
                                    shape = CircleShape,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Call, contentDescription = "Call", tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        "MANAGER" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "UPPER MANAGER - OPERATIONAL SOS RESPONSE DESK",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    letterSpacing = 0.5.sp
                )

                if (sosAlerts.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(48.dp))
                            Text("No Active SOS Emergency Alerts", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1E293B))
                            Text("All emergency distress signals have been handled and resolved.", fontSize = 12.sp, color = Color(0xFF64748B), textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    sosAlerts.forEach { alert ->
                        val isCritical = alert.status == "ACTIVE"
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = when (alert.status) {
                                    "ACTIVE" -> Color(0xFFFEF2F2)
                                    "RESOLVED" -> Color(0xFFF0FDF4)
                                    else -> Color.White
                                }
                            ),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            border = BorderStroke(
                                1.dp,
                                when (alert.status) {
                                    "ACTIVE" -> Color(0xFFFECACA)
                                    "RESOLVED" -> Color(0xFFBBF7D0)
                                    else -> Color(0xFFE2E8F0)
                                }
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                // Top Header Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f, fill = false),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = if (isCritical) Color(0xFFDC2626) else Color(0xFFD97706),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = if (isCritical) "CRITICAL SOS ALERT - WORKER IN DISTRESS" else "SOS INCIDENT AUDIT DESK",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                            color = if (isCritical) Color(0xFF991B1B) else Color(0xFF1E293B),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusBadge(status = alert.status)
                                }

                                // Metadata Block
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Worker: ${alert.userName} (${alert.department})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF1E293B),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Plant Sector: ${alert.locationName}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF475569),
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "GPS Coordinates: ${alert.gpsCoordinates}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF2563EB),
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Timestamp: ${SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(alert.timestamp))}",
                                        fontSize = 10.sp,
                                        color = Color(0xFF64748B),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Operational Controls
                                if (alert.status == "ACTIVE") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                CentralHubRepository.acknowledgeAndDispatchSos(alert.id, currentUser.name) { _, msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706), contentColor = Color.White),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Acknowledge & Dispatch Responder", fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
                                        }

                                        Button(
                                            onClick = {
                                                CentralHubRepository.resolveSosIncident(alert.id, "Resolved directly by Upper Manager on operational duty.") { _, msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.White),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Mark SOS Resolved", fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
                                        }
                                    }
                                } else if (alert.status == "RESPONDING") {
                                    var notes by remember { mutableStateOf("") }
                                    Text(
                                        text = "Responder team dispatched by ${alert.respondingManager.ifBlank { currentUser.name }}. En route to site.",
                                        fontSize = 12.sp,
                                        color = Color(0xFF1D4ED8),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    OutlinedTextField(
                                        value = notes,
                                        onValueChange = { notes = it },
                                        placeholder = { Text("Resolution Audit Notes", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color(0xFFF8FAFC),
                                            unfocusedContainerColor = Color(0xFFF8FAFC),
                                            focusedBorderColor = Color(0xFF2563EB),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        )
                                    )
                                    Button(
                                        onClick = {
                                            CentralHubRepository.resolveSosIncident(alert.id, notes.ifBlank { "Formally resolved by Upper Manager." }) { _, msg ->
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.White),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Mark SOS Resolved", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else if (alert.status == "RESOLVED") {
                                    if (alert.resolutionNotes.isNotBlank()) {
                                        Text(
                                            text = "Resolution Audit Note: ${alert.resolutionNotes}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF047857),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        "ADMIN" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "MASTER ADMIN - EXECUTIVE SOS COMMAND & LOCATION MONITOR",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    letterSpacing = 0.5.sp
                )

                if (sosAlerts.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(48.dp))
                            Text("No Active SOS Incidents Monitored", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1E293B))
                            Text("Central satellite radar feed is clear. Executive monitoring active.", fontSize = 12.sp, color = Color(0xFF64748B), textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    sosAlerts.forEach { alert ->
                        val managerName = alert.respondingManager.ifBlank { "Upper Manager" }
                        val statusTagText = when (alert.status) {
                            "ACTIVE" -> "STATUS: PENDING MANAGER DISPATCH"
                            "RESPONDING" -> "STATUS: RESPONDER DISPATCHED BY MANAGER ($managerName)"
                            "RESOLVED" -> "STATUS: RESOLVED"
                            else -> "STATUS: ${alert.status}"
                        }

                        val badgeBgColor = when (alert.status) {
                            "ACTIVE" -> Color(0xFFFFFBEB)
                            "RESPONDING" -> Color(0xFFEFF6FF)
                            "RESOLVED" -> Color(0xFFECFDF5)
                            else -> Color(0xFFF1F5F9)
                        }
                        val badgeTextColor = when (alert.status) {
                            "ACTIVE" -> Color(0xFFB45309)
                            "RESPONDING" -> Color(0xFF1D4ED8)
                            "RESOLVED" -> Color(0xFF047857)
                            else -> Color(0xFF475569)
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                // Top Header Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f, fill = false),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Security,
                                            contentDescription = null,
                                            tint = Color(0xFF2563EB),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "${alert.userName} (${alert.department})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color(0xFF1E293B),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Real-Time Status Badge
                                    Surface(
                                        color = badgeBgColor,
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Text(
                                            text = statusTagText,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeTextColor,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // Middle Incident Details
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Incident ID: ${alert.id}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF64748B),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Location Feed: ${alert.locationName}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF334155),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Timestamp: ${SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(alert.timestamp))}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (alert.status == "RESOLVED" && alert.resolutionNotes.isNotBlank()) {
                                        Text(
                                            text = "Resolution Audit Note: ${alert.resolutionNotes}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF047857),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                // Location Tracker Map / Radar View (Visual Monitor)
                                LocationTrackerMapCard(
                                    locationName = alert.locationName,
                                    gpsCoordinates = alert.gpsCoordinates
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// D. QUARTER & GRIEVANCE PORTAL COMPOSABLES
// ==========================================

@Composable
fun QuarterGrievancePortalView(
    activePortal: String,
    currentUser: User,
    grievances: List<GrievanceTicket>,
    housingTickets: List<HousingQuarterTicket>
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Apply for Quarter, 1: File Grievance

    // State for Grievance
    var isAnonymous by remember { mutableStateOf(false) }
    var gCategory by remember { mutableStateOf("Facility & Infrastructure") }
    var gCategoryExpanded by remember { mutableStateOf(false) }
    val grievanceCategories = listOf(
        "Facility & Infrastructure",
        "Safety & EHS",
        "HR & Payroll",
        "Plant Maintenance"
    )
    var gDescription by remember { mutableStateOf("") }

    // Role-based quarter allotment states
    val isExecutive = activePortal == "MANAGER" || activePortal == "ADMIN" || currentUser.role.contains("Manager", true) || currentUser.role.contains("Admin", true)
    val isAdminPortal = activePortal == "ADMIN" || currentUser.role.contains("Admin", true)
    
    val allowedQuarterTypes = remember(isExecutive) {
        if (isExecutive) {
            listOf(
                "Type-D Managerial Quarter (3 BHK)",
                "Type-E Executive Quarter (4 BHK)",
                "Executive Suites (Furnished)"
            )
        } else {
            listOf(
                "Type-A Quarter (1 BHK)",
                "Type-B Quarter (2 BHK)",
                "Type-C Quarter (2 BHK Superior)"
            )
        }
    }

    var selectedQuarterType by remember(allowedQuarterTypes) { mutableStateOf(allowedQuarterTypes.first()) }
    var quarterTypeExpanded by remember { mutableStateOf(false) }

    val sectorOptions = listOf(
        "Sector 1 - Nalco Nagar",
        "Sector 2 - Bauxite Township",
        "Sector 3 - Smelter Complex",
        "Sector 4 - Refinery Township"
    )
    var selectedSector by remember { mutableStateOf(sectorOptions.first()) }
    var sectorExpanded by remember { mutableStateOf(false) }

    var justification by remember { mutableStateOf("") }

    val priorityOptions = listOf(
        "Standard Allocation",
        "Transfer Case",
        "Emergency Medical Priority"
    )
    var selectedPriority by remember { mutableStateOf(priorityOptions.first()) }
    var priorityExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP SEGMENTED TAB SWITCHER
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("township_tab_switcher"),
            color = Color(0xFFF1F5F9),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Tab 1: Apply for Quarter
                Surface(
                    onClick = { selectedTab = 0 },
                    color = if (selectedTab == 0) Color(0xFF2563EB) else Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_apply_quarter")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.HomeWork,
                            contentDescription = null,
                            tint = if (selectedTab == 0) Color.White else Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Quarter Desk",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 0) Color.White else Color(0xFF64748B),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Tab 2: File Grievance
                Surface(
                    onClick = { selectedTab = 1 },
                    color = if (selectedTab == 1) Color(0xFF2563EB) else Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_file_grievance")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.ReportProblem,
                            contentDescription = null,
                            tint = if (selectedTab == 1) Color.White else Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Grievance Desk",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 1) Color.White else Color(0xFF64748B),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // ISOLATED SCREEN VIEWS
        when (selectedTab) {
            0 -> {
                // ==========================================
                // VIEW A: APPLY FOR QUARTER TAB
                // ==========================================
                if (!isAdminPortal) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Header Card title
                            Text(
                                "QUARTER ALLOTMENT APPLICATION",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF1E293B),
                                letterSpacing = 0.5.sp
                            )

                            // Role-detected housing grade Info Badge
                            Surface(
                                color = Color(0xFFEFF6FF),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Badge, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(14.dp))
                                    Text(
                                        if (isExecutive) "Grade: Executive (Level M-3)" else "Grade: Staff (Level W-2)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1D4ED8)
                                    )
                                }
                            }

                            // 1. Quarter Type (Filtered by user role) Dropdown
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = selectedQuarterType,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Quarter Type (Role Filtered)") },
                                    leadingIcon = { Icon(Icons.Default.HomeWork, contentDescription = null, tint = Color(0xFF2563EB)) },
                                    trailingIcon = {
                                        Icon(
                                            Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            modifier = Modifier.clickable { quarterTypeExpanded = true }
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { quarterTypeExpanded = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFFF8FAFC),
                                        unfocusedContainerColor = Color(0xFFF8FAFC),
                                        focusedBorderColor = Color(0xFF2563EB),
                                        unfocusedBorderColor = Color(0xFFCBD5E1)
                                    )
                                )
                                DropdownMenu(
                                    expanded = quarterTypeExpanded,
                                    onDismissRequest = { quarterTypeExpanded = false }
                                ) {
                                    allowedQuarterTypes.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option, fontSize = 13.sp) },
                                            onClick = {
                                                selectedQuarterType = option
                                                quarterTypeExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // 2. Sector / Township Area Dropdown
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = selectedSector,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Sector / Township Area") },
                                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF2563EB)) },
                                    trailingIcon = {
                                        Icon(
                                            Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            modifier = Modifier.clickable { sectorExpanded = true }
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { sectorExpanded = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFFF8FAFC),
                                        unfocusedContainerColor = Color(0xFFF8FAFC),
                                        focusedBorderColor = Color(0xFF2563EB),
                                        unfocusedBorderColor = Color(0xFFCBD5E1)
                                    )
                                )
                                DropdownMenu(
                                    expanded = sectorExpanded,
                                    onDismissRequest = { sectorExpanded = false }
                                ) {
                                    sectorOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option, fontSize = 13.sp) },
                                            onClick = {
                                                selectedSector = option
                                                sectorExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // 3. Priority Tag Dropdown
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = selectedPriority,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Priority Tag") },
                                    leadingIcon = { Icon(Icons.Default.PriorityHigh, contentDescription = null, tint = Color(0xFF2563EB)) },
                                    trailingIcon = {
                                        Icon(
                                            Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            modifier = Modifier.clickable { priorityExpanded = true }
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { priorityExpanded = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFFF8FAFC),
                                        unfocusedContainerColor = Color(0xFFF8FAFC),
                                        focusedBorderColor = Color(0xFF2563EB),
                                        unfocusedBorderColor = Color(0xFFCBD5E1)
                                    )
                                )
                                DropdownMenu(
                                    expanded = priorityExpanded,
                                    onDismissRequest = { priorityExpanded = false }
                                ) {
                                    priorityOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option, fontSize = 13.sp) },
                                            onClick = {
                                                selectedPriority = option
                                                priorityExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // 4. Justification / Remarks Input
                            OutlinedTextField(
                                value = justification,
                                onValueChange = { justification = it },
                                label = { Text("Justification / Remarks") },
                                placeholder = { Text("e.g. Transferred to Smelter Plant, Family Accommodation") },
                                leadingIcon = { Icon(Icons.Default.EditNote, contentDescription = null, tint = Color(0xFF2563EB)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFFF8FAFC),
                                    unfocusedContainerColor = Color(0xFFF8FAFC),
                                    focusedBorderColor = Color(0xFF2563EB),
                                    unfocusedBorderColor = Color(0xFFCBD5E1)
                                )
                            )

                            // Action Button: Submit Quarter Allotment Application
                            Button(
                                enabled = justification.isNotBlank(),
                                onClick = {
                                    CentralHubRepository.submitHousingTicket(
                                        uid = currentUser.uid,
                                        userName = currentUser.name,
                                        quarterType = selectedQuarterType,
                                        sectorArea = selectedSector,
                                        justification = justification,
                                        priorityTag = selectedPriority
                                    ) { _, msg ->
                                        justification = ""
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_quarter_button"),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                            ) {
                                Text("Submit Quarter Allotment Application", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // BOTTOM SECTION: MY QUARTER APPLICATIONS & STATUS TRACKER
                    Text("MY QUARTER APPLICATIONS & STATUS TRACKER", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 0.5.sp)

                    val myHousingTickets = housingTickets.filter { it.uid == currentUser.uid }

                    if (myHousingTickets.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Text("No housing quarter applications submitted yet.", fontSize = 12.sp, color = Color(0xFF64748B), modifier = Modifier.padding(16.dp))
                        }
                    } else {
                        myHousingTickets.forEach { h ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Default.HomeWork, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(18.dp))
                                            Text(h.quarterType.ifBlank { "Quarter Application" }, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
                                        }
                                        StatusBadge(status = h.status)
                                    }
                                    Text("Township: ${h.sectorArea.ifBlank { "Sector 1" }} | Priority: ${h.priorityTag}", fontSize = 11.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
                                    Text("Justification: ${h.description}", fontSize = 12.sp, color = Color(0xFF334155))

                                    // Real-time Status Banner Reflection
                                    when (h.status) {
                                        "APPROVED_AND_ALLOTTED", "ALLOTTED" -> {
                                            Surface(color = Color(0xFFECFDF5), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Color(0xFFA7F3D0))) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(16.dp))
                                                    Text(
                                                        text = if (h.resolutionNotes.isNotBlank()) h.resolutionNotes else "APPROVED - Unit Q-204 Allotted",
                                                        fontSize = 12.sp,
                                                        color = Color(0xFF047857),
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                        "REJECTED" -> {
                                            Surface(color = Color(0xFFFEF2F2), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Color(0xFFFECACA))) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(Icons.Default.Cancel, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                                                    Text(
                                                        text = if (h.resolutionNotes.isNotBlank()) h.resolutionNotes else "REJECTED",
                                                        fontSize = 12.sp,
                                                        color = Color(0xFFB91C1C),
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                        else -> {
                                            Surface(color = Color(0xFFEFF6FF), shape = RoundedCornerShape(8.dp)) {
                                                Text("Routing: Master Admin Portal Desk (Under Review)", fontSize = 11.sp, color = Color(0xFF1D4ED8), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // MASTER ADMIN PENDING QUEUE (ADMIN PORTAL ONLY)
                    val pendingAdminQueue = housingTickets.filter {
                        it.status == "UNDER_MASTER_ADMIN_REVIEW" || it.status == "PENDING" || it.status == "SUBMITTED"
                    }

                    Text(
                        "PENDING QUARTER ALLOTMENT REQUESTS (MASTER ADMIN DESK)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E40AF),
                        letterSpacing = 0.5.sp
                    )

                    if (pendingAdminQueue.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                                Text("No pending quarter allotment requests awaiting Master Admin action.", fontSize = 12.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
                            }
                        }
                    } else {
                        pendingAdminQueue.forEach { h ->
                            var unitInput by remember { mutableStateOf("Q-204") }
                            var isProcessing by remember { mutableStateOf(false) }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                                border = BorderStroke(1.5.dp, Color(0xFF3B82F6))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Default.Badge, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(18.dp))
                                            Text(h.userName.ifBlank { "Applicant" }, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
                                        }
                                        StatusBadge(status = h.status)
                                    }

                                    Text("Type: ${h.quarterType.ifBlank { "Standard Quarter" }} | Sector: ${h.sectorArea.ifBlank { "Sector 1" }}", fontSize = 12.sp, color = Color(0xFF475569), fontWeight = FontWeight.SemiBold)
                                    Text("Justification: ${h.description.ifBlank { "No justification specified." }}", fontSize = 12.sp, color = Color(0xFF334155))

                                    OutlinedTextField(
                                        value = unitInput,
                                        onValueChange = { unitInput = it },
                                        label = { Text("Assign Quarter Unit Number") },
                                        placeholder = { Text("e.g. Q-204") },
                                        leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, tint = Color(0xFF2563EB)) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color(0xFFF8FAFC),
                                            unfocusedContainerColor = Color(0xFFF8FAFC)
                                        )
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            enabled = !isProcessing,
                                            onClick = {
                                                isProcessing = true
                                                val allottedUnit = unitInput.ifBlank { "Q-204" }
                                                CentralHubRepository.updateHousingTicket(
                                                    id = h.id,
                                                    status = "APPROVED_AND_ALLOTTED",
                                                    costEstimate = 0.0,
                                                    notes = "APPROVED - Unit $allottedUnit Allotted"
                                                ) { success, msg ->
                                                    isProcessing = false
                                                    Toast.makeText(context, "Approved & Unit $allottedUnit Allotted!", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Approve & Allot Unit", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        OutlinedButton(
                                            enabled = !isProcessing,
                                            onClick = {
                                                isProcessing = true
                                                val rejectNote = unitInput.ifBlank { "REJECTED by Master Admin due to unit non-availability." }
                                                CentralHubRepository.updateHousingTicket(
                                                    id = h.id,
                                                    status = "REJECTED",
                                                    costEstimate = 0.0,
                                                    notes = rejectNote
                                                ) { success, msg ->
                                                    isProcessing = false
                                                    Toast.makeText(context, "Quarter Application Rejected.", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                                            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Reject", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // ==========================================
                // VIEW B: FILE GRIEVANCE TAB
                // ==========================================
                if (!isAdminPortal) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Header Card title
                            Text(
                                "FILE WORKPLACE / FACILITY GRIEVANCE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF1E293B),
                                letterSpacing = 0.5.sp
                            )

                            // Toggle Switch: Anonymous Filing (Encrypt Sender ID)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Anonymous Filing (Encrypt Sender ID)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF475569)
                                )
                                Switch(
                                    checked = isAnonymous,
                                    onCheckedChange = { isAnonymous = it },
                                    modifier = Modifier.testTag("anonymous_filing_switch")
                                )
                            }

                            // 1. Category / Department Dropdown
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = gCategory,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Category / Department") },
                                    leadingIcon = { Icon(Icons.Default.Category, contentDescription = null, tint = Color(0xFF2563EB)) },
                                    trailingIcon = {
                                        Icon(
                                            Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            modifier = Modifier.clickable { gCategoryExpanded = true }
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { gCategoryExpanded = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFFF8FAFC),
                                        unfocusedContainerColor = Color(0xFFF8FAFC),
                                        focusedBorderColor = Color(0xFF2563EB),
                                        unfocusedBorderColor = Color(0xFFCBD5E1)
                                    )
                                )
                                DropdownMenu(
                                    expanded = gCategoryExpanded,
                                    onDismissRequest = { gCategoryExpanded = false }
                                ) {
                                    grievanceCategories.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option, fontSize = 13.sp) },
                                            onClick = {
                                                gCategory = option
                                                gCategoryExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // 2. Issue Description (Multi-line text input)
                            OutlinedTextField(
                                value = gDescription,
                                onValueChange = { gDescription = it },
                                label = { Text("Issue Description") },
                                placeholder = { Text("Describe the grievance or facility issue in detail...") },
                                minLines = 3,
                                maxLines = 5,
                                leadingIcon = { Icon(Icons.Default.ReportProblem, contentDescription = null, tint = Color(0xFF2563EB)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFFF8FAFC),
                                    unfocusedContainerColor = Color(0xFFF8FAFC),
                                    focusedBorderColor = Color(0xFF2563EB),
                                    unfocusedBorderColor = Color(0xFFCBD5E1)
                                )
                            )

                            // Action Button: Submit Grievance Ticket
                            Button(
                                enabled = gDescription.isNotBlank(),
                                onClick = {
                                    CentralHubRepository.submitGrievance(
                                        uid = currentUser.uid,
                                        userName = currentUser.name,
                                        department = currentUser.department,
                                        category = gCategory,
                                        description = gDescription,
                                        isAnonymous = isAnonymous
                                    ) { _, msg ->
                                        gDescription = ""
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_grievance_button"),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                            ) {
                                Text("Submit Grievance Ticket", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // BOTTOM SECTION FOR EMPLOYEES & MANAGERS: MY GRIEVANCE TICKETS
                    Text("MY GRIEVANCE TICKETS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 0.5.sp)

                    val myGrievances = grievances.filter { it.uid == currentUser.uid }
                    if (myGrievances.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Text("No grievance tickets submitted yet.", fontSize = 12.sp, color = Color(0xFF64748B), modifier = Modifier.padding(16.dp))
                        }
                    } else {
                        myGrievances.forEach { g ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Default.ReportProblem, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(18.dp))
                                            Text(if (g.isAnonymous) "Anonymous Ticket" else g.userName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
                                        }
                                        StatusBadge(status = g.status)
                                    }
                                    Text("Category: ${g.category}", fontSize = 11.sp, color = Color(0xFF64748B))
                                    Text(g.description, fontSize = 12.sp, color = Color(0xFF334155))

                                    if (g.resolutionNotes.isNotBlank()) {
                                        Surface(
                                            color = if (g.status == "RESOLVED") Color(0xFFECFDF5) else Color(0xFFEFF6FF),
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, if (g.status == "RESOLVED") Color(0xFFA7F3D0) else Color(0xFFBFDBFE))
                                        ) {
                                            Text(
                                                text = "Admin Note: ${g.resolutionNotes}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (g.status == "RESOLVED") Color(0xFF047857) else Color(0xFF1D4ED8),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // MASTER ADMIN GRIEVANCES RESOLUTION & ESCALATIONS DESK
                    Text(
                        "GRIEVANCES RESOLUTION & ESCALATIONS DESK (MASTER ADMIN)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E40AF),
                        letterSpacing = 0.5.sp
                    )

                    val activeGrievances = grievances.filter { it.status != "RESOLVED" && it.status != "DISMISSED" }

                    if (activeGrievances.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(24.dp))
                                Text("No active grievances or escalations requiring Master Admin resolution.", fontSize = 13.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
                            }
                        }
                    } else {
                        activeGrievances.forEach { g ->
                            var resolutionNoteInput by remember { mutableStateOf("") }
                            var isUpdating by remember { mutableStateOf(false) }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    // Top Row (Flex Space-Between)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f, fill = false),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = Color(0xFFD97706),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            val locationName = if (g.department.isNotBlank()) g.department else "Panchpatmali Bauxite Mines"
                                            Text(
                                                text = if (g.isAnonymous) "Anonymous ($locationName)" else "${g.userName} ($locationName)",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = Color(0xFF1E293B),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        StatusBadge(status = g.status)
                                    }

                                    // Middle Content
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Category: ${g.category}",
                                            fontSize = 12.sp,
                                            color = Color(0xFF64748B),
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "Description: ${g.description}",
                                            fontSize = 13.sp,
                                            color = Color(0xFF334155)
                                        )
                                    }

                                    // Input Note Field
                                    OutlinedTextField(
                                        value = resolutionNoteInput,
                                        onValueChange = { resolutionNoteInput = it },
                                        placeholder = { Text("Action Taken / Admin Resolution Note", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = null,
                                                tint = Color(0xFF64748B),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color(0xFFF8FAFC),
                                            unfocusedContainerColor = Color(0xFFF8FAFC),
                                            focusedBorderColor = Color(0xFF2563EB),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        )
                                    )

                                    // Bottom Action Buttons (Equal Width Row)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            enabled = !isUpdating,
                                            onClick = {
                                                isUpdating = true
                                                val note = resolutionNoteInput.ifBlank { "Investigating issue and initiating resolution." }
                                                CentralHubRepository.updateGrievanceStatus(g.id, "IN_PROGRESS", note) { _, msg ->
                                                    isUpdating = false
                                                    Toast.makeText(context, "Ticket marked IN PROGRESS", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF2563EB)),
                                            border = BorderStroke(1.dp, Color(0xFF2563EB)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("In Progress", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }

                                        Button(
                                            enabled = !isUpdating,
                                            onClick = {
                                                isUpdating = true
                                                val note = resolutionNoteInput.ifBlank { "Grievance resolved successfully by Master Admin." }
                                                CentralHubRepository.updateGrievanceStatus(g.id, "RESOLVED", note) { _, msg ->
                                                    isUpdating = false
                                                    Toast.makeText(context, "Ticket RESOLVED successfully!", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.White),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Resolve", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }

                                        OutlinedButton(
                                            enabled = !isUpdating,
                                            onClick = {
                                                isUpdating = true
                                                val note = resolutionNoteInput.ifBlank { "Dismissed by Master Admin." }
                                                CentralHubRepository.updateGrievanceStatus(g.id, "DISMISSED", note) { _, msg ->
                                                    isUpdating = false
                                                    Toast.makeText(context, "Ticket DISMISSED", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                                            border = BorderStroke(1.dp, Color(0xFFEF4444)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Dismiss", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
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
}
