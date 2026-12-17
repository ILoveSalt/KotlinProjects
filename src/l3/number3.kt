package l3

fun main(){

    for (i in 1..5){

        for (j in 1..5){
            if (i + j == 4){

                println("Нашли пару: $i + $j")
                break
            }

        }

    }


}