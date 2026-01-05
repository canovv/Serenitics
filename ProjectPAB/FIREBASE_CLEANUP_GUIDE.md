# Panduan Membersihkan Akun Unverified Secara Otomatis

Cara ini membutuhkan **Firebase Cloud Functions** (kode backend yang berjalan di server Google). Karena ini tidak berjalan di dalam aplikasi Android, Anda perlu menyiapkannya menggunakan komputer Anda.

## Prasyarat
1.  **Node.js**: Pastikan sudah terinstall. (Download di nodejs.org)
2.  **Firebase CLI**: Tools untuk upload kode ke Firebase.

## Langkah 1: Install & Setup Firebase CLI
Buka Terminal/CMD di folder terpisah (bukan di dalam folder Android project agar tidak berantakan, buat folder baru misal `my-firebase-backend`), lalu jalankan:

```bash
# 1. Install Firebase Tools secara global
npm install -g firebase-tools

# 2. Login ke akun Google Anda
firebase login

# 3. Inisialisasi project functions
firebase init functions
```
-   Pilih **Use an existing project** -> Pilih project `projectpab` Anda.
-   Pilih bahasa **JavaScript** atau **TypeScript** (Panduan ini menggunakan JavaScript).
-   Jawab **No** untuk ESLint (agar lebih cepat).
-   Jawab **Yes** untuk install dependencies.

## Langkah 2: Tulis Kode Function
Buka file `functions/index.js` yang baru saja dibuat, dan ganti kodenya dengan ini:

```javascript
/**
 * Import function triggers from their respective submodules:
 *
 * const {onCall} = require("firebase-functions/v2/https");
 * const {onDocumentWritten} = require("firebase-functions/v2/firestore");
 *
 * See a full list of supported triggers at https://firebase.google.com/docs/functions
 */

const { onSchedule } = require("firebase-functions/v2/scheduler");
const logger = require("firebase-functions/logger");
const admin = require("firebase-admin");

admin.initializeApp();

// Jalankan setiap hari jam 00:00 (tengah malam)
// Zona waktu bisa disesuaikan, atau biarkan default UTC
exports.deleteUnverifiedUsers = onSchedule("every day 00:00", async (event) => {
  const usersToDelete = [];
  
  // Ambil semua user (batch 1000 user per request)
  // Catatan: Jika user jutaan, perlu pagination loop.
  // Untuk project skala kecil/menengah, listUsers() standar cukup.
  try {
    const listUsersResult = await admin.auth().listUsers(1000);
    
    listUsersResult.users.forEach((userRecord) => {
      // Cek apakah user sudah Unverified
      if (!userRecord.emailVerified) {
        
        // Cek umur akun (misal: hapus jika lebih dari 30 hari)
        const creationTime = new Date(userRecord.metadata.creationTime);
        const today = new Date();
        const diffTime = Math.abs(today - creationTime);
        const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));

        // Jika umur akun > 30 hari DAN belum verify
        if (diffDays > 30) {
            usersToDelete.push(userRecord.uid);
            logger.info(`Menandai user untuk dihapus: ${userRecord.email} (Umur: ${diffDays} hari)`);
        }
      }
    });

    if (usersToDelete.length > 0) {
        await admin.auth().deleteUsers(usersToDelete);
        logger.info(`Berhasil menghapus ${usersToDelete.length} akun unverified.`);
    } else {
        logger.info("Tidak ada akun unverified yang perlu dihapus hari ini.");
    }

  } catch (error) {
    logger.error("Terjadi kesalahan saat menghapus user:", error);
  }
});
```

## Langkah 3: Deploy (Upload)
Kembali ke terminal di folder tersebut, jalankan:

```bash
firebase deploy --only functions
```

## Selesai!
Sekarang Firebase memiliki "satpam" otomatis yang setiap jam 12 malam akan mengecek daftar user. Jika menemukan user yang emailnya belum diverifikasi DAN sudah mendaftar lebih dari 30 hari yang lalu, user tersebut akan dihapus permanen.

> **Catatan**: Fitur Cloud Functions (v2 / onSchedule) mungkin memerlukan project Anda terhubung ke **Blaze Plan** (Pay as you go). Namun untuk penggunaan kecil seperti ini biasanya masih masuk dalam Free Tier limit, tapi kartu kredit tetap dibutuhkan untuk mengaktifkannya.
