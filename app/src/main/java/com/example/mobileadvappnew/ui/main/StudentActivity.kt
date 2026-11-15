package com.example.mobileadvappnew.ui.main

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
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
    }

    private fun setupRecyclerView() {
        studentAdapter = StudentAdapter { student ->
            Toast.makeText(
                this,
                "Detail: ${student.name} (NIM ${student.nim}) - ${student.studyProgram}",
                Toast.LENGTH_SHORT
            ).show()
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
}