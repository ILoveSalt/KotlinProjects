package oop.l1

import hgds.hgdsEngine_lost.utils.hgdsColor

class Inventory (
    val capacity : Int
) {
    private val items = mutableListOf<String>()

    fun addItem(item: String): Boolean {
        if (items.size < capacity) {
            items.add(item)
            return true
        }
        return false
    }

    fun removeItem(item: String): Boolean {
        return items.remove(item)
    }

    fun displayItems(){
        if (items.isEmpty()) {
            println("Интвентарь пуст.")
        }else{
            println("&fСодержимое инвентаря: &6${items.joinToString("&f,&6 ")}".hgdsColor())
        }
    }
}
fun main(){
    val inventory = Inventory(capacity = 3)

    println(inventory.addItem("VSS"))
    println(inventory.addItem("AK-47"))
    println(inventory.addItem("SVD"))
    println(inventory.addItem("M-16"))

    inventory.displayItems()

    inventory.removeItem("M-16")
}