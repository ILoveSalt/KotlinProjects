package proverka

fun main()
{

 println("Введите название растения: ")
    val name = readln().toString()
 println("Напиши требуемую температуру растения: ")
    val temp = readln().toInt()
 println("Введите требуемый уровень влажности для растения: ")
    val vlash = readln().toInt()
 println("Светолюбимое ли растение? (True/False): ")
    val svet = readln().toBoolean()

 println("Введите температуру воздуха: ")
    val temp2 = readln().toInt()
 println("Введите влажность воздуха: ")
    val vlash2 = readln().toInt()
 println("Есть ли освещение? (True/False): ")
    val svet2 = readln().toBoolean()

 if (temp2 < temp)
     println("Слишком маленькая температура воздуха")
    else if (temp2 == temp){
        println("Нормальная температура для растения")
 }
    if (vlash < vlash2)
        println("Слишком маленькая влажность воздуха")
    else if (vlash2 < vlash){
        println("Нормальная влажность воздуха для растения")
    }
    if (svet == false)
        println("Растение любит когда освещенно")
       else if (svet == true){
           println("Растению не нравится когда освещенно")
    }
           if (temp < temp2 && vlash < vlash2 && svet2 == true)
               println("Вашему растение должно быть в тепле, так-же в помещении где влажно и Освещенно")
           else if (temp == temp2 && vlash == vlash2 && svet2 == false){
               println("Вашему растение будет комфортно без освещения")
           }


}