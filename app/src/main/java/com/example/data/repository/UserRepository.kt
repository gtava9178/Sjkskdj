package com.example.data.repository

import android.content.Context
import com.example.data.model.User
import com.example.util.CryptoUtil
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository(context: Context) {
    private val db = FirebaseFirestore.getInstance(context.getString(com.example.R.string.firestore_database_id))
    private val usersCol = db.collection("users")

    suspend fun saveUser(user: User): Result<Unit> {
        return try {
            usersCol.document(user.userId).set(user.toMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUser(userId: String): User? {
        return try {
            val doc = usersCol.document(userId).get().await()
            doc.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun findMatchedUsers(contactPhoneNumbers: List<String>): List<User> {
        if (contactPhoneNumbers.isEmpty()) return emptyList()
        val hashes = contactPhoneNumbers.map { CryptoUtil.sha256(CryptoUtil.normalizeToE164(it)) }
        val matched = mutableListOf<User>()
        for (chunk in hashes.chunked(30)) {
            try {
                val querySnapshot = usersCol.whereIn("phoneHash", chunk).get().await()
                for (doc in querySnapshot.documents) {
                    val user = doc.toObject(User::class.java)
                    if (user != null) {
                        matched.add(user)
                    }
                }
            } catch (e: Exception) {
                // Ignore query error for chunk
            }
        }
        return matched
    }
}
