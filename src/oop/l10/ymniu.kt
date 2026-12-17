package oop.l10

interface Controllable{
    fun turnOn()
    fun turnOff()
}
abstract class Device(val name:String, var isOn: Boolean = false) : Controllable{
    override fun turnOn() {
        isOn = true
        println("$name включено.")
    }
    override fun turnOff() {
        isOn = false
        println("$name выключен")
    }
}