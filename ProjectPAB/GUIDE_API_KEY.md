# Panduan Mendapatkan Google Gemini API Key

Berikut adalah langkah-langkah mudah untuk mendapatkan API Key agar fitur Chatbot AI Anda dapat berfungsi.

## Langkah 1: Buka Google AI Studio
1. Kunjungi situs web: [https://aistudio.google.com/](https://aistudio.google.com/)
2. Klik tombol **"Sign in to Google AI Studio"**.
3. Login menggunakan akun Google (Gmail) Anda.

## Langkah 2: Buat API Key
1. Setelah masuk ke dashboard, lihat menu di sebelah kiri (atau tombol di pojok kiri atas).
2. Klik tombol **"Get API key"** (ikon kunci).
3. Klik tombol **"Create API key"**.
   - Jika diminta memilih Project, Anda bisa memilih "Create API key in info new project" (paling mudah).
4. Tunggu sebentar, lalu sistem akan menampilkan kode API Key Anda.
5. Klik tombol **Copy** (ikon salin) untuk menyalin kode tersebut.

> **PENTING:** Jangan bagikan API Key ini kepada orang lain atau mempostingnya di internet secara terbuka.

## Langkah 3: Masukkan ke Aplikasi (Cara Cepat)
1. Kembali ke Android Studio.
2. Buka file: `app/src/main/java/com/Srenitics/projectpab/ui/chat/ChatViewModel.kt`.
3. Cari baris kode berikut (sekitar baris 27):
   ```kotlin
   private val apiKey = "AIzaxxxxxxx"
   ```
4. Ganti tulisan `AIzaxxxxxxx` dengan API Key yang sudah Anda copy.
   Contoh hasil (jangan gunakan key di bawah ini, ini hanya contoh):
   ```kotlin
   private val apiKey = "AIzaSyD-1234567890abcdefghijklmnopqrstuvwxyz"
   ```

## Langkah 4: Jalankan Aplikasi
1. Build dan Run aplikasi Anda lagi.
2. Buka menu burger di HomeScreen -> Pilih **AI Assistant**.
3. Coba kirim pesan "Halo, apa kabar?". Jika AI membalas, berarti konfigurasi sukses!

---

### Tips Keamanan (Opsional / Lanjutan)
Untuk proyek rilis atau publik, **sangat tidak disarankan** menaruh API Key langsung di dalam file `.kt` seperti langkah 3, karena bisa dicuri jika kode di-upload ke GitHub.

**Cara yang lebih aman (Best Practice):**
1. Buka file `local.properties` (file ini tidak ikut di-upload ke GitHub).
2. Tambahkan baris baru:
   ```properties
   geminiApiKey=AIzaSyD-xxxxxxxxx
   ```
3. Buka `app/build.gradle.kts` dan tambahkan konfigurasi untuk membaca key tersebut ke dalam `BuildConfig`.
4. Panggil di kode menggunakan `BuildConfig.geminiApiKey`.

*Hubungi saya lagi jika Anda ingin menerapkan cara yang lebih aman ini nanti!*
