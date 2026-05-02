package com.campus2career.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus2career.data.webrtc.SignalingClient
import com.campus2career.data.webrtc.WebRTCClient
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.webrtc.*
import javax.inject.Inject

@Serializable
data class VideoCallRecord(
    val id: String = "",
    @SerialName("caller_id") val callerId: String = "",
    @SerialName("caller_name") val callerName: String = "",
    @SerialName("callee_id") val calleeId: String = "",
    @SerialName("callee_name") val calleeName: String = "",
    @SerialName("room_id") val roomId: String = "",
    val status: String = "ringing",
    @SerialName("created_at") val createdAt: String = "",
)

@Serializable
private data class CreateCallPayload(
    @SerialName("caller_id") val callerId: String,
    @SerialName("caller_name") val callerName: String,
    @SerialName("callee_id") val calleeId: String,
    @SerialName("callee_name") val calleeName: String,
    @SerialName("room_id") val roomId: String,
    val status: String = "ringing",
)

enum class CallState {
    IDLE, CONNECTING, RINGING, CONNECTED, DISCONNECTED, FAILED
}

@HiltViewModel
class VideoCallViewModel @Inject constructor(
    private val supabase: SupabaseClient,
    @ApplicationContext private val appContext: Context,
) : ViewModel() {

    companion object {
        private const val TAG = "VideoCallVM"
    }

    private val _incomingCall = MutableStateFlow<VideoCallRecord?>(null)
    val incomingCall: StateFlow<VideoCallRecord?> = _incomingCall.asStateFlow()

    private val _activeCallId = MutableStateFlow<String?>(null)
    val activeCallId: StateFlow<String?> = _activeCallId.asStateFlow()

    private val _callState = MutableStateFlow(CallState.IDLE)
    val callState: StateFlow<CallState> = _callState.asStateFlow()

    private val _isAudioMuted = MutableStateFlow(false)
    val isAudioMuted: StateFlow<Boolean> = _isAudioMuted.asStateFlow()

    private val _isVideoMuted = MutableStateFlow(false)
    val isVideoMuted: StateFlow<Boolean> = _isVideoMuted.asStateFlow()

    private val _remoteVideoTrack = MutableStateFlow<VideoTrack?>(null)
    val remoteVideoTrack: StateFlow<VideoTrack?> = _remoteVideoTrack.asStateFlow()

    private var pollingUserId: String? = null
    private var webRTCClient: WebRTCClient? = null
    private var signalingClient: SignalingClient? = null
    private var currentRoomId: String? = null
    private var isCaller: Boolean = false

    /**
     * Initialize WebRTC and start a call as the CALLER.
     * Creates the call record, initializes WebRTC, sends SDP offer.
     */
    fun initializeCall(
        callerId: String,
        callerName: String,
        calleeId: String,
        calleeName: String,
        localRenderer: SurfaceViewRenderer,
        onRoomReady: (String) -> Unit,
    ) {
        viewModelScope.launch {
            try {
                _callState.value = CallState.CONNECTING
                isCaller = true

                val roomId = "c2c_${callerId.take(8)}_${calleeId.take(8)}_${System.currentTimeMillis()}"
                currentRoomId = roomId

                // Create call record in Supabase
                val payload = CreateCallPayload(
                    callerId = callerId,
                    callerName = callerName,
                    calleeId = calleeId,
                    calleeName = calleeName,
                    roomId = roomId,
                )
                supabase.postgrest["video_calls"].insert(payload)
                Log.d(TAG, "Call record created: $roomId")

                // Fetch the created record to get the ID
                val records = supabase.postgrest["video_calls"]
                    .select {
                        filter { eq("room_id", roomId) }
                    }
                    .decodeList<VideoCallRecord>()

                if (records.isNotEmpty()) {
                    _activeCallId.value = records.first().id
                }

                // Initialize WebRTC
                setupWebRTC(roomId, callerId, localRenderer)

                _callState.value = CallState.RINGING
                onRoomReady(roomId)

                // Create and send SDP offer
                webRTCClient?.createOffer { sdp ->
                    viewModelScope.launch {
                        signalingClient?.sendOffer(sdp)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to initialize call: ${e.message}", e)
                _callState.value = CallState.FAILED
            }
        }
    }

    /**
     * Join a call as the CALLEE (after accepting an incoming call).
     * Initializes WebRTC and waits for the caller's SDP offer via signaling.
     */
    fun joinCall(
        roomId: String,
        myId: String,
        localRenderer: SurfaceViewRenderer,
    ) {
        viewModelScope.launch {
            try {
                _callState.value = CallState.CONNECTING
                isCaller = false
                currentRoomId = roomId

                // Initialize WebRTC
                setupWebRTC(roomId, myId, localRenderer)

                Log.d(TAG, "Joined call, waiting for offer in room: $roomId")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to join call: ${e.message}", e)
                _callState.value = CallState.FAILED
            }
        }
    }

    private fun setupWebRTC(roomId: String, myId: String, localRenderer: SurfaceViewRenderer) {
        // Create WebRTC client
        webRTCClient = WebRTCClient(
            context = appContext,
            observer = object : WebRTCClient.WebRTCObserver {
                override fun onIceCandidateGenerated(candidate: IceCandidate) {
                    viewModelScope.launch {
                        signalingClient?.sendIceCandidate(candidate)
                    }
                }

                override fun onConnectionStateChanged(state: PeerConnection.IceConnectionState) {
                    when (state) {
                        PeerConnection.IceConnectionState.CONNECTED,
                        PeerConnection.IceConnectionState.COMPLETED -> {
                            _callState.value = CallState.CONNECTED
                        }

                        PeerConnection.IceConnectionState.DISCONNECTED -> {
                            _callState.value = CallState.DISCONNECTED
                        }

                        PeerConnection.IceConnectionState.FAILED -> {
                            _callState.value = CallState.FAILED
                        }

                        PeerConnection.IceConnectionState.CLOSED -> {
                            _callState.value = CallState.IDLE
                        }

                        else -> {}
                    }
                }

                override fun onRemoteVideoTrackReceived(track: VideoTrack) {
                    _remoteVideoTrack.value = track
                }
            },
        )

        webRTCClient?.initialize()
        webRTCClient?.createPeerConnection()
        webRTCClient?.startLocalMedia(localRenderer)

        // Create signaling client
        signalingClient = SignalingClient(
            supabase = supabase,
            roomId = roomId,
            myId = myId,
            listener = object : SignalingClient.SignalingListener {
                override fun onOfferReceived(sdp: SessionDescription) {
                    Log.d(TAG, "Received offer, creating answer...")
                    webRTCClient?.setRemoteDescription(sdp)
                    webRTCClient?.createAnswer { answer ->
                        viewModelScope.launch {
                            signalingClient?.sendAnswer(answer)
                        }
                    }
                }

                override fun onAnswerReceived(sdp: SessionDescription) {
                    Log.d(TAG, "Received answer, setting remote description...")
                    webRTCClient?.setRemoteDescription(sdp)
                }

                override fun onIceCandidateReceived(candidate: IceCandidate) {
                    webRTCClient?.addIceCandidate(candidate)
                }
            },
        )

        signalingClient?.startPolling()
    }

    fun getEglBase(): EglBase? = webRTCClient?.eglBase

    fun getLocalVideoTrack(): VideoTrack? = webRTCClient?.getLocalVideoTrack()

    fun toggleMuteAudio() {
        val muted = webRTCClient?.toggleMuteAudio() ?: false
        _isAudioMuted.value = muted
    }

    fun toggleMuteVideo() {
        val muted = webRTCClient?.toggleMuteVideo() ?: false
        _isVideoMuted.value = muted
    }

    fun switchCamera() {
        webRTCClient?.switchCamera()
    }

    /**
     * Start a video call: creates a record in Supabase so the callee gets notified.
     * Returns the room ID.
     */
    fun startCall(
        callerId: String,
        callerName: String,
        calleeId: String,
        calleeName: String,
        onRoomReady: (String) -> Unit,
    ) {
        viewModelScope.launch {
            try {
                val roomId = "c2c_${callerId.take(8)}_${calleeId.take(8)}_${System.currentTimeMillis()}"
                val payload = CreateCallPayload(
                    callerId = callerId,
                    callerName = callerName,
                    calleeId = calleeId,
                    calleeName = calleeName,
                    roomId = roomId,
                )
                supabase.postgrest["video_calls"].insert(payload)
                Log.d(TAG, "Call created: $roomId")

                // Fetch the created record to get the ID
                val records = supabase.postgrest["video_calls"]
                    .select {
                        filter { eq("room_id", roomId) }
                    }
                    .decodeList<VideoCallRecord>()

                if (records.isNotEmpty()) {
                    _activeCallId.value = records.first().id
                }

                onRoomReady(roomId)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to create call: ${e.message}", e)
            }
        }
    }

    /**
     * Accept an incoming call: updates status to active.
     */
    fun acceptCall(callId: String, onRoomReady: (String) -> Unit) {
        viewModelScope.launch {
            try {
                supabase.postgrest["video_calls"]
                    .update(mapOf("status" to "active")) {
                        filter { eq("id", callId) }
                    }
                _activeCallId.value = callId
                val call = _incomingCall.value
                _incomingCall.value = null
                call?.let { onRoomReady(it.roomId) }
                Log.d(TAG, "Call accepted: $callId")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to accept call: ${e.message}", e)
            }
        }
    }

    /**
     * Reject or end a call. Cleans up WebRTC and signaling resources.
     */
    fun endCall(callId: String? = null) {
        val id = callId ?: _activeCallId.value
        viewModelScope.launch {
            try {
                // Update call status in Supabase
                if (id != null) {
                    supabase.postgrest["video_calls"]
                        .update(mapOf("status" to "ended")) {
                            filter { eq("id", id) }
                        }
                }
                _activeCallId.value = null
                _incomingCall.value = null

                // Clean up WebRTC
                _remoteVideoTrack.value = null
                signalingClient?.cleanup()
                signalingClient?.dispose()
                signalingClient = null
                webRTCClient?.dispose()
                webRTCClient = null
                currentRoomId = null

                _callState.value = CallState.IDLE
                _isAudioMuted.value = false
                _isVideoMuted.value = false

                Log.d(TAG, "Call ended: $id")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to end call: ${e.message}", e)
            }
        }
    }

    fun rejectCall() {
        val call = _incomingCall.value ?: return
        endCall(call.id)
    }

    /**
     * Poll for incoming calls for this user.
     */
    fun startPollingForCalls(userId: String) {
        if (pollingUserId == userId) return
        pollingUserId = userId
        viewModelScope.launch {
            while (pollingUserId == userId) {
                try {
                    val calls = supabase.postgrest["video_calls"]
                        .select {
                            filter {
                                eq("callee_id", userId)
                                eq("status", "ringing")
                            }
                        }
                        .decodeList<VideoCallRecord>()

                    if (calls.isNotEmpty() && _incomingCall.value == null) {
                        _incomingCall.value = calls.first()
                        Log.d(TAG, "Incoming call from ${calls.first().callerName}")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Poll error: ${e.message}")
                }
                delay(3000) // Poll every 3 seconds
            }
        }
    }

    fun stopPolling() {
        pollingUserId = null
    }

    fun dismissIncomingCall() {
        _incomingCall.value = null
    }

    override fun onCleared() {
        super.onCleared()
        signalingClient?.dispose()
        webRTCClient?.dispose()
    }
}
