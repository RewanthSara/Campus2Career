package com.campus2career.ui.screens.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campus2career.data.model.UserRole
import com.campus2career.ui.components.*
import com.campus2career.ui.theme.*
import com.campus2career.ui.viewmodel.AuthViewModel
import com.campus2career.ui.viewmodel.MentorProfile
import com.campus2career.ui.viewmodel.MentorViewModel
import com.campus2career.ui.viewmodel.NotificationViewModel

// ── ProfileScreen ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsState()
    val profile = authState.profile

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("My Profile", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
        )
    }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Avatar
            AvatarImage(url = profile?.avatarUrl, name = profile?.fullName ?: "?", size = 96.dp)
            Spacer(Modifier.height(16.dp))
            Text(profile?.fullName ?: "User", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Slate900)
            Text(profile?.email ?: "", fontSize = 14.sp, color = Slate500)
            Surface(Modifier.padding(top = 8.dp), shape = PillShape, color = PrimaryContainer.copy(0.3f)) {
                Text(
                    (profile?.role?.name?.lowercase()?.replaceFirstChar { it.uppercase() }) ?: "Student",
                    Modifier.padding(horizontal = 14.dp, vertical = 4.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Primary,
                )
            }

            Spacer(Modifier.height(32.dp))

            // Profile fields
            val fields = when (profile?.role) {
                UserRole.STUDENT -> listOf(
                    "University" to (profile.university ?: "—"),
                    "Degree" to (profile.degree ?: "—"),
                    "Graduation Year" to (profile.graduationYear?.toString() ?: "—"),
                    "CGPA" to (profile.cgpa?.toString() ?: "—"),
                    "Phone" to (profile.phone ?: "—"),
                    "Bio" to (profile.bio ?: "—"),
                )
                UserRole.COMPANY -> listOf(
                    "Company Name" to (profile.companyName ?: "—"),
                    "Industry" to (profile.industry ?: "—"),
                    "Website" to (profile.website ?: "—"),
                    "Company Size" to (profile.companySize ?: "—"),
                    "Location" to (profile.location ?: "—"),
                    "Phone" to (profile.phone ?: "—"),
                )
                UserRole.FACULTY -> listOf(
                    "Department" to (profile.department ?: "—"),
                    "Designation" to (profile.designation ?: "—"),
                    "Specialization" to (profile.specialization ?: "—"),
                    "Phone" to (profile.phone ?: "—"),
                    "Bio" to (profile.bio ?: "—"),
                )
                else -> emptyList()
            }

            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    fields.forEachIndexed { index, (label, value) ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Slate500)
                            Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Slate900)
                        }
                        if (index < fields.lastIndex) HorizontalDivider(color = Slate100)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Skills
            if (profile?.role == UserRole.STUDENT && !profile.skills.isNullOrEmpty()) {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Skills", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate900)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            profile.skills?.forEach { SkillChip(it) }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = PillShape) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Edit Profile", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

// ── SettingsScreen ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onSignOut: () -> Unit,
    onEditProfile: () -> Unit = {},
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsState()
    val profile = authState.profile
    // Use Supabase avatar_url, fallback to Firebase Google photo
    val profilePhotoUrl = profile?.avatarUrl ?: authState.firebaseUser?.photoUrl?.toString()
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var notificationsEnabled by remember { mutableStateOf(true) }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Settings", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
        )
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            // Profile header card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AvatarImage(url = profilePhotoUrl, name = profile?.fullName ?: "U", size = 64.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(profile?.fullName ?: "User", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Slate900)
                        Text(profile?.email ?: "", fontSize = 13.sp, color = Slate500)
                        Surface(shape = PillShape, color = PrimaryContainer.copy(0.3f), modifier = Modifier.padding(top = 4.dp)) {
                            Text(
                                (profile?.role?.name?.lowercase()?.replaceFirstChar { it.uppercase() }) ?: "Student",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Primary,
                            )
                        }
                    }
                    IconButton(onClick = onEditProfile) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Primary)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Settings items
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column {
                    // Edit Profile
                    SettingsItem(
                        icon = Icons.Default.Person,
                        title = "Edit Profile",
                        desc = "Update your personal information",
                        onClick = onEditProfile,
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = Slate100)

                    // Notifications toggle
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(42.dp).background(SurfaceContainerLow, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Primary, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Notifications", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Slate900)
                            Text("Push notification preferences", fontSize = 12.sp, color = Slate500)
                        }
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = { notificationsEnabled = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = Primary),
                        )
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = Slate100)

                    // Privacy
                    SettingsItem(
                        icon = Icons.Default.Lock,
                        title = "Privacy & Security",
                        desc = "Password and data settings",
                        onClick = { showPrivacyDialog = true },
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = Slate100)

                    // Help
                    SettingsItem(
                        icon = Icons.Default.HelpCenter,
                        title = "Help Center",
                        desc = "FAQs and support",
                        onClick = { showHelpDialog = true },
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = Slate100)

                    // About
                    SettingsItem(
                        icon = Icons.Default.Info,
                        title = "About",
                        desc = "App version and licenses",
                        onClick = { showAboutDialog = true },
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    authViewModel.signOut()
                    onSignOut()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(containerColor = Error),
            ) {
                Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))
            Text("Campus2Career v1.0.0", fontSize = 12.sp, color = Slate400, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }

    // About Dialog
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White,
            title = { Text("About Campus2Career", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column {
                    Text("Version 1.0.0", fontSize = 14.sp, color = Slate600)
                    Spacer(Modifier.height(8.dp))
                    Text("Campus2Career bridges the gap between academic excellence and professional success.", fontSize = 13.sp, color = Slate500, lineHeight = 18.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("Built with ❤️ using Jetpack Compose, Firebase, and Supabase.", fontSize = 12.sp, color = Slate400)
                    Spacer(Modifier.height(8.dp))
                    Text("© 2024 Campus2Career. All rights reserved.", fontSize = 11.sp, color = Slate400)
                }
            },
            confirmButton = { TextButton(onClick = { showAboutDialog = false }) { Text("Close", color = Primary, fontWeight = FontWeight.Bold) } },
        )
    }

    // Privacy Dialog
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White,
            title = { Text("Privacy & Security", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column {
                    Text("Your data is secured with end-to-end encryption and stored on Supabase with Row-Level Security policies.", fontSize = 13.sp, color = Slate500, lineHeight = 18.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("• Authentication via Firebase Auth\n• Data encrypted at rest and in transit\n• Profile data only visible to you\n• You can delete your account anytime", fontSize = 13.sp, color = Slate600, lineHeight = 20.sp)
                }
            },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("Close", color = Primary, fontWeight = FontWeight.Bold) } },
        )
    }

    // Help Dialog
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White,
            title = { Text("Help Center", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column {
                    Text("Frequently Asked Questions", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                    Spacer(Modifier.height(8.dp))
                    listOf(
                        "How do I apply for internships?" to "Browse the Internships tab and click Apply on any listing.",
                        "How does AI matching work?" to "Our AI analyzes your skills and preferences to recommend the best internships.",
                        "Can I change my role?" to "Contact support to switch between Student, Company, and Faculty roles.",
                        "How do I contact support?" to "Email us at support@campus2career.com",
                    ).forEach { (q, a) ->
                        Text("Q: $q", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Slate700)
                        Text("A: $a", fontSize = 12.sp, color = Slate500, lineHeight = 16.sp)
                        Spacer(Modifier.height(8.dp))
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showHelpDialog = false }) { Text("Close", color = Primary, fontWeight = FontWeight.Bold) } },
        )
    }
}

