package com.fedorov.my_project

import kotlinx.coroutines.delay
import kotlin.random.Random

class WordRepository {

    private val words = listOf(
        Word("CAT", "Питомцы", "Домашний питомец, который ловит мышей"),
        Word("DOG", "Питомцы", "Лучший друг человека"),
        Word("APPLE", "Фрукты", "Бывает красное, зеленое, желтое"),
        Word("CAR", "Транспорт", "На ней можно ездить"),
        Word("COMPUTER", "Технологии", "На нем сидят в интернете"),
        Word("TEACHER", "Профессии", "Тот, кто дает знания"),
        Word("WINTER", "Времена года", "Бывает холодная, со снегом"),
        Word("FOOTBALL", "Спорт", "Игра с мячом и воротами"),
        Word("BOOK", "Объекты", "Ее читают, в ней много страниц"),
        Word("MUSIC", "Искусство", "Ее слушают в наушниках"),
        Word("SUN", "Природа", "Светит днем, дает тепло"),
        Word("MOON", "Космос", "Светит ночью"),
        Word("WATER", "Природа", "Без нее нельзя жить"),
        Word("FIRE", "Природа", "Горит и дает тепло"),
        Word("HOUSE", "Места", "Там живут люди"),
        Word("SCHOOL", "Места", "Туда ходят учиться"),
        Word("HAPPY", "Эмоции", "Когда все хорошо"),
        Word("SAD", "Эмоции", "Когда плохо"),
        Word("FAST", "Скорость", "Быстро"),
        Word("SLOW", "Скорость", "Медленно")
    )

    suspend fun getRandomWord(): Word {
        delay(800)
        return words[Random.nextInt(words.size)]
    }

    fun checkGuess(word: String, guess: String): Boolean {
        return word.equals(guess, ignoreCase = true)
    }
}