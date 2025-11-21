package com.example.test.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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

    inner class UserViewHolder(itemView: View): RecyclerView.ViewHolder(itemView) {
        val userName = itemView.findViewById<TextView>(R.id.user_name)
        val email = itemView.findViewById<TextView>(R.id.user_email)
    }



    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SearchUserAdapter.UserViewHolder {
       val view = LayoutInflater.from(parent.context).inflate(R.layout.search_user_row, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: SearchUserAdapter.UserViewHolder,
        position: Int,
        model: Users
    ) {

        holder.email.text = model.email
        if(model.uid.equals(Utils.getUserId())) {
            holder.userName.text = model.userName + " (Вы)"
        }else {
            holder.userName.text = model.userName
        }

        holder.itemView.setOnClickListener {

            val intent = Intent(holder.itemView.context, ChatActivity::class.java)
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.putExtra("userName", model.userName)
            intent.putExtra(("userId"), model.uid)
            holder.itemView.context.startActivity(intent)

        }
    }

}