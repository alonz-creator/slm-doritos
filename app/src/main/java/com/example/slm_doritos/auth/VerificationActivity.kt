package com.example.slm_doritos.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.slm_doritos.databinding.ActivityVerificationBinding
import com.example.slm_doritos.main.MainActivity

class VerificationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVerificationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e("onCreate", "VerificationActivity dibuat pertama kali")

        binding = ActivityVerificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val username = intent.getStringExtra("EXTRA_USERNAME") ?: "Member Alonz"
        val email = intent.getStringExtra("EXTRA_EMAIL") ?: ""

        binding.tvSubtitle.text = "Kode verifikasi telah dikirim ke $email"
        binding.tvResultUsername.text = username
        binding.tvResultEmail.text = email
        binding.tvResultPassword.text = "••••••••"

        binding.btnVerify.setOnClickListener {
            val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
            val editor = sharedPref.edit()
            editor.putBoolean("isLogin", true)
            editor.putBoolean("isVerified", true)
            editor.putString("username", username)
            editor.putString("email", email)
            editor.apply()

            Toast.makeText(this, "Verifikasi Berhasil! Selamat Datang $username", Toast.LENGTH_LONG).show()

            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
