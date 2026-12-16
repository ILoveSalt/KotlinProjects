fun getDiscount(price: Int): Int {
    require(price >= 0) { "Цена не может быть отрицательной" }
    return price / 10
}

fun main() {
    println(getDiscount(100))  // 10
    println(getDiscount(-100)) // выбросит IllegalArgumentException
}
