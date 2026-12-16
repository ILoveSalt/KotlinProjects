package topic_12.n32

fun riskyFunction() {
    throw RuntimeException("Что-то пошло не так!")
}

fun main() {
    try {
        riskyFunction()
    } catch (e: Exception) {
        println("Поймали ошибку: ${e.message}")
    }
    println("Программа продолжает работу")
}
