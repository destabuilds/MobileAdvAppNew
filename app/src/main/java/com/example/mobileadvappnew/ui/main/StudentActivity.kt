package com.example.mobileadvappnew.ui.main

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileadvappnew.R
import com.example.mobileadvappnew.data.local.Student
import com.example.mobileadvappnew.databinding.ActivityStudentBinding
import kotlinx.coroutines.launch

class StudentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentBinding
    private lateinit var studentAdapter: StudentAdapter
    private val studentViewModel: StudentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeStudentList()
        setupSaveButton()
        setupSwipeToDelete()
    }

    private fun setupRecyclerView() {
        studentAdapter = StudentAdapter { selectedStudent ->
            showEditDialog(selectedStudent)
        }
        binding.rvStudents.apply {
            layoutManager = LinearLayoutManager(this@StudentActivity)
            adapter = studentAdapter
        }
    }

    private fun observeStudentList() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                studentViewModel.allStudents.collect { list ->
                    studentAdapter.submitList(list) {
                        binding.rvStudents.scrollToPosition(0)
                    }
                }
            }
        }
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val nim = binding.etNim.text.toString().trim()
            val program = binding.etStudyProgram.text.toString().trim()

            if (name.isEmpty() || nim.isEmpty() || program.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            studentViewModel.insert(
                Student(name = name, nim = nim, studyProgram = program)
            )

            binding.etName.text.clear()
            binding.etNim.text.clear()
            binding.etStudyProgram.text.clear()
        }
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                if (position == RecyclerView.NO_POSITION) return
                val studentToDelete = studentAdapter.getStudentAt(position)

                androidx.appcompat.app.AlertDialog.Builder(this@StudentActivity)
                    .setTitle("Hapus Mata Kuliah")
                    .setMessage("Apakah Anda yakin ingin menghapus ${studentToDelete.name}?")
                    .setPositiveButton("Hapus") { _, _ ->
                        studentViewModel.deleteStudent(studentToDelete)
                        Toast.makeText(this@StudentActivity, "Mata kuliah dihapus", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Batal") { dialog, _ ->
                        studentAdapter.notifyItemChanged(position)
                        dialog.dismiss()
                    }
                    .setOnCancelListener {
                        studentAdapter.notifyItemChanged(position)
                    }
                    .show()
            }
        }

        ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(binding.rvStudents)
    }

    private fun showEditDialog(student: Student) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_student, null)

        val etNim = dialogView.findViewById<EditText>(R.id.etEditNim)
        val etName = dialogView.findViewById<EditText>(R.id.etEditStudentName)
        val etProdi = dialogView.findViewById<EditText>(R.id.etEditProdi)

        // Pre-filled data lama
        etNim.setText(student.nim)
        etName.setText(student.name)
        etProdi.setText(student.studyProgram)

        AlertDialog.Builder(this)
            .setTitle("Edit Data Mahasiswa")
            .setView(dialogView)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan Perubahan") { _, _ ->
                val newNim = etNim.text.toString().trim()
                val newName = etName.text.toString().trim()
                val newProdi = etProdi.text.toString().trim()

                if (newNim.isNotEmpty() && newName.isNotEmpty() && newProdi.isNotEmpty()) {
                    val updatedStudent = student.copy(
                        nim = newNim,
                        name = newName,
                        studyProgram = newProdi
                    )
                    studentViewModel.updateStudent(updatedStudent)
                    Toast.makeText(this, "Data mahasiswa diperbarui", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Semua kolom harus diisi!", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }
}