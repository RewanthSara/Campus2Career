package com.campus2career.ui.screens.ai

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campus2career.data.model.ChatRole
import com.campus2career.ui.components.*
import com.campus2career.ui.theme.*
import com.campus2career.ui.viewmodel.AIViewModel
import kotlinx.coroutines.launch

// ── AI Tools Hub ──
@Composable
fun AIToolsHubScreen(
    onNavigateToAssistant: () -> Unit,
    onNavigateToResumeAnalyzer: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        // Header
        Text(
            "AI Tools",
            fontFamily = HeadlineFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = Slate900,
        )
        Text(
            "Powered by Groq — lightning-fast AI to boost your career.",
            fontSize = 14.sp,
            color = OnSurfaceVariant,
        )

        Spacer(Modifier.height(24.dp))

        // AI Career Assistant Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            onClick = onNavigateToAssistant,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(Primary, Teal700)),
                        RoundedCornerShape(24.dp),
                    )
                    .padding(24.dp),
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            Modifier
                                .size(56.dp)
                                .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.SmartToy, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                        Column {
                            Text("AI Career Assistant", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color.White, fontFamily = HeadlineFont)
                            Text("Chat with AI about your career", fontSize = 13.sp, color = PrimaryFixed)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Get personalized career advice, interview tips, skill gap analysis, cover letter help, and more.",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 20.sp,
                    )
                    Spacer(Modifier.height(16.dp))
                    Surface(shape = PillShape, color = Color.White) {
                        Text(
                            "Start Chatting →",
                            Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Primary,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // AI Resume Analyzer Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            onClick = onNavigateToResumeAnalyzer,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(Secondary, SecondaryDim)),
                        RoundedCornerShape(24.dp),
                    )
                    .padding(24.dp),
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            Modifier
                                .size(56.dp)
                                .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                        Column {
                            Text("AI Resume Analyzer", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color.White, fontFamily = HeadlineFont)
                            Text("Get AI-powered resume feedback", fontSize = 13.sp, color = SecondaryFixed)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Paste your resume text and get instant scoring, strengths analysis, improvement suggestions, and missing keywords.",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 20.sp,
                    )
                    Spacer(Modifier.height(16.dp))
                    Surface(shape = PillShape, color = Color.White) {
                        Text(
                            "Analyze Resume →",
                            Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Secondary,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Quick tips section
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(1.dp),
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Amber600, modifier = Modifier.size(24.dp))
                    Text("What you can ask AI", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate900)
                }
                Spacer(Modifier.height(16.dp))
                val tips = listOf(
                    "\"Help me write a cover letter for a software engineering internship\"",
                    "\"What skills should I learn for a data science career?\"",
                    "\"Give me tips for my first technical interview\"",
                    "\"Compare career paths: Frontend vs Backend development\"",
                    "\"Review my resume and suggest improvements\"",
                )
                tips.forEach { tip ->
                    Row(
                        Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Primary, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                        Text(tip, fontSize = 13.sp, color = Slate600, lineHeight = 18.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

// ── AI Career Assistant Chat ──
@Composable
fun AIAssistantScreen(viewModel: AIViewModel = hiltViewModel()) {
    val messages by viewModel.chatMessages.collectAsState()
    val isTyping by viewModel.isTyping.collectAsState()
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("AI Career Assistant", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Slate900)
            Text("Powered by Groq — ask about careers, interview tips, or skill gaps.", fontSize = 12.sp, color = OnSurfaceVariant)
        }

        // Messages
        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (messages.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 60.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(Modifier.size(72.dp).background(PrimaryContainer.copy(0.3f), RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.SmartToy, contentDescription = null, tint = Primary, modifier = Modifier.size(36.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("How can I help you today?", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Slate900)
                        Spacer(Modifier.height(12.dp))

                        val suggestions = listOf("Help me write a cover letter", "Analyze my skills for tech roles", "Tips for remote interviews", "Compare career paths in AI vs Data Science")
                        suggestions.forEach { suggestion ->
                            OutlinedButton(
                                onClick = { input = suggestion },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(suggestion, fontSize = 13.sp, color = OnSurface)
                            }
                        }
                    }
                }
            }
            items(messages) { msg ->
                val isUser = msg.role == ChatRole.USER
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 16.dp, topEnd = 16.dp,
                            bottomStart = if (isUser) 16.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 16.dp,
                        ),
                        color = if (isUser) Primary else SurfaceContainerLowest,
                        shadowElevation = if (isUser) 0.dp else 1.dp,
                    ) {
                        Text(
                            text = msg.content,
                            modifier = Modifier.padding(12.dp).widthIn(max = 280.dp),
                            fontSize = 14.sp,
                            color = if (isUser) Color.White else OnSurface,
                            lineHeight = 20.sp,
                        )
                    }
                }
            }
            if (isTyping) {
                item {
                    Row {
                        Surface(shape = RoundedCornerShape(16.dp), color = SurfaceContainerLowest, shadowElevation = 1.dp) {
                            Text("Thinking...", Modifier.padding(12.dp), fontSize = 14.sp, color = Slate500)
                        }
                    }
                }
            }
        }

        // Input
        Row(
            Modifier.fillMaxWidth().background(SurfaceContainerLowest).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ask about your career...", color = Slate400) },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed, unfocusedContainerColor = SurfaceContainer, focusedContainerColor = SurfaceContainer),
                singleLine = true,
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                onClick = {
                    if (input.isNotBlank()) {
                        viewModel.sendMessage(input.trim())
                        input = ""
                    }
                },
                enabled = input.isNotBlank() && !isTyping,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Primary),
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}

