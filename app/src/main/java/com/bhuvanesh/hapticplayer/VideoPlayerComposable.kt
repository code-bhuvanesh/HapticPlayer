package com.bhuvanesh.hapticplayer

import android.net.Uri
import android.util.Log
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.bhuvanesh.hapticplayer.utils.AhapPattern
import com.bhuvanesh.hapticplayer.utils.HapticEvent
import com.bhuvanesh.hapticplayer.utils.HapticUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerComposable() {
    val context = LocalContext.current
    val activity = context as ComponentActivity

    val videoUri = Uri.parse("android.resource://${context.packageName}/${R.raw.f1}")

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUri))
            prepare()
            playWhenReady = true
        }
    }

    var ahapPattern: AhapPattern? = null
    val playedEvents = remember { mutableSetOf<HapticEvent>() }

    LaunchedEffect(Unit) {
        activity.lifecycleScope.launch {
            ahapPattern = HapticUtils.fetchAndParseAhap(HapticUtils.AHAP_URL)
        }
    }

    LaunchedEffect(exoPlayer) {
        while (true) {
            val currentPosition = exoPlayer.currentPosition
            Log.d("VideoPlayer", "Current time: ${currentPosition}ms")

            ahapPattern?.let { pattern ->
                val eventToPlay = pattern.patternEvents
                    .mapNotNull { it.event }
                    .find { event ->
                        val eventTimeMs = (event.time * 1000).toLong()
                        eventTimeMs in currentPosition..<(currentPosition + 100) && !playedEvents.contains(event)
                    }

                eventToPlay?.let {
                    HapticUtils.playHapticEvent(context, it)
                    playedEvents.add(it)
                }
            }

            delay(10L) // Check every 10ms for more precise haptic feedback
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = true // Show the controls
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            }
        },
        modifier = Modifier.fillMaxSize().background(Color.Black)
    )
}