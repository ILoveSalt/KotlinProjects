package oop.l2

class Lion (val name: String,) {
    fun roar() = println("$name рычит: Ррррр!")
    }
class Elephant(val name: String) {
    fun trumpet() = println("$name трубит: Ууууу!")
}
class Monkey(val name: String) {
    fun chatter() = println("$name кричит: У-а-а!")
}
class Wolf(val name: String) {
    fun holw() = println("$name воет: Ауууу!")
}

class Zoo{
    private val animals = mutableListOf<Any>()
    private val capacity = 4

    fun addAnimal(animal: Any): Boolean{
        if (animals.size < capacity){
            animals.add(animal)
            return true
        }
        return false
    }

    fun performRollCall(){
        println("\n=== Перекличка в зоопарке ===")
        for (animal in animals) {
            when(animal){
                is Lion -> animal.roar()
                is Elephant -> animal.trumpet()
                is Monkey -> animal.chatter()
                is Wolf -> animal.holw()
                else -> println("Неизвестное животное!")
            }
        }
    }
}
fun main(){
    val MyZoo = Zoo()

    MyZoo.addAnimal(Lion("Симба"))
    MyZoo.addAnimal(Elephant("Дамбо"))
    MyZoo.addAnimal(Monkey("Плюш"))
    MyZoo.addAnimal(Wolf("Альфа"))

    MyZoo.performRollCall()
}