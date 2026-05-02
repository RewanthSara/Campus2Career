package com.campus2career.ui.screens.common

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.campus2career.ui.theme.*
import com.campus2career.ui.viewmodel.DevToArticle
import com.campus2career.ui.viewmodel.NewsViewModel

@Composable
fun TechNewsScreen(
    onBack: () -> Unit,
    newsViewModel: NewsViewModel = hiltViewModel(),
) {
    val state by newsViewModel.state.collectAsState()
    val context = LocalContext.current

    // No Scaffold/TopAppBar — MainScaffold already provides the top bar
    Column(Modifier.fillMaxSize()) {
        // ── Compact Header Row ──
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.Newspaper, contentDescription = null, tint = Primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text("Tech News", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Slate900)
            Spacer(Modifier.weight(1f))
            // Live indicator
            Surface(shape = PillShape, color = Color(0xFF00E676).copy(0.15f)) {
                Row(
                    Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(Modifier.size(6.dp).background(Color(0xFF00E676), CircleShape))
                    Text("LIVE", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF00897B))
                }
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = { newsViewModel.loadNews(state.selectedCategory) }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Primary, modifier = Modifier.size(20.dp))
            }
        }

        // ── Category Chips ──
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            newsViewModel.categories.forEach { category ->
                val isSelected = state.selectedCategory == category
                Surface(
                    shape = PillShape,
                    color = if (isSelected) Primary else SurfaceContainerLow,
                    modifier = Modifier.clickable { newsViewModel.loadNews(category) },
                ) {
                    Text(
                        category.replaceFirstChar { it.uppercase() },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else Slate600,
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // ── Articles List ──
        when {
            state.loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Primary, strokeWidth = 3.dp)
                        Spacer(Modifier.height(12.dp))
                        Text("Loading latest news...", fontSize = 14.sp, color = Slate500)
                    }
                }
            }
            state.error != null -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CloudOff, contentDescription = null, tint = Slate300, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Failed to load news", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate500)
                        Text(state.error ?: "", fontSize = 13.sp, color = Slate400)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { newsViewModel.loadNews(state.selectedCategory) },
                            shape = PillShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Retry", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            state.articles.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Article, contentDescription = null, tint = Slate300, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("No articles found", fontWeight = FontWeight.Bold, color = Slate500)
                        Text("Try a different category", fontSize = 13.sp, color = Slate400)
                    }
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Last updated info
                    if (state.lastRefreshed > 0) {
                        item {
                            val ago = (System.currentTimeMillis() - state.lastRefreshed) / 1000
                            val agoText = when {
                                ago < 60 -> "just now"
                                ago < 3600 -> "${ago / 60}m ago"
                                else -> "${ago / 3600}h ago"
                            }
                            Text(
                                "${state.articles.size} articles • Updated $agoText • Auto-refreshes",
                                fontSize = 11.sp, color = Slate400,
                                modifier = Modifier.padding(bottom = 4.dp),
                            )
                        }
                    }

                    // Featured article (first one)
                    val featured = state.articles.first()
                    item {
                        FeaturedNewsCard(article = featured) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(featured.url)))
                        }
                    }

                    // Rest of articles
                    items(state.articles.drop(1)) { article ->
                        NewsCard(article = article) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(article.url)))
                        }
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun FeaturedNewsCard(article: DevToArticle, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp),
    ) {
        Column {
            // Cover image
            val imageUrl = article.coverImage ?: article.socialImage
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = article.title,
                    modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Box(
                    Modifier.fillMaxWidth().height(100.dp)
                        .background(
                            Brush.linearGradient(listOf(Primary, PrimaryDim)),
                            RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Article, contentDescription = null, tint = Color.White.copy(0.3f), modifier = Modifier.size(40.dp))
                }
            }
            Column(Modifier.padding(14.dp)) {
                // Tags
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = PillShape, color = PrimaryContainer.copy(0.3f)) {
                        Text("⭐ Featured", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Primary)
                    }
                    article.tags.take(2).forEach { tag ->
                        Surface(shape = PillShape, color = SurfaceContainerLow) {
                            Text("#$tag", modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp), fontSize = 9.sp, color = Slate600)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(article.title, fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Slate900, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(article.description, fontSize = 12.sp, color = Slate500, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 16.sp)
                Spacer(Modifier.height(10.dp))
                // Author + metadata
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = article.user.profileImage,
                        contentDescription = article.user.name,
                        modifier = Modifier.size(24.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(article.user.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate700)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = Slate400, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(2.dp))
                    Text("${article.readingTime} min", fontSize = 10.sp, color = Slate400)
                    Spacer(Modifier.width(8.dp))
                    Text(article.publishDate, fontSize = 10.sp, color = Slate400)
                }
            }
        }
    }
}

@Composable
private fun NewsCard(article: DevToArticle, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(10.dp)) {
            // Thumbnail
            val imageUrl = article.coverImage ?: article.socialImage
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = article.title,
                    modifier = Modifier.size(80.dp).clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Box(
                    Modifier.size(80.dp).background(Brush.linearGradient(listOf(Slate100, Slate200)), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Article, contentDescription = null, tint = Slate400, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                // Tags
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    article.tags.take(2).forEach { tag ->
                        Surface(shape = PillShape, color = SurfaceContainerLow) {
                            Text("#$tag", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 9.sp, color = Slate600)
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(article.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 17.sp)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(article.user.name, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Slate600)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = Slate400, modifier = Modifier.size(11.dp))
                    Spacer(Modifier.width(2.dp))
                    Text("${article.readingTime}m", fontSize = 9.sp, color = Slate400)
                    if (article.reactions > 0) {
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Default.ThumbUp, contentDescription = null, tint = Slate400, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("${article.reactions}", fontSize = 9.sp, color = Slate400)
                    }
                }
            }
        }
    }
}
