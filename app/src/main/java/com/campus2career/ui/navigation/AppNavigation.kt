package com.campus2career.ui.navigation

import androidx.compose.animation.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.campus2career.ui.screens.auth.*
import com.campus2career.ui.screens.landing.*
import com.campus2career.ui.screens.student.*
import com.campus2career.ui.screens.company.*
import com.campus2career.ui.screens.faculty.*
import com.campus2career.ui.screens.internship.*
import com.campus2career.ui.screens.onboarding.*
import com.campus2career.ui.screens.ai.*
import com.campus2career.ui.screens.common.*

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { fadeIn(initialAlpha = 0.3f) + slideInVertically { it / 20 } },
        exitTransition = { fadeOut(targetAlpha = 0.3f) },
        popEnterTransition = { fadeIn(initialAlpha = 0.3f) },
        popExitTransition = { fadeOut(targetAlpha = 0.3f) },
    ) {
        // ── Auth ──
        composable(NavRoute.Landing.route) {
            LandingScreen(
                onGetStarted = {
                    navController.navigate(NavRoute.Onboarding.route)
                },
                onExplore = { navController.navigate(NavRoute.InternshipMarketplace.route) },
                onLogin = { navController.navigate(NavRoute.Login.route) },
            )
        }
        composable(NavRoute.Onboarding.route) {
            OnboardingScreen(
                onFinish = {
                    navController.navigate(NavRoute.Login.route) {
                        popUpTo(NavRoute.Onboarding.route) { inclusive = true }
                    }
                },
            )
        }
        composable(NavRoute.Login.route) {
            LoginScreen(
                onLoginSuccess = { role ->
                    val dest = when (role) {
                        "company" -> NavRoute.CompanyDashboard.route
                        "faculty" -> NavRoute.FacultyDashboard.route
                        "student" -> NavRoute.StudentDashboard.route
                        else -> NavRoute.RoleSelection.route
                    }
                    navController.navigate(dest) {
                        popUpTo(NavRoute.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignup = { navController.navigate(NavRoute.Signup.route) },
                onNavigateToForgotPassword = { navController.navigate(NavRoute.ForgotPassword.route) },
            )
        }
        composable(NavRoute.Signup.route) {
            SignUpScreen(
                onSignUpSuccess = { role ->
                    // Role is chosen during signup, profile is already created.
                    val dest = when (role) {
                        "company" -> NavRoute.CompanyDashboard.route
                        "faculty" -> NavRoute.FacultyDashboard.route
                        else -> NavRoute.StudentDashboard.route
                    }
                    navController.navigate(dest) {
                        popUpTo(NavRoute.Signup.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.navigate(NavRoute.Login.route) },
            )
        }
        composable(NavRoute.RoleSelection.route) {
            RoleSelectionScreen(
                onRoleSelected = { role ->
                    val dest = when (role) {
                        "company" -> NavRoute.CompanyDashboard.route
                        "faculty" -> NavRoute.FacultyDashboard.route
                        else -> NavRoute.StudentDashboard.route
                    }
                    navController.navigate(dest) {
                        popUpTo(NavRoute.RoleSelection.route) { inclusive = true }
                    }
                },
            )
        }
        composable(NavRoute.ForgotPassword.route) {
            ForgotPasswordScreen(onBack = { navController.popBackStack() })
        }

        // ── Public ──
        composable(NavRoute.About.route) { AboutScreen(onBack = { navController.popBackStack() }) }
        composable(NavRoute.Contact.route) { ContactScreen(onBack = { navController.popBackStack() }) }
        composable(NavRoute.Pricing.route) { PricingScreen(onBack = { navController.popBackStack() }) }
        composable(NavRoute.Help.route) { HelpScreen(onBack = { navController.popBackStack() }) }

        // ── Student ──
        composable(NavRoute.StudentDashboard.route) {
            StudentDashboardScreen(
                onNavigateToInternships = { navController.navigate(NavRoute.InternshipMarketplace.route) },
                onNavigateToApplications = { navController.navigate(NavRoute.ApplicationTracker.route) },
                onNavigateToSkillLab = { navController.navigate(NavRoute.SkillLab.route) },
                onNavigateToMentorship = { navController.navigate(NavRoute.Mentorship.route) },
                onNavigateToInternshipDetail = { id -> navController.navigate(NavRoute.InternshipDetail.createRoute(id)) },
            )
        }
        composable(NavRoute.ApplicationTracker.route) {
            ApplicationTrackerScreen(
                onNavigateToDetail = { id -> navController.navigate(NavRoute.InternshipDetail.createRoute(id)) },
            )
        }
        composable(NavRoute.StudentLogbook.route) { StudentLogbookScreen() }
        composable(NavRoute.SkillLab.route) { SkillLabScreen() }

        // ── Company ──
        composable(NavRoute.CompanyDashboard.route) {
            CompanyDashboardScreen(
                onNavigateToPost = { navController.navigate(NavRoute.PostInternship.route) },
                onNavigateToManage = { navController.navigate(NavRoute.ManageInternships.route) },
                onNavigateToApplicants = { navController.navigate(NavRoute.ApplicantList.route) },
            )
        }
        composable(NavRoute.PostInternship.route) {
            PostInternshipScreen(onBack = { navController.popBackStack() })
        }
        composable(NavRoute.ManageInternships.route) { ManageInternshipsScreen() }
        composable(NavRoute.ApplicantList.route) {
            ApplicantListScreen(
                onNavigateToCandidate = { id -> navController.navigate(NavRoute.CandidateDetails.createRoute(id)) },
                onStartChat = { otherId, otherName ->
                    navController.navigate(NavRoute.ChatDetail.createRoute(otherId, otherName))
                },
                onVideoCall = { roomId, otherName ->
                    navController.navigate(NavRoute.VideoCall.createRoute(roomId, otherName))
                },
            )
        }
        composable(
            route = NavRoute.CandidateDetails.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            CandidateDetailsScreen(candidateId = id, onBack = { navController.popBackStack() })
        }

        // ── Faculty ──
        composable(NavRoute.FacultyDashboard.route) {
            FacultyDashboardScreen(
                onNavigateToStudents = { navController.navigate(NavRoute.StudentMonitor.route) },
                onNavigateToAssignments = { navController.navigate(NavRoute.AssignmentManagement.route) },
                onNavigateToAssignTasks = { navController.navigate(NavRoute.AssignTasks.route) },
                onNavigateToApprovals = { navController.navigate(NavRoute.ApprovalPanel.route) },
            )
        }
        composable(NavRoute.AssignmentManagement.route) { AssignmentManagementScreen() }
        composable(NavRoute.AssignTasks.route) {
            AssignTasksScreen(onBack = { navController.popBackStack() })
        }
        composable(NavRoute.StudentMonitor.route) {
            StudentMonitorScreen(
                onStartChat = { otherId, otherName ->
                    navController.navigate(NavRoute.ChatDetail.createRoute(otherId, otherName))
                },
                onVideoCall = { roomId, otherName ->
                    navController.navigate(NavRoute.VideoCall.createRoute(roomId, otherName))
                },
            )
        }
        composable(NavRoute.ApprovalPanel.route) { ApprovalPanelScreen() }

        // ── Shared ──
        composable(NavRoute.InternshipMarketplace.route) {
            InternshipMarketplaceScreen(
                onNavigateToDetail = { id -> navController.navigate(NavRoute.InternshipDetail.createRoute(id)) },
            )
        }
        composable(
            route = NavRoute.InternshipDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            InternshipDetailScreen(internshipId = id, onBack = { navController.popBackStack() })
        }
        composable(NavRoute.AIToolsHub.route) {
            AIToolsHubScreen(
                onNavigateToAssistant = { navController.navigate(NavRoute.AIAssistant.route) },
                onNavigateToResumeAnalyzer = { navController.navigate(NavRoute.AIResumeAnalyzer.route) },
            )
        }
        composable(NavRoute.AIAssistant.route) { AIAssistantScreen() }
        composable(NavRoute.AIResumeAnalyzer.route) { AIResumeAnalyzerScreen() }
        composable(NavRoute.Profile.route) { ProfileScreen(onBack = { navController.popBackStack() }) }
        composable(NavRoute.EditProfile.route) { EditProfileScreen(onBack = { navController.popBackStack() }) }
        composable(NavRoute.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onEditProfile = { navController.navigate(NavRoute.EditProfile.route) },
                onSignOut = {
                    navController.navigate(NavRoute.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }
        composable(NavRoute.TechNews.route) {
            TechNewsScreen(onBack = { navController.popBackStack() })
        }
        composable(NavRoute.Notifications.route) { NotificationsScreen(onBack = { navController.popBackStack() }) }
        composable(NavRoute.Messages.route) {
            ChatListScreen(
                onBack = { navController.popBackStack() },
                onOpenChat = { conversationId, otherName ->
                    navController.navigate(NavRoute.ChatDetail.createRoute(conversationId, otherName))
                },
            )
        }
        composable(
            NavRoute.ChatDetail.route,
            arguments = listOf(
                navArgument("conversationId") { type = NavType.StringType },
                navArgument("otherName") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val conversationId = backStackEntry.arguments?.getString("conversationId") ?: ""
            val otherName = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("otherName") ?: "", "UTF-8")
            ChatDetailScreen(
                conversationId = conversationId,
                otherName = otherName,
                onBack = { navController.popBackStack() },
                onVideoCall = {
                    navController.navigate(NavRoute.VideoCall.createRoute(conversationId, otherName))
                },
            )
        }
        composable(
            NavRoute.VideoCall.route,
            arguments = listOf(
                navArgument("roomId") { type = NavType.StringType },
                navArgument("otherName") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString("roomId") ?: ""
            val otherName = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("otherName") ?: "", "UTF-8")
            VideoCallScreen(
                roomId = roomId,
                otherName = otherName,
                onBack = { navController.popBackStack() },
            )
        }
        composable(NavRoute.Mentorship.route) {
            MentorshipScreen(
                onBack = { navController.popBackStack() },
                onStartChat = { otherId, otherName ->
                    navController.navigate(NavRoute.ChatDetail.createRoute(otherId, otherName))
                },
                onVideoCall = { roomId, otherName ->
                    navController.navigate(NavRoute.VideoCall.createRoute(roomId, otherName))
                },
            )
        }
    }
}
