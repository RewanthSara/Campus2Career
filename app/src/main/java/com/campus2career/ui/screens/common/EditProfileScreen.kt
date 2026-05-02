package com.campus2career.ui.screens.common

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.campus2career.data.model.UserRole
import com.campus2career.ui.components.*
import com.campus2career.ui.theme.*
import com.campus2career.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val authState by authViewModel.authState.collectAsState()
    val profile = authState.profile
    val scope = rememberCoroutineScope()
    val profilePhotoUrl = profile?.avatarUrl ?: authState.firebaseUser?.photoUrl?.toString()

    // Inject StorageRepository for uploading images to Supabase
    val storageRepository = remember {
        com.campus2career.data.repository.StorageRepository(
            com.campus2career.data.remote.SupabaseClientProvider.client,
        )
    }

    var fullName by remember(profile) { mutableStateOf(profile?.fullName ?: "") }
    var phone by remember(profile) { mutableStateOf(profile?.phone ?: "") }
    var bio by remember(profile) { mutableStateOf(profile?.bio ?: "") }
    var avatarUri by remember { mutableStateOf<Uri?>(null) }

    // Student fields
    var university by remember(profile) { mutableStateOf(profile?.university ?: "") }
    var degree by remember(profile) { mutableStateOf(profile?.degree ?: "") }
    var graduationYear by remember(profile) { mutableStateOf(profile?.graduationYear?.toString() ?: "") }
    var skills by remember(profile) { mutableStateOf(profile?.skills?.joinToString(", ") ?: "") }
    var cgpa by remember(profile) { mutableStateOf(profile?.cgpa?.toString() ?: "") }

    // Company fields
    var companyName by remember(profile) { mutableStateOf(profile?.companyName ?: "") }
    var industry by remember(profile) { mutableStateOf(profile?.industry ?: "") }
    var website by remember(profile) { mutableStateOf(profile?.website ?: "") }
    var companySize by remember(profile) { mutableStateOf(profile?.companySize ?: "") }
    var location by remember(profile) { mutableStateOf(profile?.location ?: "") }

    // Faculty fields
    var department by remember(profile) { mutableStateOf(profile?.department ?: "") }
    var designation by remember(profile) { mutableStateOf(profile?.designation ?: "") }
    var specialization by remember(profile) { mutableStateOf(profile?.specialization ?: "") }

    var saving by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Image picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        avatarUri = uri
    }

    fun buildUpdates(): Map<String, String> {
        val updates = mutableMapOf<String, String>()
        if (fullName.isNotBlank()) updates["full_name"] = fullName
        if (phone.isNotBlank()) updates["phone"] = phone
        if (bio.isNotBlank()) updates["bio"] = bio

        when (profile?.role) {
            UserRole.STUDENT -> {
                if (university.isNotBlank()) updates["university"] = university
                if (degree.isNotBlank()) updates["degree"] = degree
                if (graduationYear.isNotBlank()) updates["graduation_year"] = graduationYear
                if (cgpa.isNotBlank()) updates["cgpa"] = cgpa
                if (skills.isNotBlank()) updates["skills"] = "{${skills.split(",").joinToString(",") { it.trim() }}}"
            }
            UserRole.COMPANY -> {
                if (companyName.isNotBlank()) updates["company_name"] = companyName
                if (industry.isNotBlank()) updates["industry"] = industry
                if (website.isNotBlank()) updates["website"] = website
                if (companySize.isNotBlank()) updates["company_size"] = companySize
                if (location.isNotBlank()) updates["location"] = location
            }
            UserRole.FACULTY -> {
                if (department.isNotBlank()) updates["department"] = department
                if (designation.isNotBlank()) updates["designation"] = designation
                if (specialization.isNotBlank()) updates["specialization"] = specialization
            }
            null -> {}
        }

        // NOTE: avatar_url is handled separately via Supabase Storage upload
        return updates
    }

    fun saveProfile() {
        saving = true
        scope.launch {
            try {
                val updates = buildUpdates().toMutableMap()
                val userId = profile?.id ?: ""

                // Upload avatar image to Supabase Storage if a new one was selected
                if (avatarUri != null && userId.isNotBlank()) {
                    try {
                        val inputStream = context.contentResolver.openInputStream(avatarUri!!)
                        val bytes = inputStream?.readBytes()
                        inputStream?.close()

                        if (bytes != null && bytes.isNotEmpty()) {
                            // Determine file extension from MIME type
                            val mimeType = context.contentResolver.getType(avatarUri!!) ?: "image/jpeg"
                            val extension = when {
                                mimeType.contains("png") -> "png"
                                mimeType.contains("webp") -> "webp"
                                mimeType.contains("gif") -> "gif"
                                else -> "jpg"
                            }

                            val uploadResult = storageRepository.uploadAvatar(userId, bytes, extension)
                            if (uploadResult.success && uploadResult.data != null) {
                                updates["avatar_url"] = uploadResult.data
                                android.util.Log.d("EditProfile", "Avatar uploaded: ${uploadResult.data}")
                            } else {
                                snackbarHostState.showSnackbar("⚠️ Failed to upload photo: ${uploadResult.error}")
                            }
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("EditProfile", "Avatar upload error: ${e.message}", e)
                        snackbarHostState.showSnackbar("⚠️ Failed to upload photo: ${e.message}")
                    }
                }

                if (updates.isNotEmpty()) {
                    val success = authViewModel.updateProfile(updates)
                    if (success) {
                        snackbarHostState.showSnackbar("✅ Profile updated successfully!")
                    } else {
                        snackbarHostState.showSnackbar("❌ Failed to update profile. Please try again.")
                    }
                } else {
                    snackbarHostState.showSnackbar("No changes to save.")
                }
            } catch (e: Exception) {
                snackbarHostState.showSnackbar("❌ Error: ${e.message}")
            } finally {
                saving = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                actions = {
                    TextButton(
                        onClick = { saveProfile() },
                        enabled = !saving,
                    ) {
                        Text(
                            if (saving) "Saving..." else "Save",
                            fontWeight = FontWeight.Bold,
                            color = if (saving) Slate400 else Primary,
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Avatar with edit button
            Box(contentAlignment = Alignment.BottomEnd) {
                if (avatarUri != null) {
                    AsyncImage(
                        model = avatarUri,
                        contentDescription = "Profile Photo",
                        modifier = Modifier.size(100.dp).clip(CircleShape).border(3.dp, PrimaryContainer, CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    AvatarImage(
                        url = profilePhotoUrl,
                        name = profile?.fullName ?: "U",
                        size = 100.dp,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = Primary,
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(32.dp).clickable { imagePickerLauncher.launch("image/*") },
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Change Photo", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
            TextButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                Text("Change Photo", color = Primary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }

            Spacer(Modifier.height(16.dp))

            // Basic Info
            SectionHeader("Basic Information")
            ProfileField("Full Name", fullName, { fullName = it }, Icons.Default.Person)
            ProfileField("Phone", phone, { phone = it }, Icons.Default.Phone)
            ProfileField("Bio", bio, { bio = it }, Icons.Default.Info, minLines = 3)

            Spacer(Modifier.height(20.dp))

            // Role-specific fields
            when (profile?.role) {
                UserRole.STUDENT -> {
                    SectionHeader("Academic Details")
                    ProfileField("University", university, { university = it }, Icons.Default.School)
                    ProfileField("Degree", degree, { degree = it }, Icons.Default.MenuBook)
                    ProfileField("Graduation Year", graduationYear, { graduationYear = it.filter { c -> c.isDigit() } }, Icons.Default.CalendarMonth)
                    ProfileField("CGPA", cgpa, { cgpa = it }, Icons.Default.Grade)
                    ProfileField("Skills (comma-separated)", skills, { skills = it }, Icons.Default.Star)
                }
                UserRole.COMPANY -> {
                    SectionHeader("Company Details")
                    ProfileField("Company Name", companyName, { companyName = it }, Icons.Default.Business)
                    ProfileField("Industry", industry, { industry = it }, Icons.Default.Category)
                    ProfileField("Website", website, { website = it }, Icons.Default.Language)
                    ProfileField("Company Size", companySize, { companySize = it }, Icons.Default.Groups)
                    ProfileField("Location", location, { location = it }, Icons.Default.LocationOn)
                }
                UserRole.FACULTY -> {
                    SectionHeader("Faculty Details")
                    ProfileField("Department", department, { department = it }, Icons.Default.AccountBalance)
                    ProfileField("Designation", designation, { designation = it }, Icons.Default.Badge)
                    ProfileField("Specialization", specialization, { specialization = it }, Icons.Default.Science)
                }
                null -> {}
            }

            Spacer(Modifier.height(32.dp))

            // Save button
            GradientButton(
                text = if (saving) "Saving..." else "Save Changes",
                loading = saving,
                onClick = { saveProfile() },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        title,
        fontFamily = HeadlineFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 16.sp,
        color = Slate900,
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp, top = 4.dp),
    )
}

@Composable
private fun ProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    minLines: Int = 1,
) {
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = minLines == 1,
            minLines = minLines,
            leadingIcon = { Icon(icon, contentDescription = null, tint = Slate400, modifier = Modifier.size(20.dp)) },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = SurfaceContainerLowest,
                focusedContainerColor = SurfaceContainerLowest,
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = PrimaryFixed,
            ),
        )
    }
}
