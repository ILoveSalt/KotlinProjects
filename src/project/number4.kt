package project
//only even number
fun main(){

    for (i in 10..20){
        if (i % 2 == 1){
            continue
        }
        println("Четные последовательные числа $i")
    }
}