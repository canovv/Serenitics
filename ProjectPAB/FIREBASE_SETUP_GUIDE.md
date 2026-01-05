# 🔥 Firebase Setup Guide - Serenitics App

## ✅ Yang Sudah Dikerjakan

1. ✅ Update `build.gradle.kts` - tambah Firebase dependencies
2. ✅ Hapus Room dependencies (kapt, room-runtime, room-ktx)
3. ✅ Convert Entity ke Firebase Data Models (hapus @Entity, @PrimaryKey)
4. ✅ Convert DAO dari Interface ke Class dengan Firestore operations
5. ✅ Update Repository untuk pakai Firebase
6. ✅ Update UserPreferences (userId dari Long jadi String)
7. ✅ Hapus SereniticsDatabase.kt

---

## 📋 Yang Perlu Kamu Lakukan

### **STEP 1: Setup Firebase Console** ⚠️ PENTING!

1. Buka https://console.firebase.google.com/
2. Klik **"Add project"** atau **"Tambahkan project"**
3. Nama project: **Serenitics** (atau terserah)
4. Ikuti wizard:
   - Aktifkan Google Analytics (opsional)
   - Pilih region (Indonesia)
5. Setelah project dibuat, klik icon **Android** (robot hijau)
6. **Android package name:** `com.example.projectpab` ⚠️ HARUS SAMA PERSIS!
7. Nickname app: Serenitics (opsional)
8. SHA-1: kosongkan aja (buat debug)
9. **Download `google-services.json`**
10. **Taruh file `google-services.json` di folder `app/`** (sejajar dengan `build.gradle.kts`)

### **STEP 2: Aktifkan Firestore Database**

1. Di Firebase Console, pilih project Serenitics
2. Sidebar kiri → klik **"Firestore Database"** atau **"Build"** → **"Firestore Database"**
3. Klik **"Create database"**
4. Pilih **"Start in test mode"** (untuk development)
   - Production mode butuh authentication rules yang rumit
5. Pilih region: **asia-southeast1** (Singapore - paling deket Indonesia)
6. Klik **"Enable"**

### **STEP 3: Security Rules (Opsional tapi Disarankan)**

⚠️ **Default test mode akan expired dalam 30 hari!**

Ganti rules di Firebase Console → Firestore Database → Rules:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Allow read/write access to all documents (for development)
    match /{document=**} {
      allow read, write: if true;
    }
  }
}
```

Publish rules!

---

## 🚀 Cara Build & Run

### **1. Sync Gradle di Android Studio**

1. Buka Android Studio
2. File → **Sync Project with Gradle Files**
3. Tunggu download Firebase SDK (sekitar 2-5 menit)

### **2. Verifikasi google-services.json**

Pastikan file `google-services.json` ada di:

```
ProjectPAB/
  app/
    google-services.json  ← HARUS DI SINI!
    build.gradle.kts
    src/
```

### **3. Build APK**

```bash
./gradlew assembleDebug
```

Atau di Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**

### **4. Run di Emulator/Device**

**Run → Run 'app'** atau tekan **Shift + F10**

---

## 🔍 Troubleshooting

### ❌ Error: "google-services.json is missing"

**Solusi:** Taruh file `google-services.json` di folder `app/`

### ❌ Error: "Unresolved reference: Firebase"

**Solusi:**

1. File → Invalidate Caches → Invalidate and Restart
2. Build → Clean Project
3. Build → Rebuild Project

### ❌ Error: "INTERNET permission denied"

**Solusi:** Tambahkan di `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

### ❌ Data tidak muncul di app

**Solusi:**

1. Cek koneksi internet
2. Cek Firestore Console → pastikan ada collection `users`, `sleep_records`
3. Cek Logcat di Android Studio untuk error

### ❌ Firestore rules expired (setelah 30 hari)

**Solusi:** Update rules di Firebase Console (lihat STEP 3)

---

## 📊 Cara Lihat Data di Firebase Console

1. Buka https://console.firebase.google.com/
2. Pilih project **Serenitics**
3. Sidebar kiri → **Firestore Database**
4. Lihat collections:
   - **users** → data user (username, password, fullName)
   - **sleep_records** → data tidur & mood
   - **mood_records** → deprecated (tidak dipakai lagi)

---

## 🔄 Perbedaan Room vs Firebase

| Fitur            | Room (Sebelum)          | Firebase (Sekarang)     |
| ---------------- | ----------------------- | ----------------------- |
| **Database**     | SQLite (lokal)          | Cloud Firestore (cloud) |
| **Internet**     | ❌ Tidak perlu          | ✅ **Harus ada**        |
| **ID Type**      | `Long` (auto-increment) | `String` (UUID)         |
| **Query**        | SQL syntax              | Firestore Query API     |
| **Realtime**     | ❌ Manual refresh       | ✅ Auto-update (Flow)   |
| **Backup**       | ❌ Manual               | ✅ Otomatis             |
| **Multi-device** | ❌ Tidak sync           | ✅ Sync otomatis        |

---

## ⚠️ CATATAN PENTING

### **1. App Sekarang BUTUH INTERNET!**

- Tidak bisa jalan offline
- Pastikan emulator/device ada koneksi internet

### **2. Data ID Berubah dari Long ke String**

- Sebelum: `userId: Long = 1, 2, 3...`
- Sekarang: `userId: String = "abc123xyz..."`

### **3. Semua Data Lama Hilang**

- Data dari Room tidak otomatis migrate ke Firebase
- User harus register ulang
- Sleep records lama tidak ada

### **4. Security**

- Sekarang pakai test mode = **semua orang bisa baca/tulis**
- Untuk production, implement Firebase Authentication
- Atau minimal ubah security rules

---

## 📝 Next Steps (Optional)

### **1. Tambah Firebase Authentication**

Ganti hardcoded password dengan Firebase Auth:

```kotlin
Firebase.auth.createUserWithEmailAndPassword(email, password)
Firebase.auth.signInWithEmailAndPassword(email, password)
```

### **2. Offline Persistence**

Enable cache Firestore (app tetap jalan tanpa internet):

```kotlin
val settings = firestoreSettings {
    isPersistenceEnabled = true
}
db.firestoreSettings = settings
```

### **3. Security Rules**

Implement proper security (user cuma bisa baca data sendiri):

```javascript
match /sleep_records/{recordId} {
  allow read, write: if request.auth.uid == resource.data.userId;
}
```

---

## ✅ Checklist Final

- [ ] File `google-services.json` sudah di folder `app/`
- [ ] Firestore Database sudah aktif di Firebase Console
- [ ] Security rules sudah diubah (atau pakai test mode)
- [ ] Sync Gradle sukses tanpa error
- [ ] Build APK sukses
- [ ] App bisa run di emulator
- [ ] Register user berhasil
- [ ] Data muncul di Firestore Console
- [ ] Add sleep record berhasil
- [ ] History screen menampilkan data

---

## 🎓 Untuk Tugas PAB

**Yang perlu dijelaskan ke dosen:**

1. **Kenapa pakai Firebase?**

   - Belajar cloud database
   - Data bisa sync antar device
   - Scalable untuk banyak user
   - Industry standard

2. **Perbedaan dengan Room?**

   - Room = local, Firebase = cloud
   - Room = offline, Firebase = butuh internet
   - Room = SQLite, Firebase = NoSQL

3. **Demo yang bagus:**
   - Tunjukkan Firestore Console → data realtime
   - Buka app di 2 emulator → data sync otomatis
   - Edit di console → langsung update di app

---

**Good luck! 🚀**

Kalau ada error, cek Logcat di Android Studio atau tanya saya!
