package com.Srenitics.projectpab.data

import android.content.Context
import com.Srenitics.projectpab.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

// Data class untuk menampung hasil analisis dari AI
data class SleepAnalysis(
    val insights: String,
    val recommendations: String
)

class SereniticsRepository private constructor(
    private val userDao: UserDao,
    private val sleepDao: SleepDao,
    private val moodDao: MoodDao,
    private val userPreferences: UserPreferences,
    private val firebaseAuth: FirebaseAuth,
    private val generativeModel: GenerativeModel,
    private val firestore: com.google.firebase.firestore.FirebaseFirestore
) {

    private var cachedAnalysis: SleepAnalysis? = null

    fun getCachedAnalysis(): SleepAnalysis? = cachedAnalysis

    // Helper function to sync Firebase user with local DB
    private suspend fun getOrCreateLocalUser(firebaseUser: FirebaseUser, providedFullName: String? = null): UserEntity {
        val email = firebaseUser.email ?: throw IllegalStateException("Firebase user email cannot be null.")
        val existingUser = userDao.getUserByUsername(email) // Assuming email is used as username

        return if (existingUser != null) {
            existingUser
        } else {
            val newUser = UserEntity(
                username = email,
                password = "", // Password not needed for Firebase auth
                fullName = providedFullName ?: firebaseUser.displayName ?: email.substringBefore('@'),
                email = email
            )
            val newUserId = userDao.insert(newUser)
            newUser.copy(id = newUserId)
        }
    }

    suspend fun getAnalysisFromAi(userId: Long): Result<SleepAnalysis> {
        return try {
            // 1. Get recent data
            val thirtyDaysInMillis = TimeUnit.DAYS.toMillis(30)
            val sinceMillis = System.currentTimeMillis() - thirtyDaysInMillis

            val sleepData = sleepDao.getRecentSleepRecords(userId, sinceMillis)
            // moodData is used for AI prompts but not strictly needed for this rule-based logic, 
            // but we can keep fetching it if we want to expand later or just ignore it for now.
            // val moodData = moodDao.getRecentMoodRecords(userId, sinceMillis) 

            if (sleepData.isEmpty()) { // Adjusted to allow min 1 record (or just check empty)
                return Result.failure(Exception("At least 1 sleep record is needed for analysis."))
            }

            // 2. Calculate Averages
            val avgScore = sleepData.map { it.sleepScore }.average()
            val avgDurationMills = sleepData.map { it.endTimeMillis - it.startTimeMillis }.average()
            val avgDurationHours = TimeUnit.MILLISECONDS.toHours(avgDurationMills.toLong())

            // 3. Rule-based Logic
            val insights: String
            val recommendations: String

            if (avgScore >= 80) {
                // Condition A: Good (Score 80-100, ignoring duration as per request)
                insights = "Your sleep pattern is good, keep it up."
                recommendations = """
                    - Maintain your current sleep schedule.
                    - Continue your healthy bedtime routine.
                    - Keep monitoring to track long-term consistency.
                """.trimIndent()
            } else if (avgScore in 50.0..79.9 && avgDurationHours in 4..6) {
                // Condition B: Fair
                insights = "Your sleep quality could be improved."
                recommendations = """
                    - Try to go to bed at the same time every night.
                    - Avoid caffeine and heavy meals before sleep.
                    - Create a relaxing bedtime environment.
                """.trimIndent()
            } else {
                 // Condition C: Poor (or fallback if criteria don't match A/B perfectly, 
                 // e.g. high score but low duration, but user requested specific ranges.
                 // We will treat "else" as the catch-all for "needs improvement" or specifically check < 50)
                 
                 // Used precise logic from user request, anything not matching A or B falls here 
                 // (or we can add specific check if needed, but 'else' ensures we always return something).
                 // User said: < 50 score & < 4 hours. 
                 // But what if score is 90 but duration is 3 hours? The user instructions imply a specific segmentation.
                 // For safety, I will implement the specific checks and a generic fallback.
                 
                 if (avgScore < 50 || avgDurationHours < 4) {
                     insights = "Warning: Your sleep health is at risk."
                     recommendations = """
                        - **Warning**: Your sleep duration or quality is critically low.
                        - Prioritize sleep as a key part of your health.
                        - Consult a doctor if you have chronic sleep issues.
                     """.trimIndent()
                 } else {
                     // Fallback for mixed cases (e.g. good score but short duration, or long duration but poor score)
                     insights = "Your sleep pattern varies."
                     recommendations = """
                        - Aim for 7-9 hours of sleep.
                        - Focus on improving sleep continuity.
                        - Ensure your sleep environment is dark and quiet.
                     """.trimIndent()
                 }
            }
            
            val analysis = SleepAnalysis(
                insights = insights,
                recommendations = recommendations
            )
            cachedAnalysis = analysis
            Result.success(analysis)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun formatDataForPrompt(sleepData: List<SleepRecordEntity>, moodData: List<MoodRecordEntity>): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val stringBuilder = StringBuilder()

        stringBuilder.append("\n--- Catatan Tidur ---\n")
        sleepData.forEach { sleep ->
            val date = dateFormat.format(Date(sleep.endTimeMillis))
            val durationHours = TimeUnit.MILLISECONDS.toHours(sleep.endTimeMillis - sleep.startTimeMillis)
            stringBuilder.append("- Tanggal: $date, Durasi: ${durationHours} jam, Kualitas: ${sleep.sleepQuality}, Skor: ${sleep.sleepScore}/100\n")
        }

        if (moodData.isNotEmpty()) {
            stringBuilder.append("\n--- Catatan Mood ---\n")
            moodData.forEach { mood ->
                val date = dateFormat.format(Date(mood.timestampMillis))
                stringBuilder.append("- Tanggal: $date, Level Mood: ${mood.moodLevel}/5, Catatan: ${mood.note ?: "-"}\n")
            }
        }
        return stringBuilder.toString()
    }
    
    // ... (kode otentikasi yang sudah ada)

    // Firebase Authentication operations
    suspend fun registerWithFirebase(email: String, password: String, fullName: String): Result<String> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user

            if (user != null) {
                // Save user profile to Firestore
                val userProfile = hashMapOf(
                    "uid" to user.uid,
                    "fullName" to fullName,
                    "email" to email,
                    "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
                firestore.collection("users").document(user.uid).set(userProfile).await()

                // Send verification email
                user.sendEmailVerification().await()

                // Sync with local DB and get the correct local user entity
                val localUser = getOrCreateLocalUser(user, fullName)

                // Save session with the correct local user ID
                userPreferences.saveUserSession(
                    userId = localUser.id,
                    username = localUser.username,
                    fullName = localUser.fullName
                )
                Result.success(user.uid)
            } else {
                Result.failure(Exception("Failed to create user"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginWithFirebase(email: String, password: String): Result<String> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val user = result.user

            if (user != null) {
                val localUser = getOrCreateLocalUser(user)
                userPreferences.saveUserSession(localUser.id, localUser.username, localUser.fullName)
                Result.success(user.uid)
            } else {
                Result.failure(Exception("Login failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginWithGoogle(idToken: String): Result<String> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = firebaseAuth.signInWithCredential(credential).await()
            val user = result.user

            if (user != null) {
                val localUser = getOrCreateLocalUser(user)
                userPreferences.saveUserSession(localUser.id, localUser.username, localUser.fullName)
                Result.success(user.uid)
            } else {
                Result.failure(Exception("Google Sign-In failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        firebaseAuth.signOut()
        userPreferences.clearSession()
    }

    fun getCurrentUserId(): Long {
        return userPreferences.getUserId()
    }

    fun getCurrentUsername(): String {
        return userPreferences.getUsername()
    }

    fun getCurrentFullName(): String {
        return userPreferences.getFullName()
    }

    fun isLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    suspend fun insertSleep(record: SleepRecordEntity): Result<Unit> {
        return try {
            val currentUser = firebaseAuth.currentUser ?: return Result.failure(Exception("User not logged in"))

            // 1. Validate locally first
            val calendar = Calendar.getInstance().apply {
                timeInMillis = record.endTimeMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startOfDay = calendar.timeInMillis
            calendar.add(Calendar.DAY_OF_MONTH, 1)
            val endOfDay = calendar.timeInMillis

            val existingRecord = sleepDao.getSleepRecordForDate(record.userId, startOfDay, endOfDay)
            if (existingRecord != null) {
                return Result.failure(Exception("Anda sudah mengisi sleep record hari ini. Lakukan kebesokan harinya."))
            }

            // 2. Prepare clean data for Firestore
            val sleepDataForFirestore = hashMapOf(
                "startTimeMillis" to record.startTimeMillis,
                "endTimeMillis" to record.endTimeMillis,
                "sleepQuality" to record.sleepQuality,
                "moodLevel" to record.moodLevel,
                "sleepScore" to record.sleepScore,
                "note" to record.note,
                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )

            // 3. Save to Firestore and get the document ID
            val documentReference = firestore.collection("users").document(currentUser.uid)
                .collection("sleep_records").add(sleepDataForFirestore).await()

            // 4. Save to local DB with the Firestore ID
            val recordWithFirestoreId = record.copy(firestoreId = documentReference.id)
            sleepDao.insert(recordWithFirestoreId)
            
            // Invalidate cache
            cachedAnalysis = null

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun seedDummyData(): Result<Unit> {
        return try {
            // 1. Create dummy user
            val dummyEmail = "tester@serenitics.app"
            val dummyPassword = "password123"
            val authResult = firebaseAuth.createUserWithEmailAndPassword(dummyEmail, dummyPassword).await()
            val firebaseUser = authResult.user ?: return Result.failure(Exception("Failed to create dummy user"))

            // 2. Save dummy user profile to Firestore
            val userProfile = hashMapOf(
                "uid" to firebaseUser.uid,
                "fullName" to "Tester Account",
                "email" to dummyEmail,
                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            firestore.collection("users").document(firebaseUser.uid).set(userProfile).await()
            
            // 3. Get local user to get local userId
            val localUser = getOrCreateLocalUser(firebaseUser, "Tester Account")

            // 4. Generate and save 5 dummy sleep records
            for (i in 1..5) {
                val calendar = Calendar.getInstance()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                
                val endMillis = calendar.timeInMillis
                
                calendar.add(Calendar.HOUR, -(6..9).random()) // sleep duration between 6 to 9 hours
                calendar.add(Calendar.MINUTE, -(0..59).random())
                val startMillis = calendar.timeInMillis
                
                val quality = listOf("Tidur Nyenyak", "Tidur Kurang Nyenyak", "Tidur Tidak Nyenyak").random()
                val mood = (1..5).random()
                val score = (60..95).random()
                
                val record = SleepRecordEntity(
                    userId = localUser.id,
                    startTimeMillis = startMillis,
                    endTimeMillis = endMillis,
                    sleepQuality = quality,
                    moodLevel = mood,
                    sleepScore = score,
                    note = "Dummy data entry #$i"
                )

                val sleepDataForFirestore = hashMapOf(
                    "startTimeMillis" to record.startTimeMillis,
                    "endTimeMillis" to record.endTimeMillis,
                    "sleepQuality" to record.sleepQuality,
                    "moodLevel" to record.moodLevel,
                    "sleepScore" to record.sleepScore,
                    "note" to record.note,
                    "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )

                val documentReference = firestore.collection("users").document(firebaseUser.uid)
                    .collection("sleep_records").add(sleepDataForFirestore).await()
                
                val recordWithFirestoreId = record.copy(firestoreId = documentReference.id)
                sleepDao.insert(recordWithFirestoreId)
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateSleep(record: SleepRecordEntity) {
        // You might want to update this to also update Firestore
        sleepDao.insert(record) // Using insert with REPLACE strategy
        cachedAnalysis = null
    }

    suspend fun deleteSleep(record: SleepRecordEntity): Result<Unit> {
        return try {
            val currentUser = firebaseAuth.currentUser ?: return Result.failure(Exception("User not logged in"))

            // 1. Delete from Firestore if firestoreId exists
            if (record.firestoreId != null) {
                firestore.collection("users").document(currentUser.uid)
                    .collection("sleep_records").document(record.firestoreId).delete().await()
            }

            // 2. Delete from local DB
            sleepDao.deleteById(record.id)
            cachedAnalysis = null
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeLastSleep(userId: Long): Flow<SleepRecordEntity?> =
        sleepDao.observeLastSleep(userId)

    fun observeSleepRecords(userId: Long): Flow<List<SleepRecordEntity>> =
        sleepDao.observeAllSleepRecords(userId)

    fun observeSleepsInRange(userId: Long, fromMillis: Long, toMillis: Long): Flow<List<SleepRecordEntity>> =
        sleepDao.observeSleepsInRange(userId, fromMillis, toMillis)
        
    fun observeMoodsInRange(userId: Long, fromMillis: Long, toMillis: Long): Flow<List<MoodRecordEntity>> =
        moodDao.observeMoodsInRange(userId, fromMillis, toMillis)

    suspend fun getRecentSleepRecords(userId: Long, sinceMillis: Long): List<SleepRecordEntity> =
        sleepDao.getRecentSleepRecords(userId, sinceMillis)

    suspend fun getRecentMoodRecords(userId: Long, sinceMillis: Long): List<MoodRecordEntity> =
        moodDao.getRecentMoodRecords(userId, sinceMillis)

    companion object {
        @Volatile
        private var INSTANCE: SereniticsRepository? = null

        fun getInstance(context: Context): SereniticsRepository {
            return INSTANCE ?: synchronized(this) {
                val db = SereniticsDatabase.getInstance(context)
                val prefs = UserPreferences(context)
                val auth = Firebase.auth
                val firestore = Firebase.firestore
                
                // Inisialisasi Generative Model
                val generativeModel = GenerativeModel(
                    modelName = "gemini-pro", // Reverted to the stable model name
                    apiKey = BuildConfig.GEMINI_API_KEY
                )

                val instance = SereniticsRepository(
                    userDao = db.userDao(),
                    sleepDao = db.sleepDao(),
                    moodDao = db.moodDao(),
                    userPreferences = prefs,
                    firebaseAuth = auth,
                    generativeModel = generativeModel,
                    firestore = firestore
                )
                INSTANCE = instance
                instance
            }
        }
    }
}