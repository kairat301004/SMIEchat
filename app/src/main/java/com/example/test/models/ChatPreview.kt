package com.example.test.models

data class ChatPreview(
    var userId: String = "",
    var userName: String = "",
    val profileImageBase64: String = "",
    var lastMessage: String = "",
    val timestamp: Long = 0
)

