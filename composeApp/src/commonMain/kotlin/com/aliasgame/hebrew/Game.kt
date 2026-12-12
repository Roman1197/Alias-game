package com.aliasgame.hebrew

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aliasgame.hebrew.words.Category

data class GameSettings(
    val teamNames: List<String>,
    val roundSeconds: Int,
    val targetScore: Int,
    val skipPenalty: Boolean,
    val categories: List<Category>,
)

data class Team(val name: String, val score: Int = 0, val correct: Int = 0, val skipped: Int = 0)

data class WordResult(val word: String, val correct: Boolean)

enum class Screen { Setup, Turn, Playing, Review, Winner }

/** Draws words without repeating until every word in the chosen categories has been used. */
class WordDeck(categories: List<Category>) {
    private val all = categories.flatMap { it.words }.distinct()
    private val pile = ArrayDeque<String>()

    val size: Int get() = all.size

    fun next(): String {
        if (pile.isEmpty()) pile.addAll(all.shuffled())
        return pile.removeFirst()
    }
}

class GameState {
    var screen by mutableStateOf(Screen.Setup)
        private set

    var settings by mutableStateOf<GameSettings?>(null)
        private set

    val teams = mutableStateListOf<Team>()

    var currentTeam by mutableIntStateOf(0)
        private set

    /** Full rotations completed (every team has played once per round). */
    var roundNumber by mutableIntStateOf(1)
        private set

    var currentWord by mutableStateOf("")
        private set

    var remainingMs by mutableLongStateOf(0L)
        private set

    var paused by mutableStateOf(false)
        private set

    /** Time ran out: the last word on screen can still be scored once. */
    var timeUp by mutableStateOf(false)
        private set

    val turnResults = mutableStateListOf<WordResult>()

    var winners by mutableStateOf<List<Team>>(emptyList())
        private set

    private var deck: WordDeck? = null

    fun start(newSettings: GameSettings) {
        settings = newSettings
        deck = WordDeck(newSettings.categories)
        teams.clear()
        teams.addAll(newSettings.teamNames.map { Team(it) })
        currentTeam = 0
        roundNumber = 1
        winners = emptyList()
        screen = Screen.Turn
    }

    fun beginTurn() {
        val s = settings ?: return
        turnResults.clear()
        remainingMs = s.roundSeconds * 1000L
        paused = false
        timeUp = false
        currentWord = deck?.next() ?: ""
        screen = Screen.Playing
    }

    fun tick(elapsedMs: Long) {
        if (screen != Screen.Playing || paused || timeUp) return
        remainingMs = (remainingMs - elapsedMs).coerceAtLeast(0L)
        if (remainingMs == 0L) timeUp = true
    }

    fun togglePause() {
        if (screen == Screen.Playing && !timeUp) paused = !paused
    }

    fun answer(correct: Boolean) {
        if (screen != Screen.Playing || paused) return
        turnResults.add(WordResult(currentWord, correct))
        if (timeUp) {
            screen = Screen.Review
        } else {
            currentWord = deck?.next() ?: ""
        }
    }

    /** Last word after the buzzer that nobody guessed: it doesn't count either way. */
    fun dropLastWord() {
        if (screen == Screen.Playing && timeUp) screen = Screen.Review
    }

    fun toggleResult(index: Int) {
        val r = turnResults.getOrNull(index) ?: return
        turnResults[index] = r.copy(correct = !r.correct)
    }

    fun turnScore(): Int {
        val s = settings ?: return 0
        val correct = turnResults.count { it.correct }
        val skipped = turnResults.size - correct
        return correct - if (s.skipPenalty) skipped else 0
    }

    fun confirmTurn() {
        val s = settings ?: return
        val correct = turnResults.count { it.correct }
        val skipped = turnResults.size - correct
        val t = teams[currentTeam]
        teams[currentTeam] = t.copy(
            score = t.score + turnScore(),
            correct = t.correct + correct,
            skipped = t.skipped + skipped,
        )

        val next = (currentTeam + 1) % teams.size
        if (next == 0) {
            // Everyone has had the same number of turns: check for a winner.
            val best = teams.maxOf { it.score }
            val leaders = teams.filter { it.score == best }
            if (best >= s.targetScore && leaders.size == 1) {
                winners = leaders
                screen = Screen.Winner
                return
            }
            roundNumber++
        }
        currentTeam = next
        screen = Screen.Turn
    }

    fun playAgain() {
        settings?.let { start(it) }
    }

    fun backToSetup() {
        screen = Screen.Setup
    }
}
