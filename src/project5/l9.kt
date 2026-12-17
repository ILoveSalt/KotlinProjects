package project5

fun main(){
    println("Введите основание a:")
    val a = readln().toDouble()
    println("Введите основание b:")
    val b = readln().toDouble()
    println("Введите высоту h:")
    val h = readln().toDouble()

    val area = calculateArea(a, b, h)
    println("Площадь трапеции по основанию: $area")
}
fun calculateArea(a: Double, b: Double, h: Double): Double {
    return ((a + b) / 2) * h
}