package com.campus2career.ui.screens.internship

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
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
import com.campus2career.data.model.InternshipType
import com.campus2career.ui.components.*
import com.campus2career.ui.theme.*
import com.campus2career.ui.viewmodel.InternshipViewModel
import com.campus2career.util.stipendRange
import kotlinx.coroutines.launch

@Composable
fun InternshipMarketplaceScreen(
    onNavigateToDetail: (String) -> Unit,
    viewModel: InternshipViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadInternships() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Internship Marketplace", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = Slate900)
        Spacer(Modifier.height(4.dp))
        Text("Discover opportunities tailored to your skills.", fontSize = 14.sp, color = OnSurfaceVariant)
        Spacer(Modifier.height(16.dp))

        // Search
        AppSearchBar(query = state.searchQuery, onQueryChange = { viewModel.updateSearch(it) }, placeholder = "Search internships...")

        Spacer(Modifier.height(12.dp))

        // Type filters
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = state.selectedType == null, onClick = { viewModel.filterByType(null) }, label = { Text("All", fontWeight = FontWeight.Bold, fontSize = 12.sp) }, shape = PillShape)
            InternshipType.entries.forEach { type ->
                FilterChip(
                    selected = state.selectedType == type,
                    onClick = { viewModel.filterByType(if (state.selectedType == type) null else type) },
                    label = { Text(type.name.lowercase().replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    shape = PillShape,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (state.loading) {
            repeat(4) { LoadingShimmer(Modifier.fillMaxWidth().height(160.dp).padding(vertical = 4.dp)) }
        } else if (state.error != null) {
            Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFE53935), modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Failed to load internships", fontWeight = FontWeight.Bold, color = Slate500)
                    Text(state.error ?: "", fontSize = 12.sp, color = Slate400, modifier = Modifier.padding(top = 4.dp))
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { viewModel.loadInternships() }, shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                        Text("Retry", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else if (state.internships.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.SearchOff, contentDescription = null, tint = Slate300, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No internships found", fontWeight = FontWeight.Bold, color = Slate500)
                    Text("Try adjusting your search or filters.", fontSize = 13.sp, color = Slate400)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { viewModel.loadInternships() }, shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                        Text("Refresh", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyVerticalGrid(columns = GridCells.Fixed(1), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.internships) { intern ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(1.dp),
                        onClick = { onNavigateToDetail(intern.id) },
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Box(Modifier.size(48.dp).background(PrimaryContainer.copy(0.2f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                                    Text(intern.company?.companyName?.firstOrNull()?.toString() ?: "C", fontWeight = FontWeight.Bold, color = Primary, fontSize = 20.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(intern.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate900)
                                    Text("${intern.company?.companyName ?: "Company"} • ${intern.company?.location ?: "Remote"}", fontSize = 12.sp, color = Slate500, modifier = Modifier.padding(top = 2.dp))
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                intern.skillsRequired?.take(4)?.forEach { SkillChip(it) }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(stipendRange(intern.stipendMin, intern.stipendMax), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Primary)
                                Surface(shape = PillShape, color = Slate100) {
                                    Text(intern.type.name.lowercase().replaceFirstChar { it.uppercase() }, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate600)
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
@Composable
fun InternshipDetailScreen(
    internshipId: String,
    onBack: () -> Unit,
    viewModel: InternshipViewModel = hiltViewModel(),
    authViewModel: com.campus2career.ui.viewmodel.AuthViewModel = hiltViewModel(),
    studentViewModel: com.campus2career.ui.viewmodel.StudentViewModel = hiltViewModel(),
) {
    val detail by viewModel.detail.collectAsState()
    val authState by authViewModel.authState.collectAsState()
    LaunchedEffect(internshipId) { viewModel.loadDetail(internshipId) }

    // Apply state
    var applyLoading by remember { mutableStateOf(false) }
    var applySuccess by remember { mutableStateOf(false) }
    var applyError by remember { mutableStateOf<String?>(null) }
    var alreadyApplied by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Internship Details", fontWeight = FontWeight.Bold) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        if (detail == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Primary) }
        } else {
            val intern = detail!!
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
                // Header
                Card(shape = LargeCardShape, colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
                    Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Primary, PrimaryDim)), LargeCardShape).padding(24.dp)) {
                        Column {
                            Text(intern.title, fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Color.White)
                            Text("${intern.company?.companyName ?: "Company"} • ${intern.company?.location ?: "Remote"}", fontSize = 14.sp, color = PrimaryContainer, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Details
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DetailChip(Icons.Default.Schedule, "${intern.durationMonths} months")
                    DetailChip(Icons.Default.LocationOn, intern.type.name.lowercase().replaceFirstChar { it.uppercase() })
                    DetailChip(Icons.Default.CurrencyRupee, stipendRange(intern.stipendMin, intern.stipendMax))
                }

                Spacer(Modifier.height(24.dp))
                Text("Description", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Slate900)
                Spacer(Modifier.height(8.dp))
                Text(intern.description, fontSize = 14.sp, color = OnSurfaceVariant, lineHeight = 22.sp)

                Spacer(Modifier.height(24.dp))
                Text("Required Skills", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Slate900)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    intern.skillsRequired?.forEach { SkillChip(it) }
                }

                Spacer(Modifier.height(32.dp))

                // Apply Button with real functionality
                when {
                    applySuccess || alreadyApplied -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = PillShape,
                            color = if (applySuccess) SecondaryContainer else Slate100,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        if (applySuccess) Icons.Default.CheckCircle else Icons.Default.Info,
                                        contentDescription = null,
                                        tint = if (applySuccess) Secondary else Slate500,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        if (applySuccess) "Application Submitted!" else "Already Applied",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = if (applySuccess) OnSecondaryContainer else Slate600,
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        GradientButton(
                            text = if (applyLoading) "Submitting..." else "Apply Now",
                            onClick = {
                                val studentId = authState.profile?.id
                                if (studentId.isNullOrBlank()) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Please log in to apply for internships.")
                                    }
                                    return@GradientButton
                                }
                                applyLoading = true
                                applyError = null
                                scope.launch {
                                    try {
                                        val success = studentViewModel.applyToInternship(
                                            studentId = studentId,
                                            internshipId = internshipId,
                                            coverLetter = null,
                                        )
                                        if (success) {
                                            applySuccess = true
                                            snackbarHostState.showSnackbar("🎉 Application submitted successfully!")
                                        } else {
                                            alreadyApplied = true
                                            snackbarHostState.showSnackbar("You have already applied to this internship.")
                                        }
                                    } catch (e: Exception) {
                                        applyError = e.message
                                        snackbarHostState.showSnackbar("Failed to apply: ${e.message ?: "Unknown error"}")
                                    } finally {
                                        applyLoading = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            loading = applyLoading,
                        )
                    }
                }

                // Error message
                applyError?.let { error ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = error,
                        fontSize = 12.sp,
                        color = Error,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DetailChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Surface(shape = PillShape, color = SurfaceContainerLow) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = Primary, modifier = Modifier.size(16.dp))
            Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate600)
        }
    }
}
