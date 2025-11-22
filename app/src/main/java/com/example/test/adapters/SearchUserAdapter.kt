package com.example.test.adapters

import android.content.Intent
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.test.ChatActivity
import com.example.test.R
import com.example.test.Utils
import com.example.test.models.Users
import com.firebase.ui.database.FirebaseRecyclerAdapter
import com.firebase.ui.database.FirebaseRecyclerOptions

class SearchUserAdapter(options: FirebaseRecyclerOptions<Users>) :
    FirebaseRecyclerAdapter<Users, SearchUserAdapter.UserViewHolder>(options) {

    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val userName: TextView = itemView.findViewById(R.id.user_name)
        val email: TextView = itemView.findViewById(R.id.user_email)
        val userImage: ImageView = itemView.findViewById(R.id.user_image)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.search_user_row, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int, model: Users) {
        holder.email.text = model.email
        val isCurrentUser = model.uid == Utils.getUserId()
        holder.userName.text = if (isCurrentUser) "${model.userName} (Вы)" else model.userName

        // Если есть фото профиля
        if (model.profileImageBase64.isNotEmpty()) {
            try {
                val bytes = Base64.decode(model.profileImageBase64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                holder.userImage.setImageBitmap(bitmap)
            } catch (e: Exception) {
                holder.userImage.setImageResource(R.drawable.ic_profile)
            }
        } else {
            holder.userImage.setImageResource(R.drawable.ic_profile)
        }

        // ВАЖНО: Отключаем возможность писать самому себе
        if (isCurrentUser) {
            holder.itemView.isEnabled = false
            holder.itemView.alpha = 0.5f
        } else {
            holder.itemView.isEnabled = true
            holder.itemView.alpha = 1.0f

            holder.itemView.setOnClickListener {
                val intent = Intent(holder.itemView.context, ChatActivity::class.java)
                intent.putExtra("userName", model.userName)
                intent.putExtra("userId", model.uid)
                holder.itemView.context.startActivity(intent)
            }
        }
    }
}