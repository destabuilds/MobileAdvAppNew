package com.example.mobileadvappnew.ui.main

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileadvappnew.databinding.ActivityUserBinding
import kotlinx.coroutines.launch

class UserActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserBinding
    private val viewModel: UserViewModel by viewModels()
    private lateinit var userAdapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        observeViewModel()

        // Ambil data pengguna saat halaman dibuka
        viewModel.fetchUsers()
    }

    private fun setupRecyclerView() {
        userAdapter = UserAdapter { user ->
            // Tugas 1: Saat item diklik, panggil endpoint Path & Query
            viewModel.fetchUserDetailAndPosts(user.id)
        }
        binding.rvUsers.apply {
            layoutManager = LinearLayoutManager(this@UserActivity)
            adapter = userAdapter
        }
    }

    private fun setupListeners() {
        binding.btnPostRequest.setOnClickListener {
            // Menampilkan dialog konfirmasi seperti pada modul halaman 7
            AlertDialog.Builder(this)
                .setTitle("Uji POST Request (Create Data)")
                .setMessage("Kirim data post baru ke server https://jsonplaceholder.typicode.com/posts?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Kirim POST") { _, _ ->
                    viewModel.createNewPost(
                        title = "Belajar Retrofit",
                        body = "Integrasi RESTful API di Android Studio Narwhal 3",
                        userId = 1
                    )
                }
                .show()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.userState.collect { state ->
                when (state) {
                    is ResultState.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.rvUsers.visibility = View.GONE
                        binding.tvError.visibility = View.GONE
                    }
                    is ResultState.Success -> {
                        binding.progressBar.visibility = View.GONE
                        binding.rvUsers.visibility = View.VISIBLE
                        binding.tvError.visibility = View.GONE
                        userAdapter.submitList(state.data)
                    }
                    is ResultState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        binding.rvUsers.visibility = View.GONE
                        binding.tvError.visibility = View.VISIBLE
                        binding.tvError.text = state.message
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.userDetailState.collect { state ->
                if (state is ResultState.Success) {
                    val user = state.data
                    Toast.makeText(
                        this@UserActivity,
                        "Detail User (Path/Query): ID: ${user.id} - ${user.name}",
                        Toast.LENGTH_SHORT
                    ).show()
                    viewModel.clearDetailState()
                } else if (state is ResultState.Error) {
                    Toast.makeText(this@UserActivity, state.message, Toast.LENGTH_SHORT).show()
                    viewModel.clearDetailState()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.postResultState.collect { state ->
                if (state is ResultState.Success) {
                    Toast.makeText(
                        this@UserActivity,
                        "POST Berhasil! ID Respon: ${state.data.id}",
                        Toast.LENGTH_LONG
                    ).show()
                    viewModel.clearPostState()
                } else if (state is ResultState.Error) {
                    Toast.makeText(this@UserActivity, state.message, Toast.LENGTH_LONG).show()
                    viewModel.clearPostState()
                }
            }
        }
    }
}