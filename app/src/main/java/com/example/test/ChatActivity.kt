package com.example.test

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.test.adapters.ChatAdapter
import com.example.test.adapters.SearchUserAdapter
import com.example.test.databinding.ActivityChatBinding
import com.example.test.models.ChatRoomModel
import com.example.test.models.MessageModel
import com.example.test.models.Users
import com.firebase.ui.database.FirebaseRecyclerOptions
import com.google.firebase.Timestamp
import com.google.firebase.database.FirebaseDatabase
import kotlin.String

class ChatActivity : AppCompatActivity() {
    lateinit var binding: ActivityChatBinding
    var chatRoomId : String = ""
    var user2Id : String = ""
    var adapter : ChatAdapter? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //enableEdgeToEdge()
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
        // делаем статус-бар белым
        window.statusBarColor = android.graphics.Color.WHITE
        window.decorView.systemUiVisibility =
            window.decorView.systemUiVisibility or
                    android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        setupToolbar()
        createGetChatRoom()
        setupMessageAdapter()
        binding.sendBtn.setOnClickListener {
            var message : String = binding.message.text.toString()
            if (message.isEmpty()) {
                binding.message.error = "Введите сообщение перед отправкой"
            }else {
                sendMessage(message)
            }
        }



    }

    fun setupMessageAdapter() {
        val query = FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app").getReference("ChatRoom").child(chatRoomId).child("messages")
            .orderByChild("timeStamp/seconds")

        val option = FirebaseRecyclerOptions.Builder<MessageModel>()
            .setQuery(query, MessageModel::class.java)
            .build()
        adapter = ChatAdapter(option)
        binding.messageList.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        binding.messageList.adapter = adapter
        adapter?.startListening()
        adapter?.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
            override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
                super.onItemRangeInserted(positionStart, itemCount)
                binding.messageList.smoothScrollToPosition(adapter!!.itemCount - 1)
            }
        })
    }

    fun sendMessage (message : String) {
//        val chatRoom = ChatRoomModel(lastMessageTimeStamp = Timestamp.now(), lastMessageSenderId = Utils.getUserId())
//        FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app").getReference("ChatRoom").child("$chatRoomId").setValue(chatRoom)
//        val messageModel : MessageModel = MessageModel(message, Utils.getUserId(), Timestamp.now())
//        FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app").getReference("ChatRoom").child("$chatRoomId").child("messages").push().setValue(messageModel)
//        binding.message.setText("")

        val chatRoomRef = FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app").getReference("ChatRoom").child(chatRoomId)

        chatRoomRef.child("lastMessageTimeStamp").setValue(System.currentTimeMillis())
        chatRoomRef.child("lastMessageSenderId").setValue(Utils.getUserId())

        val messageModel = MessageModel(message, Utils.getUserId(), System.currentTimeMillis())
        chatRoomRef.child("messages").push().setValue(messageModel)
        binding.message.setText("")

        binding.messageList.post {
            binding.messageList.smoothScrollToPosition(adapter!!.itemCount -1)
        }
    }

    fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        val otherUserId = intent.getStringExtra("userId") ?: return
        val otherUserName = intent.getStringExtra("userName")
        binding.toolbarUserName.text = otherUserName

        val userRef = FirebaseDatabase.getInstance(
            "https://smiesend-default-rtdb.europe-west1.firebasedatabase.app"
        ).getReference("users").child(otherUserId)

        userRef.get().addOnSuccessListener { snapshot ->
            val user = snapshot.getValue(Users::class.java)
            if (user != null && user.profileImageBase64.isNotEmpty()) {
                try {
                    val decodedBytes = Base64.decode(user.profileImageBase64, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                    Glide.with(this)
                        .load(bitmap)
                        .placeholder(R.drawable.ic_profile)
                        .into(binding.toolbarUserImage)
                } catch (e: Exception) {
                    e.printStackTrace()
                    binding.toolbarUserImage.setImageResource(R.drawable.ic_profile)
                }
            } else {
                binding.toolbarUserImage.setImageResource(R.drawable.ic_profile)
            }
        }
    }


    fun createGetChatRoom() {
        user2Id = intent.getStringExtra("userId").toString()
        chatRoomId = getChatRoomId(Utils.getUserId(), user2Id)
        FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app").getReference("ChatRoom").child(chatRoomId).get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    //чат существует
                }else {
                    //создать новый чат рум
                    val userIds = ArrayList<String>()
                    userIds.add(Utils.getUserId())
                    userIds.add(user2Id)
                    val chatRoom = ChatRoomModel(chatRoomId, userIds, System.currentTimeMillis(), "")
                    FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app").getReference("ChatRoom").child("$chatRoomId").setValue(chatRoom)
                }
            }.addOnFailureListener {

            }
    }
    private fun getChatRoomId(u1 : String, u2 : String) : String {
        return if(u1.hashCode() < u2.hashCode()) {
            u1 + "_" + u2
        }else {
            u2 + "_" + u1
        }

    }
}