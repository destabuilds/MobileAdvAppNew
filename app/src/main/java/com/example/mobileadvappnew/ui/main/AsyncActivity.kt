package com.example.mobileadvappnew.ui.main

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.mobileadvappnew.databinding.ActivityAsyncBinding
import kotlinx.coroutines.launch

class AsyncActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAsyncBinding
    private val asyncViewModel: AsyncViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAsyncBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tombol 1: Unduhan normal (100%)
        binding.btnStartProcess.setOnClickListener {
            asyncViewModel.startDataFetch(simulateError = false)
        }

        // Tombol 2: Simulasi Error pada 60% (Tugas 2)
        binding.btnSimulateError.setOnClickListener {
            asyncViewModel.startDataFetch(simulateError = true)
        }

        // Tombol 3: Membatalkan Job Coroutine (Tugas 3)
        binding.btnCancelProcess.setOnClickListener {
            asyncViewModel.cancelDataFetch()
        }

        // Mengamati StateFlow secara aman mengikuti lifecycle Activity
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                asyncViewModel.uiState.collect { state ->
                    binding.tvUserProfile.text = "Profil Pengguna: ${state.userProfile}"
                    binding.progressBar.progress = state.progress
                    binding.tvStatus.text = state.statusMessage
                }
            }
        }
    }
}