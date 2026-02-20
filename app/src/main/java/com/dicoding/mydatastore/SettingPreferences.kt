package com.dicoding.mydatastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension property untuk membuat DataStore instance yang terikat dengan Context
// Dengan 'by delegate', DataStore hanya dibuat sekali dan di-reuse (singleton pattern)
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingPreferences private constructor(private val dataStore: DataStore<Preferences>) {

    // Key untuk mengidentifikasi data tema di DataStore
    // Menggunakan booleanPreferencesKey karena tema hanya punya 2 state (dark/light)
    private val THEME_KEY = booleanPreferencesKey("theme_setting")

    // Mengambil pengaturan tema dari DataStore dalam bentuk Flow
    // Flow digunakan karena data bisa berubah sewaktu-waktu dan kita perlu observe perubahannya
    fun getThemeSetting(): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            // Mengambil value dari THEME_KEY, jika tidak ada return false (default tema terang)
            preferences[THEME_KEY] ?: false
        }
    }

    // Menyimpan pengaturan tema ke DataStore
    // Suspend function karena operasi I/O yang perlu dijalankan di coroutine
    suspend fun saveThemeSetting(isDarkModeActive: Boolean) {
        // edit{} function untuk mengubah data di DataStore secara atomic
        // Atomic berarti operasi ini dijamin selesai sepenuhnya atau tidak sama sekali
        dataStore.edit { preferences ->
            preferences[THEME_KEY] = isDarkModeActive
        }
    }

    companion object {
        // @Volatile memastikan perubahan INSTANCE langsung terlihat di semua thread
        // Penting untuk thread-safety di aplikasi multi-threaded
        @Volatile
        private var INSTANCE: SettingPreferences? = null

        // Singleton pattern untuk memastikan hanya ada 1 instance SettingPreferences
        // synchronized{} mencegah race condition saat multiple thread akses bersamaan
        fun getInstance(dataStore: DataStore<Preferences>): SettingPreferences {
            return INSTANCE ?: synchronized(this) {
                val instance = SettingPreferences(dataStore)
                INSTANCE = instance
                instance
            }
        }

    }
}