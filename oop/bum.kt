package oop

import utils.printColorln

class Employee {
    var name: String = ""
    var age: Int = 0
    var salary: Int = 0
}
fun main(){
    val user1 = Employee()

    user1.name = "John"
    user1.age = 25
    user1.salary = 1000

    val user2 = Employee()

    user2.name = "eric"
    user2.age = 26
    user2.salary = 2000

    printColorln("&#ffd600У нас есть работники месяца - ${user1.name} и ${user2.name}, им по ${user1.age}, ${user2.age} лет и ех зарплата в месяц ${user1.salary}руб и &#f40000${user2.salary}руб")
}
