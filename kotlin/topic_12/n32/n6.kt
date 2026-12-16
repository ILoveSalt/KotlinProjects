package topic_12.n32

import kotlinx.coroutines.*

val handler = CoroutineExceptionHandler { _, exception ->
    println("🔧 [ExceptionHandler] ${exception.message}")
}

fun main() = runBlocking {
    val supervisor = SupervisorJob() + handler
    val scope = CoroutineScope(coroutineContext + supervisor)

    scope.launch {
        delay(300)
        throw RuntimeException("💥 Ошибка 1")
    }

    scope.launch {
        delay(600)
        throw RuntimeException("💥 Ошибка 2")
    }

    scope.launch {
        delay(900)
        println("✅ Задача 3 выполнилась успешно")
    }

    delay(1500)
    println("Программа завершена")
}
