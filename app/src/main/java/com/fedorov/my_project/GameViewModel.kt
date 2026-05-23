package com.fedorov.my_project


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GameState(
    val currentWord: Word? = null,
    val maskedWord: String = "",
    val category: String = "",
    val hint: String = "",
    val score: Int = 0,
    val attemptsLeft: Int = 5,
    val guessedLetters: Set<Char> = emptySet(),
    val isLoading: Boolean = false,
    val message: String = "",
    val isGameOver: Boolean = false,
    val isWin: Boolean = false
)

class GameViewModel : ViewModel() {

    private val repository = WordRepository()

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    init {
        loadNewWord()
    }

    fun loadNewWord() {
        viewModelScope.launch {
            _gameState.value = _gameState.value.copy(
                isLoading = true,
                message = "",
                isGameOver = false,
                isWin = false,
                guessedLetters = emptySet(),
                attemptsLeft = 5
            )

            try {
                coroutineScope {
                    val wordDeferred = async { repository.getRandomWord() }
                    val currentWord = wordDeferred.await()

                    _gameState.value = _gameState.value.copy(
                        currentWord = currentWord,
                        category = " Категория: ${currentWord.category}",
                        hint = "💡 Подсказка: ${currentWord.hint}",
                        maskedWord = maskWord(currentWord.text, emptySet()),
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _gameState.value = _gameState.value.copy(
                    isLoading = false,
                    message = "Ошибка загрузки: ${e.message}"
                )
            }
        }
    }

    fun guessLetter(letter: Char) {
        val state = _gameState.value
        val currentWordText = state.currentWord?.text ?: return

        if (state.isGameOver || state.isWin) return
        if (state.guessedLetters.contains(letter)) {
            _gameState.value = state.copy(message = "Вы уже угадали букву $letter")
            return
        }

        val newGuessedLetters = state.guessedLetters + letter

        if (currentWordText.contains(letter, ignoreCase = true)) {
            val newMaskedWord = maskWord(currentWordText, newGuessedLetters)
            val isComplete = !newMaskedWord.contains("_")

            if (isComplete) {
                _gameState.value = state.copy(
                    guessedLetters = newGuessedLetters,
                    maskedWord = newMaskedWord,
                    score = state.score + 10,
                    isWin = true,
                    isGameOver = true,
                    message = "Поздравляю! Вы угадали слово +10 очков! 🎉"
                )
            } else {
                _gameState.value = state.copy(
                    guessedLetters = newGuessedLetters,
                    maskedWord = newMaskedWord,
                    message = "✅ Верно! Буква $letter есть в слове"
                )
            }
        } else {
            val newAttempts = state.attemptsLeft - 1
            if (newAttempts <= 0) {
                _gameState.value = state.copy(
                    attemptsLeft = 0,
                    isGameOver = true,
                    message = "💀 Игра окончена! Загаданное слово: ${currentWordText.uppercase()}",
                    isWin = false
                )
            } else {
                _gameState.value = state.copy(
                    guessedLetters = newGuessedLetters,
                    attemptsLeft = newAttempts,
                    message = "❌ Буквы $letter нет в слове. Осталось попыток: $newAttempts"
                )
            }
        }
    }

    fun guessFullWord(guess: String) {
        val state = _gameState.value
        val currentWordText = state.currentWord?.text ?: return

        if (state.isGameOver) return

        if (repository.checkGuess(currentWordText, guess)) {
            _gameState.value = state.copy(
                maskedWord = currentWordText,
                score = state.score + 20,
                isWin = true,
                isGameOver = true,
                message = "🎉 Угадали слово целиком! +20 очков!"
            )
        } else {
            val newAttempts = state.attemptsLeft - 2
            if (newAttempts <= 0) {
                _gameState.value = state.copy(
                    attemptsLeft = 0,
                    isGameOver = true,
                    message = "💀 Неправильно! Слово: ${currentWordText.uppercase()}",
                    isWin = false
                )
            } else {
                _gameState.value = state.copy(
                    attemptsLeft = newAttempts,
                    message = "❌ Неправильно! Осталось попыток: $newAttempts"
                )
            }
        }
    }

    fun nextWord() {
        loadNewWord()
    }

    private fun maskWord(word: String, guessedLetters: Set<Char>): String {
        return word.map { letter ->
            if (guessedLetters.contains(letter.uppercaseChar())) letter else '_'
        }.joinToString(" ")
    }
}