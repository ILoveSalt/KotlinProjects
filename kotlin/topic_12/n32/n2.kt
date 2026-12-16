package topic_12.n32

import kotlinx.coroutines.*

suspend fun downloadFile(url: String): String {
    return try {
        println("⬇️ Загружаю $url...")
        delay(1000)
        if (url.contains("bad")) throw Exception("Файл не найден")
        "Содержимое $url"
    } catch (e: Exception) {
        println("⚠️ Ошибка загрузки: ${e.message}")
        "Пустой файл"  // Возвращаем значение по умолчанию
    }
}

fun main() = runBlocking {
    val content1 = downloadFile("good_file.txt")
    println("Результат 1: $content1")

    val content2 = downloadFile("bad_file.txt")
    println("Результат 2: $content2")

    println("Программа продолжает работу ✅")
}
