package project6

fun main(){
    val user1Hobbies: Set<String> = setOf("чтение", "спорт", "музыка")
    val user2Hobbies: Set<String> = setOf("музыка", "путешествие", "спорт")

    val common = user1Hobbies.intersect(user2Hobbies)

    println("Общие интересы $common")
}