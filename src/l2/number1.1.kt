package l2

fun main(){

    var energy: Int = 100

    while (energy > 0) {
        println("Энергия: $energy. Герой бежит...")
        energy -= 20
    }
    println("Силы закончились, герой устал")

}