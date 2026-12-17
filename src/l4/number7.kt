package l4
//Журнал оценок

fun main()
{
    val score: IntArray = intArrayOf(5, 4, 2, 3, 5, 5, 3, 2, 5, 4, 5, 4, 2, 2, 3)

    val countTwo =  score.count { it == 2}

    val aScore = score.average()

    println("Кол-во двоек $countTwo")
    println("Сред. арифмет. оценок: $aScore")



}
