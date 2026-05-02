package com.campus2career.ui.screens.student

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campus2career.ui.components.*
import com.campus2career.ui.theme.*
import com.campus2career.ui.viewmodel.AIViewModel
import com.campus2career.ui.viewmodel.AuthViewModel
import com.campus2career.ui.viewmodel.StudentViewModel
import com.campus2career.util.formatShortDate
import com.campus2career.util.getGreeting

@Composable
fun StudentDashboardScreen(
    onNavigateToInternships: () -> Unit,
    onNavigateToApplications: () -> Unit,
    onNavigateToSkillLab: () -> Unit,
    onNavigateToMentorship: () -> Unit,
    onNavigateToInternshipDetail: (String) -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
    studentViewModel: StudentViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsState()
    val dashState by studentViewModel.dashboardState.collectAsState()
    val profile = authState.profile
    val firstName = profile?.fullName?.split(" ")?.firstOrNull() ?: "there"

    LaunchedEffect(profile?.id) {
        profile?.id?.let { studentViewModel.loadDashboard(it) }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        // ── Welcome Card ──
        Card(
            shape = LargeCardShape,
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        ) {
            Box(
                Modifier.fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Primary, Teal900)), LargeCardShape)
                    .padding(24.dp),
            ) {
                // Glow orbs
                Box(Modifier.size(200.dp).offset(x = 200.dp, y = (-60).dp).background(Teal400.copy(alpha = 0.1f), CircleShape).blur(80.dp))
                Box(Modifier.size(200.dp).offset(x = (-60).dp, y = 60.dp).background(PrimaryFixed.copy(alpha = 0.1f), CircleShape).blur(80.dp))

                Column {
                    Surface(shape = PillShape, color = Color.White.copy(alpha = 0.1f)) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Text("AI Career Insight", fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Color.White)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "${getGreeting()}, $firstName.",
                        fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = Color.White,
                    )
                    Text(
                        "Your career trajectory looks promising.",
                        fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = PrimaryFixed,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (dashState.stats.total > 0) "You've applied to ${dashState.stats.total} internship${if (dashState.stats.total > 1) "s" else ""}. ${if (dashState.stats.accepted > 0) "🎉 ${dashState.stats.accepted} offer!" else "Keep going!"}"
                        else "Start applying to internships to track your progress here.",
                        fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f), lineHeight = 20.sp,
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onNavigateToInternships, shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Color.White), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                            Text("Browse Internships", fontWeight = FontWeight.Bold, color = Primary, fontSize = 12.sp, maxLines = 1)
                        }
                        OutlinedButton(onClick = onNavigateToApplications, shape = PillShape, border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(width = 1.dp), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                            Text("My Apps", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Stats ──
        Row(Modifier.fillMaxWidth()) {
            StatCard(icon = Icons.Default.Send, label = "Applied", value = dashState.stats.total.toString(), badge = "Total", iconBgColor = Blue50, iconColor = Blue600, badgeColor = Blue600, badgeBgColor = Blue50, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            StatCard(icon = Icons.Default.VideoCall, label = "Interviewing", value = dashState.stats.shortlisted.toString(), badge = "Active", iconBgColor = Amber50, iconColor = Amber600, badgeColor = Amber600, badgeBgColor = Amber50, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        StatCard(icon = Icons.Default.Stars, label = "Offers", value = dashState.stats.accepted.toString(), badge = if (dashState.stats.accepted > 0) "🎉 Congrats!" else "Keep going!", iconBgColor = SecondaryContainer, iconColor = Secondary, badgeColor = Secondary, badgeBgColor = SecondaryContainer.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth())

        Spacer(Modifier.height(24.dp))

        // ── Recommended Internships ──
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Recommended Internships", fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Slate900, modifier = Modifier.weight(1f), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            TextButton(onClick = onNavigateToInternships) {
                Text("View All →", fontWeight = FontWeight.Bold, color = Primary, fontSize = 12.sp, maxLines = 1)
            }
        }
        Text("Curated based on your profile.", fontSize = 12.sp, color = Slate500)
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(dashState.internships) { intern ->
                InternshipCard(
                    title = intern.title,
                    company = intern.company?.companyName ?: "Company",
                    location = intern.company?.location ?: "Remote",
                    skills = intern.skillsRequired ?: emptyList(),
                    onClick = { onNavigateToInternshipDetail(intern.id) },
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── Quick Actions ──
        Text("Quick Actions", fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Slate900)
        Spacer(Modifier.height(12.dp))
        Card(shape = LargeCardShape, colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(1.dp)) {
            Column(Modifier.padding(16.dp)) {
                QuickActionItem(Icons.Default.UploadFile, "Complete your profile", "Add your skills and bio.", PrimaryContainer.copy(0.3f), PrimaryDim)
                QuickActionItem(Icons.Default.AutoAwesome, "Build AI Resume", "Let AI craft a job-ready resume.", SecondaryContainer.copy(0.5f), SecondaryDim)
                QuickActionItem(Icons.Default.Psychology, "Complete a Skill Quiz", "Level up to unlock new roles.", TertiaryContainer.copy(0.5f), TertiaryDim, onClick = onNavigateToSkillLab)
                Spacer(Modifier.height(12.dp))
                Button(onClick = onNavigateToInternships, modifier = Modifier.fillMaxWidth(), shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                    Text("Browse All Internships", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── Pending Assignments ──
        if (dashState.assignments.isNotEmpty()) {
            Card(shape = LargeCardShape, colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(1.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Assignment, contentDescription = null, tint = Amber600)
                        Text("Pending Assignments", fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Slate900)
                    }
                    Spacer(Modifier.height(12.dp))
                    dashState.assignments.forEach { a ->
                        Row(
                            Modifier.fillMaxWidth().background(Slate50, RoundedCornerShape(12.dp)).padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(a.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                                Text("Due: ${formatShortDate(a.dueDate ?: "")}", fontSize = 12.sp, color = Slate500)
                            }
                            Button(onClick = {}, shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Primary), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                                Text("Submit", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── Mentorship & Skill Lab Cards ──
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(modifier = Modifier.weight(1f), shape = ExtraLargeCardShape, colors = CardDefaults.cardColors(containerColor = TertiaryFixed.copy(alpha = 0.2f)), onClick = onNavigateToMentorship) {
                Column(Modifier.padding(16.dp)) {
                    Surface(shape = PillShape, color = Tertiary) { Text("Mentorship", Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 1.sp) }
                    Spacer(Modifier.height(12.dp))
                    Text("Connect with Senior Mentors", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = TertiaryDim, lineHeight = 20.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Book your free 15-min session.", fontSize = 10.sp, color = OnTertiaryFixedVariant)
                    Spacer(Modifier.height(14.dp))
                    Surface(shape = PillShape, color = Tertiary) { Text("Browse Mentors", Modifier.padding(horizontal = 14.dp, vertical = 8.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White) }
                }
            }
            Card(modifier = Modifier.weight(1f), shape = ExtraLargeCardShape, colors = CardDefaults.cardColors(containerColor = SecondaryFixed.copy(alpha = 0.2f)), onClick = onNavigateToSkillLab) {
                Column(Modifier.padding(16.dp)) {
                    Surface(shape = PillShape, color = Secondary) { Text("Skill Lab", Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 1.sp) }
                    Spacer(Modifier.height(12.dp))
                    Text("Master New Skills", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = SecondaryDim, lineHeight = 20.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Earn badges recognized by top employers.", fontSize = 10.sp, color = OnSecondaryFixedVariant)
                    Spacer(Modifier.height(14.dp))
                    Surface(shape = PillShape, color = Secondary) { Text("Start Learning", Modifier.padding(horizontal = 14.dp, vertical = 8.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White) }
                }
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun QuickActionItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, desc: String, bgColor: Color, iconColor: Color, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(40.dp).background(bgColor, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Slate900)
            Text(desc, fontSize = 10.sp, color = Slate500)
        }
    }
}

// ── ApplicationTrackerScreen ──
@Composable
fun ApplicationTrackerScreen(
    onNavigateToDetail: (String) -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
    studentViewModel: StudentViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsState()
    val trackerState by studentViewModel.trackerState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("All", "Pending", "Shortlisted", "Accepted", "Rejected")
    val statuses = listOf(null, com.campus2career.data.model.ApplicationStatus.PENDING, com.campus2career.data.model.ApplicationStatus.SHORTLISTED, com.campus2career.data.model.ApplicationStatus.ACCEPTED, com.campus2career.data.model.ApplicationStatus.REJECTED)

    LaunchedEffect(authState.profile?.id) {
        authState.profile?.id?.let { studentViewModel.loadApplications(it) }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("My Applications", fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Slate900)
        Spacer(Modifier.height(16.dp))

        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 0.dp, containerColor = Color.Transparent) {
            tabs.forEachIndexed { index, title ->
                Tab(selected = selectedTab == index, onClick = {
                    selectedTab = index
                    authState.profile?.id?.let { studentViewModel.loadApplications(it, statuses[index]) }
                }) {
                    Text(title, Modifier.padding(horizontal = 12.dp, vertical = 12.dp), fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium, color = if (selectedTab == index) Primary else Slate500)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (trackerState.loading) {
            repeat(3) { LoadingShimmer(Modifier.fillMaxWidth().height(80.dp).padding(vertical = 4.dp)) }
        } else if (trackerState.applications.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Description, contentDescription = null, tint = Slate300, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(16.dp))
                    Text("No applications yet", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate500)
                    Text("Start browsing internships to apply!", fontSize = 13.sp, color = Slate400)
                }
            }
        } else {
            trackerState.applications.forEach { app ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    onClick = { app.internship?.id?.let(onNavigateToDetail) },
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).background(PrimaryContainer.copy(0.2f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                            Text(app.internship?.company?.companyName?.firstOrNull()?.toString() ?: "C", fontWeight = FontWeight.Bold, color = Primary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(app.internship?.title ?: "Internship", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                            Text(app.internship?.company?.companyName ?: "Company", fontSize = 12.sp, color = Slate500)
                        }
                        ApplicationStatusChip(app.status)
                    }
                }
            }
        }
    }
}

// ── StudentLogbookScreen ──
@Composable
fun StudentLogbookScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    studentViewModel: StudentViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsState()
    val entries by studentViewModel.logbookEntries.collectAsState()
    val stats by studentViewModel.logbookStats.collectAsState()

    LaunchedEffect(authState.profile?.id) {
        authState.profile?.id?.let { studentViewModel.loadLogbook(it) }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("My Logbook", fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Slate900)
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(Icons.Default.EventNote, "Entries", stats.totalEntries.toString(), "Total", Blue50, Blue600, Blue600, Blue50, Modifier.weight(1f))
            StatCard(Icons.Default.Schedule, "Hours", stats.totalHours.toInt().toString(), "Logged", Amber50, Amber600, Amber600, Amber50, Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
        entries.forEach { entry ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(entry.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                        Text(formatShortDate(entry.date), fontSize = 11.sp, color = Slate500)
                    }
                    entry.description?.let { Text(it, fontSize = 12.sp, color = Slate600, modifier = Modifier.padding(top = 4.dp)) }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        entry.skillsLearned?.forEach { SkillChip(it) }
                    }
                }
            }
        }
    }
}

// ── SkillLabScreen ──
@Composable
fun SkillLabScreen(
    aiViewModel: AIViewModel = hiltViewModel(),
) {
    var activeQuiz by remember { mutableStateOf<String?>(null) }
    val quizRawText by aiViewModel.quizRawText.collectAsState()
    val quizLoading by aiViewModel.quizLoading.collectAsState()
    val quizReview by aiViewModel.quizReview.collectAsState()
    val reviewLoading by aiViewModel.reviewLoading.collectAsState()

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Skill Lab", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = Slate900)
        Spacer(Modifier.height(8.dp))
        Text("AI-powered assessments with 20 custom questions per topic.", fontSize = 14.sp, color = OnSurfaceVariant)
        Spacer(Modifier.height(24.dp))

        val categories = listOf(
            Triple("Frontend Development", "React, TypeScript, CSS, HTML", Icons.Default.Code),
            Triple("Backend Engineering", "Node.js, Python, SQL, APIs", Icons.Default.Storage),
            Triple("Data Science & ML", "Python, TensorFlow, Analytics", Icons.Default.Analytics),
            Triple("UI/UX Design", "Figma, Design Thinking, Prototyping", Icons.Default.Palette),
            Triple("Product Management", "Strategy, Roadmaps, Agile, Scrum", Icons.Default.RocketLaunch),
            Triple("Soft Skills", "Communication, Leadership, Teamwork", Icons.Default.People),
        )

        categories.forEach { (title, desc, icon) ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                onClick = {
                    activeQuiz = title
                    aiViewModel.generateQuiz(title, 20)
                },
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).background(PrimaryContainer.copy(0.3f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = Primary, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                        Text(desc, fontSize = 11.sp, color = Slate500)
                        Text("20 AI questions \u2022 Tap to start", fontSize = 10.sp, color = Primary, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 2.dp))
                    }
                    Icon(Icons.Default.PlayArrow, contentDescription = "Start Quiz", tint = Primary, modifier = Modifier.size(24.dp))
                }
            }
        }
    }

    // Quiz Dialog
    activeQuiz?.let { category ->
        if (quizLoading) {
            AlertDialog(
                onDismissRequest = { activeQuiz = null; aiViewModel.clearQuiz() },
                shape = RoundedCornerShape(24.dp),
                containerColor = Color.White,
                title = { Text(category, fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Slate900) },
                text = {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(Modifier.height(24.dp))
                        CircularProgressIndicator(color = Primary, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(16.dp))
                        Text("Generating 20 custom questions\u2026", fontSize = 14.sp, color = Slate500, fontWeight = FontWeight.Medium)
                        Text("Powered by Gemini AI", fontSize = 11.sp, color = Slate400, modifier = Modifier.padding(top = 4.dp))
                        Spacer(Modifier.height(24.dp))
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeQuiz = null; aiViewModel.clearQuiz() }) { Text("Cancel", color = Slate500) }
                },
            )
        } else if (quizRawText != null) {
            val questions = remember(quizRawText) { parseGeminiQuiz(quizRawText!!) }
            if (questions.isEmpty()) {
                AlertDialog(
                    onDismissRequest = { activeQuiz = null; aiViewModel.clearQuiz() },
                    shape = RoundedCornerShape(24.dp),
                    containerColor = Color.White,
                    title = { Text("Oops!", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                    text = { Text("Could not parse quiz questions. Please try again.", fontSize = 14.sp, color = Slate500) },
                    confirmButton = {
                        Button(onClick = { aiViewModel.generateQuiz(category, 20) }, shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                            Text("Retry", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { activeQuiz = null; aiViewModel.clearQuiz() }) { Text("Close", color = Slate500) }
                    },
                )
            } else {
                GeminiQuizDialog(
                    category = category,
                    questions = questions,
                    quizReview = quizReview,
                    reviewLoading = reviewLoading,
                    onRequestReview = { score, total, wrong ->
                        aiViewModel.generateReview(category, score, total, wrong)
                    },
                    onDismiss = { activeQuiz = null; aiViewModel.clearQuiz() },
                )
            }
        }
    }
}

private data class GeminiQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
)

private fun parseGeminiQuiz(raw: String): List<GeminiQuestion> {
    val questions = mutableListOf<GeminiQuestion>()
    val lines = raw.lines().map { it.trim() }.filter { it.isNotBlank() }
    var currentQ = ""
    val opts = mutableListOf<String>()
    var correct = -1

    for (line in lines) {
        when {
            (line.startsWith("Q") && line.contains(":")) || line.startsWith("**Q") -> {
                if (currentQ.isNotBlank() && opts.size == 4 && correct >= 0) {
                    questions.add(GeminiQuestion(currentQ, opts.toList(), correct))
                }
                currentQ = line.substringAfter(":").replace("**", "").trim()
                opts.clear()
                correct = -1
            }
            line.startsWith("A)") || line.startsWith("A.") || line.startsWith("a)") -> opts.add(line.substring(2).trim())
            line.startsWith("B)") || line.startsWith("B.") || line.startsWith("b)") -> opts.add(line.substring(2).trim())
            line.startsWith("C)") || line.startsWith("C.") || line.startsWith("c)") -> opts.add(line.substring(2).trim())
            line.startsWith("D)") || line.startsWith("D.") || line.startsWith("d)") -> opts.add(line.substring(2).trim())
            line.uppercase().startsWith("ANSWER") || line.startsWith("**ANSWER") -> {
                val letter = line.replace("**", "").substringAfter(":").trim().uppercase().firstOrNull()
                correct = when (letter) { 'A' -> 0; 'B' -> 1; 'C' -> 2; 'D' -> 3; else -> -1 }
            }
        }
    }
    if (currentQ.isNotBlank() && opts.size == 4 && correct >= 0) {
        questions.add(GeminiQuestion(currentQ, opts.toList(), correct))
    }
    return questions
}

@Composable
private fun GeminiQuizDialog(
    category: String,
    questions: List<GeminiQuestion>,
    quizReview: String?,
    reviewLoading: Boolean,
    onRequestReview: (Int, Int, List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var idx by remember { mutableIntStateOf(0) }
    var sel by remember { mutableIntStateOf(-1) }
    var answered by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    val wrong = remember { mutableListOf<String>() }
    var showReview by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = {
            Column {
                Text(category, fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Slate900)
                if (!finished && !showReview) {
                    Text("Question ${idx + 1} of ${questions.size}", fontSize = 12.sp, color = Slate500)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (idx + 1).toFloat() / questions.size },
                        modifier = Modifier.fillMaxWidth().height(4.dp),
                        color = Primary, trackColor = Slate100,
                    )
                }
            }
        },
        text = {
            when {
                showReview -> {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        if (reviewLoading) {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                Spacer(Modifier.height(16.dp))
                                CircularProgressIndicator(color = Primary, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.height(12.dp))
                                Text("Generating detailed review\u2026", fontSize = 13.sp, color = Slate500)
                                Spacer(Modifier.height(16.dp))
                            }
                        } else if (quizReview != null) {
                            Text(quizReview, fontSize = 13.sp, color = OnSurface, lineHeight = 20.sp)
                        }
                    }
                }
                finished -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        val pct = (score * 100) / questions.size
                        Text(when { pct >= 80 -> "\uD83C\uDFC6"; pct >= 60 -> "\u2B50"; pct >= 40 -> "\uD83D\uDCDA"; else -> "\uD83D\uDCAA" }, fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("$score / ${questions.size} correct", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Slate900)
                        Text("$pct% accuracy", fontSize = 14.sp, color = Primary, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            when { pct >= 80 -> "Excellent! You've mastered this!"; pct >= 60 -> "Great job! Keep learning!"; pct >= 40 -> "Good effort!"; else -> "Keep practicing!" },
                            fontSize = 13.sp, color = Slate500, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                }
                else -> {
                    val q = questions[idx]
                    Column {
                        Text(q.question, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Slate900, lineHeight = 22.sp)
                        Spacer(Modifier.height(16.dp))
                        q.options.forEachIndexed { i, opt ->
                            val bg = when {
                                !answered -> if (sel == i) PrimaryContainer.copy(0.3f) else Slate50
                                i == q.correctIndex -> Color(0xFFE8F5E9)
                                sel == i -> Color(0xFFFFEBEE)
                                else -> Slate50
                            }
                            val border = when {
                                !answered -> if (sel == i) Primary else Color.Transparent
                                i == q.correctIndex -> Color(0xFF4CAF50)
                                sel == i -> Color(0xFFF44336)
                                else -> Color.Transparent
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                shape = RoundedCornerShape(12.dp), color = bg,
                                border = androidx.compose.foundation.BorderStroke(if (border != Color.Transparent) 2.dp else 0.dp, border),
                                onClick = { if (!answered) sel = i },
                            ) {
                                Text(opt, Modifier.padding(horizontal = 14.dp, vertical = 12.dp), fontSize = 13.sp, fontWeight = if (sel == i) FontWeight.Bold else FontWeight.Medium, color = Slate900)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            when {
                showReview -> Button(onClick = onDismiss, shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Primary)) { Text("Done", fontWeight = FontWeight.Bold) }
                finished -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, shape = PillShape) { Text("Close", fontWeight = FontWeight.Bold, color = Slate500) }
                    Button(onClick = { showReview = true; onRequestReview(score, questions.size, wrong.toList()) }, shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Primary)) { Text("AI Review \u2728", fontWeight = FontWeight.Bold) }
                }
                !answered -> Button(
                    onClick = { if (sel >= 0) { answered = true; if (sel == questions[idx].correctIndex) score++ else wrong.add(questions[idx].question) } },
                    enabled = sel >= 0, shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Primary),
                ) { Text("Submit", fontWeight = FontWeight.Bold) }
                else -> Button(
                    onClick = { if (idx < questions.size - 1) { idx++; sel = -1; answered = false } else finished = true },
                    shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Primary),
                ) { Text(if (idx < questions.size - 1) "Next" else "Results", fontWeight = FontWeight.Bold) }
            }
        },
        dismissButton = {
            if (!finished && !showReview) TextButton(onClick = onDismiss) { Text("Cancel", color = Slate500) }
        },
    )
}

