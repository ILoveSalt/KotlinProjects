package project5

fun glasnie(text: String): Int {
    val vowels = setOf('а', 'и', 'у', 'е', 'о', 'э', 'ю', 'я', 'ё')

    var count = 0
    for(char in text) {
        if (char.lowercaseChar() in vowels) {
            count++
        }
    }
    return count
}
fun main(){
    println("Введите текст или слово: ")

    val text = readln()
    val vowelsCount = glasnie(text)

    println("Кол-во гласных в $text - $vowelsCount")
}