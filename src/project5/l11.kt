package project5

fun findMax(x: Int, y: Int, z: Int): Int {
  var  maxNumber = x
    if (y > maxNumber) maxNumber = y
    if (z > maxNumber) maxNumber = z
    return maxNumber
}
fun main(){
    val x = readln().toInt()
    val y = readln().toInt()
    val z = readln().toInt()
    println("Самое большое число из $x $y $z -- ${findMax(x, y, z)}")
}