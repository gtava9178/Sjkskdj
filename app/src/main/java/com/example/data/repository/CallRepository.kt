package com.example.data.repository

import android.content.Context
import com.example.data.model.CallModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class CallRepository(context: Context) {
    private val db = FirebaseFirestore.getInstance(context.getString(com.example.R.string.firestore_database_id))
    private val callsCol = db.collection("calls")

    suspend fun createCall(call: CallModel): Result<Unit> {
        return try {
            callsCol.document(call.callId).set(call.toMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCallStatus(callId: String, status: String, answerSdp: String? = null): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>("status" to status)
            if (answerSdp != null) {
                updates["answerSdp"] = answerSdp
            }
            callsCol.document(callId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeCall(callId: String): Flow<CallModel?> = callbackFlow {
        val listener = callsCol.document(callId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(null)
                return@addSnapshotListener
            }
            val call = snapshot?.toObject(CallModel::class.java)
            trySend(call)
        }
        awaitClose { listener.remove() }
    }

    fun observeIncomingCalls(userId: String): Flow<CallModel?> = callbackFlow {
        val listener = callsCol
            .whereEqualTo("calleeId", userId)
            .whereEqualTo("status", "ringing")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || snapshot.isEmpty) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val call = snapshot.documents.firstOrNull()?.toObject(CallModel::class.java)
                trySend(call)
            }
        awaitClose { listener.remove() }
    }
}
