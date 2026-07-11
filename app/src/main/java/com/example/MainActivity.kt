package com.example

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.data.AppDatabase
import com.example.data.repository.AppRepository
import com.example.ui.screens.MainDashboard
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AgentStatus
import com.example.ui.viewmodel.CustomsViewModel
import com.example.ui.viewmodel.CustomsViewModelFactory
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {

    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null

    // Permission tracking state
    private var hasMicPermission by mutableStateOf(false)

    // Lazy load Room database components
    private val database by lazy { AppDatabase.getDatabase(this) }
    private val repository by lazy {
        AppRepository(
            chatMessageDao = database.chatMessageDao(),
            calculationDao = database.calculationDao(),
            quizDao = database.quizDao()
        )
    }

    private val viewModel: CustomsViewModel by viewModels {
        CustomsViewModelFactory(application, repository)
    }

    // Permission Request Launcher
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasMicPermission = isGranted
        if (isGranted) {
            Toast.makeText(this, "Microphone access granted.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Speech recognition requires microphone permission.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        checkMicrophonePermission()
        initTextToSpeech()
        initSpeechRecognizer()

        // Bind ViewModel speaker flows
        lifecycleScope.launch {
            viewModel.speechTrigger.collectLatest { textToSpeak ->
                speakText(textToSpeak)
            }
        }

        setContent {
            MyApplicationTheme {
                MainDashboard(
                    viewModel = viewModel,
                    hasMicPermission = hasMicPermission,
                    onRequestMicPermission = { requestMicrophonePermission() },
                    onStartListening = { startSpeechListening() },
                    onStopListening = { stopSpeechListening() },
                    onOpenUrl = { url -> openWebPage(url) },
                    onDialPhone = { phone -> dialPhoneNumber(phone) },
                    onSendEmail = { email -> sendEmail(email) }
                )
            }
        }
    }

    private fun checkMicrophonePermission() {
        hasMicPermission = ContextCompat.checkSelfPermission(
            this,
            android.Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestMicrophonePermission() {
        requestPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
    }

    private fun initTextToSpeech() {
        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Default to English locale
                textToSpeech?.language = Locale.US
            }
        }
    }

    private fun initSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        viewModel.setAgentStatus(AgentStatus.LISTENING)
                    }

                    override fun onBeginningOfSpeech() {}

                    override fun onRmsChanged(rmsdB: Float) {}

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        viewModel.setAgentStatus(AgentStatus.THINKING)
                    }

                    override fun onError(error: Int) {
                        viewModel.setAgentStatus(AgentStatus.IDLE)
                        // Log or fallback
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull()
                        if (!text.isNullOrEmpty()) {
                            viewModel.sendMessage(text)
                        } else {
                            viewModel.setAgentStatus(AgentStatus.IDLE)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {}

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }
        }
    }

    private fun startSpeechListening() {
        if (!hasMicPermission) return

        val language = viewModel.activeLanguage.value
        val langCode = when (language) {
            "Amharic" -> "am-ET"
            "Wolaytaighna" -> "am-ET" // Fallback language code
            else -> "en-US"
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, langCode)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, langCode)
            putExtra(RecognizerIntent.EXTRA_SUPPORTED_LANGUAGES, langCode)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, langCode)
        }

        try {
            speechRecognizer?.startListening(intent)
            viewModel.setAgentStatus(AgentStatus.LISTENING)
        } catch (e: Exception) {
            viewModel.setAgentStatus(AgentStatus.IDLE)
            Toast.makeText(this, "Speech recognizer failed to start.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun stopSpeechListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (e: Exception) {
            // Safe ignore
        }
    }

    private fun speakText(text: String) {
        val language = viewModel.activeLanguage.value
        
        // Setup proper locales
        val amharicLocale = Locale("am", "ET")
        textToSpeech?.language = if (language == "Amharic") amharicLocale else Locale.US

        // Clean formatting for natural TTS speech output
        val cleanedText = text
            .replace("*", "")
            .replace("#", "")
            .replace("_", "")
            .take(300) // Keep verbalizations concise for better UX

        textToSpeech?.speak(cleanedText, TextToSpeech.QUEUE_FLUSH, null, "customs_tts_id")
    }

    // --- Direct Intents ---

    private fun openWebPage(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to open link.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun dialPhoneNumber(phoneNumber: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to launch dialer.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendEmail(emailAddress: String) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$emailAddress")
                putExtra(Intent.EXTRA_SUBJECT, "Inquiry: Capacity Building Department")
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to launch email composer.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer?.destroy()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
    }
}
