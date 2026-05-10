package com.example.coach360.ui.chat

import android.Manifest
import android.content.Context
import android.media.AudioManager
import android.media.RingtoneManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.coach360.ui.components.Poppins
import com.example.coach360.utils.CallManager
import io.livekit.android.LiveKit
import io.livekit.android.room.Room
import io.livekit.android.room.track.Track
import io.livekit.android.room.track.VideoTrack
import io.livekit.android.compose.ui.VideoTrackView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import com.google.firebase.auth.FirebaseAuth

@Composable
fun GlobalCallUI(content: @Composable () -> Unit) {
    val incomingCall by CallManager.incomingCall.collectAsState()
    val activeCall by CallManager.activeCall.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
    val isForeground = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)

    val ringtone = remember {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            RingtoneManager.getRingtone(context, uri)
        } catch (_: Exception) { null }
    }

    DisposableEffect(incomingCall, isForeground) {
        if (incomingCall != null && isForeground) {
            try { ringtone?.play() } catch (_: Exception) { }
        } else {
            try { ringtone?.stop() } catch (_: Exception) { }
        }
        onDispose { try { ringtone?.stop() } catch (_: Exception) { } }
    }

    LaunchedEffect(Unit) { CallManager.listenForCalls() }

    Box(modifier = Modifier.fillMaxSize()) {
        content()

        if (isForeground) {
            if (activeCall != null && CallManager.activeToken != null) {
                val myUid = FirebaseAuth.getInstance().currentUser?.uid
                val otherName = if (activeCall!!.callerId == myUid) activeCall!!.targetName else activeCall!!.callerName

                ActiveCallOverlay(
                    token = CallManager.activeToken!!,
                    startTime = activeCall!!.startTime,
                    remoteName = otherName,
                    callStatus = activeCall!!.status,
                    onEndCall = { CallManager.endCall() }
                )
            }

            AnimatedVisibility(
                visible = incomingCall != null,
                enter = slideInVertically { -it },
                exit = slideOutVertically { -it },
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp, start = 16.dp, end = 16.dp)
            ) {
                incomingCall?.let { call ->
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                        modifier = Modifier.fillMaxWidth().systemBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (call.callerImage.isNotEmpty()) {
                                AsyncImage(model = call.callerImage, contentDescription = "Caller", modifier = Modifier.size(50.dp).clip(CircleShape))
                            } else {
                                Box(modifier = Modifier.size(50.dp).background(Color.Gray, CircleShape), contentAlignment = Alignment.Center) {
                                    Text(call.callerName.firstOrNull()?.toString() ?: "?", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(call.callerName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Poppins)
                                Text("Incoming video call", color = Color.LightGray, fontSize = 13.sp, fontFamily = Poppins)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FloatingActionButton(
                                    onClick = { CallManager.declineCall(call) },
                                    containerColor = Color(0xFFFF3B30),
                                    modifier = Modifier.size(48.dp),
                                    shape = CircleShape
                                ) { Icon(Icons.Default.CallEnd, "Decline", tint = Color.White) }

                                FloatingActionButton(
                                    onClick = {
                                        scope.launch {
                                            val token = CallManager.fetchLiveKitToken(call.roomName)
                                            if (token != null) {
                                                CallManager.activeToken = token
                                                CallManager.acceptCall(call)
                                            } else {
                                                Toast.makeText(context, "Connection failed", Toast.LENGTH_SHORT).show()
                                                CallManager.declineCall(call)
                                            }
                                        }
                                    },
                                    containerColor = Color(0xFF34C759),
                                    modifier = Modifier.size(48.dp),
                                    shape = CircleShape
                                ) { Icon(Icons.Default.Call, "Answer", tint = Color.White) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveCallOverlay(
    token: String,
    startTime: Long,
    remoteName: String,
    callStatus: String,
    onEndCall: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val room = remember { LiveKit.create(context) }
    var isConnected by remember { mutableStateOf(false) }

    if (callStatus == "declined") {
        LaunchedEffect(Unit) {
            room.disconnect()
            delay(1500)
            onEndCall()
        }
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF1E1E1E)), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.CallEnd, contentDescription = null, tint = Color(0xFFFF3B30), modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Call Declined", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = Poppins)
            }
        }
        return
    }

    fun connectToLiveKit() {
        coroutineScope.launch {
            try {
                // THE FIX: Set AudioManager BEFORE connecting to prevent mic disconnects!
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
                @Suppress("DEPRECATION")
                audioManager.isSpeakerphoneOn = true
                audioManager.isMicrophoneMute = false // Force OS-level un-mute

                room.connect("wss://coach360-l1qqawkq.livekit.cloud", token)
                room.localParticipant.setCameraEnabled(true)
                room.localParticipant.setMicrophoneEnabled(true)
                isConnected = true
            } catch (e: CancellationException) { throw e
            } catch (_: Exception) {
                Toast.makeText(context, "Connection failed", Toast.LENGTH_SHORT).show()
                onEndCall()
            }
        }
    }

    val permissionsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        if (permissions.entries.all { it.value }) connectToLiveKit() else onEndCall()
    }

    LaunchedEffect(Unit) {
        val cam = androidx.core.content.ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        val mic = androidx.core.content.ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
        if (cam == android.content.pm.PackageManager.PERMISSION_GRANTED && mic == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            connectToLiveKit()
        } else permissionsLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                room.disconnect()
                room.release()
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                audioManager.mode = AudioManager.MODE_NORMAL
                @Suppress("DEPRECATION")
                audioManager.isSpeakerphoneOn = false
                audioManager.isMicrophoneMute = false
            } catch (_: Exception) {}
        }
    }

    if (isConnected) {
        VideoCallScreen(room = room, startTime = startTime, remoteName = remoteName, onEndCall = onEndCall)
    } else {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF1E1E1E)), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Color.White)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Connecting...", color = Color.White, fontFamily = Poppins)
            }
        }
    }
}

