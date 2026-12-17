package project5

import colors.*

fun getAG(grades: IntArray): Double {
    if (grades.isEmpty()) return 0.0
    var sum = 0.0
    for (grade in grades) {
        sum += grade
    }
    val average = sum.toDouble() / grades.size
    return String.format(java.util.Locale.US, "%.2f", average).toDouble()
}

fun countTwos(grades: IntArray): Int {
    var count = 0
    for (grade in grades) {
        if (grade == 2) count++
    }
    return count
}

fun getEP(grades: IntArray): Double {
    if (grades.isEmpty()) return 0.0
    var countFive = 0.0
    for (grade in grades) {
        if (grade == 5) countFive++
    }
    val percentage = (countFive.toDouble() / grades.size) * 100
    return String.format(java.util.Locale.US, "%.2f", percentage).toDouble()
}

fun main(){
    println("$yellow Статистика студентов")
    val gradesList = mutableListOf<Int>()

    println("$green Вводите оценки студентов от 1 до 5, для завершения введите 0")

    while (true){
        val input = readln().toIntOrNull()
        if (input == 0) break

        if (input != null && input in 1..5) {
            gradesList.add(input)
        }else{
            println("$red Неккоректный ввод! Пожалуйста введите число от 1 до 5 или 0 для выхода")
        }
    }

    val gradesArray = gradesList.toIntArray()

    if (gradesArray.isNotEmpty()) {
        println("\n$reset---$bold Результаты анализа$reset ---")
        println("$blue Средний балл: ${getAG(gradesArray)}")
        println("$red Кол-во двоек: ${countTwos(gradesArray)}")
        println("$cyan Процент отличников (оценка 5): ${getEP(gradesArray)}%")
    }else{
        println("$white Массив оценок пуст")
    }
}