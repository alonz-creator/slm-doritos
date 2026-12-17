package com.example.slm_doritos.product

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

/**
 * Pertemuan 11: FragmentStateAdapter untuk mengelola 2 Tab (Info VIP dan Syarat Booking)
 */
class InfoProdukTabsAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TabInfoLayananFragment()
            1 -> TabSyaratBookingFragment()
            else -> throw IllegalStateException("Posisi tab tidak valid")
        }
    }
}
