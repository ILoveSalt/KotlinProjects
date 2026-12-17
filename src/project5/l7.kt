package project5

fun main(){

    var area = 0
    val wight = 15
    val height = 10

    for(i in 1..height) {

        for(j in 1..wight) {
            area++
        }
    }

    println("Площадь прямоугольника $area")
}

