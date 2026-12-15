package com.example.mobileadvappnew.ui.main

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileadvappnew.R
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
        setupSwipeToDelete()
    }

    private fun setupRecyclerView() {
        courseAdapter = CourseAdapter { selectedCourse ->
            showEditDialog(selectedCourse)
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
                val courseToDelete = courseAdapter.getCourseAt(position)

                androidx.appcompat.app.AlertDialog.Builder(this@CourseActivity)
                    .setTitle("Hapus Mata Kuliah")
                    .setMessage("Apakah Anda yakin ingin menghapus ${courseToDelete.courseName}?")
                    .setPositiveButton("Hapus") { _, _ ->
                        viewModel.deleteCourse(courseToDelete)
                        Toast.makeText(this@CourseActivity, "Mata kuliah dihapus", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Batal") { dialog, _ ->
                        courseAdapter.notifyItemChanged(position)
                        dialog.dismiss()
                    }
                    .setOnCancelListener {
                        courseAdapter.notifyItemChanged(position)
                    }
                    .show()
            }
        }

        ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(binding.rvCourses)
    }

    private fun showEditDialog(course: Course) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_course, null)

        val etCode = dialogView.findViewById<EditText>(R.id.etEditCode)
        val etName = dialogView.findViewById<EditText>(R.id.etEditName)
        val etSks = dialogView.findViewById<EditText>(R.id.etEditSks)
        val etLecturer = dialogView.findViewById<EditText>(R.id.etEditLecturer)

        etCode.setText(course.courseCode)
        etName.setText(course.courseName)
        etSks.setText(course.credits.toString())
        etLecturer.setText(course.lecturerName)

        androidx.appcompat.app.AlertDialog.Builder(this@CourseActivity)
            .setTitle("Edit Data Mata Kuliah")
            .setView(dialogView)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan Perubahan") { _, _ ->
                val newCode = etCode.text.toString().trim()
                val newName = etName.text.toString().trim()
                val newSksStr = etSks.text.toString().trim()
                val newLecturer = etLecturer.text.toString().trim()

                if (newCode.isNotEmpty() && newName.isNotEmpty() && newSksStr.isNotEmpty() && newLecturer.isNotEmpty()) {
                    val updatedCourse = course.copy(
                        courseCode = newCode,
                        courseName =  newName,
                        credits =  newSksStr.toIntOrNull() ?: course.credits,
                        lecturerName =  newLecturer
                    )

                    viewModel.updateCourse(updatedCourse)
                    Toast.makeText(this, "Data berhasil diperbarui", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }
}