package com.dicoding.mydatastore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

// Factory pattern untuk membuat ViewModel dengan custom constructor parameter
// Diperlukan karena ViewModel default tidak bisa menerima parameter di constructor-nya
class ViewModelFactory(private val pref: SettingPreferences) : ViewModelProvider.NewInstanceFactory() {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Mengecek apakah class yang diminta adalah MainViewModel
        // Ini penting untuk memastikan factory hanya membuat ViewModel yang tepat
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            // Membuat instance MainViewModel dengan dependency SettingPreferences
            // Cast ke T diperlukan karena function ini generic
            return MainViewModel(pref) as T
        }
        // Throw error jika mencoba membuat ViewModel class yang tidak dikenali
        // Ini mencegah penggunaan factory untuk ViewModel yang salah
        throw IllegalArgumentException("Unknown ViewModel class: " + modelClass.name)
    }
}