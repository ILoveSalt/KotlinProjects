package l2

fun main(){

    var attemps:Int = 0

    while (true) {
        attemps++
        println("Попытка №$attemps")

    if (attemps == 3) {

        println("Достигнут лимит. Выход")
        break
    }
    }

}