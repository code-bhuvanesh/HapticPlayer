package com.bhuvanesh.hapticplayer.utils

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

object HapticUtils {

    const val AHAP_URL = "https://raw.githubusercontent.com/thomasdye12/HapticPlayer/refs/heads/master/HapticPlayer/apx_touch_clip_evergreen.ahap"
    private val HTTP_CLIENT = OkHttpClient()
    private val GSON = Gson()

    suspend fun fetchAndParseAhap(urlString: String): AhapPattern? = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(urlString).build()
        try {
            HTTP_CLIENT.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e("HapticUtils", "Failed to fetch AHAP. Code: ${response.code}")
                    return@withContext null
                }
                val jsonString = response.body?.string() ?: return@withContext null
                GSON.fromJson(jsonString, AhapPattern::class.java)
            }
        } catch (e: Exception) {
            Log.e("HapticUtils", "Error during fetch/parse: ${e.message}")
            null
        }
    }

    @Suppress("DEPRECATION")
    fun playHapticEvent(context: Context, event: HapticEvent) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val vibrator = context.getSystemService(Vibrator::class.java)

        val durationMs = when (event.eventType) {
            "HapticTransient" -> 50L // A short, sharp vibration for transient events
            "HapticContinuous" -> (event.eventDuration * 1000).toLong()
            else -> 0L
        }

        if (durationMs <= 0) return

        val intensity = event.eventParameters.find { it.parameterID == "HapticIntensity" }?.parameterValue ?: 0.5
        val amplitude = (intensity.coerceIn(0.0, 1.0) * 255).toInt().coerceIn(1, 255)

        if (amplitude == 0) return

        val effect = VibrationEffect.createOneShot(durationMs, amplitude)
        vibrator.vibrate(effect)
        Log.d("HapticUtils", "Playing one-shot haptic: duration=${durationMs}ms, amplitude=${amplitude}")
    }
}