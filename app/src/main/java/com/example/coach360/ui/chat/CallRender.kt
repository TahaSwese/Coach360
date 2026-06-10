package com.example.coach360.ui.chat

import android.Manifest
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.coach360.language.appstrings
import com.example.coach360.notifications.CallNotificationManager
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.components.AppFont
import com.example.coach360.ui.components.V0TextDark
import com.example.coach360.utils.calls.CallManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import io.livekit.android.LiveKit
import io.livekit.android.compose.ui.VideoTrackView
import io.livekit.android.events.RoomEvent
import io.livekit.android.room.track.CameraPosition
import io.livekit.android.room.track.LocalVideoTrack
import io.livekit.android.room.track.Track
import io.livekit.android.room.track.VideoTrack
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun CallRenderScreen(
    callerName: String,
    callerImage: String,
    roomName: String,
    callerId: String,
    initialAction: String,
    isVideoCall: Boolean,
    onEndCall: () -> Unit
) {
    var callState by remember {
        mutableStateOf(
            when (initialAction) {
                "OUTGOING" -> "CALLING"
                "ANSWER" -> "ACTIVE"
                else -> "RINGING"
            }
        )
    }

    var endCallReason by remember { mutableStateOf("Call Ended") }

    val context = LocalContext.current
    val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val scope = rememberCoroutineScope()

    var isActionLocked by remember { mutableStateOf(false) }
    var wasCallLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(initialAction) {
        if (initialAction == "ANSWER") {
            isActionLocked = true
            CallNotificationManager.cancelCallNotification(context)
            CallManager.acceptCall(callerId = callerId, targetId = myUid)
        }
    }

    val activeCall by CallManager.activeCall.collectAsState()
    val incomingCall by CallManager.incomingCall.collectAsState()

    // Listens for the FCM assassination signal
    DisposableEffect(Unit) {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: android.content.Intent?) {
                onEndCall() // Kill the screen instantly
            }
        }
        val filter = android.content.IntentFilter("ACTION_KILL_CALL_ACTIVITY")
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            ContextCompat.registerReceiver(
                context,
                receiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }
        onDispose { context.unregisterReceiver(receiver) }
    }

    fun triggerEndCall(reason: String, updateNetworkInstantly: Boolean = false, delayMillis: Long = 2000L) {
        CallNotificationManager.cancelCallNotification(context)
        if (callState == "CALL_ENDED") return

        callState = "CALL_ENDED"
        endCallReason = reason

        if (updateNetworkInstantly) CallManager.endCall()

        scope.launch {
            // DELETED the broken LiveKit.create().disconnect() line! The DisposableEffect handles it safely.
            delay(delayMillis) // Wait dynamically!

            if (!updateNetworkInstantly) CallManager.endCall()
            onEndCall()
        }
    }

    if (activeCall != null || incomingCall != null) {
        wasCallLoaded = true
    }

    // Clean up Firebase if the user swipes Back to exit the app!
    BackHandler {
        if (!isActionLocked) {
            isActionLocked = true
            when (callState) {
                "RINGING" -> {
                    CallManager.declineCall(callerId, myUid)
                    triggerEndCall("Call Declined", updateNetworkInstantly = true)
                }
                "CALLING", "ACTIVE" -> {
                    triggerEndCall("Call Ended", updateNetworkInstantly = true)
                }
                else -> {
                    onEndCall()
                }
            }
            Log.d("CallDebug", "Call has ended because BACK HANDLER activated.")
        }
    }

    LaunchedEffect(activeCall?.status, incomingCall?.status) {
        val status = activeCall?.status ?: incomingCall?.status
        if (status == "answered") {
            callState = "ACTIVE"
        } else if (status == "declined") {
            triggerEndCall("Call Declined", false, 1500L)
        } else if (status == "no_response") {
            triggerEndCall("No Response", true, 1500L)
        } else if (wasCallLoaded && activeCall == null && incomingCall == null && callState != "CALL_ENDED") {
            if (callState == "RINGING") {
                triggerEndCall("Missed Call", false, 0L)
            } else {
                triggerEndCall("Call Ended", false, 2000L)
            }
        }
    }

    LaunchedEffect(callState) {
        Log.d("CallDebug", "UI State Changed to: $callState")
    }

    // --- RINGING / CALLING / ENDED STATE ---
    if (callState == "RINGING" || callState == "CALLING" || callState == "CALL_ENDED") {

        DisposableEffect(callState) {
            var toneGenerator: ToneGenerator? = null
            var ringJob: kotlinx.coroutines.Job? = null

            // Only play the manual beep if WE are calling someone else
            if (callState == "CALLING") {
                toneGenerator = ToneGenerator(AudioManager.STREAM_VOICE_CALL, 100)
                ringJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    while (true) {
                        toneGenerator.startTone(ToneGenerator.TONE_SUP_RINGTONE, 1000)
                        delay(3000)
                    }
                }
            }
            onDispose {
                ringJob?.cancel()
                toneGenerator?.release()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0D1418))
        ) {
            if (callerImage.isNotEmpty()) {
                AsyncImage(
                    model = callerImage,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(radius = 50.dp)
                        .background(ThemeColors.TextPrimary.copy(alpha = 0.5f))
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 60.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = callerName,
                        color = V0TextDark,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AppFont
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val currentCall = activeCall ?: incomingCall
                    val isActualVideoCall = if (wasCallLoaded) {
                        currentCall?.isVideoCall ?: isVideoCall
                    } else {
                        isVideoCall
                    }

                    val statusText = when(callState) {
                        "CALL_ENDED" -> when (endCallReason) {
                            "Call Ended" -> appstrings.callRenderCallEnded
                            "Call Declined" -> appstrings.callRenderCallDeclined
                            "No Response" -> appstrings.callRenderNoResponse
                            "Missed Call" -> appstrings.callRenderMissedCall
                            else -> endCallReason
                        }
                        "CALLING" -> appstrings.callRenderCalling
                        else -> if (!wasCallLoaded) appstrings.callRenderConnecting else if (isActualVideoCall) appstrings.callRenderIncomingVideo else appstrings.callRenderIncomingVoice
                    }
                    Text(statusText, color = if(callState == "CALL_ENDED") Color.Red else Color.LightGray, fontSize = 16.sp, fontFamily = AppFont)
                }

                if (callerImage.isNotEmpty()) {
                    AsyncImage(
                        model = callerImage,
                        contentDescription = "Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(180.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .clip(CircleShape)
                            .background(ThemeColors.TextSecondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = ThemeColors.Surface,
                            modifier = Modifier.size(80.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp),
                    horizontalArrangement = if (callState == "CALLING") Arrangement.Center else Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (callState == "RINGING" || callState == "CALLING") {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            FloatingActionButton(
                                onClick = {
                                    if (!isActionLocked) {
                                        isActionLocked = true
                                        if (callState == "RINGING") CallManager.declineCall(callerId, myUid)
                                        triggerEndCall("Call Ended", updateNetworkInstantly = true)
                                    }
                                },
                                containerColor = Color(0xFFFF3B30),
                                shape = CircleShape,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CallEnd,
                                    contentDescription = "End Call",
                                    tint = ThemeColors.Surface,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (callState == "CALLING") appstrings.callRenderCancel else appstrings.callRenderDecline,
                                color = ThemeColors.Surface,
                                fontSize = 14.sp
                            )
                        }
                    }

                    if (callState == "RINGING") {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            FloatingActionButton(
                                onClick = {
                                    if (!isActionLocked) {
                                        isActionLocked = true
                                        CallNotificationManager.cancelCallNotification(context)
                                        CallManager.acceptCall(callerId, myUid)
                                    }
                                },
                                containerColor = Color(0xFF34C759),
                                shape = CircleShape,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = "Answer",
                                    tint = ThemeColors.Surface,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = appstrings.callRenderAnswer, color = ThemeColors.Surface, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
    // --- ACTIVE CALL ---
    if (callState == "ACTIVE") {
        // FAILSAFE: If we clicked "Answer" from the OS Notification, wait 0.5s for Firebase
        // to tell us if it's a Voice or Video call so LiveKit doesn't accidentally turn the camera on!
        if (!wasCallLoaded) {
            Box(modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0D1418)), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ThemeColors.Surface)
            }
        } else {
            val currentCall = activeCall ?: incomingCall
            val isActualVideoCall = currentCall?.isVideoCall ?: isVideoCall

            ActiveCallUI(roomName = roomName, callerName = callerName, callerImage = callerImage, isVideoCall = isActualVideoCall, onEndCall = {
                triggerEndCall("Call Ended", updateNetworkInstantly = true)
            })
        }
    }
}

@Composable
fun ActiveCallUI(
    roomName: String,
    callerName: String,
    callerImage: String,
    isVideoCall: Boolean,
    onEndCall: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val room = remember { LiveKit.create(context) }
    var isConnected by remember { mutableStateOf(false) }

    // Read the universal start time from Firebase
    val activeCall by CallManager.activeCall.collectAsState()
    val incomingCall by CallManager.incomingCall.collectAsState()

    // CACHE FIX: Remember the start time so it doesn't reset to 0 when Firebase deletes the call!
    var cachedStartTime by remember { mutableLongStateOf(0L) }
    val currentFirebaseTime = activeCall?.startTime ?: incomingCall?.startTime ?: 0L
    if (currentFirebaseTime > 0L) {
        cachedStartTime = currentFirebaseTime
    }

    var isCamOn by remember { mutableStateOf(isVideoCall) }
    var isFrontCam by remember { mutableStateOf(true) }

    // FIX FOR AUDIO/VIDEO CUTS:
    // Stop recompiling the UI 100x a second! Only redraw when someone connects or toggles a track.
    var participantCount by remember { mutableIntStateOf(0) }
    LaunchedEffect(room) {
        room.events.events.collect { event ->
            if (event is RoomEvent.ParticipantConnected ||
                event is RoomEvent.ParticipantDisconnected ||
                event is RoomEvent.TrackSubscribed ||
                event is RoomEvent.TrackUnsubscribed ||
                event is RoomEvent.TrackMuted ||
                event is RoomEvent.TrackUnmuted
            ) {
                participantCount++
            }
        }
    }
    participantCount.let { } // Read the value safely

    val permissionsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        if (permissions.entries.all { it.value }) {
            scope.launch {
                Log.d("CallDebug", "Fetching LiveKit Token...")
                val token = CallManager.fetchLiveKitToken(roomName)
                if (token != null) {
                    Log.d("CallDebug", "Token Fetched! Connecting to LiveKit...")

                    room.connect("wss://coach360-l1qqawkq.livekit.cloud", token)
                    Log.d("CallDebug", "LiveKit Connected!")

                    room.localParticipant.setMicrophoneEnabled(true)
                    room.localParticipant.setCameraEnabled(isVideoCall)
                    isConnected = true

                } else {
                    Log.e("CallDebug", "Token was NULL, ending call.")
                    onEndCall()
                }
            }
        } else {
            onEndCall()
        }
    }

    LaunchedEffect(Unit) {
        permissionsLauncher.launch(
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                room.disconnect()
                room.release()
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                audioManager.mode = AudioManager.MODE_NORMAL
            } catch (_: Exception) {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D1418))
    ) {
        val remoteParticipant = room.remoteParticipants.values.firstOrNull()
        val remotePub = remoteParticipant?.getTrackPublication(Track.Source.CAMERA)
        val remoteVideoTrack = remotePub?.track as? VideoTrack
        val isRemoteVideoActive = remoteVideoTrack != null && !remotePub.muted

        if (isRemoteVideoActive) {
            VideoTrackView(
                passedRoom = room,
                videoTrack = remoteVideoTrack,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            if (callerImage.isNotEmpty()) {
                AsyncImage(
                    model = callerImage,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(70.dp)
                        .background(ThemeColors.TextPrimary.copy(0.6f))
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            if (!isRemoteVideoActive) {
                Text(
                    text = callerName,
                    color = ThemeColors.Surface,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                if (isConnected && cachedStartTime > 0L) {
                    ActiveCallTimer(cachedStartTime)
                } else {
                    Text(appstrings.callRenderConnecting, color = Color.LightGray, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(40.dp))

                if (callerImage.isNotEmpty()) {
                    AsyncImage(
                        model = callerImage,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(160.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(CircleShape)
                            .background(ThemeColors.TextSecondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = ThemeColors.Surface,
                            modifier = Modifier.size(80.dp)
                        )
                    }
                }
            } else if (isConnected && cachedStartTime > 0L) {
                Surface(color = ThemeColors.TextPrimary.copy(0.4f), shape = RoundedCornerShape(8.dp)) {
                    ActiveCallTimer(cachedStartTime)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            val localPub = room.localParticipant.getTrackPublication(Track.Source.CAMERA)
            val localVideoTrack = localPub?.track as? LocalVideoTrack
            val isLocalVideoActive = localVideoTrack != null

            if (isLocalVideoActive && isCamOn) {
                localVideoTrack.let { track ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp, bottom = 16.dp),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        Card(
                            modifier = Modifier.size(100.dp, 140.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = ThemeColors.TextDarkGray)
                        ) {
                            VideoTrackView(
                                passedRoom = room,
                                videoTrack = track,
                                mirror = isFrontCam,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            Surface(
                color = Color(0xFF1E2329),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                var isMicOn by remember { mutableStateOf(true) }
                var isSpeakerOn by remember { mutableStateOf(isVideoCall) }

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    FloatingActionButton(
                        onClick = {
                            scope.launch {
                                localVideoTrack?.switchCamera()
                                // Wait for the camera switch to be processed.
                                // Adjust the delay if necessary for your specific device.
                                delay(1000)

                                // Check the current position after the switch and update state
                                val isFront = localVideoTrack?.options?.position == CameraPosition.FRONT
                                isFrontCam = isFront
                            }
                        },
                        containerColor = Color(0xFF2C3137),
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.FlipCameraIos, null, tint = Color.White)
                    }


                    FloatingActionButton(
                        onClick = {
                            isCamOn = !isCamOn
                            scope.launch { room.localParticipant.setCameraEnabled(isCamOn) }
                        },
                        containerColor = if (isCamOn) Color(0xFF2C3137) else ThemeColors.Surface,
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = if (isCamOn) Icons.Default.Videocam else Icons.Default.VideocamOff,
                            contentDescription = "Toggle Camera",
                            tint = if (isCamOn) ThemeColors.Surface else Color.White
                        )
                    }

                    FloatingActionButton(
                        onClick = {
                            isSpeakerOn = !isSpeakerOn
                            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                            audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
                            @Suppress("DEPRECATION")
                            audioManager.isSpeakerphoneOn = isSpeakerOn
                        },
                        containerColor = if (isSpeakerOn) ThemeColors.Surface else Color(0xFF2C3137),
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = if (isSpeakerOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeDown,
                            contentDescription = "Toggle Speaker",
                            tint = if (isSpeakerOn) ThemeColors.TextPrimary else Color.White
                        )
                    }

                    FloatingActionButton(
                        onClick = {
                            isMicOn = !isMicOn
                            scope.launch { room.localParticipant.setMicrophoneEnabled(isMicOn) }
                        },
                        containerColor = if (isMicOn) Color(0xFF2C3137) else ThemeColors.Surface,
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = if (isMicOn) Icons.Default.Mic else Icons.Default.MicOff,
                            contentDescription = "Toggle Mic",
                            tint = if (isMicOn) ThemeColors.Surface else Color.White
                        )
                    }

                    FloatingActionButton(
                        onClick = { onEndCall() },
                        containerColor = Color(0xFFFF3B30),
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.CallEnd, null, tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveCallTimer(startTime: Long) {
    var timeInSeconds by remember { mutableLongStateOf(0L) }
    var serverOffset by remember { mutableLongStateOf(0L) }

    // 1. Automatically fetch the exact clock difference between this phone and the Firebase Server
    LaunchedEffect(Unit) {
        FirebaseDatabase.getInstance().getReference(".info/serverTimeOffset")
            .addValueEventListener(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    serverOffset = snapshot.getValue(Long::class.java) ?: 0L
                }
                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
            })
    }

    // 2. Calculate the exact synchronized time
    LaunchedEffect(startTime, serverOffset) {
        if (startTime > 0L) {
            while (true) {
                val trueCurrentTime = System.currentTimeMillis() + serverOffset
                val diff = trueCurrentTime - startTime
                timeInSeconds = if (diff > 0) diff / 1000 else 0
                delay(1000)
            }
        }
    }

    val minutes = timeInSeconds / 60
    val seconds = timeInSeconds % 60
    Text(
        text = String.format(Locale.US, "%02d:%02d", minutes, seconds),
        color = ThemeColors.Surface,
        fontSize = 16.sp,
        fontFamily = AppFont,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0D1418)
@Composable
fun BottomControlsPreview() {
    Surface(
        color = Color(0xFF1E2329).copy(alpha = 0.95f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mock Buttons for Preview
            val iconList = listOf(Icons.Default.FlipCameraIos, Icons.Default.Videocam, Icons.AutoMirrored.Filled.VolumeUp, Icons.Default.Mic)

            iconList.forEach { icon ->
                FloatingActionButton(
                    onClick = {},
                    containerColor = Color(0xFF2C3137),
                    shape = CircleShape,
                    modifier = Modifier.size(50.dp)
                ) {
                    Icon(icon, null, tint = Color.White)
                }
            }

            // End Call Button
            FloatingActionButton(
                onClick = {},
                containerColor = Color(0xFFFF3B30),
                shape = CircleShape,
                modifier = Modifier.size(50.dp)
            ) {
                Icon(Icons.Default.CallEnd, null, tint = Color.White)
            }
        }
    }
}