package topic_12.n30

import kotlinx.coroutines.*

fun main() = runBlocking {
    println("Запускаю 3 задачи...")
    delay(1000)

    launch{
        delay (2000)
        println("Задача 1 готова")
    }
    launch{
        delay (500)
        println("Задача 2 готова")
    }
    launch{
        delay (3000)
        println("Задача 3 готова")
    }

    println("Все задачи запущены, жду....")
    delay (2000)
}