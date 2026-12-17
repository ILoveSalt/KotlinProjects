package project2
//Одинаковые цифры
fun main(){

    val a = readln()
    val b = a.all { it == a[0] }

    if (b){
        println("true")
    }else{
        println("false")
    }
}
