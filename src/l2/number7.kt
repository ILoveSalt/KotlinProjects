package l2

fun main(){

    val secretNumber: Int = 7
    var userNumber: Int = 0
    var attempts: Int = 0

    println("Добро пожаловать в игру! Я загадал число от 1 до 10.")

    do {
        println("Введите ваше число: ")
        userNumber = readln().toInt()
        attempts++

    if (userNumber < secretNumber) {
        println("Мое число больше.")

    }else if(userNumber > secretNumber){
        println("Мое чилсо меньше")
    }    else{
        println("Вы угадали мое число с $attempts попытки!")
    }
    } while (userNumber != secretNumber)

}