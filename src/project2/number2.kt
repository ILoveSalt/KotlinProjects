package project2
//Ведьмак
fun main(){

    var amount = readln().toInt()

    var vl1 = 0
    var vl5 = 0
    var vl10 = 0
    var vl25 = 0

    while (amount >= 25){
        vl25++
        amount -= 25
    }
    while (amount >= 10) {
        vl10++
        amount -= 10
    }
    while (amount >= 5){
        vl5++
        amount -= 5
    }
    while (amount >= 1){
        vl1++
        amount -= 1
    }
    println("Кол-во монет по 25 - $vl25")
    println("Кол-во монет по 10 - $vl10")
    println("Кол-во монет по 5 - $vl5")
    println("Кол-во монет по 1 - $vl1")



}
