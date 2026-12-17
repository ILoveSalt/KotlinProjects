package project5

fun years_visok(year: Int): Boolean{
    return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
}
fun main(){
    println("Введите год: ")

    val input = readln()
    val year = input.toIntOrNull()

    if (year != null && year > 0) {
        if (years_visok(year)){
            println("Год $year Высококосный.")
        }else {
            println("Год $year невысококосный.")
        }
    }else{
        println("Ошибка")
    }

}