package topic_12.n30

import kotlinx.coroutines.*
import kotlin.system.measureTimeMillis

suspend fun downloadFile(name: String, sizeMb: Int) {
    println("⬇️ Начинаю загрузку $name ($sizeMb МБ)")
    for (i in 1..sizeMb) {
        delay(100)
        print(".")
    }
    println("\n✅ $name загружен!")
}

fun main() = runBlocking {
    val files = listOf(
        "photo.jpg" to 5,
        "video.mp4" to 10,
        "document.pdf" to 3,
        "music.mp3" to 7
    )

    println("=== ПАРАЛЛЕЛЬНАЯ ЗАГРУЗКА ===")
    val time = measureTimeMillis {
        val jobs = files.map { (name, size) ->
            async { downloadFile(name, size) }
        }
        jobs.forEach { it.await() }
    }

    println("\nВсе файлы загружены за $time мс")
}