@Composable
fun VideoCallScreen(room: Room, onEndCall: () -> Unit, startTime: Long, remoteName: String) {
    var isMicOn by remember { mutableStateOf(true) }
    var isCameraOn by remember { mutableStateOf(true) }
    var isSpeakerOn by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // THE FIX: Removed the mode switch here. Just toggle the speaker cleanly.
    LaunchedEffect(isSpeakerOn) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        @Suppress("DEPRECATION")
        audioManager.isSpeakerphoneOn = isSpeakerOn
    }

    var updateTrigger by remember { mutableIntStateOf(0) }
    LaunchedEffect(room) { room.events.events.collect { updateTrigger++ } }
    updateTrigger.let { }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        val remoteParticipant = room.remoteParticipants.values.firstOrNull()
        val remotePub = remoteParticipant?.getTrackPublication(Track.Source.CAMERA)
        val remoteVideoTrack = remotePub?.track as? VideoTrack
        val isRemoteCameraOff = remoteVideoTrack == null || remotePub.muted

        if (!isRemoteCameraOff) {
            VideoTrackView(passedRoom = room, videoTrack = remoteVideoTrack, modifier = Modifier.fillMaxSize())
        } else {
            Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(80.dp).background(Color.DarkGray, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(40.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(remoteName, color = Color.White, fontSize = 18.sp, fontFamily = Poppins)
                Text(if (remoteParticipant == null) "Connecting..." else "Camera Off", color = Color.Gray, fontFamily = Poppins)
            }
        }

        CallTimer(startTime = startTime, modifier = Modifier.align(Alignment.TopCenter).padding(top = 40.dp))

        if (isCameraOn) {
            val localPub = room.localParticipant.getTrackPublication(Track.Source.CAMERA)
            val localVideoTrack = localPub?.track as? VideoTrack
            val isLocalCameraOff = localVideoTrack == null || localPub.muted

            if (!isLocalCameraOff) {
                Card(
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 40.dp, end = 16.dp).size(100.dp, 140.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.DarkGray)
                ) {
                    VideoTrackView(passedRoom = room, videoTrack = localVideoTrack, modifier = Modifier.fillMaxSize())
                }
            }
        }

        CallControlRow(
            isMicOn = isMicOn,
            isCameraOn = isCameraOn,
            isSpeakerOn = isSpeakerOn,
            onMicToggle = { isMicOn = !isMicOn; scope.launch { room.localParticipant.setMicrophoneEnabled(isMicOn) } },
            onCamToggle = { isCameraOn = !isCameraOn; scope.launch { room.localParticipant.setCameraEnabled(isCameraOn) } },
            onSpeakerToggle = { isSpeakerOn = !isSpeakerOn },
            onEndCall = { onEndCall() },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun CallControlRow(
    isMicOn: Boolean, isCameraOn: Boolean, isSpeakerOn: Boolean,
    onMicToggle: () -> Unit, onCamToggle: () -> Unit, onSpeakerToggle: () -> Unit, onEndCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(bottom = 32.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FloatingActionButton(onClick = onSpeakerToggle, containerColor = if (isSpeakerOn) Color.White else Color.Gray) {
            Icon(if (isSpeakerOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeDown, "Speaker")
        }
        FloatingActionButton(onClick = onCamToggle, containerColor = if (isCameraOn) Color.White else Color.Gray) {
            Icon(if (isCameraOn) Icons.Default.Videocam else Icons.Default.VideocamOff, "Cam")
        }
        FloatingActionButton(onClick = onMicToggle, containerColor = if (isMicOn) Color.White else Color.Gray) {
            Icon(if (isMicOn) Icons.Default.Mic else Icons.Default.MicOff, "Mic")
        }
        FloatingActionButton(onClick = onEndCall, containerColor = Color.Red, contentColor = Color.White, shape = CircleShape) {
            Icon(Icons.Default.CallEnd, "End")
        }
    }
}

@Composable
fun CallTimer(startTime: Long, modifier: Modifier = Modifier) {
    if (startTime == 0L) {
        Surface(color = Color.Black.copy(alpha = 0.5f), shape = CircleShape, modifier = modifier) {
            Text("Ringing...", color = Color.White, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp), fontFamily = Poppins)
        }
        return
    }

    var timeInSeconds by remember { mutableLongStateOf(0L) }
    LaunchedEffect(startTime) {
        while (true) {
            timeInSeconds = (System.currentTimeMillis() - startTime) / 1000
            delay(1000)
        }
    }

    val minutes = timeInSeconds / 60
    val seconds = timeInSeconds % 60

    Surface(color = Color.Black.copy(alpha = 0.5f), shape = CircleShape, modifier = modifier) {
        Text(
            text = String.format(Locale.US, "%02d:%02d", minutes, seconds),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )
    }
}