@Composable
private fun SettingsItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, desc: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(42.dp).background(SurfaceContainerLow, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Primary, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Slate900)
            Text(desc, fontSize = 12.sp, color = Slate500)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Slate400)
    }
}

// ── NotificationsScreen ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
    notificationViewModel: NotificationViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsState()
    val notifications by notificationViewModel.notifications.collectAsState()
    val loading by notificationViewModel.loading.collectAsState()

    LaunchedEffect(authState.profile?.id) {
        authState.profile?.id?.let { notificationViewModel.loadNotifications(it) }
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Notifications", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
            actions = {
                TextButton(onClick = { authState.profile?.id?.let { notificationViewModel.markAllAsRead(it) } }) {
                    Text("Mark all read", fontWeight = FontWeight.Bold, color = Primary, fontSize = 12.sp)
                }
            },
        )
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (loading) {
                repeat(5) { LoadingShimmer(Modifier.fillMaxWidth().height(72.dp).padding(vertical = 4.dp)) }
            } else if (notifications.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(60.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.NotificationsOff, contentDescription = null, tint = Slate300, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("No notifications", fontWeight = FontWeight.Bold, color = Slate500)
                        Text("You're all caught up!", fontSize = 13.sp, color = Slate400)
                    }
                }
            } else {
                notifications.forEach { notif ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = if (notif.isRead) Color.White else PrimaryContainer.copy(alpha = 0.1f)),
                        onClick = { notificationViewModel.markAsRead(notif.id) },
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier.size(40.dp).background(
                                    if (!notif.isRead) PrimaryContainer.copy(0.3f) else SurfaceContainer,
                                    RoundedCornerShape(10.dp),
                                ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = null, tint = if (!notif.isRead) Primary else Slate400, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                                Text(notif.message, fontSize = 12.sp, color = Slate500, maxLines = 2)
                            }
                            if (!notif.isRead) {
                                Box(Modifier.size(8.dp).background(Primary, RoundedCornerShape(50)))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── MessagesScreen ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesScreen(onBack: () -> Unit) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Messages", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
        )
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = Slate300, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(12.dp))
                Text("No messages yet", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate500)
                Text("Start a conversation with mentors or peers.", fontSize = 13.sp, color = Slate400)
            }
        }
    }
}

