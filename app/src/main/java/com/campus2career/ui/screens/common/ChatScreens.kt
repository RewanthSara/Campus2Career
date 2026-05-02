package com.campus2career.ui.screens.common

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.campus2career.ui.components.AvatarImage
import com.campus2career.ui.theme.*
import com.campus2career.ui.viewmodel.AuthViewModel
import com.campus2career.ui.viewmodel.CallState
import com.campus2career.ui.viewmodel.ChatConversation
import com.campus2career.ui.viewmodel.ChatMessage
import com.campus2career.ui.viewmodel.ChatViewModel
import com.campus2career.ui.viewmodel.VideoCallViewModel
import androidx.compose.ui.platform.LocalContext

// ── Conversations List Screen ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    onBack: () -> Unit,
    onOpenChat: (String, String) -> Unit, // conversationId, otherName
    authViewModel: AuthViewModel = hiltViewModel(),
    chatViewModel: ChatViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsState()
    val conversations by chatViewModel.conversations.collectAsState()
    val loading by chatViewModel.loading.collectAsState()
    val userId = authState.profile?.id ?: ""

    LaunchedEffect(userId) {
        if (userId.isNotBlank()) chatViewModel.loadConversations(userId)
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Messages", fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Slate900)
        Spacer(Modifier.height(16.dp))
        if (loading) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Primary)
            }
        } else if (conversations.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = Slate300, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No conversations yet", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate500)
                    Text("Start a chat with a mentor, student, or colleague.", fontSize = 13.sp, color = Slate400, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(conversations) { conv ->
                    val otherName = if (conv.participant1 == userId) conv.participant2Name else conv.participant1Name
                    val otherId = if (conv.participant1 == userId) conv.participant2 else conv.participant1
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        onClick = { onOpenChat(conv.id, otherName) },
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            AvatarImage(url = null, name = otherName, size = 48.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(otherName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                                if (conv.lastMessage.isNotBlank()) {
                                    Text(conv.lastMessage, fontSize = 13.sp, color = Slate500, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Slate400)
                        }
                    }
                }
            }
        }
    }
}

// ── Chat Detail Screen ──
// conversationId can be either an actual conversation UUID or the other user's ID
// (when navigating from mentor/applicant cards)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    conversationId: String,
    otherName: String,
    onBack: () -> Unit,
    onVideoCall: () -> Unit = {},
    authViewModel: AuthViewModel = hiltViewModel(),
    chatViewModel: ChatViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsState()
    val messages by chatViewModel.messages.collectAsState()
    val userId = authState.profile?.id ?: ""
    val userName = authState.profile?.fullName ?: "User"
    val activeConversationId by chatViewModel.currentConversationId.collectAsState()

    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Smart init: try to load as conversation first, or create one if it's a user ID
    LaunchedEffect(conversationId, userId) {
        if (userId.isNotBlank()) {
            // Try to start or get a conversation — handles both existing convId and otherId
            chatViewModel.startOrGetConversation(
                myId = userId,
                myName = userName,
                otherId = conversationId,
                otherName = otherName,
                onConversationReady = { realConvId ->
                    chatViewModel.loadMessages(realConvId)
                    chatViewModel.startPolling(realConvId)
                },
            )
        }
    }

    // Stop polling when leaving
    DisposableEffect(Unit) {
        onDispose { chatViewModel.stopPolling() }
    }

    // Auto-scroll to bottom when new messages arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarImage(url = null, name = otherName, size = 36.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(otherName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Online", fontSize = 11.sp, color = Secondary)
                        }
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                actions = {
                    IconButton(onClick = onVideoCall) {
                        Icon(Icons.Default.VideoCall, contentDescription = "Video Call", tint = Primary)
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Messages list
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                if (messages.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Chat, contentDescription = null, tint = Slate300, modifier = Modifier.size(48.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("Start the conversation!", fontWeight = FontWeight.Bold, color = Slate500)
                                Text("Say hello to $otherName", fontSize = 13.sp, color = Slate400)
                            }
                        }
                    }
                }
                items(messages) { message ->
                    val isMe = message.senderId == userId
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
                    ) {
                        if (!isMe) {
                            AvatarImage(url = null, name = message.senderName, size = 28.dp)
                            Spacer(Modifier.width(6.dp))
                        }
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp, topEnd = 16.dp,
                                bottomStart = if (isMe) 16.dp else 4.dp,
                                bottomEnd = if (isMe) 4.dp else 16.dp,
                            ),
                            color = if (isMe) Primary else SurfaceContainerLow,
                            modifier = Modifier.widthIn(max = 280.dp),
                        ) {
                            Text(
                                message.content,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                fontSize = 14.sp,
                                color = if (isMe) Color.White else Slate900,
                                lineHeight = 20.sp,
                            )
                        }
                    }
                }
            }

            // Message input
            Surface(
                tonalElevation = 4.dp,
                shadowElevation = 8.dp,
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Type a message...", color = Slate400) },
                        shape = RoundedCornerShape(24.dp),
                        singleLine = false,
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = SurfaceContainerLowest,
                            focusedContainerColor = SurfaceContainerLowest,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = PrimaryFixed,
                        ),
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = if (messageText.isNotBlank()) Primary else Slate200,
                        modifier = Modifier.size(44.dp),
                        onClick = {
                            val realConvId = activeConversationId
                            if (messageText.isNotBlank() && realConvId != null) {
                                chatViewModel.sendMessage(
                                    conversationId = realConvId,
                                    senderId = userId,
                                    senderName = userName,
                                    content = messageText.trim(),
                                )
                                messageText = ""
                            }
                        },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

