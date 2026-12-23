package com.example.mobileadvappnew.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class SyncDataWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    companion object {
        const val KEY_USER_NAME = "KEY_USER_NAME"
        const val KEY_SYNC_COUNT = "KEY_SYNC_COUNT"
    }

    override suspend fun doWork(): Result {
        // Membaca input data yang dikirim dari Activity
        val userName = inputData.getString(KEY_USER_NAME) ?: "Guest"
        Log.d("SyncWorker", "Memulai sinkronisasi data untuk akun: $userName")

        return try {
            // Simulasi proses sinkronisasi jaringan/database selama 3 detik
            delay(3000)

            val syncedFilesCount = 15 // Simulasi jumlah berkas yang berhasil di-sync
            Log.d("SyncWorker", "Sinkronisasi data berhasil untuk $userName ($syncedFilesCount berkas).")

            // Mengembalikan output data ke UI
            val outputData = workDataOf(
                KEY_SYNC_COUNT to syncedFilesCount
            )
            Result.success(outputData)
        } catch (e: Exception) {
            Log.e("SyncWorker", "Sinkronisasi gagal: ${e.message}")
            Result.retry()
        }
    }
}