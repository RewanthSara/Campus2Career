package com.campus2career.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.campus2career.data.model.ApplicationStatus
import com.campus2career.ui.theme.*

// ==============================================
// GlassCard — Glassmorphism container
// Matches .glass-card CSS class
// ==============================================
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.7f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp), content = content)
    }
}

// ==============================================
// GradientButton — Primary CTA button
// Matches bg-gradient-to-r from-primary to-primary-dim
// ==============================================
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        enabled = enabled && !loading,
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(listOf(Primary, PrimaryDim)),
                    shape = PillShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = OnPrimary,
                    strokeWidth = 2.dp,
                )
            } else {
                Text(
                    text = text,
                    color = OnPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
        }
    }
}

// ==============================================
// StatCard — Dashboard statistics
// ==============================================
@Composable
fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    badge: String,
    iconBgColor: Color,
    iconColor: Color,
    badgeColor: Color,
    badgeBgColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(iconBgColor, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = label, tint = iconColor, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate500,
                    letterSpacing = 1.sp,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Slate900)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeBgColor,
                    ) {
                        Text(
                            text = badge,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

// ==============================================
// InternshipCard — Used in marketplace & dashboard
// ==============================================
@Composable
fun InternshipCard(
    title: String,
    company: String,
    location: String,
    skills: List<String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.width(300.dp),
        shape = LargeCardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(PrimaryContainer.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = company.firstOrNull()?.toString() ?: "C",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Primary,
                    )
                }
                IconButton(onClick = {}) {
                    Icon(Icons.Default.BookmarkBorder, contentDescription = "Save", tint = Slate300)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Slate900,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "$company • $location",
                fontSize = 12.sp,
                color = Slate500,
                maxLines = 1,
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                skills.take(3).forEach { skill ->
                    SkillChip(skill)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Surface(
                    shape = PillShape,
                    color = PrimaryContainer,
                ) {
                    Text(
                        text = "View Details",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnPrimaryContainer,
                    )
                }
            }
        }
    }
}

// ==============================================
// SkillChip — Skill tag pills
// ==============================================
@Composable
fun SkillChip(
    skill: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = PillShape,
        color = Slate100,
    ) {
        Text(
            text = skill.uppercase(),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = Slate600,
            letterSpacing = 0.5.sp,
        )
    }
}

// ==============================================
// ApplicationStatusChip
// ==============================================
@Composable
fun ApplicationStatusChip(status: ApplicationStatus) {
    val (color, bgColor, text) = when (status) {
        ApplicationStatus.PENDING -> Triple(Amber600, Amber50, "Pending")
        ApplicationStatus.REVIEWED -> Triple(Blue600, Blue50, "Reviewed")
        ApplicationStatus.SHORTLISTED -> Triple(Primary, PrimaryContainer.copy(alpha = 0.3f), "Shortlisted")
        ApplicationStatus.ACCEPTED -> Triple(Secondary, SecondaryContainer.copy(alpha = 0.3f), "Accepted")
        ApplicationStatus.REJECTED -> Triple(Error, ErrorContainer.copy(alpha = 0.2f), "Rejected")
        ApplicationStatus.WITHDRAWN -> Triple(Slate500, Slate100, "Withdrawn")
    }
    Surface(shape = PillShape, color = bgColor) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = color,
        )
    }
}

// ==============================================
// AvatarImage — User profile image with fallback
// ==============================================
@Composable
fun AvatarImage(
    url: String?,
    name: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
) {
    if (!url.isNullOrBlank()) {
        AsyncImage(
            model = url,
            contentDescription = name,
            modifier = modifier.size(size).clip(CircleShape),
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .background(PrimaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = name.firstOrNull()?.uppercase() ?: "?",
                fontWeight = FontWeight.Bold,
                color = OnPrimaryContainer,
                fontSize = (size.value / 2.5).sp,
            )
        }
    }
}

// ==============================================
// SearchBar — Search with icon
// ==============================================
@Composable
fun AppSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Search...",
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = OutlineVariant) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = OutlineVariant) },
        shape = InputShape,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = SurfaceContainerLowest,
            focusedContainerColor = SurfaceContainerLowest,
            unfocusedBorderColor = Color.Transparent,
            focusedBorderColor = PrimaryFixed,
        ),
        singleLine = true,
    )
}

// ==============================================
// LoadingShimmer — Skeleton loading
// ==============================================
@Composable
fun LoadingShimmer(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shimmer_alpha",
    )
    Box(
        modifier = modifier
            .background(Slate200.copy(alpha = alpha), RoundedCornerShape(12.dp))
    )
}

// ==============================================
// ErrorBanner — Error display
// ==============================================
@Composable
fun ErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = ErrorContainer.copy(alpha = 0.2f),
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(12.dp),
            color = Error,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

// ==============================================
// TestimonialCard — Landing page
// ==============================================
@Composable
fun TestimonialCard(
    quote: String,
    name: String,
    role: String,
    imageUrl: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = LargeCardShape,
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(5) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = PrimaryFixedDim,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "\"$quote\"",
                fontSize = 15.sp,
                fontStyle = FontStyle.Italic,
                color = OnSurface,
                lineHeight = 22.sp,
            )
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AvatarImage(url = imageUrl, name = name, size = 44.dp)
                Column {
                    Text(text = name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = role, fontSize = 12.sp, color = OnSurfaceVariant)
                }
            }
        }
    }
}
