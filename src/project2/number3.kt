package project2
//Упорядоченные цифры
fun main(){

    val a = readln()
    var b = true

    for (i in 0 until a.length - 1){
        if (a[i]< a[i + 1]){
            b = false
            break
        }
    }
    if (b){
        println("YES")
    }else
        println("NO")
}