// ── MentorshipScreen ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MentorshipScreen(
    onBack: () -> Unit,
    onStartChat: (String, String) -> Unit = { _, _ -> }, // otherId, otherName
    onVideoCall: (String, String) -> Unit = { _, _ -> }, // roomId, otherName
    authViewModel: AuthViewModel = hiltViewModel(),
    mentorViewModel: MentorViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsState()
    val userRole = authState.profile?.role ?: UserRole.STUDENT
    val userId = authState.profile?.id ?: ""
    val userName = authState.profile?.fullName ?: "User"
    val userEmail = authState.profile?.email ?: ""

    val registeredMentors by mentorViewModel.mentors.collectAsState()
    val myMentorProfile by mentorViewModel.myMentorProfile.collectAsState()
    val bookings by mentorViewModel.bookings.collectAsState()

    var selectedMentor by remember { mutableStateOf<MentorProfile?>(null) }
    var showBookingDialog by remember { mutableStateOf(false) }
    var bookingMentor by remember { mutableStateOf<MentorProfile?>(null) }
    var bookingConfirmed by remember { mutableStateOf(false) }
    var showBecomeMentorDialog by remember { mutableStateOf(false) }

    val studentBookings by mentorViewModel.studentBookings.collectAsState()

    // Load mentors and check status on mount
    LaunchedEffect(userId) {
        if (userId.isNotBlank()) {
            mentorViewModel.loadMentors()
            if (userRole == UserRole.COMPANY || userRole == UserRole.FACULTY) {
                mentorViewModel.checkMyMentorStatus(userId)
                mentorViewModel.loadMyBookings(userId)
            }
            if (userRole == UserRole.STUDENT) {
                mentorViewModel.loadStudentBookings(userId)
            }
        }
    }

    val isRegisteredMentor = myMentorProfile != null

    // Default mentors to show when DB is empty
    val defaultMentors = listOf(
        MentorProfile(fullName = "Dr. Sarah Chen", role = "company", expertise = "AI, System Design, Leadership", bio = "VP Engineering @ Google. 10+ years in tech."),
        MentorProfile(fullName = "James Rodriguez", role = "faculty", expertise = "Product Strategy, Growth, UX", bio = "Product Director @ Meta. Built products used by billions."),
        MentorProfile(fullName = "Priya Sharma", role = "company", expertise = "Cloud, DevOps, Architecture", bio = "Staff Engineer @ Microsoft. Cloud architecture expert."),
    )

    // Show registered mentors + defaults (excluding self)
    val displayMentors = if (registeredMentors.isEmpty()) defaultMentors
        else registeredMentors.filter { it.userId != userId }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Mentorship", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Slate900)
        Spacer(Modifier.height(16.dp))
            // ── Section for Company/Faculty: Become a Mentor / Mentor Dashboard ──
            if (userRole == UserRole.COMPANY || userRole == UserRole.FACULTY) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                ) {
                    Box(
                        Modifier.fillMaxWidth().background(
                            Brush.linearGradient(listOf(Secondary, SecondaryDim)),
                            RoundedCornerShape(24.dp),
                        ).padding(24.dp),
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(52.dp).background(Color.White.copy(0.15f), RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Default.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                }
                                Spacer(Modifier.width(14.dp))
                                Column {
                                    Text(
                                        if (isRegisteredMentor) "You're a Mentor! 🎉" else "Become a Mentor",
                                        fontFamily = HeadlineFont,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp,
                                        color = Color.White,
                                    )
                                    Text(
                                        if (isRegisteredMentor) "Students can now book sessions with you."
                                        else "Share your expertise with students.",
                                        fontSize = 13.sp,
                                        color = Color.White.copy(0.8f),
                                    )
                                }
                            }
                            if (!isRegisteredMentor) {
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    "Help the next generation of talent grow by offering career guidance, mock interviews, and industry insights.",
                                    fontSize = 13.sp, color = Color.White.copy(0.7f), lineHeight = 18.sp,
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { showBecomeMentorDialog = true },
                                    shape = PillShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                ) {
                                    Icon(Icons.Default.Favorite, contentDescription = null, tint = Secondary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Register as Mentor", fontWeight = FontWeight.Bold, color = Secondary)
                                }
                            } else {
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Column {
                                        Text("Status", fontSize = 11.sp, color = Color.White.copy(0.6f))
                                        Text("✅ Active", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    }
                                    Column {
                                        Text("Expertise", fontSize = 11.sp, color = Color.White.copy(0.6f))
                                        Text(myMentorProfile?.expertise?.take(20) ?: "", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    }
                                    Column {
                                        Text("Bookings", fontSize = 11.sp, color = Color.White.copy(0.6f))
                                        Text("${bookings.size}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Mentor Dashboard: Show Bookings ──
                if (isRegisteredMentor) {
                    Spacer(Modifier.height(20.dp))
                    Text("Session Requests", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Slate900)
                    Text("Students who booked sessions with you", fontSize = 13.sp, color = Slate500)
                    Spacer(Modifier.height(12.dp))

                    if (bookings.isEmpty()) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                        ) {
                            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Slate300, modifier = Modifier.size(40.dp))
                                    Spacer(Modifier.height(8.dp))
                                    Text("No bookings yet", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate500)
                                    Text("Students will appear here when they book sessions.", fontSize = 12.sp, color = Slate400)
                                }
                            }
                        }
                    } else {
                        bookings.forEach { booking ->
                            Card(
                                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AvatarImage(url = null, name = booking.studentName, size = 40.dp)
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(booking.studentName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                                            Text("Requested session", fontSize = 12.sp, color = Slate500)
                                        }
                                        Surface(shape = PillShape, color = when (booking.status) {
                                            "confirmed" -> SecondaryContainer
                                            "rejected" -> Color(0xFFFFE0E0)
                                            else -> PrimaryContainer.copy(0.3f)
                                        }) {
                                            Text(
                                                booking.status.replaceFirstChar { it.uppercase() },
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                                color = when (booking.status) {
                                                    "confirmed" -> OnSecondaryContainer
                                                    "rejected" -> Error
                                                    else -> Primary
                                                },
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    when (booking.status) {
                                        "pending" -> {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { mentorViewModel.updateBookingStatus(booking.id, "confirmed", userId) },
                                                    modifier = Modifier.weight(1f),
                                                    shape = PillShape,
                                                    colors = ButtonDefaults.buttonColors(containerColor = Secondary),
                                                ) {
                                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Accept", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                                OutlinedButton(
                                                    onClick = { mentorViewModel.updateBookingStatus(booking.id, "rejected", userId) },
                                                    modifier = Modifier.weight(1f),
                                                    shape = PillShape,
                                                ) {
                                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = Error)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Reject", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Error)
                                                }
                                            }
                                        }
                                        "confirmed" -> {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { onStartChat(booking.studentId, booking.studentName) },
                                                    modifier = Modifier.weight(1f),
                                                    shape = PillShape,
                                                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                                                ) {
                                                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Chat", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                                Button(
                                                    onClick = { onVideoCall(booking.studentId, booking.studentName) },
                                                    modifier = Modifier.weight(1f),
                                                    shape = PillShape,
                                                    colors = ButtonDefaults.buttonColors(containerColor = Secondary),
                                                ) {
                                                    Icon(Icons.Default.VideoCall, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Video Call", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                            }
                                        }
                                        else -> {} // rejected — no actions
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                HorizontalDivider(color = Slate100)
                Spacer(Modifier.height(16.dp))
            }

            // ── Student: My Booked Sessions ──
            if (userRole == UserRole.STUDENT && studentBookings.isNotEmpty()) {
                Text("My Booked Sessions", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Slate900)
                Text("Your mentorship sessions", fontSize = 13.sp, color = Slate500)
                Spacer(Modifier.height(12.dp))
                studentBookings.forEach { booking ->
                    val mentorName = registeredMentors.find { it.userId == booking.mentorId }?.fullName ?: "Mentor"
                    Card(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AvatarImage(url = null, name = mentorName, size = 40.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(mentorName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                                    Text("Mentorship session", fontSize = 12.sp, color = Slate500)
                                }
                                Surface(shape = PillShape, color = when (booking.status) {
                                    "confirmed" -> SecondaryContainer
                                    "rejected" -> Color(0xFFFFE0E0)
                                    else -> PrimaryContainer.copy(0.3f)
                                }) {
                                    Text(
                                        when (booking.status) {
                                            "confirmed" -> "✅ Confirmed"
                                            "rejected" -> "Rejected"
                                            else -> "⏳ Pending"
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                        color = when (booking.status) {
                                            "confirmed" -> OnSecondaryContainer
                                            "rejected" -> Error
                                            else -> Primary
                                        },
                                    )
                                }
                            }
                            if (booking.status == "confirmed") {
                                Spacer(Modifier.height(10.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onStartChat(booking.mentorId, mentorName) },
                                        modifier = Modifier.weight(1f),
                                        shape = PillShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                                    ) {
                                        Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Chat", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = { onVideoCall(booking.mentorId, mentorName) },
                                        modifier = Modifier.weight(1f),
                                        shape = PillShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = Secondary),
                                    ) {
                                        Icon(Icons.Default.VideoCall, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Video Call", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
                HorizontalDivider(color = Slate100)
                Spacer(Modifier.height(16.dp))
            }

            // ── Browse Mentors Section (visible to all) ──
            Text(
                if (userRole == UserRole.STUDENT) "Find Your Mentor" else "Other Mentors",
                fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Slate900,
            )
            Text(
                if (userRole == UserRole.STUDENT) "Connect with industry professionals for 1-on-1 guidance."
                else "See who else is mentoring on the platform.",
                fontSize = 14.sp, color = OnSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))

            if (displayMentors.isEmpty()) {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)) {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Groups, contentDescription = null, tint = Slate300, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("No mentors available yet", fontWeight = FontWeight.Bold, color = Slate500)
                        }
                    }
                }
            } else {
                displayMentors.forEach { mentor ->
                    Card(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(1.dp),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AvatarImage(url = null, name = mentor.fullName, size = 52.dp)
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(mentor.fullName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                                    Text(
                                        if (mentor.bio.isNotBlank()) mentor.bio.take(50) + if (mentor.bio.length > 50) "..." else ""
                                        else mentor.role.replaceFirstChar { it.uppercase() },
                                        fontSize = 12.sp, color = Slate500,
                                    )
                                }
                                Surface(shape = PillShape, color = if (mentor.role == "company") SecondaryContainer.copy(0.4f) else TertiaryContainer.copy(0.4f)) {
                                    Text(
                                        mentor.role.replaceFirstChar { it.uppercase() },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                        color = if (mentor.role == "company") OnSecondaryContainer else OnTertiaryContainer,
                                    )
                                }
                            }
                            if (mentor.expertise.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                    mentor.expertise.split(", ").take(3).forEach { SkillChip(it) }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { selectedMentor = mentor },
                                    modifier = Modifier.weight(1f),
                                    shape = PillShape,
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("View Profile", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                if (userRole == UserRole.STUDENT) {
                                    Button(
                                        onClick = { bookingMentor = mentor; showBookingDialog = true },
                                        modifier = Modifier.weight(1f),
                                        shape = PillShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                                    ) {
                                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Book Session", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }

    // ── View Profile Dialog ──
    selectedMentor?.let { mentor ->
        AlertDialog(
            onDismissRequest = { selectedMentor = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White,
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    AvatarImage(url = null, name = mentor.fullName, size = 72.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(mentor.fullName, fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Slate900)
                    Text(mentor.role.replaceFirstChar { it.uppercase() }, fontSize = 13.sp, color = Slate500)
                }
            },
            text = {
                Column {
                    HorizontalDivider(color = Slate100)
                    Spacer(Modifier.height(16.dp))
                    if (mentor.expertise.isNotBlank()) {
                        Text("Expertise", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            mentor.expertise.split(", ").forEach { SkillChip(it) }
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                    Text("About", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (mentor.bio.isNotBlank()) mentor.bio
                        else "Experienced professional passionate about mentoring the next generation of talent.",
                        fontSize = 13.sp, color = Slate600, lineHeight = 20.sp,
                    )
                    if (mentor.availability.isNotBlank()) {
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column { Text("Availability", fontSize = 12.sp, color = Slate400); Text(mentor.availability, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900) }
                        }
                    }
                }
            },
            confirmButton = {
                if (userRole == UserRole.STUDENT) {
                    Button(onClick = { selectedMentor = null; bookingMentor = mentor; showBookingDialog = true }, shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                        Text("Book Session", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedMentor = null }) { Text("Close", color = Slate500) }
            },
        )
    }

    // ── Book Session Dialog (Students only) ──
    if (showBookingDialog && userRole == UserRole.STUDENT && bookingMentor != null) {
        AlertDialog(
            onDismissRequest = { showBookingDialog = false; bookingConfirmed = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White,
            icon = {
                Box(
                    Modifier.size(56.dp).background(
                        if (bookingConfirmed) SecondaryContainer.copy(0.3f) else PrimaryContainer.copy(0.3f),
                        RoundedCornerShape(16.dp),
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (bookingConfirmed) Icons.Default.CheckCircle else Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = if (bookingConfirmed) Secondary else Primary,
                        modifier = Modifier.size(32.dp),
                    )
                }
            },
            title = {
                Text(
                    if (bookingConfirmed) "Session Booked!" else "Book a Session",
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        if (bookingConfirmed) "Your mentorship session with ${bookingMentor?.fullName} has been requested. You'll receive a confirmation soon."
                        else "Would you like to book a 1-on-1 mentorship session with ${bookingMentor?.fullName}? You'll receive scheduling details via email.",
                        fontSize = 14.sp, color = Slate600,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center, lineHeight = 20.sp,
                    )
                    // Show Chat & Video Call buttons AFTER booking is confirmed
                    if (bookingConfirmed && bookingMentor != null) {
                        Spacer(Modifier.height(16.dp))
                        Text("Connect with your mentor now:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Slate900)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    showBookingDialog = false; bookingConfirmed = false
                                    onStartChat(bookingMentor!!.userId, bookingMentor!!.fullName)
                                },
                                shape = PillShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Chat", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Button(
                                onClick = {
                                    showBookingDialog = false; bookingConfirmed = false
                                    onVideoCall(bookingMentor!!.userId, bookingMentor!!.fullName)
                                },
                                shape = PillShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Secondary),
                            ) {
                                Icon(Icons.Default.VideoCall, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Video Call", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (bookingConfirmed) {
                            showBookingDialog = false; bookingConfirmed = false
                        } else {
                            // Persist booking
                            mentorViewModel.bookSession(
                                mentorUserId = bookingMentor?.userId ?: "",
                                studentId = userId,
                                studentName = userName,
                            )
                            bookingConfirmed = true
                        }
                    },
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(containerColor = if (bookingConfirmed) Slate600 else Primary),
                ) { Text(if (bookingConfirmed) "Close" else "Confirm Booking", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                if (!bookingConfirmed) {
                    TextButton(onClick = { showBookingDialog = false }) { Text("Cancel", color = Slate500) }
                }
            },
        )
    }

    // ── Become a Mentor Dialog (Company/Faculty) ──
    if (showBecomeMentorDialog) {
        var mentorExpertise by remember { mutableStateOf("") }
        var mentorBio by remember { mutableStateOf("") }
        var mentorAvailability by remember { mutableStateOf("Weekday Evenings") }

        AlertDialog(
            onDismissRequest = { showBecomeMentorDialog = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White,
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Box(Modifier.size(56.dp).background(SecondaryContainer.copy(0.3f), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Secondary, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Register as Mentor", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
            },
            text = {
                Column {
                    Text("Expertise Areas", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = mentorExpertise, onValueChange = { mentorExpertise = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g. AI, System Design, Leadership", color = Slate400) },
                        shape = RoundedCornerShape(12.dp), singleLine = true,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Short Bio", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = mentorBio, onValueChange = { mentorBio = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Tell students about your experience...", color = Slate400) },
                        shape = RoundedCornerShape(12.dp), minLines = 2,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Availability", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Weekday Evenings", "Weekends", "Flexible").forEach { opt ->
                            FilterChip(
                                selected = mentorAvailability == opt,
                                onClick = { mentorAvailability = opt },
                                label = { Text(opt, fontSize = 12.sp) },
                                shape = PillShape,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        mentorViewModel.registerAsMentor(
                            userId = userId,
                            fullName = userName,
                            email = userEmail,
                            role = userRole.name.lowercase(),
                            expertise = mentorExpertise,
                            bio = mentorBio,
                            availability = mentorAvailability,
                        )
                        showBecomeMentorDialog = false
                    },
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Secondary),
                    enabled = mentorExpertise.isNotBlank(),
                ) { Text("Submit Registration", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showBecomeMentorDialog = false }) { Text("Cancel", color = Slate500) }
            },
        )
    }
}
