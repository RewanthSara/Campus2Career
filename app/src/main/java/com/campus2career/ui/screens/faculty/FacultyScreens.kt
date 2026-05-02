package com.campus2career.ui.screens.faculty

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
import com.campus2career.ui.viewmodel.FacultyViewModel
import com.campus2career.util.formatShortDate
import com.campus2career.util.getGreeting

@Composable
fun FacultyDashboardScreen(
    onNavigateToStudents: () -> Unit,
    onNavigateToAssignments: () -> Unit,
    onNavigateToAssignTasks: () -> Unit,
    onNavigateToApprovals: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
    facultyViewModel: FacultyViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsState()
    val dashState by facultyViewModel.dashboardState.collectAsState()
    val profile = authState.profile
    val name = profile?.fullName?.split(" ")?.firstOrNull() ?: "Professor"

    LaunchedEffect(profile?.id) { profile?.id?.let { facultyViewModel.loadDashboard(it) } }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Card(shape = LargeCardShape, colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
            Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Tertiary, TertiaryDim)), LargeCardShape).padding(24.dp)) {
                Column {
                    Text("${getGreeting()}, $name", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Color.White)
                    Text("Monitor and guide your students' progress.", fontSize = 14.sp, color = OnTertiary.copy(alpha = 0.8f))
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onNavigateToAssignTasks, shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Color.White)) {
                            Icon(Icons.Default.AddTask, contentDescription = null, tint = Tertiary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Assign Task", fontWeight = FontWeight.Bold, color = Tertiary, fontSize = 13.sp)
                        }
                        OutlinedButton(onClick = onNavigateToStudents, shape = PillShape) {
                            Text("View Students", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(Icons.Default.School, "Students", dashState.students.size.toString(), "Monitored", Blue50, Blue600, Blue600, Blue50, Modifier.weight(1f))
            StatCard(Icons.Default.Assignment, "Tasks", dashState.assignments.size.toString(), "Assigned", Amber50, Amber600, Amber600, Amber50, Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Recent Assignments", fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Slate900)
            TextButton(onClick = onNavigateToAssignments) { Text("View All", fontWeight = FontWeight.Bold, color = Primary) }
        }
        Spacer(Modifier.height(8.dp))

        dashState.assignments.take(5).forEach { a ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).background(TertiaryContainer.copy(0.3f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Assignment, contentDescription = null, tint = Tertiary, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(a.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                        Text("Due: ${formatShortDate(a.dueDate ?: "")}", fontSize = 12.sp, color = Slate500)
                    }
                    Surface(shape = PillShape, color = when (a.status) { AssignmentStatus.ACTIVE -> Amber50; AssignmentStatus.COMPLETED -> SecondaryContainer.copy(0.3f); else -> ErrorContainer.copy(0.2f) }) {
                        Text(a.status.name.lowercase().replaceFirstChar { it.uppercase() }, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = when (a.status) { AssignmentStatus.ACTIVE -> Amber600; AssignmentStatus.COMPLETED -> Secondary; else -> Error })
                    }
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable fun AssignmentManagementScreen(facultyViewModel: FacultyViewModel = hiltViewModel(), authViewModel: AuthViewModel = hiltViewModel()) {
    val authState by authViewModel.authState.collectAsState()
    val dashState by facultyViewModel.dashboardState.collectAsState()
    LaunchedEffect(authState.profile?.id) { authState.profile?.id?.let { facultyViewModel.loadDashboard(it) } }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Assignment Management", fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Slate900)
        Spacer(Modifier.height(16.dp))
        dashState.assignments.forEach { a ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text(a.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                    a.description?.let { Text(it, fontSize = 12.sp, color = Slate500, modifier = Modifier.padding(top = 4.dp)) }
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {}, shape = PillShape) { Text("View Submissions", fontSize = 12.sp) }
                        OutlinedButton(onClick = { facultyViewModel.deleteAssignment(a.id) }, shape = PillShape, colors = ButtonDefaults.outlinedButtonColors(contentColor = Error)) { Text("Delete", fontSize = 12.sp) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AssignTasksScreen(onBack: () -> Unit, facultyViewModel: FacultyViewModel = hiltViewModel(), authViewModel: AuthViewModel = hiltViewModel()) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val authState by authViewModel.authState.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Assign New Task", fontWeight = FontWeight.Bold) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text("Title", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = title, onValueChange = { title = it }, modifier = Modifier.fillMaxWidth(), shape = InputShape, singleLine = true, colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SurfaceContainerLowest, focusedContainerColor = SurfaceContainerLowest, unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed))
            Spacer(Modifier.height(14.dp))
            Text("Description", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = description, onValueChange = { description = it }, modifier = Modifier.fillMaxWidth(), shape = InputShape, minLines = 3, colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SurfaceContainerLowest, focusedContainerColor = SurfaceContainerLowest, unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed))
            Spacer(Modifier.height(24.dp))
            GradientButton(text = "Create Assignment", onClick = {
                val assignment = Assignment(facultyId = authState.profile?.id ?: "", title = title, description = description)
                facultyViewModel.createAssignment(assignment); onBack()
            }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable fun StudentMonitorScreen(
    onStartChat: (String, String) -> Unit = { _, _ -> },
    onVideoCall: (String, String) -> Unit = { _, _ -> },
    facultyViewModel: FacultyViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsState()
    val dashState by facultyViewModel.dashboardState.collectAsState()
    LaunchedEffect(authState.profile?.id) { authState.profile?.id?.let { facultyViewModel.loadDashboard(it) } }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Student Monitor", fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Slate900)
        Spacer(Modifier.height(8.dp))
        Text("Track student progress and internship engagement.", fontSize = 14.sp, color = OnSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        dashState.students.forEach { student ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarImage(url = student.avatarUrl, name = student.fullName, size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(student.fullName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                            Text(student.university ?: student.email, fontSize = 12.sp, color = Slate500)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Slate400)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OutlinedButton(
                            onClick = { onStartChat(student.id, student.fullName) },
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
                            onClick = { onVideoCall(student.id, student.fullName) },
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

@Composable fun ApprovalPanelScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Approval Panel", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Slate900)
        Spacer(Modifier.height(8.dp))
        Text("Review and approve pending internship applications.", fontSize = 14.sp, color = OnSurfaceVariant)
        Spacer(Modifier.height(32.dp))
        Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.FactCheck, contentDescription = null, tint = Slate300, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(12.dp))
                Text("No pending approvals", fontWeight = FontWeight.Bold, color = Slate500)
                Text("All caught up!", fontSize = 13.sp, color = Slate400)
            }
        }
    }
}
