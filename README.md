# Word Guess Game - Игра "Угадай слово"

 **Android-приложение на Jetpack Compose**

##  Описание

Word Guess Game - это интерактивная игра, где нужно угадывать слова по буквам или целиком. Приложение построено с использованием современного стека технологий Android: **Kotlin**, **Jetpack Compose**, **MVVM** архитектура и **Coroutines**.

##  Как играть

1. Вам показывается зашифрованное слово (в виде подчеркиваний)
2. Категория слова и подсказка помогают в отгадывании
3. Можно угадывать:
   - **Отдельные буквы** (+10 очков за победу)
   - **Слово целиком** (+20 очков)
4. За каждую неверную букву теряется одна попытка
5. За неверное слово целиком - две попытки
6. У вас есть **5 попыток**

##  Скриншоты приложения

### Главный экран
![MainActivity](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/MainActivity.png)

### Интерфейс игры
![Интерфейс](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/interfeis_Fedorov.png)

### Угадывание буквы
![Угадал букву](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/ugadal_bukvu_Fedorov.png)

### Угадывание слова
![Угадал слово](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/ugadal_slovo_Fedorov.png)

### Минус шансы
![Минус шансы](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/minus_chsns_Fedorov.png)

### Минус два
![Минус два](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/minus_dva_Fedorov.png)

### Архитектура приложения

#### MainActivity
![MainActivity Architecture](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/1MainActivity.png)
![MainActivity Flow](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/2MainActivity.png)
![MainActivity UI](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/4MainActivity.png)

#### GameViewModel
![GameViewModel](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/GameVievModel.png)
![GameViewModel State](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/2GameVievModel.png)
![GameViewModel Logic](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/3GameVievModel.png)
![GameViewModel Flow](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/4GameVievModel.png)

#### WordRepository
![WordRepository](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/WordRepository.png)

#### Word Model
![Word Model](https://raw.githubusercontent.com/dream839/Project_Androidd_Fedorov/master/app/img/Word_Fedorov.png)



##  MainActivity.kt — Краткое описание
> Главный экран приложения, реализованный на **Jetpack Compose**.

###  Назначение
- Точка входа в приложение (`ComponentActivity`)
- Отображение игрового интерфейса
- Обработка пользовательского ввода
- Связь UI с `GameViewModel`

###  Ключевые компоненты
| Компонент | Описание |
|-----------|----------|
| `WordGuessGame()` | Главный `@Composable`: наблюдает за `gameState`, показывает диалог победы/поражения |
| `GameScreen()` | Основной интерфейс: счёт, попытки, подсказки, поля ввода, кнопки |
| `GameOverDialog()` | Модальное окно с результатом игры и кнопкой рестарта |


---


###  GameViewModel.kt — Бизнес-логика и состояние
> Хранит состояние игры, управляет очками, попытками и проверяет ответы.

####  Назначение
- Управление жизненным циклом UI-данных
- Инкапсуляция игровой логики (подсчет, проверка, маскировка)
- Передача обновлений UI через `StateFlow`

####  Ключевые компоненты
| Компонент | Описание |
|-----------|----------|
| `GameState` | `data class` со всеми полями состояния игры |
| `_gameState` / `gameState` | `MutableStateFlow` → публичный `StateFlow` для реактивности |
| `loadNewWord()` | Загружает случайное слово, сбрасывает счёт и попытки |
| `guessLetter()` | Проверяет букву, обновляет маску, начисляет очки |
| `guessFullWord()` | Проверяет слово целиком, снимает 2 попытки за ошибку |
| `maskWord()` | Приватный метод: заменяет неугаданные буквы на `_` |


---

###  WordRepository.kt — Слой данных
> Абстракция для работы с данными. Поставляет слова и имитирует асинхронные операции.

####  Назначение
- Хранение коллекции игровых слов (демо-база в виде списка)
- Предоставление данных `GameViewModel` через `suspend` функции
- Имитация задержки сети/базы данных для демонстрации работы Coroutines
- Изоляция источника данных от бизнес-логики и UI

####  Ключевые методы
| Метод | Описание |
|-------|----------|
| `getRandomWord(): Word` | Возвращает случайный объект `Word` из внутренней коллекции |
| `checkGuess(guess: String, target: String): Boolean` | Сравнивает строки без учёта регистра и пробелов |
