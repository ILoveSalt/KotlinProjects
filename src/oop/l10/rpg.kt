package oop.l10

interface Attackable{
    fun attack(target: Character)
}

interface Defendable{
    fun defend(damage: Int)
}

abstract class Character(val name: String, var hp: Int) : Attackable, Defendable{
    override fun defend(damage: Int) {
        hp -= damage
        if (hp < 0) hp = 0
        println("$name получает $damage урона. Осталось здоровья $hp")
    }
}
class Warrior(name: String, hp: Int) : Character(name, hp){
    override fun attack(target: Character) {
        println("Воин $name бьет мечом!")
        target.defend(20)
    }
}

class Mage(name: String, hp: Int) : Character(name, hp){
    override fun attack(target: Character) {
        println("Маг $name запускает огненный шар!")
        target.defend(25)
    }
}

fun main(){
    val hero1: Character = Warrior("Артур", 100)
    val hero2: Character = Mage("Николас", 80)

    while (hero1.hp > 0 && hero2.hp > 0) {
        hero1.attack(hero2)
        if (hero2.hp <= 0) {
            println("${hero1.name} победил!")
            break
        }

        hero2.attack(hero1)
        if (hero1.hp <= 0) {
            println("${hero2.name} победил!")
            break
        }
    }
}