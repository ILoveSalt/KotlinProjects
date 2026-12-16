package topic_12.n30

import kotlinx.coroutines.*
import kotlin.system.measureTimeMillis

suspend fun cookSoupAsync() {
    println("🍲 Ставлю суп вариться...")
    delay(3000)  // Не блокирует поток!
    println("✅ Суп готов!")
}

suspend fun makeSaladAsync() {
    println("🥗 Режу салат...")
    delay(2000)
    println("✅ Салат готов!")
}

fun main() = runBlocking {
    val time = measureTimeMillis {
        val soup = async { cookSoupAsync() }
        val salad = async { makeSaladAsync() }

        soup.await()
        salad.await()
    }
    println("Общее время: ${time} мс")
}
