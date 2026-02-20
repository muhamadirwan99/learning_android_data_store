# MyDataStore - Aplikasi Android Theme Switcher

Aplikasi Android sederhana yang mengimplementasikan **DataStore** untuk menyimpan preferensi tema (Light/Dark Mode) secara persisten.

## 📋 Deskripsi

Aplikasi ini mendemonstrasikan penggunaan **Jetpack DataStore** sebagai pengganti SharedPreferences yang lebih modern dan aman. User dapat toggle antara tema terang dan gelap, dan pilihan tersebut akan tersimpan meskipun aplikasi ditutup.

## 🎯 Fitur Utama

- ✅ Switch toggle untuk mengubah tema aplikasi
- ✅ Menyimpan preferensi tema menggunakan DataStore
- ✅ Tema persisten (tetap tersimpan setelah aplikasi ditutup)
- ✅ Implementasi MVVM Architecture
- ✅ Reactive programming dengan LiveData dan Flow
- ✅ ViewBinding untuk akses UI yang type-safe

## 🏗️ Arsitektur Aplikasi

Aplikasi ini menggunakan **MVVM (Model-View-ViewModel)** pattern dengan komponen:

```
┌─────────────────┐
│   MainActivity  │  ← View Layer (UI)
│   (View)        │
└────────┬────────┘
         │ observes LiveData
         ▼
┌─────────────────┐
│  MainViewModel  │  ← ViewModel Layer (Logic)
│   (ViewModel)   │
└────────┬────────┘
         │ calls methods
         ▼
┌─────────────────┐
│ SettingPref...  │  ← Data Layer (Persistence)
│   (Repository)  │
└────────┬────────┘
         │ saves to
         ▼
┌─────────────────┐
│   DataStore     │  ← Storage (Key-Value)
└─────────────────┘
```

## 📁 Struktur File

### 1. **MainActivity.kt**
- **Tugas**: Menampilkan UI dan menangani interaksi user
- **Fungsi utama**:
  - Setup ViewBinding untuk akses view
  - Inisialisasi ViewModel dengan Factory
  - Observe perubahan tema dari DataStore
  - Handle click event pada switch tema

### 2. **MainViewModel.kt**
- **Tugas**: Menghubungkan UI dengan Data Layer
- **Fungsi utama**:
  - `getThemeSettings()`: Mengambil data tema dalam bentuk LiveData
  - `saveThemeSetting()`: Menyimpan preferensi tema baru
- **Keuntungan**: 
  - Memisahkan logika dari Activity
  - Survive configuration changes (rotate screen)
  - Mudah di-test

### 3. **SettingPreferences.kt**
- **Tugas**: Mengatur read/write data ke DataStore
- **Fungsi utama**:
  - `getThemeSetting()`: Membaca tema dari DataStore (Flow)
  - `saveThemeSetting()`: Menyimpan tema ke DataStore
  - `getInstance()`: Singleton pattern untuk 1 instance saja
- **Pattern**: Repository pattern untuk abstraksi data source

### 4. **ViewModelFactory.kt**
- **Tugas**: Membuat instance ViewModel dengan dependency injection
- **Alasan diperlukan**: ViewModel default tidak bisa menerima parameter constructor
- **Fungsi**: Inject `SettingPreferences` ke dalam `MainViewModel`

## 🔧 Teknologi yang Digunakan

| Library | Versi | Kegunaan |
|---------|-------|----------|
| **DataStore** | Latest | Menyimpan key-value data secara asynchronous |
| **ViewModel** | Jetpack | Manage UI data dengan lifecycle-aware |
| **LiveData** | Jetpack | Observable data holder untuk reactive UI |
| **Coroutines** | Kotlin | Asynchronous programming |
| **Flow** | Kotlin | Stream data yang cold dan asynchronous |
| **ViewBinding** | Jetpack | Type-safe view access tanpa findViewById |

## 🚀 Cara Kerja Aplikasi

### Flow Membaca Tema (saat aplikasi dibuka):
```
1. MainActivity.onCreate() dipanggil
2. ViewModel.getThemeSettings() diobserve
3. SettingPreferences.getThemeSetting() dibaca dari DataStore
4. Data dikembalikan sebagai Flow -> LiveData
5. Observer di MainActivity menerima data (true/false)
6. AppCompatDelegate mengubah tema sesuai data
7. Switch UI di-update sesuai tema aktif
```

### Flow Menyimpan Tema (saat user toggle switch):
```
1. User klik switch tema
2. setOnCheckedChangeListener terpanggil
3. ViewModel.saveThemeSetting(boolean) dipanggil
4. Coroutine diluncurkan di viewModelScope
5. SettingPreferences.saveThemeSetting() menyimpan ke DataStore
6. DataStore menulis data secara asynchronous
7. Observer otomatis menerima perubahan data
8. UI ter-update dengan tema baru
```

