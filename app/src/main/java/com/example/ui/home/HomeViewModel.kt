package com.example.ui.home

import android.annotation.SuppressLint
import android.content.Context
import android.provider.ContactsContract
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CallModel
import com.example.data.model.User
import com.example.data.repository.CallRepository
import com.example.data.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class HomeViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val _matchedUsers = MutableStateFlow<List<User>>(emptyList())
    val matchedUsers: StateFlow<List<User>> = _matchedUsers.asStateFlow()

    private val _incomingCall = MutableStateFlow<CallModel?>(null)
    val incomingCall: StateFlow<CallModel?> = _incomingCall.asStateFlow()

    private val _activeCallId = MutableStateFlow<String?>(null)
    val activeCallId: StateFlow<String?> = _activeCallId.asStateFlow()

    fun startListening(context: Context) {
        val uid = auth.currentUser?.uid ?: return
        val callRepo = CallRepository(context)
        viewModelScope.launch {
            callRepo.observeIncomingCalls(uid).collect { call ->
                _incomingCall.value = call
            }
        }
    }

    @SuppressLint("Range")
    fun syncContacts(context: Context) {
        val contactNumbers = mutableListOf<String>()
        try {
            val cursor = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                null,
                null,
                null
            )
            cursor?.use {
                val numberIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                while (it.moveToNext()) {
                    val number = it.getString(numberIdx)
                    if (!number.isNullOrBlank()) {
                        contactNumbers.add(number)
                    }
                }
            }
        } catch (e: Exception) {
            // Permission or query failure
        }

        viewModelScope.launch {
            val userRepo = UserRepository(context)
            val matched = userRepo.findMatchedUsers(contactNumbers)
            val currentUid = auth.currentUser?.uid
            _matchedUsers.value = matched.filter { it.userId != currentUid }
        }
    }

    fun startCall(context: Context, callee: User, onCallStarted: (String) -> Unit) {
        val currentUser = auth.currentUser ?: return
        val callId = UUID.randomUUID().toString()
        val callRepo = CallRepository(context)
        val call = CallModel(
            callId = callId,
            callerId = currentUser.uid,
            callerName = "User",
            calleeId = callee.userId,
            calleeName = callee.displayName,
            status = "ringing"
        )
        viewModelScope.launch {
            val result = callRepo.createCall(call)
            if (result.isSuccess) {
                _activeCallId.value = callId
                onCallStarted(callId)
            }
        }
    }

    fun answerCall(context: Context, callId: String, onAnswered: () -> Unit) {
        val callRepo = CallRepository(context)
        viewModelScope.launch {
            callRepo.updateCallStatus(callId, "connected")
            _activeCallId.value = callId
            _incomingCall.value = null
            onAnswered()
        }
    }

    fun rejectCall(context: Context, callId: String) {
        val callRepo = CallRepository(context)
        viewModelScope.launch {
            callRepo.updateCallStatus(callId, "rejected")
            _incomingCall.value = null
        }
    }

    fun signOut() {
        auth.signOut()
    }
}
