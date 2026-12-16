package topic_12

import kotlin.system.measureTimeMillis

fun cookSoup(){
    println("Варится суп...")
    Thread.sleep(3500)
    println("Суп готов!")
}

fun makeSalad(){
    println("Нарезаю салат...")
    Thread.sleep(1551)
    println("Салат готов!")
}

fun main(){
    val time = measureTimeMillis {
        cookSoup()
        makeSalad()
    }
    println("Общее время ожидания ${time/1000} секунд(ы)")
}