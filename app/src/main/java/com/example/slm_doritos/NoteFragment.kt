package com.example.slm_doritos

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.slm_doritos.data.AppDatabase
import com.example.slm_doritos.data.entity.NoteEntity
import com.example.slm_doritos.databinding.FragmentNoteBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Pertemuan 13: Fragment pengelola daftar catatan lokal Room Database
 */
class NoteFragment : Fragment() {

    private var _binding: FragmentNoteBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: NoteAdapter
    private lateinit var db: AppDatabase
    private val notes = mutableListOf<NoteEntity>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNoteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        try {
            (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        } catch (e: Exception) {
            Log.e("NoteFragment", "Toolbar setup error: ${e.localizedMessage}")
        }

        // 1. Inisialisasi AppDatabase & Adapter
        db = AppDatabase.getInstance(requireContext().applicationContext)
        adapter = NoteAdapter(notes, this)

        binding.rvNotes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvNotes.adapter = adapter

        // 2. Tambah garis pemisah antar item catatan
        try {
            if (binding.rvNotes.itemDecorationCount == 0) {
                val dividerItemDecoration = DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
                binding.rvNotes.addItemDecoration(dividerItemDecoration)
            }
        } catch (_: Exception) {}

        fetchNotes()

        // 3. Tombol Tambah Catatan (FAB) -> Membuka NoteFormActivity
        binding.fabAddNote.setOnClickListener {
            startActivity(Intent(requireContext(), NoteFormActivity::class.java))
        }
    }

    private fun fetchNotes() {
        if (_binding == null) return
        lifecycleScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    db.noteDao().getAll() // Query SELECT * FROM notes
                }
                if (_binding != null) {
                    notes.clear()
                    notes.addAll(data)
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                Log.e("NoteFragment", "Gagal memuat catatan Room: ${e.localizedMessage}")
            }
        }
    }

    fun deleteNote(note: NoteEntity) {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    db.noteDao().delete(note) // Query DELETE FROM notes
                }
                fetchNotes()
            } catch (e: Exception) {
                Log.e("NoteFragment", "Gagal menghapus catatan Room: ${e.localizedMessage}")
            }
        }
    }

    override fun onResume() {
        super.onResume()
        fetchNotes()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
