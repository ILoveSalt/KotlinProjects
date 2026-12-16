package topic_12.n32

import kotlinx.coroutines.*

suspend fun fetchFromPrimary(): String {
    delay(500)
    throw Exception("Основной сервер недоступен")
}

suspend fun fetchFromSecondary(): String {
    delay(300)
    return "Данные с резервного сервера"
}

suspend fun fetchFromCache(): String {
    delay(100)
    return "Данные из кэша"
}

suspend fun fetchWithFallback(): String {
    return try {
        fetchFromPrimary()
    } catch (e: Exception) {
        println("⚠️ Основной сервер упал, пробуем резервный...")
        try {
            fetchFromSecondary()
        } catch (e: Exception) {
            println("⚠️ Резервный тоже упал, берём из кэша")
            fetchFromCache()
        }
    }
}

fun main() = runBlocking {
    println("=== СИСТЕМА С FALLBACK ===\n")

    val result = fetchWithFallback()
    println("\n✅ Итоговый результат: $result")
}
