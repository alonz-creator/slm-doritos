package com.example.slm_doritos.main

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.slm_doritos.data.api.SupabaseApiClient
import com.example.slm_doritos.data.model.BookingModel
import com.example.slm_doritos.databinding.FragmentRiwayatBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class RiwayatFragment : Fragment() {

    private var _binding: FragmentRiwayatBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiwayatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        try {
            (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        } catch (e: Exception) {
            Log.e("RiwayatFragment", "Toolbar error: ${e.localizedMessage}")
        }

        binding.rvBookings.layoutManager = LinearLayoutManager(requireContext())

        binding.swipeRefresh.setOnRefreshListener {
            loadBookingsFromSupabase()
        }

        loadBookingsFromSupabase()
    }

    private fun loadBookingsFromSupabase() {
        if (_binding == null) return
        binding.swipeRefresh.isRefreshing = true
        lifecycleScope.launch {
            try {
                val bookings = try {
                    val result = SupabaseApiClient.apiService.getBookings()
                    if (result.isEmpty()) getFallbackBookings() else result
                } catch (e: Exception) {
                    Log.e("RiwayatFragment", "Offline fallback activated: ${e.localizedMessage}")
                    getFallbackBookings()
                }
                if (_binding != null) {
                    val adapter = BookingAdapter(
                        bookingList = bookings,
                        onEditClick = { booking ->
                            showEditStatusDialog(booking)
                        },
                        onDeleteClick = { booking ->
                            showDeleteConfirmDialog(booking)
                        }
                    )
                    binding.rvBookings.adapter = adapter
                }
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat booking: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            } finally {
                _binding?.swipeRefresh?.isRefreshing = false
            }
        }
    }

    private fun getFallbackBookings(): List<BookingModel> {
        return listOf(
            BookingModel(id = 1, user_email = "member@alonz.com", service_name = "Gentleman Haircut", notes = "Potong pendek rapi samping", status = "Done"),
            BookingModel(id = 2, user_email = "member@alonz.com", service_name = "Beard Trim & Shape", notes = "Cukur jenggot rapi", status = "To Do")
        )
    }

    private fun showEditStatusDialog(booking: BookingModel) {
        val statuses = arrayOf("To Do", "On Progress", "Done")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Update Status Booking")
            .setItems(statuses) { dialog, which ->
                val newStatus = statuses[which]
                updateBookingStatusInSupabase(booking, newStatus)
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun updateBookingStatusInSupabase(booking: BookingModel, newStatus: String) {
        if (booking.id == null) return
        lifecycleScope.launch {
            try {
                val updated = booking.copy(status = newStatus)
                SupabaseApiClient.apiService.updateBooking(idEq = "eq.${booking.id}", booking = updated)
                Toast.makeText(requireContext(), "Status booking diupdate ke $newStatus", Toast.LENGTH_SHORT).show()
                loadBookingsFromSupabase()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal update: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDeleteConfirmDialog(booking: BookingModel) {
        if (booking.id == null) return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Konfirmasi Hapus Booking")
            .setMessage("Apakah Anda yakin ingin membatalkan/menghapus booking ini dari Supabase?")
            .setPositiveButton("Hapus") { dialog, _ ->
                dialog.dismiss()
                deleteBookingFromSupabase(booking.id)
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun deleteBookingFromSupabase(bookingId: Long) {
        lifecycleScope.launch {
            try {
                SupabaseApiClient.apiService.deleteBooking(idEq = "eq.$bookingId")
                Toast.makeText(requireContext(), "Booking berhasil dihapus dari Supabase", Toast.LENGTH_SHORT).show()
                loadBookingsFromSupabase()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal hapus: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
