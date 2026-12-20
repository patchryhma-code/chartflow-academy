package com.example.ui.components

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.QuizCheckpoint
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.MonoValueStyle
import com.example.ui.theme.Sky400
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import kotlinx.coroutines.delay

class YouTubeJsBridge(
    private val onTimeUpdate: (Int) -> Unit,
    private val onPlayerError: () -> Unit,
    private val onPlayerReady: () -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun postTime(seconds: Int) {
        mainHandler.post { onTimeUpdate(seconds) }
    }

    @JavascriptInterface
    fun postError() {
        mainHandler.post { onPlayerError() }
    }

    @JavascriptInterface
    fun postReady() {
        mainHandler.post { onPlayerReady() }
    }
}

fun formatSeconds(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeQuizPlayer(
    videoId: String,
    lessonTitle: String,
    checkpoints: List<QuizCheckpoint>,
    triggeredCheckpointIds: Set<String>,
    isQuizOverlayOpen: Boolean,
    resumeSignal: Int,
    usePreviewFallback: Boolean,
    onToggleFallback: (Boolean) -> Unit,
    onCheckpointTriggered: (QuizCheckpoint) -> Unit,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isPlayerError by remember(videoId) { mutableStateOf(false) }
    var isSimulatedPlaying by remember(videoId) { mutableStateOf(false) }
    var currentSeconds by remember(videoId) { mutableFloatStateOf(0f) }

    val latestCheckpoints by rememberUpdatedState(checkpoints)
    val latestTriggered by rememberUpdatedState(triggeredCheckpointIds)
    val latestQuizOpen by rememberUpdatedState(isQuizOverlayOpen)
    val latestOnCheckpoint by rememberUpdatedState(onCheckpointTriggered)

    val maxPreviewSeconds = remember(checkpoints) {
        maxOf(60, (checkpoints.maxOfOrNull { it.timestampSeconds } ?: 45) + 15)
    }

    val showingFallback = usePreviewFallback || isPlayerError

    fun checkTimeForQuiz(sec: Int) {
        if (latestQuizOpen) return
        val hit = latestCheckpoints.firstOrNull { cp ->
            cp.id !in latestTriggered && sec >= cp.timestampSeconds && sec <= cp.timestampSeconds + 2
        }
        if (hit != null) {
            isSimulatedPlaying = false
            webViewRef?.evaluateJavascript("if (window.pauseYt) window.pauseYt();", null)
            latestOnCheckpoint(hit)
        }
    }

    // Pause video whenever quiz overlay opens
    LaunchedEffect(isQuizOverlayOpen) {
        if (isQuizOverlayOpen) {
            isSimulatedPlaying = false
            webViewRef?.evaluateJavascript("if (window.pauseYt) window.pauseYt();", null)
        }
    }

    // Resume video when quiz overlay closes via Resume button
    LaunchedEffect(resumeSignal) {
        if (resumeSignal > 0) {
            if (showingFallback) {
                isSimulatedPlaying = true
            } else {
                webViewRef?.evaluateJavascript("if (window.playYt) window.playYt();", null)
            }
        }
    }

    // Simulated timeline timer for offline/fallback preview mode so auto-pause quiz works anywhere
    LaunchedEffect(showingFallback, isSimulatedPlaying, isQuizOverlayOpen) {
        while (showingFallback && isSimulatedPlaying && !isQuizOverlayOpen) {
            delay(500L)
            currentSeconds = (currentSeconds + 0.5f).coerceAtMost(maxPreviewSeconds.toFloat())
            checkTimeForQuiz(currentSeconds.toInt())
            if (currentSeconds >= maxPreviewSeconds.toFloat()) {
                isSimulatedPlaying = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
                .background(Slate950)
        ) {
            if (!showingFallback) {
                val safeId = remember(videoId) {
                    videoId.replace(Regex("[^A-Za-z0-9_-]"), "").ifEmpty { "p7HKvqRI_Bo" }
                }
                val htmlContent = remember(safeId) { buildYouTubeIFrameHtml(safeId) }

                AndroidView(
                    factory = { context ->
                        WebView(context).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            setBackgroundColor(android.graphics.Color.parseColor("#090E1A"))
                            webChromeClient = WebChromeClient()
                            webViewClient = object : WebViewClient() {
                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        isPlayerError = true
                                    }
                                }
                            }
                            addJavascriptInterface(
                                YouTubeJsBridge(
                                    onTimeUpdate = { sec ->
                                        currentSeconds = sec.toFloat()
                                        checkTimeForQuiz(sec)
                                    },
                                    onPlayerError = { isPlayerError = true },
                                    onPlayerReady = { /* Player initialized */ }
                                ),
                                "AndroidBridge"
                            )
                            loadDataWithBaseURL(
                                "https://www.youtube-nocookie.com",
                                htmlContent,
                                "text/html",
                                "utf-8",
                                null
                            )
                            webViewRef = this
                        }
                    },
                    update = { view ->
                        if (view.tag != safeId) {
                            view.tag = safeId
                            isPlayerError = false
                            view.loadDataWithBaseURL(
                                "https://www.youtube-nocookie.com",
                                htmlContent,
                                "text/html",
                                "utf-8",
                                null
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Sleek interactive preview player fallback
                Image(
                    painter = painterResource(id = R.drawable.img_lesson_preview),
                    contentDescription = lessonTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Slate950.copy(alpha = 0.55f),
                                    Slate950.copy(alpha = 0.35f),
                                    Slate950.copy(alpha = 0.90f)
                                )
                            )
                        )
                )

                // Top status pill
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AccentPill(
                        text = if (isPlayerError) "Offline Preview Mode" else "Interactive Timeline Preview",
                        accentColor = Sky400,
                        containerColor = Slate950.copy(alpha = 0.8f)
                    )
                }

                // Center Play/Pause Button
                Surface(
                    shape = CircleShape,
                    color = Emerald500.copy(alpha = 0.95f),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(62.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (currentSeconds >= maxPreviewSeconds) currentSeconds = 0f
                            isSimulatedPlaying = !isSimulatedPlaying
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("preview_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isSimulatedPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isSimulatedPlaying) "Pause preview" else "Play preview",
                            tint = Slate950,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                // Bottom scrubber with checkpoint indicator
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Slider(
                        value = currentSeconds,
                        onValueChange = { newVal ->
                            currentSeconds = newVal
                        },
                        onValueChangeFinished = {
                            checkTimeForQuiz(currentSeconds.toInt())
                        },
                        valueRange = 0f..maxPreviewSeconds.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = Emerald400,
                            activeTrackColor = Emerald500,
                            inactiveTrackColor = Slate700
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${formatSeconds(currentSeconds.toInt())} / ${formatSeconds(maxPreviewSeconds)}",
                            style = MonoValueStyle.copy(color = Slate50)
                        )
                        if (checkpoints.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Quiz,
                                    contentDescription = null,
                                    tint = Amber500,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Quiz at ${checkpoints.joinToString(", ") { formatSeconds(it.timestampSeconds) }}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Amber500,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Player source switch bar (real YouTube IFrame vs Preview Timeline)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.OndemandVideo,
                    contentDescription = null,
                    tint = Slate400,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Video ID: $videoId",
                    style = MonoValueStyle.copy(color = Slate400)
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Slate900,
                onClick = {
                    isPlayerError = false
                    onToggleFallback(!showingFallback)
                },
                modifier = Modifier.testTag("toggle_player_mode_button")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (showingFallback) "Use YouTube Embed" else "Use Preview Player",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Sky400,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}

private fun buildYouTubeIFrameHtml(videoId: String): String {
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
          <style>
            html, body, #player {
              margin: 0; padding: 0; width: 100%; height: 100%;
              background: #090E1A; overflow: hidden;
            }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <script>
            var tag = document.createElement('script');
            tag.src = "https://www.youtube.com/iframe_api";
            var firstScriptTag = document.getElementsByTagName('script')[0];
            firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

            var player;
            var timer = null;

            function onYouTubeIframeAPIReady() {
              try {
                player = new YT.Player('player', {
                  height: '100%',
                  width: '100%',
                  videoId: '$videoId',
                  playerVars: {
                    'playsinline': 1,
                    'rel': 0,
                    'modestbranding': 1,
                    'enablejsapi': 1
                  },
                  events: {
                    'onReady': onPlayerReady,
                    'onStateChange': onPlayerStateChange,
                    'onError': onPlayerError
                  }
                });
              } catch (e) {
                if (window.AndroidBridge) AndroidBridge.postError();
              }
            }

            function onPlayerReady(event) {
              if (window.AndroidBridge) AndroidBridge.postReady();
            }

            function onPlayerStateChange(event) {
              if (event.data === YT.PlayerState.PLAYING) {
                if (timer) clearInterval(timer);
                timer = setInterval(function() {
                  if (player && player.getCurrentTime && window.AndroidBridge) {
                    var t = Math.floor(player.getCurrentTime());
                    AndroidBridge.postTime(t);
                  }
                }, 500);
              } else {
                if (timer) {
                  clearInterval(timer);
                  timer = null;
                }
              }
            }

            function onPlayerError(event) {
              if (window.AndroidBridge) AndroidBridge.postError();
            }

            window.pauseYt = function() {
              if (player && player.pauseVideo) player.pauseVideo();
            };

            window.playYt = function() {
              if (player && player.playVideo) player.playVideo();
            };
          </script>
        </body>
        </html>
    """.trimIndent()
}
