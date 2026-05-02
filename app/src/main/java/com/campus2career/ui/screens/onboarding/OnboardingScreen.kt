package com.campus2career.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campus2career.ui.theme.*
import kotlinx.coroutines.launch

data class OnboardingPage(
    val badge: String,
    val title: String,
    val highlight: String,
    val description: String,
    val icon: ImageVector,
    val gradientColors: List<Color>,
    val iconBg: Color,
    val features: List<Pair<ImageVector, String>>,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
) {
    val pages = listOf(
        OnboardingPage(
            badge = "FUTURE READY",
            title = "Campus2Career: Your\nBridge to the",
            highlight = "Professional World.",
            description = "Transform your academic journey into a high-impact career with personalized mentorship and internships.",
            icon = Icons.Default.RocketLaunch,
            gradientColors = listOf(
                PrimaryContainer.copy(alpha = 0.4f),
                SecondaryContainer.copy(alpha = 0.3f),
                Color(0xFFE0F7FA),
            ),
            iconBg = Primary,
            features = listOf(
                Icons.Default.Psychology to "AI-Powered Matching",
                Icons.Default.Work to "Top Internships",
                Icons.Default.Groups to "Expert Mentors",
            ),
        ),
        OnboardingPage(
            badge = "SKILL UP",
            title = "Master Skills,\nAce Interviews,",
            highlight = "Land Your Dream Job.",
            description = "Interactive Skill Labs, AI Resume Analyzer, and mock interviews — everything you need to stand out.",
            icon = Icons.Default.EmojiEvents,
            gradientColors = listOf(
                SecondaryContainer.copy(alpha = 0.4f),
                TertiaryContainer.copy(alpha = 0.3f),
                Color(0xFFE8F5E9),
            ),
            iconBg = Secondary,
            features = listOf(
                Icons.Default.Terminal to "Skill Lab Quizzes",
                Icons.Default.Description to "Resume AI Analysis",
                Icons.Default.SmartToy to "AI Career Assistant",
            ),
        ),
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier.fillMaxSize().background(Color.White),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
            ) { pageIndex ->
                OnboardingPageContent(pages[pageIndex])
            }

            // Bottom section
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp).padding(bottom = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Page indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 32.dp),
                ) {
                    repeat(pages.size) { index ->
                        val isSelected = pagerState.currentPage == index
                        val color by animateColorAsState(
                            targetValue = if (isSelected) Primary else Slate300,
                            label = "indicator_color",
                        )
                        val width by animateDpAsState(
                            targetValue = if (isSelected) 28.dp else 8.dp,
                            animationSpec = spring(dampingRatio = 0.7f),
                            label = "indicator_width",
                        )
                        Box(
                            modifier = Modifier.height(8.dp).width(width)
                                .clip(CircleShape).background(color),
                        )
                    }
                }

                // Button
                Button(
                    onClick = {
                        if (pagerState.currentPage < pages.size - 1) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else {
                            onFinish()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(
                            brush = Brush.horizontalGradient(listOf(Primary, PrimaryDim)),
                            shape = RoundedCornerShape(28.dp),
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = if (pagerState.currentPage < pages.size - 1) "Next" else "Start Your Journey",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White,
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Skip text on first page
                if (pagerState.currentPage < pages.size - 1) {
                    TextButton(
                        onClick = onFinish,
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text("Skip", color = Slate400, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    // Floating animation
    val infiniteTransition = rememberInfiniteTransition(label = "float")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float_offset",
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top illustration area
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.verticalGradient(page.gradientColors),
                ),
            contentAlignment = Alignment.Center,
        ) {
            // Badge
            Surface(
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 24.dp),
                shape = RoundedCornerShape(20.dp),
                color = page.iconBg.copy(alpha = 0.15f),
            ) {
                Text(
                    page.badge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = page.iconBg,
                    letterSpacing = 2.sp,
                )
            }

            // Main icon card with glassmorphism
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.offset(y = floatOffset.dp),
            ) {
                // Glass card
                Surface(
                    modifier = Modifier.size(160.dp),
                    shape = RoundedCornerShape(32.dp),
                    color = Color.White.copy(alpha = 0.7f),
                    shadowElevation = 8.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            page.icon,
                            contentDescription = null,
                            tint = page.iconBg,
                            modifier = Modifier.size(72.dp),
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Feature pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    page.features.forEach { (icon, label) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.85f),
                            shadowElevation = 2.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(icon, contentDescription = null, tint = page.iconBg, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Slate700)
                            }
                        }
                    }
                }
            }
        }

        // Content area with curved top
        Box(
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                .background(Color.White)
                .padding(horizontal = 32.dp, vertical = 28.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = page.title,
                    fontFamily = HeadlineFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    textAlign = TextAlign.Center,
                    color = Slate900,
                )
                Text(
                    text = page.highlight,
                    fontFamily = HeadlineFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    textAlign = TextAlign.Center,
                    color = Primary,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = page.description,
                    fontSize = 15.sp,
                    color = Slate500,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                )
            }
        }
    }
}
