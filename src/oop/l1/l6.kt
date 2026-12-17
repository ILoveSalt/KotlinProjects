package oop.l1

class Student (
    val name: String,
    val grades: List<Int>
){
    fun getAverage(): Double{
        if (grades.isEmpty()) return 0.0
        return grades.average()
    }

    fun isExcellent(): Boolean{
        return getAverage() >= 4.5
    }
}
fun main(){
    val student = Student("Петя Петров", listOf(4,4,5,5,5))

    println("Имя: ${student.name}")
    println("Средний балл: ${student.grades}")
    println("Отличник: ${student.isExcellent()}")
}