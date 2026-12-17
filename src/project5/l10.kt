package project5

fun main(){

    println("Введите число Х: ")
    val x1 = readln().toDouble()
    println("Введите число y: ")
    val y1 = readln().toDouble()
    println("Введите число Х 2: ")
    val x2 = readln().toDouble()
    println("Введите число y 2: ")
    val y2 = readln().toDouble()

    val distant = Math.sqrt(Math.pow(x2 - x1, 2.0) + Math.pow(y2 - y1, 2.0))
    println("$distant")


}