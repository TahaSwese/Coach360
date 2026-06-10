package com.example.coach360.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coach360.data.models.ChatMessage
import com.example.coach360.data.models.ChatRoom
import com.example.coach360.data.models.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.core.graphics.scale
import com.example.coach360.data.models.UploadingMessage
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import java.io.File

class ChatViewModel : ViewModel() {
    private var rtdbStatusListener: com.google.firebase.database.ValueEventListener? = null
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val currentUid: String
        get() = auth.currentUser?.uid ?: ""
    private val _inbox = MutableStateFlow<List<ChatRoom>>(emptyList())
    val inbox = _inbox.asStateFlow()
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages = _messages.asStateFlow()
    private val _uploadingMessages = MutableStateFlow<List<UploadingMessage>>(emptyList())
    val uploadingMessages = _uploadingMessages.asStateFlow()
    private val _availableCoaches = MutableStateFlow<List<UserModel>>(emptyList())
    val availableCoaches = _availableCoaches.asStateFlow()
    private val _availableUsers = MutableStateFlow<List<UserModel>>(emptyList())
    val availableUsers = _availableUsers.asStateFlow()
    private val _otherUserStatus = MutableStateFlow(false)
    val otherUserStatus = _otherUserStatus.asStateFlow()
    private var messagesListener: ListenerRegistration? = null
    private var statusListener: ListenerRegistration? = null
    private var offlineCheckJob: kotlinx.coroutines.Job? = null
    private val _isOtherUserTyping = MutableStateFlow(false)
    val isOtherUserTyping = _isOtherUserTyping.asStateFlow()
    private var typingListener: com.google.firebase.database.ValueEventListener? = null
    private var typingResetJob: kotlinx.coroutines.Job? = null
    private val _currentMessageLimit = MutableStateFlow(50L)
    val currentMessageLimit = _currentMessageLimit.asStateFlow()

    private var currentChatId = ""
    init {
        val uid = auth.currentUser?.uid ?: ""
        if (uid.isNotEmpty()) {
            listenToInbox()
        }
    }

