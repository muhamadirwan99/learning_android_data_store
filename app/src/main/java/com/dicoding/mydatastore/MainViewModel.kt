package com.dicoding.mydatastore

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

// ViewModel berfungsi sebagai penghubung antara UI dan Data Layer
// Memisahkan logika bisnis dari Activity agar lebih mudah di-test dan maintain
class MainViewModel(private val pref: SettingPreferences) : ViewModel() {

    // Mengambil data tema dari DataStore dan mengubahnya menjadi LiveData
    // LiveData diperlukan agar UI bisa observe perubahan data secara reaktif
    fun getThemeSettings(): LiveData<Boolean> {
        return pref.getThemeSetting().asLiveData()
    }

    // Menyimpan pengaturan tema ke DataStore
    // Menggunakan viewModelScope agar coroutine otomatis dibatalkan saat ViewModel dihancurkan
    // Ini mencegah memory leak dan crash jika Activity sudah tertutup
    fun saveThemeSetting(isDarkModeActive: Boolean) {
        viewModelScope.launch {
            pref.saveThemeSetting(isDarkModeActive)
        }
    }
}