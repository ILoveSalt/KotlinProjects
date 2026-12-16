package topic_12.n31

fun main() {
    println("Главный поток: Начало")
    println("Главный поток: ${Thread.currentThread().name}")

    Thread.sleep(1000)
    println("Главный поток: После задержки")
}
