package com.example.ui.call

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CallModel
import com.example.data.repository.CallRepository
import com.example.webrtc.WebRtcClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CallViewModel : ViewModel() {
    private val _callModel = MutableStateFlow<CallModel?>(null)
    val callModel: StateFlow<CallModel?> = _callModel.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isSpeakerOn = MutableStateFlow(false)
    val isSpeakerOn: StateFlow<Boolean> = _isSpeakerOn.asStateFlow()

    private var webRtcClient: WebRtcClient? = null

    fun initCall(context: Context, callId: String) {
        webRtcClient = WebRtcClient(context).apply {
            initAudio()
        }
        val callRepo = CallRepository(context)
        viewModelScope.launch {
            callRepo.observeCall(callId).collect { call ->
                _callModel.value = call
            }
        }
    }

    fun toggleMute(context: Context) {
        val newMute = !_isMuted.value
        _isMuted.value = newMute
        webRtcClient?.setMute(newMute)
    }

    fun toggleSpeaker(context: Context) {
        val newSpeaker = !_isSpeakerOn.value
        _isSpeakerOn.value = newSpeaker
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
        audioManager.isSpeakerphoneOn = newSpeaker
    }

    fun endCall(context: Context, callId: String, onEnded: () -> Unit) {
        val callRepo = CallRepository(context)
        viewModelScope.launch {
            callRepo.updateCallStatus(callId, "ended")
            webRtcClient?.close()
            onEnded()
        }
    }

    override fun onCleared() {
        super.onCleared()
        webRtcClient?.close()
    }
}
