package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

@Keep
@IgnoreExtraProperties
data class User(
    val userId: String = "",
    val phoneNumber: String = "",
    val phoneHash: String = "",
    val displayName: String = "",
    val fcmToken: String = "",
    @ServerTimestamp
    val createdAt: Date? = null
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "userId" to userId,
        "phoneNumber" to phoneNumber,
        "phoneHash" to phoneHash,
        "displayName" to displayName,
        "fcmToken" to fcmToken,
        "createdAt" to (createdAt ?: Date())
    ).filterValues { it != null }
}
