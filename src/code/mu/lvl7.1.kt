package code.mu

fun main(){
//fun main(){
//    val x = readln().toInt()
//
//    println(x*x)
//}
//fun main(){
//    val x = readln().toDouble()
//    println(x*x)
//}
//fun main(){
//    val x = 10
//    val y = 40
//
//    println(x+y)
//}
//fun main(){
//
//    val x = readln().toInt().toDouble()
//    val y = readln().toInt().toDouble()
//
//    println(x/y)
//}
//fun main(){
//    val x = readln().toDouble().toInt()
//    if (x % 2 == 0)
//        println("четное")
//    else
//        println("не четное")
//}
fun func(list: List<Int>){
    for(i in list){
        if(i < 10) print(0)
        if (i == list.last()) print(i)
        else print("$i.")
    }
}
val list: List<Int> = listOf(24, 3, 2009)

func(list)

}