package com.example.test.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.test.R
import com.example.test.Utils
import com.example.test.models.MessageModel
import com.firebase.ui.database.FirebaseRecyclerAdapter
import com.firebase.ui.database.FirebaseRecyclerOptions

class ChatAdapter(options: FirebaseRecyclerOptions<MessageModel>) :
    FirebaseRecyclerAdapter<MessageModel, ChatAdapter.ChatViewHolder>(options) {

    inner class ChatViewHolder(itemView: View): RecyclerView.ViewHolder(itemView) {
        val leftHolder = itemView.findViewById<CardView>(R.id.leftHolder)
        val rightHolder = itemView.findViewById<CardView>(R.id.rightHolder)
        val leftMessage = itemView.findViewById<TextView>(R.id.leftChat)
        val rightMessage = itemView.findViewById<TextView>(R.id.rightChat)
        val leftTime = itemView.findViewById<TextView>(R.id.leftTime)
        val rightTime = itemView.findViewById<TextView>(R.id.rightTime)
    }

    private fun formatTime(timestamp: Long): String {
        val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }



    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ChatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.message_row, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ChatViewHolder,
        position: Int,
        model: MessageModel
    ) {
        if (model.senderId.equals(Utils.getUserId())) { //отправитель я
            holder.leftHolder.visibility = View.GONE
            holder.rightHolder.visibility = View.VISIBLE
            holder.rightMessage.text = model.message
            holder.rightTime.text = formatTime(model.timeStamp)
        }else { // отправитель 2
            holder.leftHolder.visibility = View.VISIBLE
            holder.rightHolder.visibility = View.GONE
            holder.leftMessage.text = model.message
            holder.leftTime.text = formatTime(model.timeStamp)

        }
    }
}