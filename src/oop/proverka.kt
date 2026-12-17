package oop

class Bus(val seats: Int = 12, val maxSpeed: Int = 160) {
    val passengers = mutableListOf<String>()
    var speed = 0
        private set

    val hasEmptySeats: Boolean
        get() = passengers.size < seats

    fun board(name: String) {
        if (hasEmptySeats) {
            passengers.add(name)
            println("$name сел в автобус. Пассажиров: ${passengers.size}/$seats")
        } else println("Мест нет!")
    }

    fun unboard(name: String) {
        if (passengers.remove(name)) println("$name вышел из автобуса.")
        else println("$name в автобусе нет.")
    }

    fun speedUp(delta: Int) {
        speed = (speed + delta).coerceAtMost(maxSpeed)
        println("Увеличил скорость: $speed")
    }

    fun speedDown(delta: Int) {
        speed = (speed - delta).coerceAtLeast(0)
        println("Снизил скорость: $speed")
    }

    operator fun contains(name: String) = name in passengers //in
    operator fun plusAssign(name: String) { board(name) } //+=
    operator fun minusAssign(name: String) { unboard(name) } //-=

    override fun toString() = "Школьный автобус (скорость = $speed км/час, мест = $seats, свободно = ${hasEmptySeats})"
}

fun main() {
    val bus = Bus()
    bus += "Аня"
    bus += "Боря"
    bus += "Гоша"
    bus += "Егор"
    bus += "Данил"
    bus += "Миша"
    bus += "Али"
    bus += "Максим"
    bus += "Назар"
    bus += "Маша"
    bus += "Виталик"
    bus.speedUp(60)
    println("Аня в автобусе: ${"Аня" in bus}")
    println("Дима в автобусе: ${"Дима" in bus}")
    println("Егор в автобусе: ${"Егор" in bus}")
    bus.speedUp(110)
    bus.speedDown(160)
    bus -= "Боря"
    bus -= "Егор"
    bus -= "Данил"
    bus -= "Виталик"
    println(bus)
}