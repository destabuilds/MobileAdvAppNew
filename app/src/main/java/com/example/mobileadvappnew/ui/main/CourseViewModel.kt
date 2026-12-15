package com.example.mobileadvappnew.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileadvappnew.data.local.AppDatabase
import com.example.mobileadvappnew.data.local.Course
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class CourseViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).courseDao()

    val allCourses: Flow<List<Course>> = dao.getAllCourses()

    fun insert(course: Course) = viewModelScope.launch {
        dao.insertCourse(course)
    }

    fun updateCourse(course: Course) {
        viewModelScope.launch {
            dao.updateCourse(course)
        }
    }

    fun deleteCourse(course: Course) {
        viewModelScope.launch {
            dao.deleteCourse(course)
        }
    }
}