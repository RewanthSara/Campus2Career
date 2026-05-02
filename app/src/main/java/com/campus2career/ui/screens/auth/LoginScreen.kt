package com.campus2career.ui.screens.auth

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campus2career.ui.components.*
import com.campus2career.ui.theme.*
import com.campus2career.ui.viewmodel.AuthViewModel
import com.campus2career.util.friendlyAuthError
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLoginSuccess: (String?) -> Unit,
    onNavigateToSignup: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Google Sign-In setup
    val webClientId = "640078886270-qd4c6docekm80f6gfslf0s2mok97e1q7.apps.googleusercontent.com"
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account?.idToken
                if (idToken != null) {
                    scope.launch {
                        loading = true
                        error = null
                        val authResult = authViewModel.signInWithGoogle(idToken)
                        authResult.onSuccess { uid ->
                            var role = authViewModel.getUserRole(uid)
                            // If no profile exists (new Google user), auto-create one
                            if (role == null) {
                                val displayName = account.displayName ?: "User"
                                val email = account.email ?: ""
                                val created = authViewModel.createProfile(
                                    firebaseUid = uid,
                                    email = email,
                                    fullName = displayName,
                                    role = com.campus2career.data.model.UserRole.STUDENT,
                                )
                                if (created) role = "student"
                            }
                            onLoginSuccess(role)
                        }
                        authResult.onFailure { e ->
                            error = friendlyAuthError(e.message ?: "Google sign-in failed")
                        }
                        loading = false
                    }
                } else {
                    error = "Google sign-in failed: no ID token received."
                }
            } catch (e: ApiException) {
                Log.e("LoginScreen", "Google sign-in failed", e)
                error = "Google sign-in failed: ${e.statusCode}"
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(PrimaryContainer.copy(alpha = 0.3f), Surface, TertiaryContainer.copy(alpha = 0.2f)),
                    radius = 1200f,
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Background orbs
        Box(
            Modifier
                .size(300.dp)
                .offset(x = (-80).dp, y = (-200).dp)
                .background(TertiaryContainer.copy(alpha = 0.3f), RoundedCornerShape(50))
                .blur(100.dp)
        )
        Box(
            Modifier
                .size(300.dp)
                .offset(x = 80.dp, y = 200.dp)
                .background(PrimaryContainer.copy(alpha = 0.3f), RoundedCornerShape(50))
                .blur(100.dp)
        )

        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Glass card
            GlassCard(cornerRadius = 28.dp) {
                // Logo
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(Primary, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.School, contentDescription = null, tint = OnPrimary, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Campus2Career", fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = OnSurface)
                    Text("Curating the future of work.", fontSize = 14.sp, color = OnSurfaceVariant, fontWeight = FontWeight.Medium)
                }

                Spacer(Modifier.height(28.dp))

                // Error
                error?.let {
                    ErrorBanner(it)
                    Spacer(Modifier.height(12.dp))
                }

                // Email field
                Text("Email Address", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("student@university.edu", color = OutlineVariant) },
                    leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null, tint = OutlineVariant) },
                    shape = InputShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = SurfaceContainerLowest,
                        focusedContainerColor = SurfaceContainerLowest,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = PrimaryFixed,
                    ),
                    singleLine = true,
                )

                Spacer(Modifier.height(16.dp))

                // Password field
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Password", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
                    TextButton(onClick = onNavigateToForgotPassword, contentPadding = PaddingValues(0.dp)) {
                        Text("Forgot Password?", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Primary)
                    }
                }
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("••••••••", color = OutlineVariant) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = OutlineVariant) },
                    visualTransformation = PasswordVisualTransformation(),
                    shape = InputShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = SurfaceContainerLowest,
                        focusedContainerColor = SurfaceContainerLowest,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = PrimaryFixed,
                    ),
                    singleLine = true,
                )

                Spacer(Modifier.height(24.dp))

                // Sign in button
                GradientButton(
                    text = if (loading) "Signing in…" else "Sign In",
                    onClick = {
                        if (email.isBlank()) {
                            error = "Please enter your email."
                            return@GradientButton
                        }
                        if (password.length < 6) {
                            error = "Password must be at least 6 characters."
                            return@GradientButton
                        }
                        scope.launch {
                            loading = true
                            error = null
                            val result = authViewModel.signInWithEmail(email, password)
                            result.onSuccess { uid ->
                                val role = authViewModel.getUserRole(uid)
                                onLoginSuccess(role)
                            }
                            result.onFailure { e ->
                                error = friendlyAuthError(e.message ?: "Unknown error")
                            }
                            loading = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    loading = loading,
                )

                Spacer(Modifier.height(28.dp))

                // Divider
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = OutlineVariant.copy(alpha = 0.15f))
                    Text(
                        "  OR CONTINUE WITH  ",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurfaceVariant,
                        letterSpacing = 1.sp,
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = OutlineVariant.copy(alpha = 0.15f))
                }

                Spacer(Modifier.height(20.dp))

                // Social buttons — Google is now functional
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = {
                            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                                .requestIdToken(webClientId)
                                .requestEmail()
                                .build()
                            val googleSignInClient = GoogleSignIn.getClient(context, gso)
                            // Sign out first to force account picker
                            googleSignInClient.signOut().addOnCompleteListener {
                                googleSignInLauncher.launch(googleSignInClient.signInIntent)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceContainerLowest),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(width = 0.dp),
                    ) {
                        Text("Google", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = OnSurface)
                    }
                    OutlinedButton(
                        onClick = {
                            error = "LinkedIn sign-in is coming soon."
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceContainerLowest),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(width = 0.dp),
                    ) {
                        Text("LinkedIn", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = OnSurface)
                    }
                }

                Spacer(Modifier.height(28.dp))

                // Sign up link
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text("Don't have an account? ", fontSize = 13.sp, color = OnSurfaceVariant)
                    TextButton(onClick = onNavigateToSignup, contentPadding = PaddingValues(0.dp)) {
                        Text("Join the Network", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Primary)
                    }
                }
            }

            // Footer links
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Text("Privacy Policy", fontSize = 11.sp, color = OnSurfaceVariant)
                Text("Terms of Service", fontSize = 11.sp, color = OnSurfaceVariant)
                Text("Support", fontSize = 11.sp, color = OnSurfaceVariant)
            }
        }
    }
}