// ── AI Resume Analyzer ──
@Composable
fun AIResumeAnalyzerScreen(viewModel: AIViewModel = hiltViewModel()) {
    val analysis by viewModel.resumeAnalysis.collectAsState()
    val loading by viewModel.analysisLoading.collectAsState()
    var resumeText by remember { mutableStateOf("") }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var pdfExtracting by remember { mutableStateOf(false) }
    var pdfError by remember { mutableStateOf<String?>(null) }
    var inputMode by remember { mutableStateOf(0) } // 0 = Upload PDF, 1 = Paste Text
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    // PDF file picker launcher
    val pdfLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            pdfExtracting = true
            pdfError = null
            selectedFileName = com.campus2career.util.PdfTextExtractor.getFileName(context, it)
            scope.launch {
                val result = com.campus2career.util.PdfTextExtractor.extractText(context, it)
                result.onSuccess { text ->
                    resumeText = text
                    pdfExtracting = false
                }.onFailure { error ->
                    pdfError = error.message
                    pdfExtracting = false
                }
            }
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        // Header
        Text("AI Resume Analyzer", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = Slate900)
        Text("Upload your resume PDF or paste text for AI-powered feedback.", fontSize = 14.sp, color = OnSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Surface(shape = PillShape, color = PrimaryContainer.copy(0.3f)) {
            Text(
                "⚡ Powered by Groq AI",
                Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Primary,
            )
        }
        Spacer(Modifier.height(20.dp))

        // Input mode tabs
        Surface(shape = RoundedCornerShape(16.dp), color = SurfaceContainerLow) {
            Row(Modifier.fillMaxWidth().padding(4.dp)) {
                listOf("📄 Upload PDF", "✏️ Paste Text").forEachIndexed { index, label ->
                    val selected = inputMode == index
                    Surface(
                        onClick = { inputMode = index },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) Color.White else Color.Transparent,
                        shadowElevation = if (selected) 2.dp else 0.dp,
                    ) {
                        Text(
                            label,
                            Modifier.padding(vertical = 12.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) Primary else Slate500,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (inputMode == 0) {
            // PDF Upload Card
            Card(
                onClick = { pdfLauncher.launch(arrayOf("application/pdf")) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    SurfaceContainerLowest,
                                    PrimaryContainer.copy(alpha = 0.1f),
                                )
                            ),
                            RoundedCornerShape(20.dp),
                        )
                        .then(
                            Modifier.dashedBorder(
                                color = if (selectedFileName != null) Primary else OutlineVariant,
                                shape = RoundedCornerShape(20.dp),
                            )
                        )
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (pdfExtracting) {
                            CircularProgressIndicator(color = Primary, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("Extracting text from PDF...", fontSize = 14.sp, color = Slate500)
                        } else if (selectedFileName != null) {
                            // File selected state
                            Box(
                                Modifier.size(56.dp).background(PrimaryContainer.copy(0.3f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Primary, modifier = Modifier.size(32.dp))
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(selectedFileName!!, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                            Text("${resumeText.length} characters extracted", fontSize = 12.sp, color = Slate500)
                            Spacer(Modifier.height(8.dp))
                            Surface(shape = PillShape, color = PrimaryContainer.copy(0.2f)) {
                                Text("Tap to change file", Modifier.padding(horizontal = 12.dp, vertical = 4.dp), fontSize = 12.sp, color = Primary)
                            }
                        } else {
                            // Empty state — prompt to upload
                            Box(
                                Modifier.size(64.dp).background(PrimaryContainer.copy(0.2f), RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Primary, modifier = Modifier.size(36.dp))
                            }
                            Spacer(Modifier.height(16.dp))
                            Text("Tap to upload your resume", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate900)
                            Spacer(Modifier.height(4.dp))
                            Text("Supports PDF files", fontSize = 13.sp, color = Slate500)
                        }
                    }
                }
            }

            // PDF error message
            pdfError?.let { error ->
                Spacer(Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(12.dp), color = ErrorContainer.copy(0.3f)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Error, contentDescription = null, tint = Error, modifier = Modifier.size(20.dp))
                        Text(error, fontSize = 13.sp, color = Error)
                    }
                }
            }

            // Show extracted text preview
            if (resumeText.isNotBlank() && selectedFileName != null) {
                Spacer(Modifier.height(12.dp))
                Text("Extracted Text Preview", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Slate600)
                Spacer(Modifier.height(4.dp))
                Surface(shape = RoundedCornerShape(12.dp), color = SurfaceContainerLowest) {
                    Text(
                        resumeText.take(500) + if (resumeText.length > 500) "\n\n... (${resumeText.length} total characters)" else "",
                        Modifier.padding(12.dp).fillMaxWidth(),
                        fontSize = 12.sp,
                        color = Slate600,
                        lineHeight = 18.sp,
                    )
                }
            }
        } else {
            // Paste Text mode
            OutlinedTextField(
                value = resumeText, onValueChange = { resumeText = it },
                modifier = Modifier.fillMaxWidth().height(220.dp),
                placeholder = {
                    Text(
                        "Paste your resume content here...\n\nInclude your education, skills, experience, projects, and certifications for the best analysis.",
                        color = Slate400,
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = SurfaceContainerLowest,
                    focusedContainerColor = SurfaceContainerLowest,
                    unfocusedBorderColor = OutlineVariant.copy(0.3f),
                    focusedBorderColor = PrimaryFixed,
                ),
            )
        }

        Spacer(Modifier.height(20.dp))

        // Analyze button
        GradientButton(
            text = if (loading) "Analyzing..." else "✨ Analyze Resume",
            onClick = { if (resumeText.isNotBlank()) viewModel.analyzeResume(resumeText) },
            modifier = Modifier.fillMaxWidth(),
            loading = loading,
        )

        if (resumeText.isBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                if (inputMode == 0) "Upload a PDF to get started" else "Paste your resume to get started",
                fontSize = 12.sp,
                color = Slate400,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }

        Spacer(Modifier.height(24.dp))

        // Analysis results
        analysis?.let { result ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(40.dp).background(PrimaryContainer.copy(0.3f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Primary, modifier = Modifier.size(22.dp))
                        }
                        Column {
                            Text("Analysis Results", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Slate900)
                            Text("AI-powered resume feedback", fontSize = 12.sp, color = Slate500)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Divider(color = OutlineVariant.copy(0.2f))
                    Spacer(Modifier.height(16.dp))
                    Text(result, fontSize = 14.sp, color = OnSurface, lineHeight = 22.sp)
                }
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

/**
 * Helper for dashed border modifier.
 */
private fun Modifier.dashedBorder(
    color: androidx.compose.ui.graphics.Color,
    shape: RoundedCornerShape,
): Modifier = this.then(
    Modifier.drawWithContent {
        drawContent()
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
            width = 2.dp.toPx(),
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                floatArrayOf(12.dp.toPx(), 8.dp.toPx()), 0f
            ),
        )
        drawRoundRect(
            color = color,
            style = stroke,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx()),
        )
    }
)
