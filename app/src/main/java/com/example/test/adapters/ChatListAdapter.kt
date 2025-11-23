package com.example.test.adapters

import android.content.Intent
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.test.ChatActivity
import com.example.test.R
import com.example.test.Utils.formatTimestamp
import com.example.test.models.ChatPreview
import com.example.test.models.Users
import com.firebase.ui.database.FirebaseRecyclerAdapter
import com.firebase.ui.database.FirebaseRecyclerOptions
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ChatListAdapter(options: FirebaseRecyclerOptions<ChatPreview>) :
    FirebaseRecyclerAdapter<ChatPreview, ChatListAdapter.ChatViewHolder>(options) {

    // УБРАНО: setHasStableIds(true) - может вызывать проблемы с FirebaseUI

    inner class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val userName = itemView.findViewById<TextView>(R.id.user_name)
        val lastMessage = itemView.findViewById<TextView>(R.id.last_message)
        val userImage = itemView.findViewById<ImageView>(R.id.user_image)
        val messageTime = itemView.findViewById<TextView>(R.id.message_time)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.chat_row, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int, model: ChatPreview) {
        try {
            // ВАЖНО: Проверяем, что это не чат с самим собой
            if (model.userId == com.example.test.Utils.getUserId()) {
                // Это чат с самим собой - скрываем или показываем специальное сообщение
                holder.userName.text = "Нельзя писать самому себе"
                holder.lastMessage.text = ""
                holder.itemView.isEnabled = false
                holder.userImage.setImageResource(R.drawable.ic_profile)
                return
            }

            holder.userName.text = model.userName ?: "Unknown User"
            holder.lastMessage.text = model.lastMessage ?: ""
            holder.itemView.isEnabled = true
            holder.messageTime.text = formatTimestamp(model.timestamp)


            try {
                if (!model.profileImageBase64.isNullOrEmpty()) {
                    val bytes = Base64.decode(model.profileImageBase64, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    holder.userImage.setImageBitmap(bitmap)
                } else {
                    holder.userImage.setImageResource(R.drawable.ic_person)
                }
            } catch (e: Exception) {
                Log.e("ChatListAdapter", "Error loading profile image", e)
                holder.userImage.setImageResource(R.drawable.ic_person)
            }

            holder.itemView.setOnClickListener {
                val context = holder.itemView.context
                val intent = Intent(context, ChatActivity::class.java)
                intent.putExtra("userName", model.userName)
                intent.putExtra("userId", model.userId)
                context.startActivity(intent)
            }
        } catch (e: Exception) {
            Log.e("ChatListAdapter", "Error in onBindViewHolder at position $position", e)
        }
        val onlineIndicator = holder.itemView.findViewById<View>(R.id.online_indicator)

        val userRef = FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app")
            .getReference("users/${model.userId}")

        userRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user = snapshot.getValue(Users::class.java)
                if (user != null && user.online) {
                    onlineIndicator.visibility = View.VISIBLE
                } else {
                    onlineIndicator.visibility = View.GONE
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }


}