package com.hiraganadojo

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

// ───────────────────────────── Home ─────────────────────────────

@Composable
fun HomeScreen(
    history: List<Session>,
    boxes: Map<String, Int>,
    includeVoiced: Boolean,
    onToggleVoiced: (Boolean) -> Unit,
    onStart: () -> Unit,
    onClearHistory: () -> Unit,
) {
    var confirmClear by remember { mutableStateOf(false) }
    val best = history.maxByOrNull { it.score }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            "ひらがな道場",
            fontFamily = Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 40.sp,
            color = Sumi,
            letterSpacing = 4.sp,
        )
        Text(
            "HIRAGANA DOJO",
            fontFamily = Serif,
            fontSize = 13.sp,
            color = Shu,
            letterSpacing = 6.sp,
        )
        Spacer(Modifier.height(10.dp))
        Ornament(Modifier.padding(horizontal = 40.dp))
        Spacer(Modifier.height(20.dp))

        // Best rank
        Plaque(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (best != null) {
                    Hanko(best.rank.kanji, 64.dp)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Highest rank", color = SumiSoft, fontSize = 13.sp)
                        Text(
                            "${best.rank.name} · ${best.rank.meaning}",
                            fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Sumi,
                        )
                        Text(
                            "%.1f correct / min · %d sessions".format(best.score, history.size),
                            color = SumiSoft, fontSize = 13.sp,
                        )
                    }
                } else {
                    Hanko("初", 64.dp)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Welcome, student", fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text(
                            "Read each character and type its sound. Earn ranks by correct answers per minute.",
                            color = SumiSoft, fontSize = 13.sp,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Options
        Plaque(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Include ゛ and ゜", fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("が ざ だ ば ぱ rows (ga, ji, be, po…)", color = SumiSoft, fontSize = 13.sp)
                }
                Switch(
                    checked = includeVoiced,
                    onCheckedChange = onToggleVoiced,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = WashiLight,
                        checkedTrackColor = Shu,
                        uncheckedThumbColor = SumiSoft,
                        uncheckedTrackColor = WashiDeep,
                        uncheckedBorderColor = SumiSoft,
                    ),
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Start
        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Shu, contentColor = WashiLight),
        ) {
            Text("始め", fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            Spacer(Modifier.width(12.dp))
            Text("Start", fontFamily = Serif, fontSize = 20.sp, letterSpacing = 2.sp)
        }

        // Characters to review (flashcard boxes 0 and 1)
        val allKana = KanaSet.pool(includeVoiced)
        val weak = allKana.filter { (boxes[it.char] ?: Deck.NEW_BOX) <= 1 }
            .sortedBy { boxes[it.char] ?: Deck.NEW_BOX }
        val mastered = allKana.count { (boxes[it.char] ?: Deck.NEW_BOX) >= Deck.MAX_BOX }
        if (boxes.isNotEmpty()) {
            Spacer(Modifier.height(28.dp))
            Plaque(Modifier.fillMaxWidth()) {
                SectionTitle("復習", "To review")
                Spacer(Modifier.height(10.dp))
                if (weak.isEmpty()) {
                    Text("No weak characters right now. 見事! (Splendid!)", color = Matcha, fontSize = 14.sp)
                } else {
                    Text(
                        weak.joinToString("  ") { it.char },
                        fontFamily = Serif, fontSize = 30.sp, color = Shu, lineHeight = 42.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("These come up more often until you get them right.", color = SumiSoft, fontSize = 13.sp)
                }
                Spacer(Modifier.height(6.dp))
                Text("Mastered: $mastered / ${allKana.size}", color = SumiSoft, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(28.dp))

        // History
        Plaque(Modifier.fillMaxWidth()) {
            SectionTitle("修行の道", "Path of training")
            Spacer(Modifier.height(12.dp))
            HistoryChart(history)
            if (history.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Ornament()
                Spacer(Modifier.height(4.dp))
                history.takeLast(6).reversed().forEach { SessionRow(it) }
                Spacer(Modifier.height(4.dp))
                TextButton(
                    onClick = { confirmClear = true },
                    modifier = Modifier.align(Alignment.End),
                ) { Text("Clear history", color = SumiSoft, fontSize = 13.sp) }
            }
        }
        Spacer(Modifier.height(90.dp)) // room above the waves
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = WashiLight,
            title = { Text("Clear all history?", fontFamily = Serif) },
            text = { Text("Every saved session, your highest rank and your flashcard progress will be erased. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = { confirmClear = false; onClearHistory() }) {
                    Text("Clear", color = Shu)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel", color = Sumi) }
            },
        )
    }
}

@Composable
private fun SessionRow(s: Session) {
    val fmt = remember { SimpleDateFormat("d MMM · HH:mm", Locale.getDefault()) }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Hanko(s.rank.kanji, 34.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(s.rank.name, fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(fmt.format(Date(s.timestamp)), color = SumiSoft, fontSize = 12.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("%.1f /min".format(s.score), fontFamily = Serif, fontWeight = FontWeight.Bold, color = Shu)
            Text("○ ${s.correct}  × ${s.wrong}", color = SumiSoft, fontSize = 12.sp)
        }
    }
}

// ───────────────────────────── Chart ─────────────────────────────

@Composable
fun HistoryChart(history: List<Session>) {
    if (history.isEmpty()) {
        Column(
            Modifier.fillMaxWidth().height(140.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("千里の道も一歩から", fontFamily = Serif, fontSize = 20.sp, color = Sumi)
            Spacer(Modifier.height(6.dp))
            Text(
                "A journey of a thousand miles begins with a single step.\nYour progress will appear here.",
                color = SumiSoft, fontSize = 13.sp, textAlign = TextAlign.Center,
            )
        }
        return
    }

    val points = history.takeLast(30)
    val firstIndex = history.size - points.size + 1
    val measurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontFamily = Serif, fontSize = 11.sp, color = SumiSoft)

    Canvas(Modifier.fillMaxWidth().height(210.dp)) {
        val left = 34.dp.toPx()
        val right = 10.dp.toPx()
        val top = 10.dp.toPx()
        val bottom = 22.dp.toPx()
        val w = size.width - left - right
        val h = size.height - top - bottom
        val maxY = max(points.maxOf { it.score }, 10.0) * 1.15

        fun x(i: Int) = if (points.size == 1) left + w / 2 else left + w * i / (points.size - 1)
        fun y(v: Double) = (top + h - (v / maxY) * h).toFloat()

        // Rank thresholds, labelled with their kanji
        Ranks.all.filter { it.minScore < maxY }.forEach { r ->
            val yy = y(r.minScore)
            drawLine(
                color = Sumi.copy(alpha = if (r.minScore == 0.0) 0.35f else 0.12f),
                start = Offset(left, yy), end = Offset(left + w, yy),
                strokeWidth = 1.dp.toPx(),
                pathEffect = if (r.minScore == 0.0) null else PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
            )
            val label = measurer.measure(r.kanji, labelStyle)
            drawText(label, topLeft = Offset(0f, yy - label.size.height / 2f))
        }

        // Area under the line
        val line = Path()
        points.forEachIndexed { i, s ->
            if (i == 0) line.moveTo(x(i), y(s.score)) else line.lineTo(x(i), y(s.score))
        }
        if (points.size > 1) {
            val area = Path().apply {
                addPath(line)
                lineTo(x(points.lastIndex), top + h)
                lineTo(x(0), top + h)
                close()
            }
            drawPath(area, Brush.verticalGradient(listOf(Shu.copy(alpha = 0.28f), Color.Transparent), top, top + h))
            drawPath(
                line, Shu,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }

        // Points
        points.forEachIndexed { i, s ->
            val isLast = i == points.lastIndex
            val c = Offset(x(i), y(s.score))
            drawCircle(WashiLight, radius = (if (isLast) 7f else 4.5f).dp.toPx(), center = c)
            drawCircle(
                if (isLast) Sumi else Shu,
                radius = (if (isLast) 7f else 4.5f).dp.toPx(), center = c,
                style = Stroke(width = 2.dp.toPx()),
            )
        }

        // X labels: first and last session numbers
        val first = measurer.measure("#$firstIndex", labelStyle)
        drawText(first, topLeft = Offset(x(0) - first.size.width / 2f, top + h + 4.dp.toPx()))
        if (points.size > 1) {
            val last = measurer.measure("#${history.size}", labelStyle)
            drawText(
                last,
                topLeft = Offset(x(points.lastIndex) - last.size.width.toFloat(), top + h + 4.dp.toPx()),
            )
        }
    }
    Text(
        "Correct answers per minute, last ${points.size} sessions",
        color = SumiSoft, fontSize = 12.sp,
        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
    )
}

// ───────────────────────────── Practice ─────────────────────────────

private data class Feedback(val ok: Boolean, val kana: Kana)

@Composable
fun PracticeScreen(
    store: HistoryStore,
    includeVoiced: Boolean,
    onStop: (correct: Int, wrong: Int, durationMs: Long) -> Unit,
) {
    val deck = remember { Deck(store, KanaSet.pool(includeVoiced)) }
    var current by remember { mutableStateOf(deck.next(null)) }
    var answer by remember { mutableStateOf("") }
    var correct by remember { mutableIntStateOf(0) }
    var wrong by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf<Feedback?>(null) }
    val startTime = remember { SystemClock.elapsedRealtime() }
    var now by remember { mutableLongStateOf(startTime) }
    val scope = rememberCoroutineScope()
    val focus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        while (true) {
            now = SystemClock.elapsedRealtime()
            delay(250)
        }
    }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    fun stop() = onStop(correct, wrong, SystemClock.elapsedRealtime() - startTime)
    BackHandler { stop() }

    fun submit() {
        if (feedback != null || answer.isBlank()) return
        val ok = current.accepts(answer)
        if (ok) correct++ else wrong++
        deck.record(current, ok)
        feedback = Feedback(ok, current)
        scope.launch {
            delay(if (ok) 650 else 1700) // a little longer to learn from mistakes
            current = deck.next(current)
            answer = ""
            feedback = null
        }
    }

    val inkColor by animateColorAsState(
        when (feedback?.ok) {
            true -> Matcha
            false -> Shu
            null -> Sumi
        },
        animationSpec = tween(250),
        label = "ink",
    )

    val elapsed = (now - startTime) / 1000
    Column(
        Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Status bar: timer and tallies
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "%02d:%02d".format(elapsed / 60, elapsed % 60),
                fontFamily = Serif, fontSize = 22.sp, color = Sumi, fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.weight(1f))
            Tally("○", correct, Matcha)
            Spacer(Modifier.width(10.dp))
            Tally("×", wrong, Shu)
        }

        Spacer(Modifier.weight(0.6f))

        // The character inside an ensō
        Box(Modifier.size(260.dp), contentAlignment = Alignment.Center) {
            Enso(inkColor, Modifier.fillMaxSize())
            AnimatedContent(
                targetState = current,
                transitionSpec = { (fadeIn(tween(220)) + scaleIn(initialScale = 0.85f)) togetherWith fadeOut(tween(150)) },
                label = "kana",
            ) { k ->
                Text(k.char, fontFamily = Serif, fontSize = 120.sp, color = inkColor, lineHeight = 130.sp)
            }
        }

        // Feedback line (fixed height so nothing jumps)
        Box(Modifier.height(64.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val f = feedback
            if (f != null) {
                if (f.ok) {
                    Text(
                        "✔️ Correct",
                        fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Matcha,
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "❌ Wrong",
                            fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Shu,
                        )
                        Text(
                            "${f.kana.char} is “${f.kana.romaji}”",
                            fontFamily = Serif, fontSize = 16.sp, color = Sumi,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.weight(0.4f))

        OutlinedTextField(
            value = answer,
            onValueChange = { v ->
                if (feedback == null) answer = v.filter { it.isLetter() }.lowercase().take(4)
            },
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
            singleLine = true,
            placeholder = { Text("Type the sound… (e.g. me)", color = SumiSoft.copy(alpha = 0.7f)) },
            textStyle = TextStyle(fontFamily = Serif, fontSize = 24.sp, textAlign = TextAlign.Center, color = Sumi),
            shape = RoundedCornerShape(6.dp),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Shu,
                unfocusedBorderColor = Kin,
                cursorColor = Shu,
                focusedContainerColor = WashiLight,
                unfocusedContainerColor = WashiLight,
            ),
        )

        Spacer(Modifier.height(14.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { stop() },
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(6.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Sumi),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Sumi),
            ) {
                Text("止め  Stop", fontFamily = Serif, fontSize = 17.sp)
            }
            Button(
                onClick = { submit() },
                enabled = feedback == null && answer.isNotBlank(),
                modifier = Modifier.weight(1.4f).height(56.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Shu,
                    contentColor = WashiLight,
                    disabledContainerColor = Shu.copy(alpha = 0.35f),
                    disabledContentColor = WashiLight,
                ),
            ) {
                Text("OK", fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 20.sp, letterSpacing = 2.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun Tally(mark: String, count: Int, color: Color) {
    Row(
        Modifier
            .background(WashiLight, RoundedCornerShape(50))
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(mark, color = color, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.width(6.dp))
        Text("$count", fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Sumi)
    }
}

// ───────────────────────────── Result ─────────────────────────────

@Composable
fun ResultScreen(
    session: Session,
    isBest: Boolean,
    onAgain: () -> Unit,
    onHome: () -> Unit,
) {
    BackHandler { onHome() }
    val rank = session.rank
    val next = Ranks.next(rank)
    val secs = session.durationMs / 1000

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(16.dp))
        Text("結果", fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 34.sp, letterSpacing = 6.sp)
        Text("RESULT", fontFamily = Serif, color = Shu, fontSize = 13.sp, letterSpacing = 6.sp)
        Spacer(Modifier.height(10.dp))
        Ornament(Modifier.padding(horizontal = 40.dp))
        Spacer(Modifier.height(28.dp))

        Hanko(rank.kanji, 120.dp)
        Spacer(Modifier.height(16.dp))
        Text(rank.name, fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 30.sp)
        Text(rank.meaning, color = SumiSoft, fontSize = 16.sp)
        if (isBest) {
            Spacer(Modifier.height(10.dp))
            Text(
                "★ New personal best ★",
                color = Kin, fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 16.sp,
            )
        }

        Spacer(Modifier.height(24.dp))
        Plaque(Modifier.fillMaxWidth()) {
            Stat("Correct per minute", "%.1f".format(session.score), Shu)
            Stat("Correct", "${session.correct}", Matcha)
            Stat("Wrong", "${session.wrong}", Shu)
            Stat("Accuracy", "%.0f%%".format(session.accuracy * 100), Sumi)
            Stat("Time", "%d:%02d".format(secs / 60, secs % 60), Sumi)
            if (next != null) {
                Spacer(Modifier.height(8.dp))
                Ornament()
                Spacer(Modifier.height(8.dp))
                Text(
                    "%.1f more per minute to reach %s %s".format(next.minScore - session.score, next.kanji, next.name),
                    color = SumiSoft, fontSize = 13.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onAgain,
            modifier = Modifier.fillMaxWidth().height(58.dp),
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Shu, contentColor = WashiLight),
        ) { Text("もう一度  Again", fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onHome,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(6.dp),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, Sumi),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Sumi),
        ) { Text("道場へ  Home", fontFamily = Serif, fontSize = 17.sp) }
        Spacer(Modifier.height(90.dp))
    }
}

@Composable
private fun Stat(label: String, value: String, color: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = SumiSoft, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(value, color = color, fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 20.sp)
    }
}
