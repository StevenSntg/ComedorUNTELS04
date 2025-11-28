package pe.edu.untels.comedoruntels04.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import pe.edu.untels.comedoruntels04.R
import pe.edu.untels.comedoruntels04.SettingsActivity

/**
 * Gestor de feedback de sonido y vibración
 * SEMANA 9: Hardware, sonido y manejo de GPS
 */
class FeedbackManager(private val context: Context) {

    private var soundPool: SoundPool? = null
    private var vibrator: Vibrator? = null

    // IDs de sonidos (se cargarían desde archivos de audio)
    private var successSoundId: Int = 0
    private var errorSoundId: Int = 0
    private var clickSoundId: Int = 0

    companion object {
        // Patrones de vibración (en milisegundos)
        private val SUCCESS_PATTERN = longArrayOf(0, 100, 50, 100)
        private val ERROR_PATTERN = longArrayOf(0, 200, 100, 200, 100, 200)
        private val CLICK_PATTERN = longArrayOf(0, 50)
        private val WARNING_PATTERN = longArrayOf(0, 100, 50, 100, 50, 100)
    }

    init {
        initializeSoundPool()
        initializeVibrator()
    }

    private fun initializeSoundPool() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(audioAttributes)
            .build()

        // Cargar sonidos desde res/raw
        try {
            successSoundId = soundPool?.load(context, R.raw.mixkitaggressivebeastroar13, 1) ?: 0
            errorSoundId = soundPool?.load(context, R.raw.mixkitairzoomvacuum2608, 1) ?: 0
            clickSoundId = soundPool?.load(context, R.raw.mixkitfastwhooshtransition1490, 1) ?: 0
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun initializeVibrator() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    /**
     * Reproduce feedback de éxito (sonido + vibración)
     */
    fun playSuccess() {
        if (SettingsActivity.isSoundEnabled(context)) {
            soundPool?.play(successSoundId, 1f, 1f, 1, 0, 1f)
        }

        if (SettingsActivity.isVibrationEnabled(context)) {
            vibratePattern(SUCCESS_PATTERN)
        }
    }

    /**
     * Reproduce feedback de error (sonido + vibración)
     */
    fun playError() {
        if (SettingsActivity.isSoundEnabled(context)) {
            soundPool?.play(errorSoundId, 1f, 1f, 1, 0, 1f)
        }

        if (SettingsActivity.isVibrationEnabled(context)) {
            vibratePattern(ERROR_PATTERN)
        }
    }

    /**
     * Reproduce feedback de click (vibración suave)
     */
    fun playClick() {
        if (SettingsActivity.isSoundEnabled(context)) {
            soundPool?.play(clickSoundId, 0.5f, 0.5f, 1, 0, 1f)
        }

        if (SettingsActivity.isVibrationEnabled(context)) {
            vibratePattern(CLICK_PATTERN)
        }
    }

    /**
     * Reproduce feedback de advertencia
     */
    fun playWarning() {
        if (SettingsActivity.isSoundEnabled(context)) {
            soundPool?.play(errorSoundId, 0.8f, 0.8f, 1, 0, 1f)
        }

        if (SettingsActivity.isVibrationEnabled(context)) {
            vibratePattern(WARNING_PATTERN)
        }
    }

    /**
     * Vibra con un patrón específico
     */
    private fun vibratePattern(pattern: LongArray) {
        vibrator?.let { vib ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(
                    VibrationEffect.createWaveform(pattern, -1)
                )
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(pattern, -1)
            }
        }
    }

    /**
     * Vibra una sola vez con duración específica
     */
    fun vibrateOnce(durationMs: Long) {
        if (!SettingsActivity.isVibrationEnabled(context)) return

        vibrator?.let { vib ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(
                    VibrationEffect.createOneShot(
                        durationMs,
                        VibrationEffect.DEFAULT_AMPLITUDE
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        }
    }

    /**
     * Cancela cualquier vibración en curso
     */
    fun cancelVibration() {
        vibrator?.cancel()
    }

    /**
     * Libera recursos
     */
    fun release() {
        soundPool?.release()
        soundPool = null
        cancelVibration()
    }
}

/**
 * Tipos de feedback disponibles
 */
enum class FeedbackType {
    SUCCESS,
    ERROR,
    CLICK,
    WARNING
}
