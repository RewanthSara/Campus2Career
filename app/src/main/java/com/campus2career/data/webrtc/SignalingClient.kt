package com.campus2career.data.webrtc

import android.util.Log
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.webrtc.IceCandidate
import org.webrtc.SessionDescription

/**
 * Supabase-based WebRTC signaling client.
 * Exchanges SDP offers/answers and ICE candidates via the `webrtc_signals` table.
 * Uses polling (every ~1 second) to receive signals from the remote peer.
 */
class SignalingClient(
    private val supabase: SupabaseClient,
    private val roomId: String,
    private val myId: String,
    private val listener: SignalingListener,
) {
    companion object {
        private const val TAG = "SignalingClient"
        private const val TABLE = "webrtc_signals"
        private const val POLL_INTERVAL_MS = 1000L
    }

    interface SignalingListener {
        fun onOfferReceived(sdp: SessionDescription)
        fun onAnswerReceived(sdp: SessionDescription)
        fun onIceCandidateReceived(candidate: IceCandidate)
    }

    @Serializable
    private data class SignalPayload(
        @SerialName("room_id") val roomId: String,
        @SerialName("sender_id") val senderId: String,
        val type: String,        // "offer", "answer", "ice-candidate"
        val payload: String,     // JSON string
    )

    @Serializable
    private data class SignalRecord(
        val id: String = "",
        @SerialName("room_id") val roomId: String = "",
        @SerialName("sender_id") val senderId: String = "",
        val type: String = "",
        val payload: String = "",
        @SerialName("created_at") val createdAt: String = "",
    )

    @Serializable
    private data class IceCandidatePayload(
        val sdpMid: String,
        val sdpMLineIndex: Int,
        val sdp: String,
    )

    private var pollingJob: Job? = null
    private val processedSignalIds = mutableSetOf<String>()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    /**
     * Send SDP offer to the signaling table.
     */
    suspend fun sendOffer(sdp: SessionDescription) {
        try {
            val payload = SignalPayload(
                roomId = roomId,
                senderId = myId,
                type = "offer",
                payload = sdp.description,
            )
            supabase.postgrest[TABLE].insert(payload)
            Log.d(TAG, "SDP offer sent for room: $roomId")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send offer: ${e.message}", e)
        }
    }

    /**
     * Send SDP answer to the signaling table.
     */
    suspend fun sendAnswer(sdp: SessionDescription) {
        try {
            val payload = SignalPayload(
                roomId = roomId,
                senderId = myId,
                type = "answer",
                payload = sdp.description,
            )
            supabase.postgrest[TABLE].insert(payload)
            Log.d(TAG, "SDP answer sent for room: $roomId")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send answer: ${e.message}", e)
        }
    }

    /**
     * Send ICE candidate to the signaling table.
     */
    suspend fun sendIceCandidate(candidate: IceCandidate) {
        try {
            val icPayload = kotlinx.serialization.json.Json.encodeToString(
                IceCandidatePayload.serializer(),
                IceCandidatePayload(
                    sdpMid = candidate.sdpMid ?: "",
                    sdpMLineIndex = candidate.sdpMLineIndex,
                    sdp = candidate.sdp,
                ),
            )
            val payload = SignalPayload(
                roomId = roomId,
                senderId = myId,
                type = "ice-candidate",
                payload = icPayload,
            )
            supabase.postgrest[TABLE].insert(payload)
            Log.d(TAG, "ICE candidate sent")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send ICE candidate: ${e.message}", e)
        }
    }

    /**
     * Start polling for signals from the remote peer.
     */
    fun startPolling() {
        pollingJob?.cancel()
        pollingJob = scope.launch {
            Log.d(TAG, "Started polling for signals in room: $roomId")
            while (isActive) {
                try {
                    val signals = supabase.postgrest[TABLE]
                        .select {
                            filter {
                                eq("room_id", roomId)
                                neq("sender_id", myId)
                            }
                        }
                        .decodeList<SignalRecord>()

                    for (signal in signals) {
                        if (signal.id in processedSignalIds) continue
                        processedSignalIds.add(signal.id)

                        when (signal.type) {
                            "offer" -> {
                                Log.d(TAG, "Received SDP offer")
                                val sdp = SessionDescription(
                                    SessionDescription.Type.OFFER,
                                    signal.payload,
                                )
                                withContext(Dispatchers.Main) {
                                    listener.onOfferReceived(sdp)
                                }
                            }

                            "answer" -> {
                                Log.d(TAG, "Received SDP answer")
                                val sdp = SessionDescription(
                                    SessionDescription.Type.ANSWER,
                                    signal.payload,
                                )
                                withContext(Dispatchers.Main) {
                                    listener.onAnswerReceived(sdp)
                                }
                            }

                            "ice-candidate" -> {
                                try {
                                    val ic = kotlinx.serialization.json.Json.decodeFromString(
                                        IceCandidatePayload.serializer(),
                                        signal.payload,
                                    )
                                    val candidate = IceCandidate(
                                        ic.sdpMid,
                                        ic.sdpMLineIndex,
                                        ic.sdp,
                                    )
                                    withContext(Dispatchers.Main) {
                                        listener.onIceCandidateReceived(candidate)
                                    }
                                    Log.d(TAG, "Received ICE candidate")
                                } catch (e: Exception) {
                                    Log.e(TAG, "Failed to parse ICE candidate: ${e.message}")
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Poll error: ${e.message}")
                }
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    /**
     * Stop polling and clean up signals for this room.
     */
    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
        Log.d(TAG, "Stopped polling for room: $roomId")
    }

    /**
     * Delete all signals for this room (cleanup after call ends).
     */
    suspend fun cleanup() {
        try {
            supabase.postgrest[TABLE].delete {
                filter { eq("room_id", roomId) }
            }
            Log.d(TAG, "Cleaned up signals for room: $roomId")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to cleanup signals: ${e.message}")
        }
    }

    fun dispose() {
        stopPolling()
        scope.cancel()
    }
}
