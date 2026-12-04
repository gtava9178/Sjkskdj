package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

@Keep
@IgnoreExtraProperties
data class CallModel(
    val callId: String = "",
    val callerId: String = "",
    val callerName: String = "",
    val calleeId: String = "",
    val calleeName: String = "",
    val status: String = "ringing", // ringing, connected, ended, rejected
    val offerSdp: String = "",
    val answerSdp: String = "",
    @ServerTimestamp
    val createdAt: Date? = null
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "callId" to callId,
        "callerId" to callerId,
        "callerName" to callerName,
        "calleeId" to calleeId,
        "calleeName" to calleeName,
        "status" to status,
        "offerSdp" to offerSdp,
        "answerSdp" to answerSdp,
        "createdAt" to (createdAt ?: Date())
    ).filterValues { it != null }
}
