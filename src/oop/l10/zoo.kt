package oop.l10

abstract class Animal(val name: String) {
    abstract fun feed()
}
class Lion(name: String) : Animal(name) {
    override fun feed() {
        println("Лев $name ест мясо.")
    }
}

class Elephant(name: String) : Animal(name) {
    override fun feed() {
        println("Слон $name ест траву")
    }
}

class Penguin(name: String) : Animal(name) {
    override fun feed() {
        println("Пингвин $name ест рыбу")
    }
}
class zayats(name: String) : Animal(name) {
    override fun feed() {
        println("")
    }
}

fun main(){
    val zoo: List<Animal> = listOf(
        Lion("Симба"),
        Elephant("Дамбо"),
        Penguin("Шкипер")
    )

    for (animal in zoo) {
        animal.feed()
    }
}