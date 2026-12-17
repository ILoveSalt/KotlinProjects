package project
//Последовательность чисел 3

fun main() {
    println("Введите 1 число: ")
    val m: Int = readln().toInt()
    println("Введите 2 число: ")
    val n: Int = readln().toInt()

    if (m > n) {
        println("Числа от $m до $n")
        for (i in m downTo n){
            println("$i ")
        }
    }else
        println("Ошибка, число 1 должно быть больше числа 2!")





}
