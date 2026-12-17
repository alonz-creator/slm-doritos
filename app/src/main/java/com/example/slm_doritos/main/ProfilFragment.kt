package com.example.slm_doritos.main

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.slm_doritos.R
import com.example.slm_doritos.auth.LoginActivity
import com.example.slm_doritos.camera.EditFotoProfilActivity
import com.example.slm_doritos.camera.KameraAlonzActivity
import com.example.slm_doritos.databinding.FragmentProfilBinding
import com.example.slm_doritos.info.ProfilDevActivity
import com.example.slm_doritos.info.WebViewActivity
import com.example.slm_doritos.note.NoteActivity
import com.example.slm_doritos.product.InfoProdukActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)

        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val username = sharedPref.getString("username", null)
            ?: sharedPref.getString("registered_username", "Member Alonz")
        val email = sharedPref.getString("email", null)
            ?: sharedPref.getString("registered_email", "$username@gmail.com")

        binding.tvUsername.text = username
        binding.tvRole.text = email

        loadProfileImage()

        val openEditFotoAction = View.OnClickListener {
            val intent = Intent(requireContext(), EditFotoProfilActivity::class.java)
            startActivity(intent)
        }
        binding.imgAvatar.setOnClickListener(openEditFotoAction)
        binding.btnEditAvatar.setOnClickListener(openEditFotoAction)

        val isDarkMode = sharedPref.getBoolean("isDarkMode", false)
        binding.switchDarkMode.isChecked = isDarkMode

        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            sharedPref.edit().putBoolean("isDarkMode", isChecked).apply()

            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        binding.btnInfoVip.setOnClickListener {
            val intent = Intent(requireContext(), InfoProdukActivity::class.java)
            startActivity(intent)
        }

        binding.btnKamera.setOnClickListener {
            val intent = Intent(requireContext(), KameraAlonzActivity::class.java)
            startActivity(intent)
        }

        binding.btnNoteRoom.setOnClickListener {
            val intent = Intent(requireContext(), NoteActivity::class.java)
            startActivity(intent)
        }

        binding.btnWebsite.setOnClickListener {
            val intent = Intent(requireContext(), WebViewActivity::class.java)
            startActivity(intent)
        }

        binding.btnDevProfile.setOnClickListener {
            val intent = Intent(requireContext(), ProfilDevActivity::class.java)
            startActivity(intent)
        }

        binding.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Konfirmasi Logout")
                .setMessage("Apakah Anda yakin ingin keluar dari aplikasi?")
                .setPositiveButton("Ya") { dialog, _ ->
                    val editor = sharedPref.edit()
                    editor.clear()
                    editor.apply()

                    dialog.dismiss()

                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    startActivity(intent)
                    requireActivity().finish()
                }
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }
    }

    private fun loadProfileImage() {
        if (_binding == null) return
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val savedUriStr = sharedPref.getString("profile_image_uri", null)
        if (!savedUriStr.isNullOrEmpty()) {
            binding.imgAvatar.imageTintList = null
            Glide.with(this)
                .load(Uri.parse(savedUriStr))
                .circleCrop()
                .placeholder(R.drawable.ic_profil)
                .error(R.drawable.ic_profil)
                .into(binding.imgAvatar)
        } else {
            val goldColor = androidx.core.content.ContextCompat.getColorStateList(requireContext(), R.color.gold_primary)
            binding.imgAvatar.imageTintList = goldColor
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfileImage()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
