package com.campus2career.ui.navigation

import android.util.Log
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.campus2career.data.model.UserRole
import com.campus2career.ui.theme.*
import com.campus2career.ui.viewmodel.AuthViewModel
import com.campus2career.ui.viewmodel.VideoCallViewModel

// Routes that show the bottom bar
private val bottomBarRoutes = setOf(
    NavRoute.StudentDashboard.route,
    NavRoute.InternshipMarketplace.route,
    NavRoute.ApplicationTracker.route,
    NavRoute.SkillLab.route,
    NavRoute.AIToolsHub.route,
    NavRoute.CompanyDashboard.route,
    NavRoute.PostInternship.route,
    NavRoute.ManageInternships.route,
    NavRoute.ApplicantList.route,
    NavRoute.FacultyDashboard.route,
    NavRoute.StudentMonitor.route,
    NavRoute.AssignmentManagement.route,
    NavRoute.ApprovalPanel.route,
    NavRoute.Mentorship.route,
    NavRoute.StudentLogbook.route,
    NavRoute.TechNews.route,
    NavRoute.Messages.route,
)

// Routes that show the top bar
private val topBarRoutes = bottomBarRoutes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    authViewModel: AuthViewModel = hiltViewModel(),
    videoCallViewModel: VideoCallViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val authState by authViewModel.authState.collectAsState()
    val userRole = authState.profile?.role
    val incomingCall by videoCallViewModel.incomingCall.collectAsState()

    // Start polling for incoming calls when user is logged in
    LaunchedEffect(authState.profile?.id) {
        authState.profile?.id?.let { userId ->
            videoCallViewModel.startPollingForCalls(userId)
        }
    }

    // Show bottom/top bar when on a dashboard route AND the user role is known.
    val isOnDashboardRoute = currentRoute in bottomBarRoutes
    val effectiveRole = userRole  // Use actual profile role only — no fallback to STUDENT
    val showBottomBar = isOnDashboardRoute && effectiveRole != null
    val showTopBar = isOnDashboardRoute && effectiveRole != null

    // Auto-navigate ONLY on initial app launch when auth state resolves.
    val hasNavigated = remember { mutableStateOf(false) }

    LaunchedEffect(authState.loading, authState.firebaseUser, authState.profile) {
        if (!authState.loading && !hasNavigated.value) {
            hasNavigated.value = true

            when {
                // User is logged in AND has a profile → go to their dashboard
                authState.firebaseUser != null && authState.profile != null -> {
                    val dest = when (authState.profile?.role) {
                        UserRole.COMPANY -> NavRoute.CompanyDashboard.route
                        UserRole.FACULTY -> NavRoute.FacultyDashboard.route
                        else -> NavRoute.StudentDashboard.route
                    }
                    Log.d("MainScaffold", "Auto-navigating to $dest (role=${authState.profile?.role})")
                    navController.navigate(dest) {
                        popUpTo(NavRoute.Onboarding.route) { inclusive = true }
                    }
                }

                // User has a stale Firebase session but NO profile in Supabase.
                // This means they either never completed registration or their profile
                // was deleted. Sign them out so they get a clean login experience.
                authState.firebaseUser != null && authState.profile == null -> {
                    Log.d("MainScaffold", "Stale Firebase session (no profile). Signing out.")
                    authViewModel.signOut()
                    // Stay on landing — user must log in again
                }

                // No user → stay on landing (dest = null means no navigation)
                else -> {
                    Log.d("MainScaffold", "No user session. Staying on landing.")
                }
            }
        }
    }

    Scaffold(
        topBar = {
            if (showTopBar) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Campus2Career",
                            fontFamily = HeadlineFont,
                            fontWeight = FontWeight.ExtraBold,
                            color = Teal900,
                        )
                    },
                    actions = {
                        IconButton(onClick = { navController.navigate(NavRoute.Notifications.route) }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Slate500)
                        }
                        IconButton(onClick = { navController.navigate(NavRoute.Messages.route) }) {
                            Icon(Icons.Default.ChatBubble, contentDescription = "Messages", tint = Slate500)
                        }
                        IconButton(onClick = { navController.navigate(NavRoute.Settings.route) }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Slate500)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = SurfaceContainerLowest.copy(alpha = 0.9f),
                    ),
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    userRole = effectiveRole!!,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
        containerColor = Surface,
    ) { innerPadding ->
        AppNavigation(
            navController = navController,
            startDestination = NavRoute.Onboarding.route,
            modifier = Modifier.padding(innerPadding),
        )
    }

    // ── Incoming Call Dialog (WhatsApp-style) ──
    incomingCall?.let { call ->
        IncomingCallDialog(
            callerName = call.callerName,
            onAccept = {
                videoCallViewModel.acceptCall(call.id) { roomId ->
                    navController.navigate(NavRoute.VideoCall.createRoute(roomId, call.callerName))
                }
            },
            onReject = {
                videoCallViewModel.rejectCall()
            },
        )
    }
}

@Composable
private fun IncomingCallDialog(
    callerName: String,
    onAccept: () -> Unit,
    onReject: () -> Unit,
) {
    // Pulsing animation for the call ring
    val infiniteTransition = rememberInfiniteTransition(label = "ring")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    Dialog(
        onDismissRequest = { /* Cannot dismiss incoming call */ },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            Modifier.fillMaxSize().background(Color(0xDD1A1A2E)),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D44)),
                modifier = Modifier.padding(32.dp).fillMaxWidth(),
            ) {
                Column(
                    Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Incoming Video Call", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color.White.copy(0.6f))
                    Spacer(Modifier.height(20.dp))

                    // Pulsing avatar
                    Box(
                        Modifier.size(100.dp).scale(pulseScale).background(Primary.copy(0.2f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier.size(80.dp).background(PrimaryContainer, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                callerName.firstOrNull()?.uppercase() ?: "?",
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp,
                                color = Primary,
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(callerName, fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Color.White)
                    Text("is calling you...", fontSize = 14.sp, color = Color.White.copy(0.5f))

                    Spacer(Modifier.height(32.dp))

                    // Accept / Reject buttons
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        // Reject
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = CircleShape,
                                color = Error,
                                modifier = Modifier.size(64.dp),
                                onClick = onReject,
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Icon(Icons.Default.CallEnd, contentDescription = "Reject", tint = Color.White, modifier = Modifier.size(28.dp))
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Decline", fontSize = 12.sp, color = Error)
                        }

                        // Accept
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = CircleShape,
                                color = Secondary,
                                modifier = Modifier.size(64.dp),
                                onClick = onAccept,
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Icon(Icons.Default.Videocam, contentDescription = "Accept", tint = Color.White, modifier = Modifier.size(28.dp))
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Accept", fontSize = 12.sp, color = Secondary)
                        }
                    }
                }
            }
        }
    }
}
