package oop.l10

interface PaymentMethod{
    fun pay(amount: Double)
}

class CreditCard : PaymentMethod{
    override fun pay(amount: Double) {
        println("Оплата $amount рубю банковской картой.")
    }
}

class EWallet : PaymentMethod{
    override fun pay(amount: Double) {
        println("Оплата $amount руб. через электронный кошелек.")
    }
}

class CryptoWallet : PaymentMethod{
    override fun pay(amount: Double) {
        println("Оплата $amount руб. через крипто кошелек.")
    }
}

fun checkout(method: List<PaymentMethod>){
    println("Введите сумму для оплаты: ")
    val amount = readln().toDouble()

    println("Выберите способ оплаты: 1 - карта, 2 - Электронный кошелек, 3 - крипто кошелек")
    val choice = readln().toInt()

    if (choice >= 1 && choice <= method.size) {
        method[choice - 1].pay(amount)
    } else{
        println("Неверный способ оплаты")
    }
}

fun main(){
    val method = listOf(CreditCard(), EWallet(), CryptoWallet())
    checkout(method)
}