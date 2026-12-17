package project3

fun main(){

    println("Введите натуральное число:")
    val n = readln().toInt()

    var row = 1

    while (row <= n){
        var count = 1

        while (count <= row){
            print(row)
            count++
        }
        println()
        row++
    }


}