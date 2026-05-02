package com.campus2career.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campus2career.data.model.UserRole
import com.campus2career.ui.theme.*
import com.campus2career.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

@Composable
fun RoleSelectionScreen(
    onRoleSelected: (String) -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    var selectedRole by remember { mutableStateOf<UserRole?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val authState by authViewModel.authState.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.radialGradient(
                colors = listOf(PrimaryContainer.copy(alpha = 0.15f), Surface),
                radius = 1500f,
            )
        ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 500.dp).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Choose Your Role", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = OnSurface)
            Text("Select how you'll use Campus2Career", fontSize = 14.sp, color = OnSurfaceVariant, modifier = Modifier.padding(top = 8.dp))

            Spacer(Modifier.height(36.dp))

            val roles = listOf(
                Triple(UserRole.STUDENT, Icons.Default.School, "Find internships, build skills, and launch your career."),
                Triple(UserRole.COMPANY, Icons.Default.Business, "Post internships, find talent, and manage applications."),
                Triple(UserRole.FACULTY, Icons.Default.AccountBalance, "Monitor students, assign tasks, and approve applications."),
            )

            roles.forEach { (role, icon, desc) ->
                RoleCard(
                    role = role,
                    icon = icon,
                    description = desc,
                    selected = selectedRole == role,
                    onClick = { selectedRole = role },
                )
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    selectedRole?.let { role ->
                        scope.launch {
                            loading = true
                            val user = authState.firebaseUser
                            if (user != null) {
                                authViewModel.createProfile(
                                    firebaseUid = user.uid,
                                    email = user.email ?: "",
                                    fullName = user.displayName ?: "",
                                    role = role,
                                )
                                onRoleSelected(role.name.lowercase())
                            }
                            loading = false
                        }
                    }
                },
                enabled = selectedRole != null && !loading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
            ) {
                if (loading) CircularProgressIndicator(Modifier.size(24.dp), color = OnPrimary, strokeWidth = 2.dp)
                else Text("Continue", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun RoleCard(
    role: UserRole,
    icon: ImageVector,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bgColor = if (selected) PrimaryContainer.copy(alpha = 0.3f) else Color.White
    val borderColor = if (selected) Primary else Color.Transparent

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = if (selected) CardDefaults.outlinedCardBorder().copy(width = 2.dp) else null,
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(56.dp).background(
                    if (selected) Primary else SurfaceContainer,
                    RoundedCornerShape(16.dp),
                ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = if (selected) OnPrimary else OnSurfaceVariant, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(role.name.lowercase().replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = if (selected) Primary else OnSurface)
                Text(description, fontSize = 12.sp, color = OnSurfaceVariant, lineHeight = 16.sp)
            }
        }
    }
}
