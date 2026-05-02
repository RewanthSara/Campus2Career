package com.campus2career.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

// ==============================================
// Campus2Career — Navigation Routes
// Mirrors ROUTES from constants.ts
// ==============================================

sealed class NavRoute(val route: String) {
    // Auth
    object Landing : NavRoute("landing")
    object Onboarding : NavRoute("onboarding")
    object Login : NavRoute("login")
    object Signup : NavRoute("signup")
    object RoleSelection : NavRoute("role_selection")
    object ForgotPassword : NavRoute("forgot_password")

    // Public
    object About : NavRoute("about")
    object Contact : NavRoute("contact")
    object Pricing : NavRoute("pricing")
    object Help : NavRoute("help")

    // Student
    object StudentDashboard : NavRoute("student_dashboard")
    object ApplicationTracker : NavRoute("application_tracker")
    object StudentLogbook : NavRoute("student_logbook")
    object SkillLab : NavRoute("skill_lab")

    // Company
    object CompanyDashboard : NavRoute("company_dashboard")
    object PostInternship : NavRoute("post_internship")
    object ManageInternships : NavRoute("manage_internships")
    object ApplicantList : NavRoute("applicant_list")
    object CandidateDetails : NavRoute("candidate_details/{id}") {
        fun createRoute(id: String) = "candidate_details/$id"
    }

    // Faculty
    object FacultyDashboard : NavRoute("faculty_dashboard")
    object AssignmentManagement : NavRoute("assignment_management")
    object AssignTasks : NavRoute("assign_tasks")
    object StudentMonitor : NavRoute("student_monitor")
    object ApprovalPanel : NavRoute("approval_panel")

    // Shared
    object InternshipMarketplace : NavRoute("internship_marketplace")
    object InternshipDetail : NavRoute("internship_detail/{id}") {
        fun createRoute(id: String) = "internship_detail/$id"
    }
    object AIToolsHub : NavRoute("ai_tools_hub")
    object AIAssistant : NavRoute("ai_assistant")
    object AIResumeAnalyzer : NavRoute("ai_resume_analyzer")
    object Profile : NavRoute("profile")
    object EditProfile : NavRoute("edit_profile")
    object Settings : NavRoute("settings")
    object Notifications : NavRoute("notifications")
    object Messages : NavRoute("messages")
    object ChatDetail : NavRoute("chat_detail/{conversationId}/{otherName}") {
        fun createRoute(conversationId: String, otherName: String): String {
            val encodedName = java.net.URLEncoder.encode(otherName, "UTF-8")
            return "chat_detail/$conversationId/$encodedName"
        }
    }
    object VideoCall : NavRoute("video_call/{roomId}/{otherName}") {
        fun createRoute(roomId: String, otherName: String): String {
            val encodedName = java.net.URLEncoder.encode(otherName, "UTF-8")
            return "video_call/$roomId/$encodedName"
        }
    }
    object Mentorship : NavRoute("mentorship")
    object TechNews : NavRoute("tech_news")
}

// Bottom nav items per role
data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

val studentBottomNavItems = listOf(
    BottomNavItem(NavRoute.StudentDashboard.route, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(NavRoute.InternshipMarketplace.route, "Internships", Icons.Filled.Work, Icons.Outlined.Work),
    BottomNavItem(NavRoute.TechNews.route, "News", Icons.Filled.Newspaper, Icons.Outlined.Newspaper),
    BottomNavItem(NavRoute.SkillLab.route, "Skill Lab", Icons.Filled.Psychology, Icons.Outlined.Psychology),
    BottomNavItem(NavRoute.AIToolsHub.route, "AI Tools", Icons.Filled.SmartToy, Icons.Outlined.SmartToy),
)

val companyBottomNavItems = listOf(
    BottomNavItem(NavRoute.CompanyDashboard.route, "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    BottomNavItem(NavRoute.ApplicantList.route, "Applicants", Icons.Filled.Groups, Icons.Outlined.Groups),
    BottomNavItem(NavRoute.Mentorship.route, "Mentorship", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    BottomNavItem(NavRoute.Messages.route, "Messages", Icons.Filled.Chat, Icons.Outlined.Chat),
    BottomNavItem(NavRoute.TechNews.route, "News", Icons.Filled.Newspaper, Icons.Outlined.Newspaper),
)

val facultyBottomNavItems = listOf(
    BottomNavItem(NavRoute.FacultyDashboard.route, "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    BottomNavItem(NavRoute.StudentMonitor.route, "Students", Icons.Filled.School, Icons.Outlined.School),
    BottomNavItem(NavRoute.Messages.route, "Messages", Icons.Filled.Chat, Icons.Outlined.Chat),
    BottomNavItem(NavRoute.TechNews.route, "News", Icons.Filled.Newspaper, Icons.Outlined.Newspaper),
    BottomNavItem(NavRoute.Mentorship.route, "Mentorship", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
)
