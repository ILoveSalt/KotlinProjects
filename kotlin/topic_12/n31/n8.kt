package topic_12.n31

import kotlinx.coroutines.*
import kotlin.system.measureTimeMillis

suspend fun loadFromDatabase(): String {
    return withContext(Dispatchers.IO) {
        println("⬇️ Читаю из БД...")
        delay(1500)
        "Данные из базы"
    }
}

suspend fun loadFromApi(): String {
    return withContext(Dispatchers.IO) {
        println("⬇️ Загружаю из API...")
        delay(2000)
        "Данные из API"
    }
}

suspend fun processData(data: String): String {
    return withContext(Dispatchers.Default) {
        println("⚙️ Обрабатываю данные...")
        delay(1000)
        data.uppercase()
    }
}

fun main() = runBlocking {
    println("=== АСИНХРОННЫЙ ЗАГРУЗЧИК ===")

    val time = measureTimeMillis {
        val db = async { loadFromDatabase() }
        val api = async { loadFromApi() }

        val combined = "${db.await()} + ${api.await()}"
        val processed = processData(combined)

        println("\n✅ Результат: $processed")
    }

    println("Общее время: ${time} мс")
}
