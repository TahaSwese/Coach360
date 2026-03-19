package com.example.coach360.ui.chat

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.coach360.data.models.ChatMessage
import com.example.coach360.data.models.ChatRoom
import com.example.coach360.data.models.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ChatViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val currentUid = auth.currentUser?.uid ?: ""

    // 1. State for the Inbox (List of Chat Rooms)
    private val _inbox = MutableStateFlow<List<ChatRoom>>(emptyList())
    val inbox = _inbox.asStateFlow()

    // 2. State for the active Chat (List of Messages)
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages = _messages.asStateFlow()

    // 3. State for the Discover Directory (List of Coaches)
    private val _availableCoaches = MutableStateFlow<List<UserModel>>(emptyList())
    val availableCoaches = _availableCoaches.asStateFlow()

    private val _otherUserStatus = MutableStateFlow<Boolean>(false)
    val otherUserStatus = _otherUserStatus.asStateFlow()


    init {
        // As soon as the ViewModel starts, listen to the Inbox!
        if (currentUid.isNotEmpty()) {
            listenToInbox()
        }
    }

    // --- DIRECTORY LOGIC (FIND COACHES) ---
    fun fetchAvailableCoaches() {
        firestore.collection("Users")
            .whereEqualTo("role", "coach")
            .get()
            .addOnSuccessListener { snapshot ->
                val coaches = snapshot.documents.mapNotNull { it.toObject(UserModel::class.java) }
                _availableCoaches.value = coaches
            }
            .addOnFailureListener { Log.e("ChatVM", "Error fetching coaches", it) }
    }

    // --- INBOX LOGIC ---
    private fun listenToInbox() {
        // "Give me all ChatRooms where I am a participant, sorted by newest message"
        firestore.collection("Chats")
            .whereArrayContains("participants", currentUid)
            .orderBy("lastMessageTime", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("ChatVM", "Inbox listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val rooms = snapshot.documents.mapNotNull { it.toObject(ChatRoom::class.java) }
                    _inbox.value = rooms
                }
            }
    }

    // --- CHAT ROOM LOGIC ---

    // Generates a unique ID so User A and User B always share the exact same room
    fun generateChatId(otherUid: String): String {
        return if (currentUid < otherUid) "${currentUid}_$otherUid" else "${otherUid}_$currentUid"
    }

    fun listenToMessages(chatId: String) {
        // Listen to the "Messages" sub-collection inside this specific Chat Room
        firestore.collection("Chats").document(chatId)
            .collection("Messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("ChatVM", "Message listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val msgs = snapshot.documents.mapNotNull { it.toObject(ChatMessage::class.java) }
                    _messages.value = msgs
                }
            }
    }

    fun listenToOtherUserOnlineStatus(otherUid: String) {
        if (otherUid.isEmpty()) return
        firestore.collection("Users").document(otherUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null && snapshot.exists()) {
                    val isOnline = snapshot.getBoolean("isOnline") ?: false
                    _otherUserStatus.value = isOnline
                }
            }
    }

    fun sendMessage(chatId: String, text: String, otherUid: String, otherUserName: String, myUserName: String) {
        if (text.isBlank() || currentUid.isEmpty()) return

        val timestamp = System.currentTimeMillis()
        val messageId = firestore.collection("Chats").document(chatId).collection("Messages").document().id

        val newMessage = ChatMessage(
            messageId = messageId,
            senderId = currentUid,
            text = text,
            timestamp = timestamp
        )

        // 1. Add the message to the sub-collection
        firestore.collection("Chats").document(chatId)
            .collection("Messages").document(messageId)
            .set(newMessage)

        // 2. Update the "Inbox" document with the last message so the Inbox UI updates
        val chatRoomUpdate = hashMapOf(
            "chatId" to chatId,
            "participants" to listOf(currentUid, otherUid),
            "participantNames" to listOf(myUserName, otherUserName),
            "lastMessage" to text,
            "lastMessageTime" to timestamp
        )

        firestore.collection("Chats").document(chatId)
            .set(chatRoomUpdate, SetOptions.merge())
    }
}