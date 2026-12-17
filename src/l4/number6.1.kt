package l4

fun main(){

    val balances: IntArray = intArrayOf(100, -50, 200, -10, 0)

    for (i in balances.indices){
        if (balances[i] < 0){
            balances[i] = 0

        }
        println(balances.toList())
    }
}