package oop

class Dog {
    var name: String = ""
    var age : Int = 0

    fun bark(){
        println("$name говорит: Гав!")
    }
}
fun main(){
    val dog1 = Dog()
    dog1.name = "Бобик"
    dog1.age = 3
    dog1.bark()
}