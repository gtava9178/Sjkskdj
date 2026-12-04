package com.example.ui.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onSignOut: () -> Unit,
    onStartCall: (String) -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val matchedUsers by viewModel.matchedUsers.collectAsState()
    val incomingCall by viewModel.incomingCall.collectAsState()

    var hasContactPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasContactPermission = granted
        if (granted) {
            viewModel.syncContacts(context)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.startListening(context)
        if (hasContactPermission) {
            viewModel.syncContacts(context)
        } else {
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SecureVoice - Contacts") },
                actions = {
                    IconButton(onClick = {
                        if (hasContactPermission) viewModel.syncContacts(context)
                        else permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sync Contacts")
                    }
                    IconButton(onClick = {
                        viewModel.signOut()
                        onSignOut()
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Sign Out")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (!hasContactPermission) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Contacts permission is required to find registered users.")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.READ_CONTACTS) }) {
                        Text("Grant Permission")
                    }
                }
            } else if (matchedUsers.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No matched contacts found on SecureVoice.")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Only contacts who registered and saved your number will appear.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(matchedUsers) { user ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = user.displayName.ifEmpty { "Secure User" }, style = MaterialTheme.typography.titleMedium)
                                    Text(text = user.phoneNumber, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = {
                                    viewModel.startCall(context, user) { callId ->
                                        onStartCall(callId)
                                    }
                                }) {
                                    Icon(Icons.Default.Call, contentDescription = "Call", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            incomingCall?.let { call ->
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text("Incoming Call") },
                    text = { Text("Incoming secure voice call from ${call.callerName}") },
                    confirmButton = {
                        Button(onClick = {
                            viewModel.answerCall(context, call.callId) {
                                onStartCall(call.callId)
                            }
                        }) {
                            Text("Answer")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(onClick = {
                            viewModel.rejectCall(context, call.callId)
                        }) {
                            Text("Decline")
                        }
                    }
                )
            }
        }
    }
}
