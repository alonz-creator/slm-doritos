package com.example.slm_doritos.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.slm_doritos.databinding.ActivityLoginBinding
import com.example.slm_doritos.main.MainActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e("onCreate", "LoginActivity dibuat pertama kali")

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val username = binding.inputUsername.text.toString().trim()
            val password = binding.inputPassword.text.toString().trim()

            // 1. Cek Kolom Kosong
            if (username.isEmpty() || password.isEmpty()) {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Peringatan")
                    .setMessage("Username dan Password tidak boleh kosong!")
                    .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                    .show()
                return@setOnClickListener
            }

            // 2. Ambil Kredensial Terdaftar dari SharedPreferences
            val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
            val regUsername = sharedPref.getString("registered_username", null)
            val regPassword = sharedPref.getString("registered_password", null)
            val regEmail = sharedPref.getString("registered_email", null)

            // 3. Logika Pencocokan Kredensial Akun
            val isAccountValid = if (!regUsername.isNullOrEmpty() && !regPassword.isNullOrEmpty()) {
                (username.equals(regUsername, ignoreCase = true) || username.equals(regEmail, ignoreCase = true)) && password == regPassword
            } else {
                password.length >= 3
            }

            if (isAccountValid) {
                val finalUsername = regUsername ?: username
                val finalEmail = regEmail ?: (if (username.contains("@")) username else "$username@gmail.com")

                val editor = sharedPref.edit()
                editor.putBoolean("isLogin", true)
                editor.putString("username", finalUsername)
                editor.putString("email", finalEmail)
                editor.apply()

                Log.e("Login", "Login Berhasil untuk user: $finalUsername ($finalEmail)")
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Login Gagal")
                    .setMessage("Username atau Password yang Anda masukkan salah! Silakan periksa kembali akun Anda.")
                    .setPositiveButton("Coba Lagi") { dialog, _ -> dialog.dismiss() }
                    .show()
            }
        }

        binding.btnRegisterNav.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: LoginActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "LoginActivity dihapus dari stack")
    }
}
