package com.example.mobileadvappnew.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.delay

class PeriodicCleanupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Log.d("CleanupWorker", "Memulai pembersihan berkas temporary/cache...")
        return try {
            // Simulasi proses pembersihan cache selama 2 detik
            delay(2000)
            Log.d("CleanupWorker", "Pembersihan cache selesai!")
            Result.success()
        } catch (e: Exception) {
            Log.e("CleanupWorker", "Gagal membersihkan cache: ${e.message}")
            Result.retry()
        }
    }
}