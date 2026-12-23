package uz.sozlab.vocab.core.data.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import uz.sozlab.vocab.core.domain.model.TtsAccent
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PronunciationPlayer @Inject constructor(
    @ApplicationContext private val context: Context
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private val _isAvailable = MutableStateFlow(false)
    val isAvailable: StateFlow<Boolean> = _isAvailable.asStateFlow()

    @Synchronized
    private fun ensureInitialized() {
        if (tts == null) {
            tts = TextToSpeech(context, this)
        }
    }

    override fun onInit(status: Int) {
        _isAvailable.value = status == TextToSpeech.SUCCESS
    }

    fun speak(
        text: String,
        accent: TtsAccent = TtsAccent.US,
        speed: Float = 1.0f
    ) {
        if (text.isBlank()) return
        ensureInitialized()
        val engine = tts ?: return
        if (!_isAvailable.value) return

        val locale = when (accent) {
            TtsAccent.US -> Locale.US
            TtsAccent.UK -> Locale.UK
        }
        val langResult = engine.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.ENGLISH)
        }
        engine.setSpeechRate(speed.coerceIn(0.5f, 1.5f))
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sozlab_${System.currentTimeMillis()}")
    }

    fun warmUp() {
        ensureInitialized()
    }

    fun stop() {
        tts?.stop()
    }
}
