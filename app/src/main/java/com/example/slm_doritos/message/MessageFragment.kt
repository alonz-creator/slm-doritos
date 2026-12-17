package com.example.slm_doritos.message

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.slm_doritos.databinding.FragmentMessageBinding
import com.google.android.material.snackbar.Snackbar

class MessageFragment : Fragment() {

    private var _binding: FragmentMessageBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMessageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val messageList = listOf(
            MessageModel("Admin Alonz", "Halo! Booking slot Gentleman Haircut Anda sudah dikonfirmasi.", "09:15 WIB", "https://picsum.photos/seed/admin1/200"),
            MessageModel("Kapster Doni", "Sudah siap untuk potong rambut hari ini mas?", "10:30 WIB", "https://picsum.photos/seed/kapster1/200"),
            MessageModel("Customer Service", "Terima kasih telah berlangganan Paket VIP Alonz Barbershop.", "Kemarin", "https://picsum.photos/seed/cs1/200")
        )

        val adapter = MessageAdapter(requireContext(), messageList)
        binding.listMessageItems.adapter = adapter

        binding.listMessageItems.setOnItemClickListener { _, _, position, _ ->
            val selectedMessage = messageList[position]
            Snackbar.make(binding.root, "Pesan dari ${selectedMessage.senderName}", Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
