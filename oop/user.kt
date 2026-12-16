package oop

class User(
    val name: String,
    val age: Int
)
val users = arrayOf(
    User("John", 21),
    User("Eric", 22),
    User("Kyle", 23)
)

fun main(){

    println("${users[1].name}, ${users[1].age}")
    println("${users[0].name}, ${users[0].age}")
}



