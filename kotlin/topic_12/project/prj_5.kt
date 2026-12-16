package topic_12.project

import kotlinx.coroutines.*

suspend fun readData(): String = withContext(Dispatchers.IO){
    println("1. Чтение данных... ${Thread.currentThread().name}")
    delay(1000L)
    "Сырые данные"
}

suspend fun processData(date: String): String = withContext(Dispatchers.Default){
    println("2. Обработка... (${date}) ${Thread.currentThread().name}")
    delay(500L)
    "Обработка данных"
}

suspend fun saveData(processData: String): String = withContext(Dispatchers.IO){
    println("3. Сохранение (${processData}) ${Thread.currentThread().name}")
    delay(800L)
    "Обработка сохранения"
}

fun main(): Unit = runBlocking {
    val raw = readData()
    val processed = processData(raw)
    saveData(processed)
}
