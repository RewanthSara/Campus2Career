package com.campus2career.ui.screens.auth

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campus2career.data.model.UserRole
import com.campus2career.ui.components.*
import com.campus2career.ui.theme.*
import com.campus2career.ui.viewmodel.AuthViewModel
import com.campus2career.util.friendlyAuthError
import kotlinx.coroutines.launch

@Composable
fun SignUpScreen(
    onSignUpSuccess: (String) -> Unit,
    onNavigateToLogin: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf<UserRole?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.radialGradient(
                colors = listOf(SecondaryContainer.copy(alpha = 0.2f), Surface, PrimaryContainer.copy(alpha = 0.2f)),
                radius = 1200f,
            )
        ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp).padding(24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GlassCard(cornerRadius = 28.dp) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(64.dp).background(Secondary, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, tint = OnSecondary, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Join Campus2Career", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                    Text("Start your career journey today.", fontSize = 14.sp, color = OnSurfaceVariant)
                }

                Spacer(Modifier.height(24.dp))
                error?.let { ErrorBanner(it); Spacer(Modifier.height(12.dp)) }

                // Full Name
                Text("Full Name", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = fullName, onValueChange = { fullName = it }, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("John Doe", color = OutlineVariant) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = OutlineVariant) },
                    shape = InputShape, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SurfaceContainerLowest, focusedContainerColor = SurfaceContainerLowest, unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed),
                )

                Spacer(Modifier.height(14.dp))
                Text("Email Address", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = email, onValueChange = { email = it }, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("student@university.edu", color = OutlineVariant) },
                    leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null, tint = OutlineVariant) },
                    shape = InputShape, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SurfaceContainerLowest, focusedContainerColor = SurfaceContainerLowest, unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed),
                )

                Spacer(Modifier.height(14.dp))
                Text("Password", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = password, onValueChange = { password = it }, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("••••••••", color = OutlineVariant) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = OutlineVariant) },
                    visualTransformation = PasswordVisualTransformation(), shape = InputShape, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SurfaceContainerLowest, focusedContainerColor = SurfaceContainerLowest, unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed),
                )

                Spacer(Modifier.height(14.dp))
                Text("Confirm Password", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = confirmPassword, onValueChange = { confirmPassword = it }, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("••••••••", color = OutlineVariant) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = OutlineVariant) },
                    visualTransformation = PasswordVisualTransformation(), shape = InputShape, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SurfaceContainerLowest, focusedContainerColor = SurfaceContainerLowest, unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed),
                )

                // ── Role Selection (built into signup) ──
                Spacer(Modifier.height(20.dp))
                Text("I am a…", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoleChip("Student", Icons.Default.School, UserRole.STUDENT, selectedRole) { selectedRole = it }
                    RoleChip("Company", Icons.Default.Business, UserRole.COMPANY, selectedRole) { selectedRole = it }
                    RoleChip("Faculty", Icons.Default.AccountBalance, UserRole.FACULTY, selectedRole) { selectedRole = it }
                }

                Spacer(Modifier.height(24.dp))
                GradientButton(
                    text = if (loading) "Creating account…" else "Create Account",
                    onClick = {
                        error = null
                        when {
                            fullName.isBlank() -> error = "Please enter your full name."
                            email.isBlank() -> error = "Please enter your email."
                            password.length < 6 -> error = "Password must be at least 6 characters."
                            password != confirmPassword -> error = "Passwords don't match."
                            selectedRole == null -> error = "Please select your role."
                            else -> scope.launch {
                                loading = true
                                val result = authViewModel.signUpWithEmail(email, password)
                                result.onSuccess { uid ->
                                    // Create profile immediately with role
                                    try {
                                        val profileCreated = authViewModel.createProfile(
                                            firebaseUid = uid,
                                            email = email,
                                            fullName = fullName,
                                            role = selectedRole!!,
                                        )
                                        if (profileCreated) {
                                            onSignUpSuccess(selectedRole!!.name.lowercase())
                                        } else {
                                            // Profile creation returned false but Firebase account exists
                                            // Still navigate — profile will be re-fetched on login
                                            Log.w("SignUp", "Profile creation returned false, navigating anyway")
                                            onSignUpSuccess(selectedRole!!.name.lowercase())
                                        }
                                    } catch (e: Exception) {
                                        Log.e("SignUp", "Profile creation exception: ${e.message}", e)
                                        // Firebase account exists, navigate to role selection
                                        onSignUpSuccess(selectedRole!!.name.lowercase())
                                    }
                                }
                                result.onFailure { e -> error = friendlyAuthError(e.message ?: "") }
                                loading = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(), loading = loading,
                )

                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text("Already have an account? ", fontSize = 13.sp, color = OnSurfaceVariant)
                    TextButton(onClick = onNavigateToLogin, contentPadding = PaddingValues(0.dp)) {
                        Text("Sign In", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.RoleChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    role: UserRole,
    selectedRole: UserRole?,
    onSelect: (UserRole) -> Unit,
) {
    val selected = selectedRole == role
    Surface(
        modifier = Modifier.weight(1f).clickable { onSelect(role) },
        shape = RoundedCornerShape(14.dp),
        color = if (selected) PrimaryContainer.copy(alpha = 0.5f) else SurfaceContainerLowest,
        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, Primary) else null,
        shadowElevation = if (selected) 0.dp else 1.dp,
    ) {
        Column(
            Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                icon, contentDescription = null,
                tint = if (selected) Primary else Slate400,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Primary else Slate500,
            )
        }
    }
}