    fun fetchAvailableCoaches() {
        firestore.collection("Users")
            .whereEqualTo("role", "coach")
            .limit(50) // Safely limits reads WITHOUT requiring a custom Firebase Index!
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val coaches = snapshot.documents.mapNotNull { it.toObject(UserModel::class.java) }

                    // ALWAYS fetch the UID live here to guarantee it is not empty/stale
                    val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

                    // Filter out my own account
                    _availableCoaches.value = coaches.filter { it.uid != myUid }
                }
            }
    }

    fun fetchAvailableUsers() {
        firestore.collection("Users")
            .whereEqualTo("role", "user")
            .limit(50) // Safely limits reads WITHOUT requiring a custom Firebase Index!
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val users = snapshot.documents.mapNotNull { it.toObject(UserModel::class.java) }

                    // ALWAYS fetch the UID live here to guarantee it is not empty/stale
                    val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

                    // Filter out my own account
                    _availableUsers.value = users.filter { it.uid != myUid }
                }
            }
    }

    private fun listenToInbox() {
        firestore.collection("Chats")
            .whereArrayContains("participants", currentUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val rooms = snapshot.documents.mapNotNull { it.toObject(ChatRoom::class.java) }
                        .sortedByDescending { it.lastMessageTime }
                    _inbox.value = rooms

                    // Fix the double black tick crash
                    rooms.forEach { room ->
                        val myUnread = room.unreadCounts[currentUid] ?: 0
                        if (myUnread > 0) {
                            val otherUid = room.participants.firstOrNull { it != currentUid } ?: return@forEach

                            // Removed .whereEqualTo("senderId") to bypass Firestore Index crash
                            firestore.collection("Chats").document(room.chatId).collection("Messages")
                                .whereEqualTo("status", 0)
                                .get()
                                .addOnSuccessListener { msgSnapshot ->
                                    if (msgSnapshot.documents.isNotEmpty()) {
                                        val batch = firestore.batch()
                                        msgSnapshot.documents.forEach { doc ->
                                            // Filter locally instead of in the query!
                                            if (doc.getString("senderId") == otherUid) {
                                                batch.update(doc.reference, "status", 1) // Delivered
                                            }
                                        }
                                        batch.commit()
                                    }
                                }
                        }
                    }
                }
            }
    }

    private suspend fun uploadFileToCloudinaryAsync(filePath: String, mediaType: String, chatId: String, onProgress: (Long) -> Unit): String? =
        kotlinx.coroutines.suspendCancellableCoroutine { cont ->
            com.cloudinary.android.MediaManager.get().upload(filePath)
                .unsigned("coach360")
                .option("folder", "ChatMedia/$chatId")
                .option("resource_type", if (mediaType == "video") "video" else "image")
                .callback(object : com.cloudinary.android.callback.UploadCallback {
                    override fun onStart(requestId: String?) {}
                    override fun onReschedule(requestId: String?, error: com.cloudinary.android.callback.ErrorInfo?) {}

                    // Fires multiple times a second with live byte data!
                    override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
                        onProgress(bytes)
                    }

                    override fun onError(requestId: String?, error: com.cloudinary.android.callback.ErrorInfo?) {
                        cont.resumeWith(Result.success(null))
                    }
                    override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                        val url = resultData?.get("secure_url")?.toString()
                        cont.resumeWith(Result.success(url))
                    }
                }).dispatch()
        }

    fun sendMessage(chatId: String, text: String, otherUid: String, otherUserName: String, myUserName: String, myUserImage: String) {
        if (text.isBlank() || currentUid.isEmpty()) return
        // Send a standard text message (no media)
        saveMessageToFirestore(
            chatId = chatId,
            text = text,
            mediaUrls = emptyList(), // Pass an empty list for text messages
            mediaTypes = emptyList(), // Pass an empty list for text messages
            otherUid = otherUid,
            otherUserName = otherUserName,
            myUserName = myUserName,
            myUserImage = myUserImage
        )
    }

    fun sendMediaMessages(
        chatId: String,
        filePaths: List<String>,
        mediaType: String,
        otherUid: String,
        otherUserName: String,
        myUserName: String,
        myUserImage: String
    ) {
        // 1. Validation
        if (currentUid.isEmpty() || filePaths.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            val uploadId = java.util.UUID.randomUUID().toString()
            // Calculate total size for meaningful progress tracking
            val totalBytes = filePaths.sumOf { File(it).length() }
            // 2. Add the placeholder message to the UI immediately
            val uploadMsg = UploadingMessage(
                id = uploadId,
                filePaths = filePaths,
                mediaType = mediaType,
                progress = 0f,
                transferredBytes = 0L,
                totalBytes = totalBytes
            )
            _uploadingMessages.value += uploadMsg
            // Thread-safe map to track bytes sent per individual file
            val progressMap = java.util.concurrent.ConcurrentHashMap<String, Long>()
            // 3. Start the concurrent upload process
            val uploadedUrls = coroutineScope {
                filePaths.map { path ->
                    async {
                        val file = File(path)
                        if (!file.exists()) return@async null
                        // Step A: Compress images locally to save user data and speed up upload
                        val finalPath = if (mediaType == "image") {
                            compressImageLocally(file)
                        } else {
                            file.absolutePath
                        }
                        // Step B: Upload to Cloudinary with real-time progress callback
                        val url = uploadFileToCloudinaryAsync(finalPath, mediaType, chatId) { bytes ->
                            // Update progress map for this specific file
                            progressMap[path] = bytes
                            // Sum up all currently uploading files in this batch
                            val currentTotal = progressMap.values.sum()
                            val calculatedProgress = currentTotal.toFloat() / totalBytes.toFloat()
                            // Update the UI state flow
                            _uploadingMessages.value = _uploadingMessages.value.map {
                                if (it.id == uploadId) it.copy(
                                    progress = calculatedProgress.coerceIn(0f, 0.99f), // Keep at 99% until Firestore saves
                                    transferredBytes = currentTotal
                                ) else it
                            }
                        }
                        // Step C: Cleanup temp compressed file
                        if (finalPath != file.absolutePath) {
                            try { File(finalPath).delete() } catch (_: Exception) {}
                        }
                        url // This returns the String URL to the 'async' block
                    }
                }.awaitAll().filterNotNull() // Wait for EVERY file to finish or fail
            }
            // 4. All uploads finished - Save to Firestore
            if (uploadedUrls.isNotEmpty()) {
                saveMessageToFirestore(
                    chatId = chatId,
                    text = "", // Media messages don't need text
                    mediaUrls = uploadedUrls,
                    mediaTypes = List(uploadedUrls.size) { mediaType },
                    otherUid = otherUid,
                    otherUserName = otherUserName,
                    myUserName = myUserName,
                    myUserImage = myUserImage
                )
            }

            // 5. Finally, remove the loading spinner from the UI
            _uploadingMessages.value = _uploadingMessages.value.filter { it.id != uploadId }
        }
    }

    fun markMessagesAsRead(chatId: String, otherUid: String) {
        if (currentUid.isEmpty() || otherUid.isEmpty()) return
        // 1. Reset the unread counter on the Chat Room document
        try {
            firestore.collection("Chats").document(chatId).update("unreadCounts.$currentUid", 0)
        } catch (_: Exception) {}
        // 2. Find any messages sent by the OTHER person that I haven't read yet (status < 2)
        val unreadMsgs = _messages.value.filter { it.senderId == otherUid && it.status < 2 }
        // 3. Mark them all as Read (status = 2) in a batch
        if (unreadMsgs.isNotEmpty()) {
            val batch = firestore.batch()
            unreadMsgs.forEach { msg ->
                val ref = firestore.collection("Chats").document(chatId).collection("Messages").document(msg.messageId)
                batch.update(ref, "status", 2)
            }
            batch.commit()
        }
    }

    private fun compressImageLocally(originalFile: File): String {
        try {
            val bitmap = android.graphics.BitmapFactory.decodeFile(originalFile.absolutePath) ?: return originalFile.absolutePath
            val ratio = (1080f / bitmap.width).coerceAtMost(1080f / bitmap.height).coerceAtMost(1f)
            val scaled =
                bitmap.scale((bitmap.width * ratio).toInt(), (bitmap.height * ratio).toInt())
            val tempFile = File.createTempFile("chat_img_", ".jpg")
            val os = java.io.FileOutputStream(tempFile)
            scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, os)
            os.close()
            return tempFile.absolutePath
        } catch (_: Exception) { return originalFile.absolutePath }
    }

    fun saveMessageToFirestore(
        chatId: String,
        text: String,
        mediaUrls: List<String>,
        mediaTypes: List<String>,
        otherUid: String,
        otherUserName: String,
        myUserName: String,
        myUserImage: String
    ) {
        if (text.isBlank() && mediaUrls.isEmpty()) return

        val timestamp = System.currentTimeMillis()
        val messageId = firestore.collection("Chats").document(chatId).collection("Messages").document().id
        val status = if (_otherUserStatus.value) 1 else 0

        val newMessage = hashMapOf(
            "messageId" to messageId,
            "senderId" to currentUid,
            "text" to text.trim(),
            "mediaUrls" to mediaUrls,
            "mediaTypes" to mediaTypes,
            "timestamp" to timestamp,
            "createdAt" to FieldValue.serverTimestamp(),
            "status" to status,
            "isEdited" to false,

            // Default fields for regular text/media messages
            "type" to "text",
            "callDuration" to 0,
            "isVideoCall" to false,
            "callStatus" to ""
        )

        val lastMsgText = when {
            mediaUrls.isNotEmpty() && mediaTypes.first() == "video" -> "🎥 Video"
            mediaUrls.isNotEmpty() && mediaTypes.first() == "image" -> if (mediaUrls.size > 1) "📷 ${mediaUrls.size} Photos" else "📷 Photo"
            else -> text.trim()
        }

        val chatRoomUpdate = hashMapOf(
            "chatId" to chatId,
            "participants" to listOf(currentUid, otherUid),
            "participantNames" to listOf(myUserName, otherUserName),
            "lastMessage" to lastMsgText,
            "lastMessageTime" to timestamp,
            "lastMessageSenderId" to currentUid
        )

        val batch = firestore.batch()
        val roomRef = firestore.collection("Chats").document(chatId)
        val msgRef = roomRef.collection("Messages").document(messageId)

        batch.set(roomRef, chatRoomUpdate, com.google.firebase.firestore.SetOptions.merge())
        batch.set(msgRef, newMessage)

        batch.commit().addOnSuccessListener {
            roomRef.update("unreadCounts.$otherUid", FieldValue.increment(1))
            if (chatId == currentChatId && messagesListener == null) {
                startMessagesListener(chatId)
            }
            sendChatMessageNotification(
                targetUid = otherUid,
                senderName = myUserName,
                senderImage = myUserImage,
                chatId = chatId,
                messageText = lastMsgText
            )
        }
    }

    private fun sendChatMessageNotification(
        targetUid: String,
        senderName: String,
        senderImage: String,
        chatId: String,
        messageText: String
    ) {
        val rtdb = com.google.firebase.database.FirebaseDatabase.getInstance()
        rtdb.getReference("users/$targetUid/fcmToken").get().addOnSuccessListener { snapshot ->
            val token = snapshot.getValue(String::class.java)
            if (!token.isNullOrEmpty()) {
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        val url = java.net.URL("https://coach360-livekit-api.vercel.app/api/notify")
                        val connection = url.openConnection() as java.net.HttpURLConnection
                        connection.requestMethod = "POST"
                        connection.setRequestProperty("Content-Type", "application/json")
                        connection.doOutput = true
                        
                        val json = org.json.JSONObject().apply {
                            put("fcmToken", token)
                            put("type", "chat_message")
                            put("callerName", senderName)
                            put("callerImage", senderImage)
                            put("roomName", chatId)
                            put("callerId", currentUid)
                            put("messageText", messageText)
                        }
                        
                        connection.outputStream.write(json.toString().toByteArray())
                        connection.responseCode
                    } catch (e: Exception) {
                        android.util.Log.e("ChatDebug", "Failed to send FCM message notification", e)
                    }
                }
            }
        }
    }

    fun generateChatId(otherUid: String): String {
        return if (currentUid < otherUid) "${currentUid}_$otherUid" else "${otherUid}_$currentUid"
    }

    fun loadMoreMessages() {
        // Increase the limit by 50 and re-trigger the listener
        _currentMessageLimit.value += 50L
        listenToMessages(currentChatId)
    }

    fun startMessagesListener(chatId: String) {
        messagesListener?.remove()
        messagesListener = firestore.collection("Chats").document(chatId)
            .collection("Messages")
            // Get the NEWEST messages first to apply the limit
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(_currentMessageLimit.value)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val msgs = snapshot.documents.mapNotNull { it.toObject(ChatMessage::class.java) }
                        // Re-sort them chronologically so the UI displays them correctly
                        .sortedBy { it.createdAt?.time ?: it.timestamp }

                    _messages.value = msgs

                        //Mark as read automatically when new messages arrive while chat is OPEN
                    val otherUid = currentChatId.replace(currentUid, "").replace("_", "")
                    if (otherUid.isNotEmpty()) {
                        markMessagesAsRead(chatId, otherUid)
                    }
                }
            }
    }

    fun listenToMessages(chatId: String) {
        // If we opened a new chat, reset the limit back to 50
        if (chatId != currentChatId) {
            _currentMessageLimit.value = 50L
            currentChatId = chatId
        }

        messagesListener?.remove()
        messagesListener = null

        firestore.collection("Chats").document(chatId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    startMessagesListener(chatId)
                } else {
                    _messages.value = emptyList()
                }
            }
            .addOnFailureListener {
                _messages.value = emptyList()
            }
    }

    fun listenToOtherUserOnlineStatus(otherUid: String) {
        statusListener?.remove()
        offlineCheckJob?.cancel()

        val database = com.google.firebase.database.FirebaseDatabase.getInstance()
        rtdbStatusListener?.let { database.getReference("status/$otherUid").removeEventListener(it) }

        if (otherUid.isEmpty()) return

        val userStatusRef = database.getReference("status/$otherUid")
        rtdbStatusListener = object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val isOnline = snapshot.getValue(Boolean::class.java) ?: false
                _otherUserStatus.value = isOnline
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        }

        userStatusRef.addValueEventListener(rtdbStatusListener!!)
    }

    fun userIsTyping(chatId: String) {
        if (currentUid.isEmpty() || chatId.isEmpty()) return

        val rtdb = com.google.firebase.database.FirebaseDatabase.getInstance()
        val typingRef = rtdb.getReference("typing/$chatId/$currentUid")

        // 1. Tell the cloud we are typing
        typingRef.setValue(true)
        // 2. Safety net: If the app crashes while typing, set to false
        typingRef.onDisconnect().setValue(false)
        // 3. Start the 1-second countdown to turn it off
        typingResetJob?.cancel() // Cancel the old timer if they typed another letter
        typingResetJob = viewModelScope.launch {
            delay(1000) // Wait 1 second
            typingRef.setValue(false) // Stop typing
            typingRef.onDisconnect().cancel()
        }
    }

    fun listenToTypingStatus(chatId: String, otherUid: String) {
        val rtdb = com.google.firebase.database.FirebaseDatabase.getInstance()

        // Remove old listener if switching chats
        typingListener?.let { rtdb.getReference("typing/$chatId/$otherUid").removeEventListener(it) }

        val typingRef = rtdb.getReference("typing/$chatId/$otherUid")
        typingListener = object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                _isOtherUserTyping.value = snapshot.getValue(Boolean::class.java) ?: false
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        }
        typingRef.addValueEventListener(typingListener!!)
    }

    fun deleteMessagesForEveryone(chatId: String, messageIds: List<String>) {
        if (chatId.isEmpty() || messageIds.isEmpty()) return

        val batch = firestore.batch()
        val roomRef = firestore.collection("Chats").document(chatId)

        // Safety check: Only delete if I am the sender
        val messagesToDelete = _messages.value.filter { it.messageId in messageIds && it.senderId == currentUid }
        if (messagesToDelete.isEmpty()) return

        // FIX: Calculate how many of the deleted messages were completely UNREAD by the receiver
        val unreadCountToSubtract = messagesToDelete.count { it.status < 2 }

        messagesToDelete.forEach { msg ->
            val msgRef = roomRef.collection("Messages").document(msg.messageId)
            batch.delete(msgRef)
        }

        batch.commit().addOnSuccessListener {
            roomRef.update("lastMessage", "Message was deleted")

            // FIX: If we deleted unread messages, instantly subtract them from the receiver's badge!
            if (unreadCountToSubtract > 0) {
                val otherUid = chatId.replace(currentUid, "").replace("_", "")
                if (otherUid.isNotEmpty()) {
                    roomRef.update("unreadCounts.$otherUid", FieldValue.increment(-unreadCountToSubtract.toLong()))
                }
            }
        }
    }

    fun deleteChatCompletely(chatId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val db = FirebaseFirestore.getInstance()
                val chatRef = db.collection("Chats").document(chatId)

                // 1. Fetch all messages in the chat
                val messagesSnapshot = chatRef.collection("Messages").get().await()

                // 2. Safe chunked deletion for large chats (Firestore limit is 500 per batch)
                messagesSnapshot.documents.chunked(400).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }

                // 3. Delete the parent chat room itself
                chatRef.delete().await()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun clearChat(chatId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val db = FirebaseFirestore.getInstance()
                val chatRef = db.collection("Chats").document(chatId)

                // 1. Fetch all messages in the chat
                val messagesSnapshot = chatRef.collection("Messages").get().await()

                // 2. Safe chunked deletion for large chats (Firestore limit is 500 per batch)
                messagesSnapshot.documents.chunked(400).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }

                // 3. Reset the parent chat room's lastMessage fields
                chatRef.update(mapOf(
                    "lastMessage" to "",
                    "lastMessageTime" to System.currentTimeMillis(),
                    "unreadCounts" to emptyMap<String, Int>()
                )).await()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun editMessage(chatId: String, messageId: String, newText: String) {
        if (newText.isBlank()) return

        val firestore = FirebaseFirestore.getInstance()
        val batch = firestore.batch()

        val msgRef = firestore.collection("Chats").document(chatId)
            .collection("Messages").document(messageId)
        batch.update(msgRef, mapOf("text" to newText.trim(), "isEdited" to true))

        val roomRef = firestore.collection("Chats").document(chatId)
        batch.update(roomRef, "lastMessage", newText.trim())

        batch.commit()
    }

    fun closeChat() {
        messagesListener?.remove()
        statusListener?.remove()
        offlineCheckJob?.cancel()
        typingResetJob?.cancel()
        rtdbStatusListener?.let {
        }
        _messages.value = emptyList()
        _isOtherUserTyping.value = false
    }
}