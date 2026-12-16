package topic_12.n30

import kotlinx.coroutines.*

fun main() = runBlocking {
    println("Старт программы")

    launch{
        println("Корутина: Старт")
        delay (1000)
        println("Корутина: Конец")
    }

    println("Основной код: Продолжаю работать")
    delay(1500)
    println("Конец программы")
}
