package com.example.test

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.test.adapters.ChatAdapter
import com.example.test.databinding.ActivityChatBinding
import com.example.test.models.ChatRoomModel
import com.example.test.models.MessageModel
import com.example.test.models.Users
import com.firebase.ui.database.FirebaseRecyclerOptions
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private var chatRoomId: String = ""
    private var user2Id: String = ""
    private var otherUserImageBase64: String = ""
    private var adapter: ChatAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val userStatusRef = FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app")
            .getReference("users/${Utils.getUserId()}")

        val connectedRef = FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app").getReference(".info/connected")

        connectedRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val connected = snapshot.getValue(Boolean::class.java) ?: false
                if (connected) {
                    userStatusRef.child("online").setValue(true)
                    userStatusRef.child("lastSeen").onDisconnect().setValue(System.currentTimeMillis())
                    userStatusRef.child("online").onDisconnect().setValue(false)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        window.statusBarColor = android.graphics.Color.WHITE
        window.decorView.systemUiVisibility =
            window.decorView.systemUiVisibility or android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        setupToolbar()
        createGetChatRoom()
        setupMessageAdapter()

        binding.sendBtn.setOnClickListener {
            val message = binding.message.text.toString().trim()
            if (message.isEmpty()) {
                binding.message.error = "Введите сообщение перед отправкой"
            } else {
                sendMessage(message)
            }
        }
    }

    private fun setupMessageAdapter() {
        val query = FirebaseDatabase.getInstance(
            "https://smiesend-default-rtdb.europe-west1.firebasedatabase.app"
        ).getReference("ChatRoom")
            .child(chatRoomId)
            .child("messages")
            .orderByChild("timeStamp") // ИСПРАВЛЕНО: убрал /seconds

        val options = FirebaseRecyclerOptions.Builder<MessageModel>()
            .setQuery(query, MessageModel::class.java)
            .setLifecycleOwner(this)
            .build()

        adapter = ChatAdapter(options)

        // Настройка RecyclerView для стабильной работы
        binding.messageList.setHasFixedSize(false)
        binding.messageList.itemAnimator = null

        binding.messageList.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        binding.messageList.adapter = adapter

        adapter?.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
            override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
                super.onItemRangeInserted(positionStart, itemCount)
                val lastPosition = adapter?.itemCount?.minus(1) ?: 0
                if (lastPosition >= 0) {
                    binding.messageList.smoothScrollToPosition(lastPosition)
                }
            }
        })
    }

    override fun onStart() {
        super.onStart()
        adapter?.startListening()
    }

    override fun onStop() {
        super.onStop()
        adapter?.stopListening()
    }

    override fun onDestroy() {
        super.onDestroy()
        adapter?.stopListening()
        binding.messageList.adapter = null
        adapter = null
    }

    private fun sendMessage(message: String) {
        val currentUserId = Utils.getUserId()
        if (user2Id.isEmpty()) {
            Log.e("ChatActivity", "user2Id is empty, cannot send message")
            return
        }

        val db = FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app")
        val chatRoomRef = db.getReference("ChatRoom").child(chatRoomId)

        // Обновляем информацию о последнем сообщении в чат-комнате
        chatRoomRef.child("lastMessageTimeStamp").setValue(System.currentTimeMillis())
        chatRoomRef.child("lastMessageSenderId").setValue(currentUserId)
        chatRoomRef.child("lastMessage").setValue(message)

        // Создаем и отправляем сообщение
        val messageModel = MessageModel(message, currentUserId, System.currentTimeMillis())
        chatRoomRef.child("messages").push().setValue(messageModel)

        binding.message.setText("")

        // Обновляем превью чатов для обоих пользователей
        updateChatPreviews(currentUserId, message)
    }

    private fun updateChatPreviews(currentUserId: String, message: String) {
        val db = FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app")

        // Для текущего пользователя
        val currentUserPreview = mapOf(
            "userId" to user2Id,
            "userName" to binding.toolbarUserName.text.toString(),
            "profileImageBase64" to otherUserImageBase64,
            "lastMessage" to message,
            "timestamp" to System.currentTimeMillis()
        )

        // Для другого пользователя - получаем данные текущего пользователя
        Utils.getUserName { currentUserName ->
            Utils.getUserProfileImage { currentUserProfileImage ->
                val otherUserPreview = mapOf(
                    "userId" to currentUserId,
                    "userName" to currentUserName,
                    "profileImageBase64" to currentUserProfileImage,
                    "lastMessage" to message,
                    "timestamp" to System.currentTimeMillis()
                )

                // Сохраняем превью для обоих пользователей
                db.getReference("lastMessages").child(currentUserId).child(user2Id).setValue(currentUserPreview)
                db.getReference("lastMessages").child(user2Id).child(currentUserId).setValue(otherUserPreview)
            }
        }
    }
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }

        user2Id = intent.getStringExtra("userId") ?: ""
        val otherUserName = intent.getStringExtra("userName") ?: "Unknown User"
        binding.toolbarUserName.text = otherUserName
        val statusTextView = binding.toolbarUserStatus
        val userRef2 = FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app")
            .getReference("users/$user2Id")

        userRef2.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user = snapshot.getValue(Users::class.java)
                if (user != null) {
                    if (user.online) {
                        statusTextView.text = "Онлайн"
                    } else {
                        val diff = System.currentTimeMillis() - user.lastSeen
                        val minutes = diff / 60000
                        val hours = diff / 3600000
                        val days = diff / 86_400_000
                        statusTextView.text = when {
                            //minutes < 1 -> "был(а) недавно"
                            minutes < 60 -> "был(а) в сети $minutes мин назад"
                            hours < 24 -> "был(а) в сети $hours ч назад"
                            days == 1L -> "был(а) в сети вчера"
                            days in 2..7 -> "был(а) в сети $days д назад"
                            else -> "был(а) давно"
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        if (user2Id.isEmpty()) {
            Log.e("ChatActivity", "user2Id is empty in setupToolbar")
            finish()
            return
        }

        val userRef = FirebaseDatabase.getInstance(
            "https://smiesend-default-rtdb.europe-west1.firebasedatabase.app"
        ).getReference("users").child(user2Id)

        userRef.get().addOnSuccessListener { snapshot ->
            val user = snapshot.getValue(Users::class.java)
            if (user != null && !user.profileImageBase64.isNullOrEmpty()) {
                otherUserImageBase64 = user.profileImageBase64
                try {
                    val bytes = Base64.decode(user.profileImageBase64, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    Glide.with(this)
                        .load(bitmap)
                        .placeholder(R.drawable.ic_profile)
                        .into(binding.toolbarUserImage)
                } catch (e: Exception) {
                    binding.toolbarUserImage.setImageResource(R.drawable.ic_person2)
                }
            } else {
                binding.toolbarUserImage.setImageResource(R.drawable.ic_person2)
            }
        }
    }

    private fun createGetChatRoom() {
        if (user2Id.isEmpty()) {
            Log.e("ChatActivity", "user2Id is empty in createGetChatRoom")
            return
        }

        chatRoomId = getChatRoomId(Utils.getUserId(), user2Id)
        val ref = FirebaseDatabase.getInstance(
            "https://smiesend-default-rtdb.europe-west1.firebasedatabase.app"
        ).getReference("ChatRoom").child(chatRoomId)

        ref.get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists()) {
                val chatRoom = ChatRoomModel(
                    chatRoomId,
                    arrayListOf(Utils.getUserId(), user2Id),
                    System.currentTimeMillis(),
                    ""
                )
                ref.setValue(chatRoom)
            }
        }
    }

    // ИСПРАВЛЕННЫЙ МЕТОД: используем лексикографическое сравнение вместо hashCode
    private fun getChatRoomId(u1: String, u2: String): String {
        return if (u1 < u2) "${u1}_${u2}" else "${u2}_${u1}"
    }
}