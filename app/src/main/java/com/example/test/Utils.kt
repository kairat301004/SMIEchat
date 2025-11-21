package com.example.test

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth

object Utils {

    fun getUserId(): String {
        return FirebaseAuth.getInstance().currentUser!!.uid
    }
}