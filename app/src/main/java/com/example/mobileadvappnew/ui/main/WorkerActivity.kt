package com.example.mobileadvappnew.ui.main

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.mobileadvappnew.databinding.ActivityWorkerBinding
import com.example.mobileadvappnew.worker.PeriodicCleanupWorker
import com.example.mobileadvappnew.worker.SyncDataWorker
import java.util.concurrent.TimeUnit

class WorkerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWorkerBinding
    private lateinit var workManager: WorkManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWorkerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        workManager = WorkManager.getInstance(applicationContext)

        binding.btnStartWorker.setOnClickListener {
            startSyncWorker()
        }

        binding.btnStartPeriodic.setOnClickListener {
            startPeriodicCleanupWorker()
        }
    }

    private fun startSyncWorker() {
        // Tugas 3: Constraints wajib Wi-Fi (UNMETERED) & baterai tidak lemah
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.UNMETERED)
            .setRequiresBatteryNotLow(true)
            .build()

        // Tugas 2: Menyiapkan Input Data
        val inputData = workDataOf(
            SyncDataWorker.KEY_USER_NAME to "Budi Santoso"
        )

        val syncWorkRequest = OneTimeWorkRequestBuilder<SyncDataWorker>()
            .setConstraints(constraints)
            .setInputData(inputData)
            .build()

        workManager.enqueue(syncWorkRequest)

        // Memantau status eksekusi & membaca Output Data
        workManager.getWorkInfoByIdLiveData(syncWorkRequest.id).observe(this) { workInfo ->
            if (workInfo != null) {
                binding.tvWorkerStatus.text = "Status Task: ${workInfo.state.name}"

                if (workInfo.state == WorkInfo.State.SUCCEEDED) {
                    val syncedCount = workInfo.outputData.getInt(SyncDataWorker.KEY_SYNC_COUNT, 0)
                    binding.tvWorkerOutput.text = "Hasil Output: Berhasil menyinkronkan $syncedCount berkas!"
                    Toast.makeText(this, "Sinkronisasi Berhasil!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun startPeriodicCleanupWorker() {
        // Tugas 1: PeriodicWorkRequest minimal 15 menit
        val cleanupRequest = PeriodicWorkRequestBuilder<PeriodicCleanupWorker>(
            2, TimeUnit.MINUTES
        ).build()

        // Mendaftarkan secara unik agar tidak ada tugas ganda
        workManager.enqueueUniquePeriodicWork(
            "PeriodicCacheCleanup",
            ExistingPeriodicWorkPolicy.KEEP,
            cleanupRequest
        )

        workManager.getWorkInfoByIdLiveData(cleanupRequest.id).observe(this) { workInfo ->
            if (workInfo != null) {
                binding.tvPeriodicStatus.text = "Status Periodic Cleanup: ${workInfo.state.name}"
            }
        }
    }
}