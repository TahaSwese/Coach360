package com.example.coach360.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coach360.data.models.ChatMessage
import com.example.coach360.data.models.ChatRoom
import com.example.coach360.data.models.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.*



class ChatViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val currentUid = auth.currentUser?.uid ?: ""

    private val _inbox = MutableStateFlow<List<ChatRoom>>(emptyList())
    val inbox = _inbox.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _availableCoaches = MutableStateFlow<List<UserModel>>(emptyList())
    val availableCoaches = _availableCoaches.asStateFlow()

    private val _availableUsers = MutableStateFlow<List<UserModel>>(emptyList())
    val availableUsers = _availableUsers.asStateFlow()

    private val _otherUserStatus = MutableStateFlow<Boolean>(false)
    val otherUserStatus = _otherUserStatus.asStateFlow()

    private var messagesListener: ListenerRegistration? = null
    private var statusListener: ListenerRegistration? = null
    private var offlineCheckJob: kotlinx.coroutines.Job? = null
    private var lastObservedActiveTime: Long = 0L
    private var isObservedUserOnlineFlag = false


    init {
        if (currentUid.isNotEmpty()) {
            listenToInbox()
        }
    }

    fun fetchAvailableCoaches() {
        firestore.collection("Users").whereEqualTo("role", "coach")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val coaches = snapshot.documents.mapNotNull { it.toObject(UserModel::class.java) }
                    _availableCoaches.value = coaches
                }
            }
    }

    fun fetchAvailableUsers() {
        firestore.collection("Users").whereEqualTo("role", "user")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val users = snapshot.documents.mapNotNull { it.toObject(UserModel::class.java) }
                    // Filter myself out of the list
                    _availableUsers.value = users.filter { it.uid != currentUid }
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

                    // FIX (Issue 2): Fix the double black tick crash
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

    fun sendMessage(chatId: String, text: String, otherUid: String, otherUserName: String, myUserName: String) {
        if (text.isBlank() || currentUid.isEmpty()) return

        val timestamp = System.currentTimeMillis()
        val messageId = firestore.collection("Chats").document(chatId).collection("Messages").document().id
        val isTargetOnline = _otherUserStatus.value
        val status = if (isTargetOnline) 1 else 0

        val newMessage = hashMapOf(
            "messageId" to messageId,
            "senderId" to currentUid,
            "text" to text,
            "timestamp" to timestamp,
            "createdAt" to FieldValue.serverTimestamp(),
            "status" to status
        )

        firestore.collection("Chats").document(chatId).collection("Messages").document(messageId).set(newMessage)

        val chatRoomUpdate = hashMapOf<String, Any>(
            "chatId" to chatId,
            "participants" to listOf(currentUid, otherUid),
            "participantNames" to listOf(myUserName, otherUserName),
            "lastMessage" to text,
            "lastMessageTime" to timestamp,
            "lastMessageSenderId" to currentUid
        )

        firestore.collection("Chats").document(chatId).set(chatRoomUpdate, SetOptions.merge())
            .addOnSuccessListener {
                firestore.collection("Chats").document(chatId)
                    .update("unreadCounts.$otherUid", FieldValue.increment(1))
            }
    }

    fun markMessagesAsRead(chatId: String, otherUid: String) {
        if (currentUid.isEmpty() || otherUid.isEmpty()) return

        try {
            firestore.collection("Chats").document(chatId).update("unreadCounts.$currentUid", 0)
        } catch (_: Exception) {}

        val unreadMsgs = _messages.value.filter { it.senderId == otherUid && it.status < 2 }
        if (unreadMsgs.isNotEmpty()) {
            val batch = firestore.batch()
            unreadMsgs.forEach { msg ->
                val ref = firestore.collection("Chats").document(chatId).collection("Messages").document(msg.messageId)
                batch.update(ref, "status", 2)
            }
            batch.commit()
        }
    }

    fun generateChatId(otherUid: String): String {
        return if (currentUid < otherUid) "${currentUid}_$otherUid" else "${otherUid}_$currentUid"
    }

    fun listenToMessages(chatId: String) {
        messagesListener?.remove()
        _messages.value = emptyList()

        messagesListener = firestore.collection("Chats").document(chatId)
            .collection("Messages")
            // NO orderBy in query to prevent index crashes. We sort safely below.
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val msgs = snapshot.documents.mapNotNull { it.toObject(ChatMessage::class.java) }
                        // Sort by True Server Time. If it's still sending (null), fallback to local.
                        .sortedBy { it.createdAt?.time ?: it.timestamp }
                    _messages.value = msgs
                }
            }
    }

    fun listenToOtherUserOnlineStatus(otherUid: String) {
        statusListener?.remove()
        offlineCheckJob?.cancel()

        if (otherUid.isEmpty()) return

        // 1. Listen to the database for their heartbeat
        statusListener = firestore.collection("Users").document(otherUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null && snapshot.exists()) {
                    isObservedUserOnlineFlag = snapshot.getBoolean("isOnline") ?: false
                    lastObservedActiveTime = snapshot.getLong("lastActive") ?: 0L

                    evaluateOnlineStatus()
                }
            }
        // 2. SMART LOCAL LOOP: Check every 2 seconds if their heartbeat has expired!
        offlineCheckJob = viewModelScope.launch(Dispatchers.Default) {
            while (isActive) {
                evaluateOnlineStatus()
                delay(2000) // Check locally every 2 seconds
            }
        }
    }

    private fun evaluateOnlineStatus() {
        val now = System.currentTimeMillis()

        // If they sent a heartbeat within the last 18 seconds, they are considered active.
        // If 18 seconds pass, their app must have crashed or lost internet!
        val hasRecentHeartbeat = (now - lastObservedActiveTime) < 18000

        val isActuallyOnline = isObservedUserOnlineFlag && hasRecentHeartbeat

        // Only update the UI if the state changed (saves performance)
        if (_otherUserStatus.value != isActuallyOnline) {
            _otherUserStatus.value = isActuallyOnline
        }
    }

    fun closeChat() {
        messagesListener?.remove()
        statusListener?.remove()
        offlineCheckJob?.cancel()
        _messages.value = emptyList()
    }
}