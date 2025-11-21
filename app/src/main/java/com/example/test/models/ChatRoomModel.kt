package com.example.test.models

data class ChatRoomModel(
    val chatRoomId : String = "",
    val userIds : ArrayList<String> = ArrayList(),
    val lastMessageTimeStamp : Long = System.currentTimeMillis(),
    val lastMessageSenderId : String = ""
)
