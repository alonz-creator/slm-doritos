package com.example.slm_doritos.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.slm_doritos.R
import com.example.slm_doritos.data.api.SupabaseApiClient
import com.example.slm_doritos.data.model.BookingModel
import com.example.slm_doritos.data.model.HaircutModel
import com.example.slm_doritos.databinding.FragmentLayananBinding
import com.example.slm_doritos.haircut.HaircutAdapter
import com.example.slm_doritos.message.MessageFragment
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * Pertemuan 11 & 12: Fragment pengelola Layanan & Booking dengan Katalog Model Gaya Rambut (RecyclerView Grid 2 Kolom)
 */
class LayananFragment : Fragment() {

    private var _binding: FragmentLayananBinding? = null
    private val binding get() = _binding!!

    private var selectedService = "Two Block Cut (Rp 50.000)"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLayananBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)

        // Floating Action Button Pesan (Pojok Kanan Bawah)
        binding.fabMessages.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, MessageFragment())
                .addToBackStack(null)
                .commit()
        }

        // Inisialisasi RecyclerView Katalog 10 Model Gaya Rambut (Grid 2 Kolom)
        val haircutList = getHaircutModels()
        binding.rvHaircutModels.layoutManager = GridLayoutManager(requireContext(), 2)
        val haircutAdapter = HaircutAdapter(haircutList) { selectedModel ->
            selectedService = "${selectedModel.name} (${selectedModel.price})"
            Toast.makeText(requireContext(), "Memilih Model: ${selectedModel.name}", Toast.LENGTH_SHORT).show()
        }
        binding.rvHaircutModels.adapter = haircutAdapter

        // Chip Filter Listener
        binding.chipGroupFilter.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedChipId = checkedIds.firstOrNull()
            if (selectedChipId != null) {
                val chip = group.findViewById<Chip>(selectedChipId)
                Toast.makeText(requireContext(), "Filter: ${chip.text}", Toast.LENGTH_SHORT).show()
            }
        }

        // Tombol Simpan Booking Paling Bawah
        binding.btnSimpanBooking.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (email.isEmpty()) {
                binding.textInputLayout.error = "Email member tidak boleh kosong"
            } else {
                binding.textInputLayout.error = null
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Konfirmasi Simpan Booking")
                    .setMessage("Simpan booking slot $selectedService untuk $email?")
                    .setPositiveButton("Ya, Simpan") { dialog, _ ->
                        dialog.dismiss()
                        val customNotes = binding.etCustomDrawable.text.toString().trim()

                        // Pertemuan 12: Simpan booking ke tabel bookings Supabase (POST)
                        lifecycleScope.launch {
                            try {
                                val newBooking = BookingModel(
                                    user_email = email,
                                    service_name = selectedService,
                                    notes = customNotes,
                                    status = "To Do"
                                )
                                SupabaseApiClient.apiService.createBooking(booking = newBooking)
                                Toast.makeText(requireContext(), "Booking $selectedService Berhasil Disimpan ke Supabase!", Toast.LENGTH_LONG).show()
                            } catch (e: Exception) {
                                Toast.makeText(requireContext(), "Gagal simpan Supabase: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    .setNegativeButton("Batal") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }
        }
    }

    private fun getHaircutModels(): List<HaircutModel> {
        return listOf(
            HaircutModel(1, "Two Block Cut", "Rp 50.000", R.drawable.img_haircut_two_block),
            HaircutModel(2, "Comma Hair", "Rp 50.000", R.drawable.img_haircut_comma_hair),
            HaircutModel(3, "Modern Quiff", "Rp 50.000", R.drawable.img_haircut_modern_quiff),
            HaircutModel(4, "Texture Crop", "Rp 50.000", R.drawable.img_haircut_texture_crop),
            HaircutModel(5, "Crew Cut Fade", "Rp 45.000", R.drawable.img_haircut_crew_cut),
            HaircutModel(6, "Modern Mullet", "Rp 50.000", R.drawable.img_haircut_modern_mullet),
            HaircutModel(7, "Low Taper Fade", "Rp 50.000", R.drawable.img_haircut_low_taper),
            HaircutModel(8, "Buzz Cut Skin Fade", "Rp 40.000", R.drawable.img_haircut_buzz_cut),
            HaircutModel(9, "Slick Back Undercut", "Rp 50.000", R.drawable.img_haircut_slick_back),
            HaircutModel(10, "Classic Pompadour", "Rp 50.000", R.drawable.img_haircut_pompadour)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
