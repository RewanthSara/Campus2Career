package com.campus2career.ui.screens.landing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.campus2career.ui.components.*
import com.campus2career.ui.theme.*

@Composable
fun LandingScreen(
    onGetStarted: () -> Unit,
    onExplore: () -> Unit,
    onLogin: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Campus2Career", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Teal900)
            Button(onClick = onLogin, shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // ── Hero Section ──
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 40.dp)) {
            Box(Modifier.size(250.dp).offset(x = 200.dp, y = (-60).dp).background(PrimaryContainer.copy(alpha = 0.3f), CircleShape).blur(80.dp))
            Box(Modifier.size(200.dp).offset(x = (-60).dp, y = 80.dp).background(SecondaryContainer.copy(alpha = 0.3f), CircleShape).blur(80.dp))

            Column {
                Surface(shape = PillShape, color = SecondaryContainer) {
                    Text("AI-Powered Career Growth", modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OnSecondaryContainer, letterSpacing = 0.5.sp)
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "From Campus to Career — Simplified",
                    fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 36.sp, lineHeight = 42.sp, letterSpacing = (-0.5).sp, color = OnSurface,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "The bridge between academic excellence and professional success. Curate your journey with AI-matching, industry mentorship, and skill-building labs.",
                    fontSize = 16.sp, color = OnSurfaceVariant, lineHeight = 24.sp,
                )
                Spacer(Modifier.height(28.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GradientButton(text = "Get Started Free", onClick = onGetStarted, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = onExplore, modifier = Modifier.weight(1f).height(52.dp), shape = PillShape) {
                        Text("Explore Internships", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = OnSurface)
                    }
                }
            }
        }

        // ── Features Bento Grid ──
        Column(modifier = Modifier.fillMaxWidth().background(SurfaceContainerLow).padding(20.dp)) {
            Spacer(Modifier.height(32.dp))
            Text("Precision Crafted Tools", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = OnSurface, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text("Skip the generic job boards.", fontSize = 14.sp, color = OnSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            Spacer(Modifier.height(24.dp))

            // AI Matching
            Card(shape = LargeCardShape, colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(Modifier.padding(24.dp)) {
                    Box(Modifier.size(52.dp).background(PrimaryContainer, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = OnPrimaryContainer, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("AI Matching Engine", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Our neural network analyzes your coursework, projects, and soft skills to find roles where you'll thrive.", fontSize = 14.sp, color = OnSurfaceVariant, lineHeight = 20.sp)
                }
            }
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Skill Lab
                Card(modifier = Modifier.weight(1f), shape = LargeCardShape, colors = CardDefaults.cardColors(containerColor = Secondary)) {
                    Column(Modifier.padding(20.dp)) {
                        Box(Modifier.size(48.dp).background(SecondaryContainer, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Terminal, contentDescription = null, tint = OnSecondaryContainer, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("Skill Lab", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = OnSecondary)
                        Text("Interactive environments to polish your skills.", fontSize = 12.sp, color = OnSecondary.copy(alpha = 0.8f))
                    }
                }
                // Mentorship
                Card(modifier = Modifier.weight(1f), shape = LargeCardShape, colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)) {
                    Column(Modifier.padding(20.dp)) {
                        Box(Modifier.size(48.dp).background(TertiaryContainer, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Groups, contentDescription = null, tint = OnTertiaryContainer, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("Mentorship", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Connect with alumni from Fortune 500.", fontSize = 12.sp, color = OnSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            // Global Network
            Card(shape = LargeCardShape, colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
                Box(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Primary, PrimaryDim)), LargeCardShape).padding(24.dp)) {
                    Column {
                        Text("A Global Network", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
                        Spacer(Modifier.height(8.dp))
                        Text("Join 50k+ students and 2k+ employers across 12 countries.", fontSize = 14.sp, color = PrimaryContainer)
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }

        // ── How It Works ──
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            Spacer(Modifier.height(32.dp))
            Text("The Journey to Career-Ready", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = OnSurface, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(32.dp))

            val steps = listOf(
                Triple(Icons.Default.Search, "Find", "AI scans thousands of listings to match your unique trajectory."),
                Triple(Icons.Default.Send, "Apply", "One-click applications with AI-optimized resumes."),
                Triple(Icons.Default.Celebration, "Get Hired", "Master interviews with AI practice and land your dream role."),
            )
            steps.forEachIndexed { i, (icon, title, desc) ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier.size(56.dp).background(if (i == 2) Primary else Color.White, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(icon, contentDescription = null, tint = if (i == 2) Color.White else Primary, modifier = Modifier.size(28.dp))
                    }
                    Column {
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text(desc, fontSize = 13.sp, color = OnSurfaceVariant, lineHeight = 18.sp)
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }

        // ── Testimonials ──
        Column(modifier = Modifier.fillMaxWidth().background(SurfaceContainerLow).padding(20.dp)) {
            Spacer(Modifier.height(32.dp))
            Text("Voices of Success", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = OnSurface)
            Spacer(Modifier.height(8.dp))
            Text("See how Campus2Career rewrites careers.", fontSize = 14.sp, color = OnSurfaceVariant)
            Spacer(Modifier.height(24.dp))

            listOf(
                Triple("The Skill Lab projects were exactly what my recruiter at Google asked about.", "Sarah Jenkins", "Software Intern @ Google"),
                Triple("Campus2Career's AI found the perfect match in two days.", "Marcus Chen", "Growth Associate @ Shopify"),
                Triple("The mentorship network is incredible. A VP changed my entire outlook.", "Lila Moreno", "Data Analyst @ Meta"),
            ).forEach { (quote, name, role) ->
                TestimonialCard(quote = quote, name = name, role = role, imageUrl = "")
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(32.dp))
        }

        // ── CTA ──
        Box(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            Card(shape = LargeCardShape, colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
                Box(
                    Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Primary, PrimaryDim)), LargeCardShape).padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Ready to start your journey?", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = Color.White, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        Text("Join thousands who've bridged the gap.", fontSize = 14.sp, color = PrimaryContainer, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(24.dp))
                        Button(onClick = onGetStarted, shape = PillShape, colors = ButtonDefaults.buttonColors(containerColor = Color.White)) {
                            Text("Launch Your Career Now", fontWeight = FontWeight.Bold, color = Primary, fontSize = 16.sp)
                        }
                    }
                }
            }
        }

        // ── Footer ──
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("© 2024 Campus2Career • All Rights Reserved", fontSize = 11.sp, color = OnSurfaceVariant)
            Spacer(Modifier.height(16.dp))
        }
    }
}

// Placeholder screens for About, Pricing, Contact, Help
@Composable fun AboutScreen(onBack: () -> Unit) { PlaceholderPublicScreen("About Campus2Career", "We bridge the gap between education and employment.", onBack) }
@Composable fun PricingScreen(onBack: () -> Unit) { PlaceholderPublicScreen("Pricing", "Campus2Career is free for students. Enterprise plans available for universities.", onBack) }
@Composable fun ContactScreen(onBack: () -> Unit) { PlaceholderPublicScreen("Contact Us", "Reach us at hello@campus2career.com", onBack) }
@Composable fun HelpScreen(onBack: () -> Unit) { PlaceholderPublicScreen("Help Center", "Browse FAQs and get support for your Campus2Career journey.", onBack) }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaceholderPublicScreen(title: String, subtitle: String, onBack: () -> Unit) {
    Scaffold(topBar = {
        TopAppBar(title = { Text(title, fontWeight = FontWeight.Bold) }, navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
        })
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
            Text(subtitle, fontSize = 16.sp, color = OnSurfaceVariant)
        }
    }
}
