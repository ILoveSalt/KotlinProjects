fun main(){

    println("Введите число для таблицы умножения")
    val number: Int = readln()!!.toInt()

    println("=== Таблица умножения для $number ===")

    for (x in 0..10) {
        val result: Int = number * x
        println("$number * $x $result")
    }
}