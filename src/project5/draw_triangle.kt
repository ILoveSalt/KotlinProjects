package project5

fun draw_triangle(fill: String, base: Int){
    val maxHeight = (base + 1) / 2

    for (i in 1..maxHeight) {
        println(fill.repeat(i))
    }
    for (i in (maxHeight - 1) downTo 1) {
        println(fill.repeat(i))
    }
}

fun main(){
    println("Введите символ заполнителя: ")
    val fill = readln()

    println("Введите величину основания: ")
    val inputBase = readln()
    val base = inputBase.toIntOrNull()

    if (base != null && base > 0){
        println("\nРезультат:")
        draw_triangle(fill, base)
    } else {
        println("Ошибка")
    }
}