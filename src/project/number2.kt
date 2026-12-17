package project
//калькулятор
fun main(){

    println("Введите число для таблицы умножения: ")
    val number: Int = readln().toInt()
    println("Введите 2 число для таблици умножения:")
    val x: Int = readln().toInt()

    println("=== Таблица умножения $number на $x ===")

    for (a in 0..x) {
        val result: Int = number * a
        println("$number * $a = $result")
    }
}