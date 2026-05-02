package com.campus2career.ui.screens.auth

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campus2career.ui.components.*
import com.campus2career.ui.theme.*
import com.campus2career.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    var email by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var sent by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier.fillMaxSize().background(Brush.radialGradient(colors = listOf(PrimaryContainer.copy(alpha = 0.2f), Surface), radius = 1200f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(modifier = Modifier.widthIn(max = 420.dp).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            GlassCard(cornerRadius = 28.dp) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(64.dp).background(Primary, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                        Icon(if (sent) Icons.Default.CheckCircle else Icons.Default.LockReset, contentDescription = null, tint = OnPrimary, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        if (sent) "Email Sent!" else "Reset Password",
                        fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp,
                    )
                    Text(
                        if (sent) "Check your inbox for reset instructions." else "Enter your email to receive a reset link.",
                        fontSize = 14.sp, color = OnSurfaceVariant,
                    )
                }

                if (!sent) {
                    Spacer(Modifier.height(24.dp))
                    error?.let { ErrorBanner(it); Spacer(Modifier.height(12.dp)) }

                    OutlinedTextField(
                        value = email, onValueChange = { email = it }, modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("student@university.edu", color = OutlineVariant) },
                        leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null, tint = OutlineVariant) },
                        shape = InputShape, singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SurfaceContainerLowest, focusedContainerColor = SurfaceContainerLowest, unfocusedBorderColor = Color.Transparent, focusedBorderColor = PrimaryFixed),
                    )

                    Spacer(Modifier.height(24.dp))
                    GradientButton(
                        text = "Send Reset Link",
                        onClick = {
                            scope.launch {
                                loading = true; error = null
                                // Note: Using authViewModel's authRepository indirectly
                                try {
                                    com.campus2career.data.remote.FirebaseAuthClient.sendPasswordResetEmail(email)
                                    sent = true
                                } catch (e: Exception) {
                                    error = e.message
                                }
                                loading = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(), loading = loading,
                    )
                }

                Spacer(Modifier.height(20.dp))
                TextButton(onClick = onBack) {
                    Text("← Back to Sign In", fontWeight = FontWeight.Bold, color = Primary)
                }
            }
        }
    }
}
