package com.example.test

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowInsetsController
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.test.models.Users
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    val database = FirebaseDatabase.getInstance(
        "https://smiesend-default-rtdb.europe-west1.firebasedatabase.app"
    ).reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        // Делаем статус-бар прозрачным поверх картинки
        window.statusBarColor = android.graphics.Color.TRANSPARENT

        // Управляем иконками статус-бара и навигации
        val wic = WindowInsetsControllerCompat(window, window.decorView)
        wic.isAppearanceLightStatusBars = false   // Иконки статус-бара белые
        wic.isAppearanceLightNavigationBars = false // Кнопки навигации белые

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.registerLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()

        val emailField = findViewById<EditText>(R.id.editTextTextEmailAddress)
        val usernameField = findViewById<EditText>(R.id.userName)
        val passwordField = findViewById<EditText>(R.id.passwordText)
        val registerButton = findViewById<Button>(R.id.signUp_btn2)

        registerButton.setOnClickListener {
            val email = emailField.text.toString().trim()
            val username = usernameField.text.toString().trim()
            val password = passwordField.text.toString().trim()

            if (email.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Пароль должен содержать минимум 6 символов", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Проверяем, свободен ли email
            auth.fetchSignInMethodsForEmail(email).addOnCompleteListener { checkTask ->
                if (checkTask.isSuccessful) {
                    val signInMethods = checkTask.result?.signInMethods
                    if (signInMethods.isNullOrEmpty()) {
                        // Email свободен, создаём пользователя
                        createUser(email, password, username)
                    } else {
                        Toast.makeText(this, "Email уже используется", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Ошибка проверки email", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun createUser(email: String, password: String, username: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid ?: run {
                        Toast.makeText(this, "Не удалось получить UID", Toast.LENGTH_SHORT).show()
                        return@addOnCompleteListener
                    }

                    // Создаём объект пользователя
                    val user = Users(uid = uid, email = email, userName = username)

                    // Сохраняем в Realtime Database
                    database.child("users").child(uid).setValue(user)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Регистрация успешна", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, LoginActivity::class.java))
                            finish()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Ошибка сохранения данных: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                } else {
                    Toast.makeText(this, "Ошибка регистрации: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }
}
