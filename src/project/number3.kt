package project

//Последовательность Фибаначчи

fun main(){

    val input = readln().toIntOrNull()

    if (input != null && input > 0){
        println("Первые $input чисел Фибоначчи!")

        var a = 0L
        var b = 1L

        for (i in 1..input){
            if (i == 1){
                println(a)
            } else if (i == 2){
                println(b)
            }else{
                val next = a + b
                println(next)
                a = b
                b = next
            }
        }
    } else{
        println("Введите пожалуйста корректное натуральное число больше 0!")
    }
}