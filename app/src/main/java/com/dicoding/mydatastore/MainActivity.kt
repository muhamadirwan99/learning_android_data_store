package com.dicoding.mydatastore

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.dicoding.mydatastore.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    // ViewBinding untuk menghubungkan UI tanpa perlu findViewById berulang kali
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Mengaktifkan tampilan edge-to-edge agar konten bisa sampai ke tepi layar
        enableEdgeToEdge()
        // Inisialisasi binding untuk mengakses view di layout
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // Mengatur padding agar konten tidak tertutup oleh system bars (status bar & navigation bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Mengambil instance DataStore untuk menyimpan preferensi secara persisten
        val pref = SettingPreferences.getInstance(application.dataStore)
        // Membuat ViewModel dengan factory agar bisa inject dependencies (SettingPreferences)
        val mainViewModel = ViewModelProvider(this, ViewModelFactory(pref)).get(
            MainViewModel::class.java
        )

        // Observer untuk memantau perubahan tema dari DataStore secara reaktif
        // Setiap kali data tema berubah, UI akan otomatis terupdate
        mainViewModel.getThemeSettings().observe(this) { isDarkModeActive: Boolean ->
            if (isDarkModeActive) {
                // Mengaktifkan mode gelap di seluruh aplikasi
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                binding.switchTheme.isChecked = true
            } else {
                // Mengaktifkan mode terang di seluruh aplikasi
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                binding.switchTheme.isChecked = false
            }
        }

        // Listener untuk menangkap aksi user saat toggle switch
        // Menyimpan preferensi tema baru ke DataStore agar persisten
        binding.switchTheme.setOnCheckedChangeListener { button, isChecked ->
            mainViewModel.saveThemeSetting(isChecked)
        }
    }
}