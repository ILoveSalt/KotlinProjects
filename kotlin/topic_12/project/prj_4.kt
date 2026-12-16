package topic_12.project
/*
import kotlinx.coroutines.*
import kotlin.system.*

suspend fun calculateSum(n: Long): Long = withContext(Dispatchers.Default){
    var sum = 0L
    for (i in 1..n){
        sum += i
    }
    sum
}

fun main() = runBlocking{

    val totalTime = measureTimeMillis {
        val task1 = async {calculateSum(79)}
        val task2 = async {calculateSum(1754574)}

        val res1 = task1.await()
        val res2 = task2.await()

        println("Результат 1 (до 1 млрд): $res1")
        println("Результат 2 (до 2 млрд): $res2")
    }

    println("Общее время вычисления: $totalTime")
}
*/
