package com.hiraganadojo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT,
            ),
        )
        val store = HistoryStore(applicationContext)
        setContent {
            HiraganaDojoTheme { DojoApp(store) }
        }
    }
}

sealed interface Screen {
    data object Home : Screen
    data object Practice : Screen
    data class Result(val session: Session, val isBest: Boolean) : Screen
}

@Composable
fun DojoApp(store: HistoryStore) {
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var history by remember { mutableStateOf(store.load()) }
    var boxes by remember { mutableStateOf(store.loadBoxes()) }
    var includeVoiced by remember { mutableStateOf(store.includeVoiced) }

    Box(Modifier.fillMaxSize().washiBackground()) {
        // Seigaiha waves along the bottom of every screen
        Box(
            Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.BottomCenter)
                .seigaiha(lineColor = Ai.copy(alpha = 0.16f), fillColor = WashiDeep)
        )

        AnimatedContent(
            targetState = screen,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screen",
            modifier = Modifier.fillMaxSize().systemBarsPadding().imePadding(),
        ) { s ->
            when (s) {
                Screen.Home -> HomeScreen(
                    history = history,
                    boxes = boxes,
                    includeVoiced = includeVoiced,
                    onToggleVoiced = {
                        includeVoiced = it
                        store.includeVoiced = it
                    },
                    onStart = { screen = Screen.Practice },
                    onClearHistory = {
                        store.clear()
                        boxes = emptyMap()
                        history = emptyList()
                    },
                )

                Screen.Practice -> PracticeScreen(
                    store = store,
                    includeVoiced = includeVoiced,
                    onStop = { correct, wrong, durationMs ->
                        boxes = store.loadBoxes()
                        if (correct + wrong == 0) {
                            screen = Screen.Home // nothing answered: nothing to save
                        } else {
                            val session = Session(System.currentTimeMillis(), correct, wrong, durationMs)
                            val previousBest = history.maxOfOrNull { it.score } ?: -1.0
                            history = store.add(session)
                            screen = Screen.Result(session, session.score > previousBest)
                        }
                    },
                )

                is Screen.Result -> ResultScreen(
                    session = s.session,
                    isBest = s.isBest,
                    onAgain = { screen = Screen.Practice },
                    onHome = { screen = Screen.Home },
                )
            }
        }
    }
}
