package com.example.mobileadvappnew.ui.main

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileadvappnew.data.local.Course
import com.example.mobileadvappnew.databinding.ActivityCourseBinding
import kotlinx.coroutines.launch

class CourseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCourseBinding
    private lateinit var courseAdapter: CourseAdapter
    private val viewModel: CourseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCourseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeCourses()
        setupSaveButton()
    }

    private fun setupRecyclerView() {
        courseAdapter = CourseAdapter { course ->
            Toast.makeText(
                this,
                "Detail MK: ${course.courseName} (${course.credits} SKS)...",
                Toast.LENGTH_SHORT
            ).show()
        }
        binding.rvCourses.apply {
            layoutManager = LinearLayoutManager(this@CourseActivity)
            adapter = courseAdapter
        }
    }

    private fun observeCourses() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allCourses.collect { list ->
                    courseAdapter.submitList(list) {
                        // runs after diff is applied: keep newest item visible
                        binding.rvCourses.scrollToPosition(0)
                    }
                }
            }
        }
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            val code = binding.etCourseCode.text.toString().trim()
            val name = binding.etCourseName.text.toString().trim()
            val credits = binding.etCredits.text.toString().trim().toIntOrNull()
            val lecturer = binding.etLecturer.text.toString().trim()

            if (code.isEmpty() || name.isEmpty() || credits == null || lecturer.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi dengan benar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.insert(Course(courseCode = code, courseName = name,
                credits = credits, lecturerName = lecturer))

            binding.etCourseCode.text.clear()
            binding.etCourseName.text.clear()
            binding.etCredits.text.clear()
            binding.etLecturer.text.clear()
        }
    }
}