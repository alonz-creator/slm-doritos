package com.example.slm_doritos.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.slm_doritos.data.model.BookingModel
import com.example.slm_doritos.databinding.ItemBookingBinding

/**
 * Pertemuan 12: Adapter RecyclerView untuk menampilkan daftar booking dari Supabase (GET, PATCH, DELETE)
 */
class BookingAdapter(
    private val bookingList: List<BookingModel>,
    private val onEditClick: (BookingModel) -> Unit,
    private val onDeleteClick: (BookingModel) -> Unit
) : RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

    inner class BookingViewHolder(val binding: ItemBookingBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val binding = ItemBookingBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return BookingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val item = bookingList[position]
        with(holder.binding) {
            tvServiceName.text = item.service_name
            tvStatus.text = item.status ?: "To Do"
            tvEmail.text = "Member: ${item.user_email}"
            tvNotes.text = if (item.notes.isNullOrEmpty()) "Tanpa catatan" else "Catatan: ${item.notes}"

            btnEditBooking.setOnClickListener {
                onEditClick(item)
            }

            btnDeleteBooking.setOnClickListener {
                onDeleteClick(item)
            }
        }
    }

    override fun getItemCount(): Int = bookingList.size
}
