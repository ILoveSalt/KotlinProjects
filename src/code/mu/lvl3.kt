package code.mu

fun main(){
    val listMas = arrayOf(10, 50, 200, 44, 232, 495, 777, 989)
    for(i in listMas)
        if (i % 5 == 0){
            println(i)
        }
}