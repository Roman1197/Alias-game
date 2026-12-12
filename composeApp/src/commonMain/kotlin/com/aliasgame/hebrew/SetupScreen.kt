package com.aliasgame.hebrew

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasgame.hebrew.words.Category
import com.aliasgame.hebrew.words.WordBank

private val DefaultTeamNames = listOf("האריות", "הנשרים", "הדולפינים", "הנמרים", "הינשופים", "הזאבים")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(onStart: (GameSettings) -> Unit, initial: GameSettings?) {
    val names = remember {
        mutableStateListOf<String>().apply {
            addAll(initial?.teamNames ?: DefaultTeamNames.take(2))
        }
    }
    var roundSeconds by remember { mutableIntStateOf(initial?.roundSeconds ?: 60) }
    var targetScore by remember { mutableIntStateOf(initial?.targetScore ?: 40) }
    var skipPenalty by remember { mutableStateOf(initial?.skipPenalty ?: true) }
    val selected = remember {
        mutableStateListOf<Category>().apply { addAll(initial?.categories ?: WordBank.categories) }
    }
    val wordCount = selected.flatMap { it.words }.distinct().size

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            "תסביר!",
            fontSize = 44.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Text(
            "הסבירו את המילה בלי להגיד אותה. הקבוצה שלכם מנחשת!",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
        )

        Section("קבוצות") {
            Stepper(
                label = "מספר קבוצות",
                display = names.size.toString(),
                onMinus = { if (names.size > 2) names.removeAt(names.lastIndex) },
                onPlus = {
                    if (names.size < 6) names.add(DefaultTeamNames.getOrElse(names.size) { "קבוצה ${names.size + 1}" })
                },
            )
            names.forEachIndexed { i, name ->
                OutlinedTextField(
                    value = name,
                    onValueChange = { names[i] = it.take(20) },
                    singleLine = true,
                    label = { Text("קבוצה ${i + 1}") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Section("חוקים") {
            Stepper(
                label = "זמן לתור",
                display = "$roundSeconds שניות",
                onMinus = { roundSeconds = (roundSeconds - 10).coerceAtLeast(30) },
                onPlus = { roundSeconds = (roundSeconds + 10).coerceAtMost(180) },
            )
            Stepper(
                label = "ניקוד לניצחון",
                display = "$targetScore",
                onMinus = { targetScore = (targetScore - 5).coerceAtLeast(10) },
                onPlus = { targetScore = (targetScore + 5).coerceAtMost(200) },
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("דילוג מוריד נקודה", fontWeight = FontWeight.SemiBold)
                    Text(
                        if (skipPenalty) "ניקוד = נכונות פחות דילוגים" else "ניקוד = מספר התשובות הנכונות",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(checked = skipPenalty, onCheckedChange = { skipPenalty = it })
            }
        }

        Section("קטגוריות") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$wordCount מילים במשחק", modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    if (selected.size == WordBank.categories.size) {
                        selected.clear()
                    } else {
                        selected.clear()
                        selected.addAll(WordBank.categories)
                    }
                }) {
                    Text(if (selected.size == WordBank.categories.size) "נקה הכל" else "בחר הכל")
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WordBank.categories.forEach { cat ->
                    val on = cat in selected
                    FilterChip(
                        selected = on,
                        onClick = { if (on) selected.remove(cat) else selected.add(cat) },
                        label = { Text("${cat.emoji} ${cat.name}") },
                    )
                }
            }
        }

        val canStart = selected.isNotEmpty() && names.all { it.isNotBlank() }
        Button(
            onClick = {
                onStart(
                    GameSettings(
                        teamNames = names.map { it.trim() },
                        roundSeconds = roundSeconds,
                        targetScore = targetScore,
                        skipPenalty = skipPenalty,
                        categories = WordBank.categories.filter { it in selected },
                    )
                )
            },
            enabled = canStart,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(64.dp),
        ) {
            Text("יאללה, מתחילים!", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        if (!canStart) {
            Text(
                "בחרו לפחות קטגוריה אחת ותנו שם לכל קבוצה",
                color = Bad,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun Stepper(label: String, display: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
        FilledTonalIconButton(onClick = onMinus, modifier = Modifier.size(44.dp)) {
            Text("−", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            display,
            modifier = Modifier.width(96.dp),
            textAlign = TextAlign.Center,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
        FilledTonalIconButton(onClick = onPlus, modifier = Modifier.size(44.dp)) {
            Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }
}
