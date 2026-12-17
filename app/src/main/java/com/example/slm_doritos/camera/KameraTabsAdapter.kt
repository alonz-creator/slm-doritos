package com.example.slm_doritos.camera

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class KameraTabsAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TabQrcodeFragment()
            1 -> TabScanFragment()
            else -> throw IllegalStateException("Posisi tab tidak valid")
        }
    }
}
