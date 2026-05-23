package com.fedorov.my_project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WordGuessGame()
                }
            }
        }
    }
}

@Composable
fun WordGuessGame(viewModel: GameViewModel = viewModel()) {
    val gameState by viewModel.gameState.collectAsState()
    var guessWord by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = " УГАДАЙ СЛОВО",
            fontSize = 28.sp,
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "⭐ Очки: ${gameState.score}",
                fontSize = 18.sp
            )
            Text(
                text = " Попытки: ${gameState.attemptsLeft}",
                fontSize = 18.sp,
                color = if (gameState.attemptsLeft <= 2) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Text(
                text = gameState.category.ifEmpty { "Загрузка..." },
                modifier = Modifier.padding(16.dp),
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Text(
                text = gameState.hint.ifEmpty { "Загрузка..." },
                modifier = Modifier.padding(16.dp),
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (gameState.isLoading) {
            CircularProgressIndicator()
        } else {
            Text(
                text = gameState.maskedWord.ifEmpty { "_____" },
                fontSize = 32.sp,
                letterSpacing = 8.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (!gameState.isGameOver && !gameState.isLoading) {
            Text("🔤 Угадать букву:", fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))

            var letterInput by remember { mutableStateOf("") }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedTextField(
                    value = letterInput,
                    onValueChange = {
                        if (it.length <= 1 && it.all { char -> char.isLetter() }) {
                            letterInput = it.uppercase()
                        }
                    },
                    label = { Text("Буква") },
                    modifier = Modifier.width(100.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(16.dp))

                Button(
                    onClick = {
                        if (letterInput.isNotBlank()) {
                            viewModel.guessLetter(letterInput[0])
                            letterInput = ""
                        }
                    }
                ) {
                    Text("Проверить")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(" Или напиши слово целиком:", fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedTextField(
                    value = guessWord,
                    onValueChange = { guessWord = it.uppercase() },
                    label = { Text("Слово") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(16.dp))

                Button(
                    onClick = {
                        if (guessWord.isNotBlank()) {
                            viewModel.guessFullWord(guessWord)
                            guessWord = ""
                        }
                    }
                ) {
                    Text("Угадать!")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (gameState.message.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (gameState.message.contains("✅") || gameState.message.contains("Поздравляю"))
                        MaterialTheme.colorScheme.primaryContainer
                    else if (gameState.message.contains("❌") || gameState.message.contains("💀"))
                        MaterialTheme.colorScheme.errorContainer
                    else
                        MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Text(
                    text = gameState.message,
                    modifier = Modifier.padding(12.dp),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
        ) {
            if (gameState.isGameOver) {
                Button(onClick = { viewModel.nextWord() }) {
                    Text("🎮 Новое слово")
                }
            }

            Button(
                onClick = { viewModel.nextWord() },
                enabled = !gameState.isLoading
            ) {
                Text("🔄 Пропустить")
            }
        }
    }
}