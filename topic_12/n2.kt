package topic_12

import kotlin.coroutines.*
import kotlin.system.measureTimeMillis
import kotlinx.coroutines.*

suspend fun cookSoupAsync (){
    println("Ставлю суп варится...")
    delay(3000)
    println("Суп сварился!")
}

suspend fun makeSaladAsync(){
    println("Нарезаю салат...")
    delay (3400)
    println("Салат нарезан!")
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
