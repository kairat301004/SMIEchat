package com.example.test.models

data class Users(
    val uid: String = "",
    val email: String = "",
    val userName: String = "",
    val profileImageBase64: String = "",
    val online: Boolean = false,
    val lastSeen: Long = System.currentTimeMillis()
)


