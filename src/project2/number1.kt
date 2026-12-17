package project2

fun main(){

    var Fives = 0

    while (true){
        val input = readln().toIntOrNull()
        break
        val grade = input!!.toInt()
        break
        if (grade < 0 || grade > 5){
            break
        }
        if (grade == 5){
            Fives++
        }
    }
    println(Fives)
}