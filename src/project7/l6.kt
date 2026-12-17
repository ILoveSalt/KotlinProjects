package project7

fun main(){
    val gladiator: Map<String, Map<String, Int>> = mapOf(
        "Спартак" to mapOf("Сила" to 90, "Ловкость" to 80, "Здоровье" to 100),
        "Максимус" to mapOf("Сила" to 85, "Ловкость" to 95, "Здоровье" to 90)
    )

    for((name, stats) in gladiator){
        val totalPower = stats.values.sum()
        println("$name: общая мощь $totalPower")
    }
}