package com.campus2career.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus2career.data.model.UserProfile
import com.campus2career.data.model.UserRole
import com.campus2career.data.repository.AuthRepository
import com.campus2career.data.repository.UserRepository
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthState(
    val firebaseUser: FirebaseUser? = null,
    val profile: UserProfile? = null,
    val loading: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) : ViewModel() {

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        observeAuthState()
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            try {
                authRepository.authStateFlow().collect { user ->
                    if (user != null) {
                        try {
                            val profileResult = authRepository.fetchProfile(user.uid)
                            _authState.value = AuthState(
                                firebaseUser = user,
                                profile = profileResult.data,
                                loading = false,
                            )
                        } catch (e: Exception) {
                            Log.e("AuthViewModel", "Failed to fetch profile for uid=${user.uid}", e)
                            _authState.value = AuthState(
                                firebaseUser = user,
                                profile = null,
                                loading = false,
                                error = "Failed to load profile: ${e.message}",
                            )
                        }
                    } else {
                        _authState.value = AuthState(loading = false)
                    }
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Auth state observation failed", e)
                _authState.value = AuthState(loading = false, error = e.message)
            }
        }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<String> {
        _authState.update { it.copy(loading = true, error = null) }
        val result = authRepository.signInWithEmail(email, password)
        if (result.isFailure) {
            _authState.update { it.copy(loading = false, error = result.exceptionOrNull()?.message) }
        } else {
            // Eagerly fetch profile so bottom bar is visible immediately after navigation
            val uid = result.getOrNull() ?: ""
            try {
                val profileResult = authRepository.fetchProfile(uid)
                _authState.update {
                    it.copy(
                        firebaseUser = authRepository.currentUser,
                        profile = profileResult.data,
                        loading = false,
                    )
                }
            } catch (_: Exception) {
                // observeAuthState will catch up eventually
                _authState.update { it.copy(loading = false) }
            }
        }
        return result
    }

    suspend fun signUpWithEmail(email: String, password: String): Result<String> {
        _authState.update { it.copy(loading = true, error = null) }
        val result = authRepository.signUpWithEmail(email, password)
        if (result.isFailure) {
            _authState.update { it.copy(loading = false, error = result.exceptionOrNull()?.message) }
        }
        return result
    }

    suspend fun signInWithGoogle(idToken: String): Result<String> {
        _authState.update { it.copy(loading = true, error = null) }
        val result = authRepository.signInWithGoogle(idToken)
        if (result.isFailure) {
            _authState.update { it.copy(loading = false, error = result.exceptionOrNull()?.message) }
        } else {
            // Eagerly fetch profile so bottom bar is visible immediately after navigation
            val uid = result.getOrNull() ?: ""
            try {
                val profileResult = authRepository.fetchProfile(uid)
                _authState.update {
                    it.copy(
                        firebaseUser = authRepository.currentUser,
                        profile = profileResult.data,
                        loading = false,
                    )
                }
            } catch (_: Exception) {
                _authState.update { it.copy(loading = false) }
            }
        }
        return result
    }

    suspend fun getUserRole(uid: String): String? {
        return authRepository.getUserRole(uid)?.name?.lowercase()
    }

    suspend fun createProfile(
        firebaseUid: String,
        email: String,
        fullName: String,
        role: UserRole,
    ): Boolean {
        val profile = UserProfile(
            firebaseUid = firebaseUid,
            email = email,
            fullName = fullName,
            role = role,
        )
        val result = userRepository.createUserProfile(profile)
        if (result.success && result.data != null) {
            _authState.update { it.copy(firebaseUser = authRepository.currentUser, profile = result.data, loading = false) }
        }
        return result.success
    }

    suspend fun updateProfile(updates: Map<String, String>): Boolean {
        val profileId = _authState.value.profile?.id ?: return false
        val result = userRepository.updateUserProfile(profileId, updates)
        if (result.success && result.data != null) {
            _authState.update { it.copy(profile = result.data) }
        }
        return result.success
    }

    fun signOut() {
        authRepository.signOut()
        _authState.value = AuthState(loading = false)
    }

    fun clearError() {
        _authState.update { it.copy(error = null) }
    }
}
