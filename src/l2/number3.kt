package l2

fun main(){

    var command: String

    do {
        println("Введите команду (или 'exit' для выхода)")
        command = readln()
        println("Вы ввели: $command")

    } while (command != "exit")

    println("Программа завершена")
}