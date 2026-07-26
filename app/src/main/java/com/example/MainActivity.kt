package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import com.example.model.*
import com.example.ui.theme.NalcoConnectTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {

    private val targetTabState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        try {
            if (com.google.firebase.FirebaseApp.getApps(this).isEmpty()) {
                com.google.firebase.FirebaseApp.initializeApp(this)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        super.onCreate(savedInstanceState)

        // Initialize high-priority notification channels and global FCM topic subscriptions
        NotificationHelper.createChannel(this)
        NotificationHelper.subscribeToTopics(this)

        targetTabState.value = intent?.getStringExtra("TARGET_TAB")

        if (Build.VERSION.SDK_INT >= 33) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                101
            )
        }

        enableEdgeToEdge()

        setContent {
            NalcoConnectTheme {
                NalcoCentralAppScreen(targetTabState = targetTabState)
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra("TARGET_TAB")?.let { target ->
            if (target.isNotBlank()) {
                targetTabState.value = target
            }
        }
    }
}

@Composable
fun NalcoCentralAppScreen(targetTabState: MutableState<String?>? = null) {
    val auth = remember { FirebaseAuth.getInstance() }
    var isLoggedIn by remember { mutableStateOf(auth.currentUser != null) }

    var currentUser by remember {
        mutableStateOf(
            User(
                uid = auth.currentUser?.uid ?: "E001",
                employeeId = "E001",
                name = "Ramesh Jena",
                role = "Regular Employee",
                designation = "Senior Operator",
                department = "Panchpatmali Bauxite Mines"
            )
        )
    }

    // Active Portal Matrix Key: "EMPLOYEE", "MANAGER", "ADMIN"
    var activePortal by remember { mutableStateOf("EMPLOYEE") }

    // Active Bottom Navigation Module Key: "DASHBOARD", "ATTENDANCE", "LEAVE", "QUARTERS_GRIEVANCE", "SOS"
    var activeTab by remember { mutableStateOf("DASHBOARD") }

    // Respond to Push Notification Tap Action Intents
    LaunchedEffect(targetTabState?.value) {
        targetTabState?.value?.let { tab ->
            if (tab.isNotBlank()) {
                activeTab = tab
                targetTabState.value = null
            }
        }
    }

    // Active Language: "EN", "HI", "OR"
    var selectedLanguage by remember { mutableStateOf("EN") }

    // Central Cloud Real-Time Highway Data Flows
    val attendanceLogs by CentralHubRepository.attendanceLogs.collectAsState()
    val leaveRequests by CentralHubRepository.leaveRequests.collectAsState()
    val sosAlerts by CentralHubRepository.sosAlerts.collectAsState()
    val grievances by CentralHubRepository.grievances.collectAsState()
    val housingTickets by CentralHubRepository.housingTickets.collectAsState()
    val systemPolicy by CentralHubRepository.systemPolicy.collectAsState()

    if (!isLoggedIn) {
        NalcoLoginScreen(
            onLoginSuccess = { user, portalKey ->
                currentUser = user
                activePortal = portalKey
                isLoggedIn = true
            },
            selectedLanguage = selectedLanguage,
            onLanguageSelected = { selectedLanguage = it }
        )
        return
    }

    val navItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = Color.White,
        unselectedIconColor = Color(0xFF94A3B8),
        selectedTextColor = Color(0xFFFDBA74),
        unselectedTextColor = Color(0xFF94A3B8),
        indicatorColor = Color(0xFFD97706)
    )

    fun handleLogout() {
        try {
            auth.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        isLoggedIn = false
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("main_scaffold"),
        containerColor = Color(0xFFF8FAFC),
        topBar = {
            Column {
                SystemPortalHeader(
                    activePortal = activePortal,
                    onPortalSelected = { activePortal = it },
                    currentUser = currentUser,
                    onUserChanged = { currentUser = it },
                    selectedLanguage = selectedLanguage,
                    onLanguageSelected = { selectedLanguage = it },
                    onLogout = { handleLogout() }
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF0A2540),
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == "DASHBOARD",
                    onClick = { activeTab = "DASHBOARD" },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = navItemColors
                )
                NavigationBarItem(
                    selected = activeTab == "ATTENDANCE",
                    onClick = { activeTab = "ATTENDANCE" },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Workforce") },
                    label = { Text("Workforce", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = navItemColors
                )
                NavigationBarItem(
                    selected = activeTab == "LEAVE",
                    onClick = { activeTab = "LEAVE" },
                    icon = { Icon(Icons.Default.EventNote, contentDescription = "Leave Portal") },
                    label = { Text("Leave", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = navItemColors
                )
                NavigationBarItem(
                    selected = activeTab == "QUARTERS_GRIEVANCE",
                    onClick = { activeTab = "QUARTERS_GRIEVANCE" },
                    icon = { Icon(Icons.Default.HomeWork, contentDescription = "Township") },
                    label = { Text("Township", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = navItemColors
                )
                NavigationBarItem(
                    selected = activeTab == "SOS",
                    onClick = { activeTab = "SOS" },
                    icon = { Icon(Icons.Default.Warning, contentDescription = "Safety SOS") },
                    label = { Text("Safety", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = navItemColors
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                "DASHBOARD" -> DashboardHomeScreen(
                    currentUser = currentUser,
                    onUserChanged = { currentUser = it },
                    activePortal = activePortal,
                    onPortalSelected = { activePortal = it },
                    activeSosAlerts = sosAlerts,
                    onAcknowledgeSos = { alertId ->
                        CentralHubRepository.acknowledgeAndDispatchSos(alertId, currentUser.name) { _, _ -> }
                    },
                    onNavigateTab = { activeTab = it },
                    onLogout = { handleLogout() }
                )
                "ATTENDANCE" -> ModuleContainer(title = "Workforce Attendance Tracker", onBack = { activeTab = "DASHBOARD" }) {
                    AttendanceModuleView(
                        activePortal = activePortal,
                        currentUser = currentUser,
                        attendanceLogs = attendanceLogs,
                        systemPolicy = systemPolicy
                    )
                }
                "LEAVE" -> ModuleContainer(title = "Leave Portal & Applications", onBack = { activeTab = "DASHBOARD" }) {
                    LeavePortalView(
                        activePortal = activePortal,
                        currentUser = currentUser,
                        leaveRequests = leaveRequests
                    )
                }
                "SOS" -> ModuleContainer(title = "Emergency Safety SOS", onBack = { activeTab = "DASHBOARD" }) {
                    EmergencySosPortalView(
                        activePortal = activePortal,
                        currentUser = currentUser,
                        sosAlerts = sosAlerts
                    )
                }
                "QUARTERS_GRIEVANCE" -> ModuleContainer(title = "Township & Maintenance Grievances", onBack = { activeTab = "DASHBOARD" }) {
                    QuarterGrievancePortalView(
                        activePortal = activePortal,
                        currentUser = currentUser,
                        grievances = grievances,
                        housingTickets = housingTickets
                    )
                }
            }
        }
    }
}

@Composable
fun ModuleContainer(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back to Dashboard",
                        tint = Color(0xFF0A2540)
                    )
                }
                Text(
                    title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0A2540)
                )
            }
        }
        content()
    }
}
