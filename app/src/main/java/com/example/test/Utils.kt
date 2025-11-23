package com.example.test

import android.icu.util.Calendar
import com.example.test.models.Users
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import java.util.Date


object Utils {

    fun getUserId(): String {
        return FirebaseAuth.getInstance().currentUser?.uid ?: ""
    }

    // Асинхронный метод для получения имени пользователя
    fun getUserName(callback: (String) -> Unit) {
        val userId = getUserId()
        if (userId.isEmpty()) {
            callback("Unknown User")
            return
        }

        val db = FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app")
        val userRef = db.getReference("users").child(userId)

        userRef.child("userName").get().addOnSuccessListener { snapshot ->
            val userName = snapshot.getValue(String::class.java) ?: "Unknown User"
            callback(userName)
        }.addOnFailureListener {
            callback("Unknown User")
        }
    }

    // Асинхронный метод для получения фото профиля
    fun getUserProfileImage(callback: (String) -> Unit) {
        val userId = getUserId()
        if (userId.isEmpty()) {
            callback("")
            return
        }

        val db = FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app")
        val userRef = db.getReference("users").child(userId)

        userRef.child("profileImageBase64").get().addOnSuccessListener { snapshot ->
            val profileImage = snapshot.getValue(String::class.java) ?: ""
            callback(profileImage)
        }.addOnFailureListener {
            callback("")
        }
    }

    // Синхронные методы с кешированием (опционально)
    private var cachedUserName: String? = null
    private var cachedProfileImage: String? = null

    fun getCachedUserName(): String {
        return cachedUserName ?: "Unknown User"
    }

    fun getCachedProfileImage(): String {
        return cachedProfileImage ?: ""
    }

    // Метод для предзагрузки данных пользователя
    fun preloadUserData() {
        val userId = getUserId()
        if (userId.isEmpty()) return

        val db = FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app")
        val userRef = db.getReference("users").child(userId)

        userRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user = snapshot.getValue(Users::class.java)
                if (user != null) {
                    cachedUserName = user.userName
                    cachedProfileImage = user.profileImageBase64
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Обработка ошибки
            }
        })
    }
    fun formatTimestamp(timestamp: Long): String {
        if (timestamp == 0L) return ""

        val date = Date(timestamp)
        val now = Calendar.getInstance()
        val cal = Calendar.getInstance().apply { time = date }

        return android.text.format.DateFormat.format("HH:mm", date).toString()
    }

}