## 💡 Konsep Penting

### 1. **Kenapa DataStore, bukan SharedPreferences?**
- ✅ **Thread-safe**: DataStore menggunakan coroutines, aman dari race condition
- ✅ **Asynchronous**: Tidak blocking main thread
- ✅ **Type-safe**: Menggunakan typed key untuk menghindari error
- ✅ **Transactional**: Operasi write bersifat atomic

### 2. **Kenapa pakai Flow dan LiveData?**
- **Flow**: Stream data dari DataStore yang bersifat cold (tidak emit tanpa collector)
- **LiveData**: Lifecycle-aware, otomatis stop observe saat Activity destroyed
- **Konversi**: `asLiveData()` mengubah Flow menjadi LiveData untuk di-observe di UI

### 3. **Kenapa pakai ViewModel?**
- Survive configuration changes (rotate, language change, dll)
- Memisahkan logika bisnis dari UI
- Manage coroutine lifecycle dengan `viewModelScope`

### 4. **Kenapa pakai Singleton Pattern di SettingPreferences?**
- Memastikan hanya 1 instance DataStore di seluruh aplikasi
- Mencegah multiple DataStore instance yang bisa cause conflict
- Efisiensi memory

### 5. **Kenapa pakai ViewBinding?**
- Type-safe: Compile-time safety, menghindari NullPointerException
- Tidak perlu findViewById berulang kali
- Auto-generated dari layout XML

## 📦 Setup dan Instalasi

### Prerequisites:
- Android Studio Arctic Fox atau lebih baru
- Minimum SDK: 21 (Android 5.0)
- Target SDK: Latest

### Dependencies (build.gradle):
```gradle
// DataStore
implementation "androidx.datastore:datastore-preferences:1.0.0"

// ViewModel & LiveData
implementation "androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.0"
implementation "androidx.lifecycle:lifecycle-livedata-ktx:2.6.0"

// Coroutines
implementation "org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.0"
implementation "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.0"

// ViewBinding
viewBinding { enabled = true }
```

### Langkah Instalasi:
1. Clone repository ini
2. Buka project di Android Studio
3. Sync Gradle
4. Run aplikasi di emulator/device

## 🎓 Pelajaran yang Bisa Diambil

1. **DataStore Implementation**: Cara menyimpan data sederhana secara persisten
2. **MVVM Pattern**: Pemisahan concern antara UI dan Logic
3. **Reactive Programming**: Menggunakan Flow dan LiveData untuk reactive UI
4. **Coroutines**: Asynchronous programming di Android
5. **Dependency Injection**: Manual DI menggunakan Factory pattern
6. **Singleton Pattern**: Memastikan single instance di aplikasi

## 📝 Catatan Pengembangan

### Jika ingin menambah preferensi lain:
1. Tambahkan key baru di `SettingPreferences.kt`
   ```kotlin
   private val NEW_KEY = stringPreferencesKey("new_setting")
   ```
2. Buat fungsi get dan save untuk key tersebut
3. Tambahkan function di `MainViewModel.kt`
4. Update UI di `MainActivity.kt`

### Jika ingin migrasi dari SharedPreferences:
DataStore menyediakan `SharedPreferencesMigration` untuk migrasi otomatis:
```kotlin
val Context.dataStore by preferencesDataStore(
    name = "settings",
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, "old_prefs_name"))
    }
)
```

## 🐛 Troubleshooting

**Problem**: Tema tidak tersimpan setelah force close aplikasi
- **Solution**: Pastikan `saveThemeSetting()` dipanggil dengan benar dan coroutine selesai

**Problem**: Crash saat rotate screen
- **Solution**: Pastikan menggunakan ViewModel, bukan menyimpan state di Activity

**Problem**: DataStore tidak bisa diakses dari multiple process
- **Solution**: DataStore hanya support single-process, gunakan ContentProvider untuk multi-process

## 📚 Referensi

- [DataStore Official Documentation](https://developer.android.com/topic/libraries/architecture/datastore)
- [ViewModel Guide](https://developer.android.com/topic/libraries/architecture/viewmodel)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [MVVM Architecture](https://developer.android.com/topic/architecture)

## 👨‍💻 Author

Dibuat untuk pembelajaran Android Development dengan DataStore dan MVVM Architecture.

## 📄 License

Proyek ini dibuat untuk tujuan edukasi dan pembelajaran.

---

**Happy Coding! 🚀**

*Catatan: Kode ini sudah dilengkapi dengan inline comments dalam Bahasa Indonesia untuk memudahkan pemahaman konsep dan logika di setiap bagian.*

