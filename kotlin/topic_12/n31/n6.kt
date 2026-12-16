package topic_12.n31

import kotlinx.coroutines.*

suspend fun processUserData() {
    val data = withContext(Dispatchers.IO) {
        delay(1000)  // Имитация чтения
        "Данные пользователя"
    }

    val processed = withContext(Dispatchers.Default) {
        delay(500)  // Имитация обработки
        data.uppercase()
    }

    println("Результат: $processed")
}

fun main() = runBlocking {
    processUserData()
}

