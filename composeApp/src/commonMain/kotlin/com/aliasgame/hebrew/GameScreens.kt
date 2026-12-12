package com.aliasgame.hebrew

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.time.TimeSource

@Composable
fun TurnScreen(game: GameState, onEndGame: () -> Unit) {
    val s = game.settings ?: return
    val team = game.teams[game.currentTeam]
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "סיבוב ${game.roundNumber}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Text("משחק עד ${s.targetScore}", style = MaterialTheme.typography.bodyMedium)
        }

        Scoreboard(game, highlight = game.currentTeam, modifier = Modifier.weight(1f))

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("התור של", color = Color.White.copy(alpha = 0.85f), fontSize = 18.sp)
                Text(team.name, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black)
                Text(
                    "המסביר/ה לוקח/ת את הטלפון. ${s.roundSeconds} שניות על השעון!",
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = game::beginTurn,
                    colors = ButtonDefaults.buttonColors(containerColor = Sun, contentColor = Color(0xFF3A2A00)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                ) {
                    Text("מוכנים? התחל!", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        TextButton(onClick = onEndGame, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("סיום משחק")
        }
    }
}

@Composable
fun Scoreboard(game: GameState, highlight: Int?, modifier: Modifier = Modifier) {
    val s = game.settings ?: return
    LazyColumn(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        itemsIndexed(game.teams) { i, team ->
            val color = TeamColors[i % TeamColors.size]
            val isCurrent = i == highlight
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isCurrent) Modifier.border(3.dp, color, RoundedCornerShape(18.dp)) else Modifier),
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(14.dp).clip(CircleShape).background(color))
                        Spacer(Modifier.size(10.dp))
                        Text(team.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
                        Text("${team.score}", fontWeight = FontWeight.Black, fontSize = 28.sp, color = color)
                    }
                    LinearProgressIndicator(
                        progress = { (team.score.toFloat() / s.targetScore).coerceIn(0f, 1f) },
                        color = color,
                        trackColor = color.copy(alpha = 0.15f),
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    )
                    Text(
                        "✓ ${team.correct} נכונות   ✗ ${team.skipped} דילוגים",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
fun PlayingScreen(game: GameState) {
    val haptics = LocalHapticFeedback.current
    val team = game.teams[game.currentTeam]

    LaunchedEffect(game.paused, game.timeUp) {
        if (game.paused || game.timeUp) return@LaunchedEffect
        var last = TimeSource.Monotonic.markNow()
        while (!game.timeUp) {
            delay(100)
            val now = TimeSource.Monotonic.markNow()
            game.tick((now - last).inWholeMilliseconds)
            last = now
            if (game.remainingMs in 1..5_000 && game.remainingMs % 1000 < 100) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    val seconds = ((game.remainingMs + 999) / 1000).toInt()
    val correct = game.turnResults.count { it.correct }
    val skipped = game.turnResults.size - correct
    val total = (game.settings?.roundSeconds ?: 60) * 1000f
    val urgent = seconds <= 10

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(team.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("✓ $correct   ✗ $skipped", fontSize = 16.sp)
            }
            Box(
                Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(if (urgent) Bad else MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (game.timeUp) "0" else "$seconds",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                )
            }
        }
        LinearProgressIndicator(
            progress = { game.remainingMs / total },
            color = if (urgent) Bad else MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
        )

        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clickable(enabled = !game.timeUp) { game.togglePause() },
        ) {
            Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                when {
                    game.paused -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⏸", fontSize = 64.sp)
                        Text("המשחק מושהה", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Text("הקישו כדי להמשיך", style = MaterialTheme.typography.bodyLarge)
                    }
                    else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (game.timeUp) {
                            Text("⏰ נגמר הזמן!", color = Bad, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Text("מילה אחרונה, אפשר לסיים לנחש", style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(16.dp))
                        }
                        AnimatedContent(
                            targetState = game.currentWord,
                            transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.85f)) togetherWith fadeOut() },
                        ) { word ->
                            Text(
                                word,
                                fontSize = if (word.length > 12) 40.sp else 54.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                color = PurpleDark,
                                lineHeight = 60.sp,
                            )
                        }
                        if (!game.timeUp) {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "הקישו על הכרטיס להשהיה",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                            )
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            BigButton(
                text = "✓ נכון",
                color = Good,
                enabled = !game.paused,
                modifier = Modifier.weight(1f),
            ) { game.answer(true) }
            BigButton(
                text = if (game.timeUp) "✗ לא נוחש" else "✗ דלג",
                color = Bad,
                enabled = !game.paused,
                modifier = Modifier.weight(1f),
            ) {
                if (game.timeUp) game.dropLastWord() else game.answer(false)
            }
        }
    }
}

@Composable
private fun BigButton(text: String, color: Color, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.height(96.dp),
    ) {
        Text(text, fontSize = 26.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun ReviewScreen(game: GameState) {
    val team = game.teams[game.currentTeam]
    val correct = game.turnResults.count { it.correct }
    val skipped = game.turnResults.size - correct
    val delta = game.turnScore()

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("סיכום התור של ${team.name}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("טעיתם בלחיצה? הקישו על מילה כדי לתקן.", style = MaterialTheme.typography.bodyMedium)

        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (game.turnResults.isEmpty()) {
                item { Text("לא היו מילים בתור הזה", modifier = Modifier.padding(8.dp)) }
            }
            itemsIndexed(game.turnResults) { i, r ->
                val c = if (r.correct) Good else Bad
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.copy(alpha = 0.12f))
                        .clickable { game.toggleResult(i) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(r.word, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(if (r.correct) "✓" else "✗", fontSize = 24.sp, fontWeight = FontWeight.Black, color = c)
                }
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("✓ $correct נכונות   ✗ $skipped דילוגים")
                    if (game.settings?.skipPenalty == false) {
                        Text("דילוגים לא מורידים נקודות", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text(
                    (if (delta > 0) "+" else "") + delta,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = if (delta >= 0) Good else Bad,
                )
            }
        }

        Button(
            onClick = game::confirmTurn,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(60.dp),
        ) {
            Text("אישור ולטבלה", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun WinnerScreen(game: GameState) {
    val winner = game.winners.firstOrNull() ?: return
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("🏆", fontSize = 88.sp)
        Text("ניצחון!", fontSize = 40.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
        Text(
            "${winner.name} ניצחו עם ${winner.score} נקודות",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Scoreboard(game, highlight = game.teams.indexOfFirst { it.name == winner.name }, modifier = Modifier.weight(1f))
        Button(
            onClick = game::playAgain,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(60.dp),
        ) {
            Text("משחק חוזר", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = game::backToSetup,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text("הגדרות חדשות")
        }
    }
}
