package com.example.test

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.test.adapters.SearchUserAdapter
import com.example.test.databinding.ActivitySearchUserBinding
import com.example.test.models.Users
import com.firebase.ui.database.FirebaseRecyclerOptions
import com.google.firebase.database.FirebaseDatabase

class SearchUserActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchUserBinding
    private lateinit var adapter: SearchUserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySearchUserBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        binding.searchBtn.setOnClickListener {
            var searchText = binding.etSearch.text.toString()

            if (searchText.isEmpty()) {
                binding.etSearch.error = "Пожалуйста введите имя"

            }else {
                setupSearchRecyclerView(searchText)
            }
        }

    }

    private fun SearchUserActivity.setupSearchRecyclerView(searchText: String) {
        val db = FirebaseDatabase.getInstance(
            "https://smiesend-default-rtdb.europe-west1.firebasedatabase.app"
        )

        val query = db.getReference("users")
            .orderByChild("userName")
            .startAt(searchText)
            .endAt(searchText + "\uf8ff")

        val option = FirebaseRecyclerOptions.Builder<Users>()
            .setQuery(query, Users::class.java)
            .build()
        adapter = SearchUserAdapter(option)
        binding.userList.layoutManager = LinearLayoutManager(this)
        binding.userList.adapter = adapter
        adapter.startListening()
    }

    override fun onStart() {
        super.onStart()
        if (::adapter.isInitialized) {
            adapter.startListening()
        }
    }

    override fun onStop() {
        super.onStop()
        if (::adapter.isInitialized) {
            adapter.stopListening()
        }
    }
}


