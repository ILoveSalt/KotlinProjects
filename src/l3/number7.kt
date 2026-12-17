package l3

fun main(){

    for (i in 1..8){
        for (j in 1..8){
            if ((i +j) % 2 == 0){
                print("\u25A0 ")
            }else print("\u25A1 ")
        }
        println()
    }

}