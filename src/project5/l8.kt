package project5

fun celv(kelvin: Double): Double = kelvin - 273.15

fun main(){
    println("Ввод K: ")
    val kelvin = readln().toDouble()
    val celsius = celv(kelvin)

    println("Релзультат: $celsius")
}

