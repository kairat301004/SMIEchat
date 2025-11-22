package com.example.test

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.test.adapters.ChatListAdapter
import com.example.test.databinding.FragmentChatBinding
import com.example.test.models.ChatPreview
import com.firebase.ui.database.FirebaseRecyclerOptions
import com.google.firebase.database.FirebaseDatabase

class ChatFragment : Fragment() {

    private lateinit var binding: FragmentChatBinding
    private lateinit var adapter: ChatListAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecycler()
    }

    private fun setupRecycler() {
        val db = FirebaseDatabase.getInstance(
            "https://smiesend-default-rtdb.europe-west1.firebasedatabase.app"
        )

        val query = db.getReference("lastMessages")
            .child(Utils.getUserId())
            .orderByChild("timestamp")

        val options = FirebaseRecyclerOptions.Builder<ChatPreview>()
            .setQuery(query, ChatPreview::class.java)
            .setLifecycleOwner(viewLifecycleOwner)
            .build()

        adapter = ChatListAdapter(options)

        // Настройка RecyclerView для стабильной работы
        binding.chatList.setHasFixedSize(false)
        binding.chatList.itemAnimator = null // Временно отключаем анимации
        binding.chatList.layoutManager = LinearLayoutManager(requireContext())

        binding.chatList.layoutManager = LinearLayoutManager(requireContext()).apply {
            reverseLayout = true
            stackFromEnd = true
        }
        binding.chatList.adapter = adapter
    }

    override fun onStart() {
        super.onStart()
        adapter.startListening()
    }

    override fun onStop() {
        super.onStop()
        adapter.stopListening()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        adapter.stopListening()
        // Очищаем ссылки для избежания утечек памяти
        binding.chatList.adapter = null
    }
}