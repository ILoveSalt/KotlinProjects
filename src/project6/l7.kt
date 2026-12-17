package project6

fun main(){

    val listword: List<String> = listOf("реклама", "купи", "акция", "бесплатно")

    val message = ("Внимание проходит акция!")
    val lowerMessage = message.lowercase()

    val IsSpam = listword.any {keyword -> lowerMessage.contains(keyword)}

    if (IsSpam) {
        println("Сообщение заблокировано, обнаружен спам!")
    }else
    {
        println("Сообщение отправлено!")
    }


}