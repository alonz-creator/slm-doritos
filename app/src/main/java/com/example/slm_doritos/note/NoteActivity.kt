package com.example.slm_doritos.note

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.slm_doritos.R
import com.example.slm_doritos.data.AppDatabase
import com.example.slm_doritos.data.entity.NoteEntity
import com.example.slm_doritos.databinding.ActivityNoteBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoteBinding
    private lateinit var adapter: NoteAdapter
    private lateinit var db: AppDatabase
    private val notes = mutableListOf<NoteEntity>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Report Catatan"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        db = AppDatabase.getInstance(this.applicationContext)
        adapter = NoteAdapter(notes) { noteToDelete ->
            deleteNote(noteToDelete)
        }

        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter

        val dividerItemDecoration = DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        binding.rvNotes.addItemDecoration(dividerItemDecoration)

        fetchNotes()

        binding.fabAddNote.setOnClickListener {
            startActivity(Intent(this, NoteFormActivity::class.java))
        }
    }

    private fun fetchNotes() {
        lifecycleScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    db.noteDao().getAll()
                }
                notes.clear()
                notes.addAll(data)
                adapter.notifyDataSetChanged()
            } catch (e: Exception) {
                Log.e("NoteActivity", "Gagal memuat catatan Room: ${e.localizedMessage}")
            }
        }
    }

    private fun deleteNote(note: NoteEntity) {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    db.noteDao().delete(note)
                }
                fetchNotes()
            } catch (e: Exception) {
                Log.e("NoteActivity", "Gagal menghapus catatan Room: ${e.localizedMessage}")
            }
        }
    }

    override fun onResume() {
        super.onResume()
        fetchNotes()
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
