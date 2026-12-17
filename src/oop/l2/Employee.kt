package oop.l2

import hgds.hgdsEngine_lost.utils.*

open class Employee (
    val name: String,
    val salary: Double
){
    open fun displayInfo(){
        println("Сотрудник: $name, Зарплата: $salary")

    }
}

class Manager(
    name: String,
    salary: Double,
    val department: String
) : Employee(name, salary) {

    override fun displayInfo() {
        printColorln("&#00FFC1Менеджер: &#ACACA9$name, Отдел: &#FFE300$department&#ACACA9, Зарплата: &#03FF00$salary")
    }
}

class Developer(
    name: String,
    salary: Double,
    val language: String
) : Employee(name, salary) {

    override fun displayInfo() {
        printColorln("&#FFE300Разработчик: &#ACACA9$name, Язык: &#FFE300$language&#ACACA9, Зарплата: &#03FF00$salary")
    }
}

fun main(){
    val manager = Manager("Алексей", 120000.0, "Разработчик")
    val developer = Developer("Евгений", 250000.0, "C#")
    manager.displayInfo()
    developer.displayInfo()
}