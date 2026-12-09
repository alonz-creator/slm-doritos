package com.example.slm_doritos

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.slm_doritos.databinding.ActivityKameraAlonzBinding
import com.google.android.material.tabs.TabLayoutMediator

/**
 * Pertemuan 14: Activity utama pengelola fitur Kamera, Generate QR, dan Scan QR Code
 */
class KameraAlonzActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKameraAlonzBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKameraAlonzBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Kamera & QR Scanner Alonz"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        val adapter = KameraTabsAdapter(this)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = "Ambil Foto"
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_edit)
                }
                1 -> {
                    tab.text = "Buat QR"
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_info)
                }
                2 -> {
                    tab.text = "Scan QR"
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_search)
                }
            }
        }.attach()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
