package l5

fun main(){

    val readOnlyList: MutableList<String> = mutableListOf("А", "Б", "В")

    readOnlyList.add("Г")


    println(readOnlyList)

}