package topic_12.n30

import kotlinx.coroutines.*
import kotlin.system.measureTimeMillis

suspend fun task1() {
    delay(1000)
    println("Задача 1")
}

suspend fun task2() {
    delay(1000)
    println("Задача 2")
}

fun main() = runBlocking {
    val time1 = measureTimeMillis {
        task1()
        task2()
    }
    println("Последовательно: ${time1} мс")  // ~2000 мс

    val time2 = measureTimeMillis {
        val t1 = async { task1() }
        val t2 = async { task2() }
        t1.await()
        t2.await()
    }
    println("Параллельно: ${time2} мс")  // ~1000 мс
}
