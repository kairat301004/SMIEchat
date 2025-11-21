package com.example.test

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import com.bumptech.glide.Glide
import com.example.test.databinding.FragmentProfileBinding
import com.example.test.models.Users
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.io.ByteArrayOutputStream

class ProfileFragment : Fragment() {

    private lateinit var binding: FragmentProfileBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)

        loadUserData()

        // Обработчик выбора изображения
        binding.profileImageView.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.logoutBtn.setOnClickListener {
            logout()
        }

        return binding.root
    }

    // Выбор изображения
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) uploadProfileImage(uri)
    }

    // Загрузка данных пользователя
    private fun loadUserData() {
        val userId = auth.currentUser?.uid ?: return

        val userRef = FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app")
            .getReference("users")
            .child(userId)

        userRef.get().addOnSuccessListener { snapshot ->
            val user = snapshot.getValue(Users::class.java)

            if (user != null) {
                binding.usernameTv.text = user.userName

                val base64Image = snapshot.child("profileImageBase64").getValue(String::class.java)
                if (!base64Image.isNullOrEmpty()) {
                    val imageBytes = Base64.decode(base64Image, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                    binding.profileImageView.setImageBitmap(bitmap)
                } else {
                    binding.profileImageView.setImageResource(R.drawable.ic_profile)
                }
            }
        }
    }

    // Загрузка фото в Realtime Database (Base64)
    private fun uploadProfileImage(uri: Uri) {
        val userId = auth.currentUser!!.uid

        val bitmap = BitmapFactory.decodeStream(requireContext().contentResolver.openInputStream(uri))
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
        val imageBytes = baos.toByteArray()
        val base64String = Base64.encodeToString(imageBytes, Base64.DEFAULT)

        val dbRef = FirebaseDatabase.getInstance("https://smiesend-default-rtdb.europe-west1.firebasedatabase.app")
            .getReference("users")
            .child(userId)
            .child("profileImageBase64")

        dbRef.setValue(base64String).addOnSuccessListener {
            // Обновляем ImageView сразу
            binding.profileImageView.setImageBitmap(bitmap)
        }
    }

    // Выход из аккаунта
    private fun logout() {
        FirebaseAuth.getInstance().signOut()

        val prefs = requireContext().getSharedPreferences("MyAppPrefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().clear().apply()

        val intent = Intent(requireActivity(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)

        requireActivity().finish()
    }
}
