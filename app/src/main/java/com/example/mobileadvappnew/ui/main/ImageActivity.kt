package com.example.mobileadvappnew.ui.main

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.example.mobileadvappnew.data.local.SettingPreferences
import com.example.mobileadvappnew.data.local.dataStore
import com.example.mobileadvappnew.databinding.ActivityImageBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ImageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImageBinding
    private lateinit var pref: SettingPreferences

    // Menggunakan OpenDocument agar takePersistableUriPermission berjalan aman di Android terbaru
    private val getImageLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            try {
                // Mempertahankan izin akses URI gambar secara permanen
                contentResolver.takePersistableUriPermission(
                    selectedUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                e.printStackTrace()
            }

            // Menampilkan gambar ke ImageView
            binding.imageView.setImageURI(selectedUri)

            // TUGAS 1: Simpan String URI ke DataStore Preferences
            lifecycleScope.launch {
                pref.saveProfileImageUri(selectedUri.toString())
                Toast.makeText(this@ImageActivity, "Foto profil disimpan", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi DataStore Preferences
        pref = SettingPreferences.getInstance(applicationContext.dataStore)

        // TUGAS 2: Autoload foto profil saat ImageActivity dibuka
        loadSavedProfileImage()

        binding.btnSelectImage.setOnClickListener {
            // Parameter OpenDocument berupa Array tipe MIME
            getImageLauncher.launch(arrayOf("image/*"))
        }
    }

    private fun loadSavedProfileImage() {
        lifecycleScope.launch {
            // Ambil nilai URI terakhir yang tersimpan di DataStore
            val savedUriString = pref.getProfileImageUri().first()
            if (!savedUriString.isNullOrEmpty()) {
                try {
                    val savedUri = savedUriString.toUri()
                    binding.imageView.setImageURI(savedUri)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}