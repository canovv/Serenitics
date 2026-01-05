package com.Srenitics.projectpab.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import com.Srenitics.projectpab.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val isError: Boolean = false
)

class ChatViewModel : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    // Read API key from BuildConfig (configured in local.properties)
    private val apiKey = BuildConfig.GEMINI_API_KEY

    // Initialize Gemini AI model
    // Using gemini-1.5-flash - fast and efficient model for text generation
    // Note: gemini-pro was deprecated in 2025, now using gemini-1.5-flash
    private val generativeModel = GenerativeModel(
        modelName = "gemini-flash-latest",
        apiKey = apiKey,
        generationConfig = generationConfig {
            temperature = 0.7f
            topK = 40
            topP = 0.95f
            maxOutputTokens = 1024
        }
    )

    init {
        // Pesan sambutan awal
        _messages.value = listOf(
            ChatMessage(
                text = "Halo! Saya asisten kesehatan tidur dan mood Anda yang didukung oleh AI 🤖✨\n\nAda yang bisa saya bantu? Tanya apa saja tentang:\n- Tips tidur nyenyak 😴\n- Cara mengatasi insomnia 🌙\n- Mengelola mood dan stres 😌\n- Kebiasaan hidup sehat 🌱",
                isUser = false
            )
        )
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        // 1. Tambahkan pesan user
        val userMessage = ChatMessage(text = text, isUser = true)
        _messages.value = _messages.value + userMessage
        _isLoading.value = true

        viewModelScope.launch {
            try {
                // 2. Panggil Gemini API dengan konteks sistem
                val prompt = """
                    Kamu adalah asisten kesehatan tidur dan mood yang ramah dan helpful.
                    Kamu membantu pengguna untuk: Memberikan tips tidur berkualitas, mengatasi masalah insomnia,
                    menyarankan kebiasaan tidur yang baik, memberikan tips mengelola mood dan mental health,
                    menjelaskan hubungan antara tidur dan kesehatan mental.

                    Instruksi penting:
                    - Jawab dengan bahasa Indonesia yang santai dan ramah
                    - Jawaban singkat dan mudah dipahami (maksimal 3-4 kalimat)
                    - Gunakan emoji yang sesuai untuk membuat percakapan lebih friendly
                    - Jika ditanya di luar topik tidur/mood tetap coba bantu tapi arahkan kembali ke topik utama
                    - Jangan gunakan formatting markdown yang kompleks, cukup plain text dengan emoji

                    Pertanyaan pengguna: $text
                """.trimIndent()

                val response = generativeModel.generateContent(prompt)
                val responseText = response.text ?: "Maaf, saya tidak bisa memproses permintaan Anda saat ini."

                // 3. Tambahkan balasan bot
                val botMessage = ChatMessage(
                    text = responseText,
                    isUser = false
                )
                _messages.value = _messages.value + botMessage

            } catch (e: Exception) {
                // 4. Handle error
                val errorMessage = ChatMessage(
                    text = "Maaf, terjadi kesalahan saat menghubungi AI. Silakan coba lagi. 🙏\n\nError: ${e.message}",
                    isUser = false,
                    isError = true
                )
                _messages.value = _messages.value + errorMessage
            } finally {
                _isLoading.value = false
            }
        }
    }
}
