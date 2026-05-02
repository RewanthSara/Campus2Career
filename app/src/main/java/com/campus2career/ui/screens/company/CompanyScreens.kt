package com.campus2career.ui.screens.company

import androidx.compose.foundation.background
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
import com.campus2career.data.model.*
import com.campus2career.ui.components.*
import com.campus2career.ui.theme.*
import com.campus2career.ui.viewmodel.AuthViewModel
import com.campus2career.ui.viewmodel.CompanyViewModel
import com.campus2career.util.getGreeting
import kotlinx.coroutines.launch

@Composable
fun CompanyDashboardScreen(
    onNavigateToPost: () -> Unit,
    onNavigateToManage: () -> Unit,
    onNavigateToApplicants: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
    companyViewModel: CompanyViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsState()
    val dashState by companyViewModel.dashboardState.collectAsState()
    val profile = authState.profile
    val companyName = profile?.companyName ?: "Company"

    LaunchedEffect(profile?.id) { profile?.id?.let { companyViewModel.loadDashboard(it) } }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        // Welcome
        Card(shape = LargeCardShape, colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
            Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Secondary, SecondaryDim)), LargeCardShape).padding(24.dp)) {
                Column {
                    Text("${getGreeting()}, $companyName", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Color.White)
                    Text("Manage your internship postings and find top talent.", fontSize = 14.sp, color = OnSecondary.copy(alpha = 0.8f))
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onNavigateToPost, shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Color.White), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.AddCircle, contentDescription = null, tint = Secondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Post Internship", fontWeight = FontWeight.Bold, color = Secondary, fontSize = 13.sp, maxLines = 1)
                        }
                        OutlinedButton(onClick = onNavigateToApplicants, shape = PillShape, modifier = Modifier.weight(1f)) {
                            Text("Applicants", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp, maxLines = 1)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(Icons.Default.Work, "Postings", dashState.internships.size.toString(), "Active", Blue50, Blue600, Blue600, Blue50, Modifier.weight(1f))
            StatCard(Icons.Default.Groups, "Applicants", dashState.totalApplicants.toString(), "Total", Amber50, Amber600, Amber600, Amber50, Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Your Internships", fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Slate900)
            TextButton(onClick = onNavigateToManage) { Text("Manage All", fontWeight = FontWeight.Bold, color = Primary) }
        }
        Spacer(Modifier.height(8.dp))

        if (dashState.internships.isEmpty()) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(32.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.PostAdd, contentDescription = null, tint = Slate300, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No internships posted yet", fontWeight = FontWeight.Bold, color = Slate500)
                    Text("Start by posting your first internship!", fontSize = 13.sp, color = Slate400)
                }
            }
        } else {
            dashState.internships.take(5).forEach { intern ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(intern.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                            Text("${intern.type.name.lowercase().replaceFirstChar { it.uppercase() }} • ${intern.durationMonths} months", fontSize = 12.sp, color = Slate500)
                        }
                        Surface(shape = PillShape, color = if (intern.status == InternshipStatus.ACTIVE) SecondaryContainer.copy(0.3f) else Slate100) {
                            Text(intern.status.name.lowercase().replaceFirstChar { it.uppercase() }, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (intern.status == InternshipStatus.ACTIVE) Secondary else Slate500)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostInternshipScreen(onBack: () -> Unit, companyViewModel: CompanyViewModel = hiltViewModel(), authViewModel: AuthViewModel = hiltViewModel()) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(InternshipType.REMOTE) }
    var stipendMin by remember { mutableStateOf("") }
    var stipendMax by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("3") }
    var skills by remember { mutableStateOf("") }
    var posting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val authState by authViewModel.authState.collectAsState()
    val postSuccess by companyViewModel.postSuccess.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Handle post success
    LaunchedEffect(postSuccess) {
        when (postSuccess) {
            true -> {
                snackbarHostState.showSnackbar("✅ Internship published successfully!")
                posting = false
                onBack()
            }
            false -> {
                error = "Failed to publish. Please try again."
                posting = false
            }
            null -> {} // no-op
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Post Internship", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            error?.let {
                Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFEE2E2)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Error, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(it, fontSize = 13.sp, color = Color(0xFFDC2626))
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Title
            Text("Title *", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = title, onValueChange = { title = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("e.g. Software Engineering Intern") }, shape = InputShape, singleLine = true, colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SurfaceContainerLowest, focusedContainerColor = SurfaceContainerLowest, unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed))
            Spacer(Modifier.height(14.dp))

            // Description
            Text("Description *", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = description, onValueChange = { description = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Describe the role, responsibilities, and requirements...") }, shape = InputShape, singleLine = false, minLines = 3, colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SurfaceContainerLowest, focusedContainerColor = SurfaceContainerLowest, unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed))
            Spacer(Modifier.height(14.dp))

            // Location
            Text("Location", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = location, onValueChange = { location = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("e.g. Bangalore, India") }, shape = InputShape, singleLine = true, colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SurfaceContainerLowest, focusedContainerColor = SurfaceContainerLowest, unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed))
            Spacer(Modifier.height(14.dp))

            // Type selector
            Text("Type", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InternshipType.values().forEach { t ->
                    FilterChip(
                        selected = type == t,
                        onClick = { type = t },
                        label = { Text(t.name.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 13.sp) },
                        shape = PillShape,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))

            // Skills
            Text("Skills (comma-separated)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = skills, onValueChange = { skills = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("React, Python, SQL") }, shape = InputShape, singleLine = true, colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SurfaceContainerLowest, focusedContainerColor = SurfaceContainerLowest, unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed))
            Spacer(Modifier.height(14.dp))

            // Stipend row
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Min Stipend (₹)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = stipendMin, onValueChange = { stipendMin = it.filter { c -> c.isDigit() } }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("5000") }, shape = InputShape, singleLine = true, colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SurfaceContainerLowest, focusedContainerColor = SurfaceContainerLowest, unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed))
                }
                Column(Modifier.weight(1f)) {
                    Text("Max Stipend (₹)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = stipendMax, onValueChange = { stipendMax = it.filter { c -> c.isDigit() } }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("15000") }, shape = InputShape, singleLine = true, colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SurfaceContainerLowest, focusedContainerColor = SurfaceContainerLowest, unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed))
                }
            }
            Spacer(Modifier.height(14.dp))

            // Duration
            Text("Duration (months)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = duration, onValueChange = { duration = it.filter { c -> c.isDigit() } }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("3") }, shape = InputShape, singleLine = true, colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SurfaceContainerLowest, focusedContainerColor = SurfaceContainerLowest, unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed))

            Spacer(Modifier.height(28.dp))
            GradientButton(
                text = if (posting) "Publishing..." else "Publish Internship",
                loading = posting,
                onClick = {
                    error = null
                    when {
                        title.isBlank() -> error = "Please enter a title"
                        description.isBlank() -> error = "Please enter a description"
                        authState.profile?.id == null -> error = "Please log in again"
                        else -> {
                            posting = true
                            val internship = Internship(
                                companyId = authState.profile?.id,
                                title = title,
                                description = description,
                                location = location.ifBlank { "Remote" },
                                type = type,
                                stipendMin = stipendMin.toIntOrNull(),
                                stipendMax = stipendMax.toIntOrNull(),
                                durationMonths = duration.toIntOrNull() ?: 3,
                                skillsRequired = skills.split(",").map { it.trim() }.filter { it.isNotBlank() },
                            )
                            companyViewModel.postInternship(internship)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable fun ManageInternshipsScreen(companyViewModel: CompanyViewModel = hiltViewModel(), authViewModel: AuthViewModel = hiltViewModel()) {
    val authState by authViewModel.authState.collectAsState()
    val dashState by companyViewModel.dashboardState.collectAsState()
    LaunchedEffect(authState.profile?.id) { authState.profile?.id?.let { companyViewModel.loadDashboard(it) } }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Manage Internships", fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Slate900)
        Spacer(Modifier.height(16.dp))
        dashState.internships.forEach { intern ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text(intern.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                    Text("${intern.type.name.lowercase().replaceFirstChar { it.uppercase() }} • ${intern.durationMonths} months", fontSize = 12.sp, color = Slate500, modifier = Modifier.padding(top = 4.dp))
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {}, shape = PillShape) { Text("Edit", fontSize = 12.sp) }
                        OutlinedButton(onClick = { companyViewModel.deleteInternship(intern.id) }, shape = PillShape, colors = ButtonDefaults.outlinedButtonColors(contentColor = Error)) { Text("Delete", fontSize = 12.sp) }
                    }
                }
            }
        }
    }
}

@Composable fun ApplicantListScreen(
    onNavigateToCandidate: (String) -> Unit,
    onStartChat: (String, String) -> Unit = { _, _ -> },
    onVideoCall: (String, String) -> Unit = { _, _ -> },
    companyViewModel: CompanyViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val applicants by companyViewModel.applicants.collectAsState()
    val authState by authViewModel.authState.collectAsState()
    val companyId = authState.profile?.id

    // Load all applicants for this company on mount
    LaunchedEffect(companyId) {
        companyId?.let { companyViewModel.loadAllApplicants(it) }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Applicants", fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Slate900)
        Text("${applicants.size} total applications", fontSize = 13.sp, color = Slate500)
        Spacer(Modifier.height(16.dp))
        if (companyId == null) {
            Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                Text("Loading...", color = Slate500)
            }
        } else if (applicants.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Groups, contentDescription = null, tint = Slate300, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No applicants yet", fontWeight = FontWeight.Bold, color = Slate500)
                    Text("Applications will appear here once students apply.", fontSize = 13.sp, color = Slate400)
                }
            }
        } else {
            applicants.forEach { app ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    onClick = { app.student?.id?.let(onNavigateToCandidate) },
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AvatarImage(url = app.student?.avatarUrl, name = app.student?.fullName ?: "?", size = 44.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(app.student?.fullName ?: "Student", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                                Text(app.student?.university ?: "", fontSize = 12.sp, color = Slate500)
                                if (app.internship != null) {
                                    Text("Applied for: ${app.internship.title}", fontSize = 11.sp, color = Primary, fontWeight = FontWeight.Medium)
                                }
                            }
                            ApplicationStatusChip(app.status)
                        }
                        // Accept / Reject actions for PENDING applications
                        if (app.status == com.campus2career.data.model.ApplicationStatus.PENDING) {
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        companyViewModel.updateApplicationStatus(app.id, com.campus2career.data.model.ApplicationStatus.ACCEPTED)
                                        companyId?.let { companyViewModel.loadAllApplicants(it) }
                                    },
                                    modifier = Modifier.weight(1f).height(36.dp),
                                    shape = PillShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = Secondary),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Accept", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        companyViewModel.updateApplicationStatus(app.id, com.campus2career.data.model.ApplicationStatus.REJECTED)
                                        companyId?.let { companyViewModel.loadAllApplicants(it) }
                                    },
                                    modifier = Modifier.weight(1f).height(36.dp),
                                    shape = PillShape,
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = Error)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Reject", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Error)
                                }
                            }
                        }
                        // Chat & Video Call actions
                        if (app.student?.id != null) {
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                OutlinedButton(
                                    onClick = { onStartChat(app.student.id, app.student.fullName) },
                                    shape = PillShape,
                                    modifier = Modifier.height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                ) {
                                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Chat", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = { onVideoCall(app.student.id, app.student.fullName) },
                                    shape = PillShape,
                                    modifier = Modifier.height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                ) {
                                    Icon(Icons.Default.VideoCall, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Video Call", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun CandidateDetailsScreen(candidateId: String, onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Candidate Details", fontWeight = FontWeight.Bold) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text("Candidate ID: $candidateId", fontSize = 14.sp, color = Slate500)
            Spacer(Modifier.height(16.dp))
            Text("Full candidate profile with resume, skills, and actions will be displayed here.", fontSize = 14.sp, color = OnSurfaceVariant)
        }
    }
}