// ── Video Call Screen (Native WebRTC — In-App) ──
// Full peer-to-peer video calling using WebRTC with Supabase signaling
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoCallScreen(
    roomId: String,
    otherName: String,
    onBack: () -> Unit,
    videoCallViewModel: VideoCallViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val authState by authViewModel.authState.collectAsState()
    val myId = authState.profile?.id ?: ""
    val myName = authState.profile?.fullName ?: "User"

    val callState by videoCallViewModel.callState.collectAsState()
    val isAudioMuted by videoCallViewModel.isAudioMuted.collectAsState()
    val isVideoMuted by videoCallViewModel.isVideoMuted.collectAsState()
    val remoteVideoTrack by videoCallViewModel.remoteVideoTrack.collectAsState()

    var permissionsGranted by remember { mutableStateOf(false) }

    // Request camera + mic permissions
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        permissionsGranted = permissions.values.all { it }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                android.Manifest.permission.CAMERA,
                android.Manifest.permission.RECORD_AUDIO,
            ),
        )
    }

    // Local SurfaceViewRenderer reference
    var localRenderer by remember { mutableStateOf<org.webrtc.SurfaceViewRenderer?>(null) }

    // Initialize WebRTC once permissions are granted and renderer is ready
    LaunchedEffect(permissionsGranted, localRenderer, myId) {
        if (permissionsGranted && localRenderer != null && myId.isNotBlank()) {
            if (!roomId.startsWith("c2c_")) {
                // We are the CALLER — roomId is actually the calleeId
                videoCallViewModel.initializeCall(
                    callerId = myId,
                    callerName = myName,
                    calleeId = roomId,
                    calleeName = otherName,
                    localRenderer = localRenderer!!,
                    onRoomReady = { /* room created */ },
                )
            } else {
                // We are the CALLEE — roomId is the actual room
                videoCallViewModel.joinCall(
                    roomId = roomId,
                    myId = myId,
                    localRenderer = localRenderer!!,
                )
            }
        }
    }

    // Clean up on dispose
    DisposableEffect(Unit) {
        onDispose {
            videoCallViewModel.endCall()
        }
    }

    Box(
        Modifier.fillMaxSize().background(Color(0xFF0D0D1A)),
    ) {
        if (!permissionsGranted) {
            // Permission request screen
            Column(
                Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Default.VideocamOff, contentDescription = null, tint = Slate400, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(16.dp))
                Text("Camera & Microphone Required", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                Spacer(Modifier.height(8.dp))
                Text("Please grant camera and microphone permissions to make video calls.", fontSize = 14.sp, color = Slate400, textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        permissionLauncher.launch(
                            arrayOf(
                                android.Manifest.permission.CAMERA,
                                android.Manifest.permission.RECORD_AUDIO,
                            ),
                        )
                    },
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                ) {
                    Text("Grant Permissions", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // ── Remote Video (Full Screen) ──
            val currentRemoteTrack = remoteVideoTrack
            if (currentRemoteTrack != null) {
                AndroidView(
                    factory = { ctx ->
                        org.webrtc.SurfaceViewRenderer(ctx).apply {
                            setMirror(false)
                            setEnableHardwareScaler(true)
                            videoCallViewModel.getEglBase()?.let { egl ->
                                init(egl.eglBaseContext, null)
                            }
                            currentRemoteTrack.addSink(this)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    onRelease = { renderer ->
                        currentRemoteTrack.removeSink(renderer)
                        renderer.release()
                    },
                )
            } else {
                // Waiting for remote video
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    // Avatar
                    Box(
                        Modifier.size(120.dp).background(Primary.copy(0.2f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier.size(96.dp).background(PrimaryContainer, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                otherName.firstOrNull()?.uppercase() ?: "?",
                                fontWeight = FontWeight.Bold,
                                fontSize = 40.sp,
                                color = Primary,
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(otherName, fontFamily = HeadlineFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        when (callState) {
                            CallState.CONNECTING -> "Connecting..."
                            CallState.RINGING -> "Ringing..."
                            CallState.CONNECTED -> "Connected"
                            CallState.DISCONNECTED -> "Reconnecting..."
                            CallState.FAILED -> "Connection failed"
                            else -> "Initializing..."
                        },
                        fontSize = 14.sp,
                        color = when (callState) {
                            CallState.CONNECTED -> Secondary
                            CallState.FAILED -> Error
                            else -> Slate400
                        },
                    )
                    if (callState == CallState.CONNECTING || callState == CallState.RINGING) {
                        Spacer(Modifier.height(16.dp))
                        CircularProgressIndicator(color = Primary, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    }
                }
            }

            // ── Local Video (Picture-in-Picture, top-right) ──
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 60.dp, end = 16.dp)
                    .size(width = 120.dp, height = 160.dp)
                    .background(Color(0xFF1A1A2E), RoundedCornerShape(16.dp)),
            ) {
                AndroidView(
                    factory = { ctx ->
                        org.webrtc.SurfaceViewRenderer(ctx).apply {
                            setMirror(true)
                            setEnableHardwareScaler(true)
                            setZOrderMediaOverlay(true)
                            videoCallViewModel.getEglBase()?.let { egl ->
                                init(egl.eglBaseContext, null)
                            }
                            localRenderer = this
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1A1A2E), RoundedCornerShape(16.dp)),
                    onRelease = { renderer ->
                        localRenderer = null
                        renderer.release()
                    },
                )

                // Camera off overlay
                if (isVideoMuted) {
                    Box(
                        Modifier.fillMaxSize().background(Color(0xFF1A1A2E), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.VideocamOff, contentDescription = null, tint = Slate400, modifier = Modifier.size(32.dp))
                    }
                }
            }

            // ── Top Bar (overlaid) ──
            Row(
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xCC0D0D1A), Color.Transparent),
                        ),
                    )
                    .padding(horizontal = 8.dp, vertical = 12.dp)
                    .statusBarsPadding(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = {
                    videoCallViewModel.endCall()
                    onBack()
                }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(Modifier.weight(1f)) {
                    Text(otherName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(8.dp).background(
                                when (callState) {
                                    CallState.CONNECTED -> Secondary
                                    CallState.FAILED -> Error
                                    else -> Slate400
                                },
                                CircleShape,
                            ),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            when (callState) {
                                CallState.CONNECTING -> "Connecting"
                                CallState.RINGING -> "Ringing"
                                CallState.CONNECTED -> "Connected"
                                CallState.DISCONNECTED -> "Reconnecting"
                                CallState.FAILED -> "Failed"
                                else -> "Starting"
                            },
                            fontSize = 12.sp,
                            color = Slate400,
                        )
                    }
                }
            }

            // ── Bottom Controls ──
            Row(
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0xCC0D0D1A)),
                        ),
                    )
                    .padding(horizontal = 24.dp, vertical = 32.dp)
                    .navigationBarsPadding(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Mute audio
                CallControlButton(
                    icon = if (isAudioMuted) Icons.Default.MicOff else Icons.Default.Mic,
                    label = if (isAudioMuted) "Unmute" else "Mute",
                    isActive = isAudioMuted,
                    onClick = { videoCallViewModel.toggleMuteAudio() },
                )

                // Toggle camera
                CallControlButton(
                    icon = if (isVideoMuted) Icons.Default.VideocamOff else Icons.Default.Videocam,
                    label = if (isVideoMuted) "Camera On" else "Camera Off",
                    isActive = isVideoMuted,
                    onClick = { videoCallViewModel.toggleMuteVideo() },
                )

                // Switch camera
                CallControlButton(
                    icon = Icons.Default.Cameraswitch,
                    label = "Flip",
                    isActive = false,
                    onClick = { videoCallViewModel.switchCamera() },
                )

                // End call
                Surface(
                    shape = CircleShape,
                    color = Error,
                    modifier = Modifier.size(64.dp),
                    onClick = {
                        videoCallViewModel.endCall()
                        onBack()
                    },
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(Icons.Default.CallEnd, contentDescription = "End Call", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CallControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = if (isActive) Color.White.copy(0.3f) else Color.White.copy(0.1f),
            modifier = Modifier.size(52.dp),
            onClick = onClick,
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 11.sp, color = Color.White.copy(0.7f))
    }
}

