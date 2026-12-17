package hgds.hgdsEngine_lost.utils

import java.util.regex.Pattern

fun String.hgdsColor(): String {
    var result = this

    val hexPattern = Pattern.compile("&#([A-Fa-f0-9]{6})")
    val matcher = hexPattern.matcher(result)
    while (matcher.find()) {
        val hexCode = matcher.group(1)
        val r = hexCode.substring(0, 2).toInt(16)
        val g = hexCode.substring(2, 4).toInt(16)
        val b = hexCode.substring(4, 6).toInt(16)
        val ansiHex = "\u001B[38;2;$r;$g;${b}m"
        result = result.replace("&#$hexCode", ansiHex)
    }

    val codes = mapOf(
        "&0" to "\u001B[30m", "&1" to "\u001B[34m", "&2" to "\u001B[32m",
        "&3" to "\u001B[36m", "&4" to "\u001B[31m", "&5" to "\u001B[35m",
        "&6" to "\u001B[33m", "&7" to "\u001B[37m", "&8" to "\u001B[90m",
        "&9" to "\u001B[94m", "&a" to "\u001B[92m", "&b" to "\u001B[96m",
        "&c" to "\u001B[91m", "&d" to "\u001B[95m", "&e" to "\u001B[93m",
        "&f" to "\u001B[97m", "&r" to "\u001B[0m"
    )

    codes.forEach { (mcCode, ansiCode) ->
        result = result.replace(mcCode, ansiCode)
    }

    return result + "\u001B[0m"
}

fun printColor(message: Any?) {
    print(message.toString().hgdsColor())
}

fun printColorln(message: Any?) {
    println(message.toString().hgdsColor())
}

// ---------------------- Типы (аналоги цел/вещ/лит/лог) ----------------------
typealias цел = Int
typealias вещ = Double
typealias лит = String
typealias лог = Boolean

// ---------------------- Логические константы ----------------------
val да: Boolean = true
val нет: Boolean = false

// ---------------------- Логика словами: и, или, не ----------------------
infix fun Boolean.и(другой: Boolean): Boolean = this && другой
infix fun Boolean.или(другой: Boolean): Boolean = this || другой
fun не(значение: Boolean): Boolean = !значение

// ---------------------- Вывод (аналог "вывод" в Кумире) ----------------------
/** Печатает значения через пробел и переводит строку. */
fun вывод(vararg значения: Any?) {
    println(выводСтрока(значения))
}

/** То же самое, что вывод — вариант с явным "перевод строки" в названии. */
fun выводл(vararg значения: Any?) {
    println(выводСтрока(значения))
}

/** Печать без перевода строки. */
fun выводБезПереноса(vararg значения: Any?) {
    print(выводСтрока(значения))
}

/** Собирает значения в одну строку: bool -> да/нет, массивы -> [1, 2, 3]. */
private fun выводСтрока(значения: Array<out Any?>): String =
    значения.joinToString(" ") { значение ->
        when (значение) {
            is Boolean -> if (значение) "да" else "нет"
            is IntArray -> значение.toList().toString()
            is DoubleArray -> значение.toList().toString()
            is Array<*> -> значение.joinToString(" ", "[", "]") { it.toString() }
            else -> значение?.toString() ?: ""
        }
    }

// ---------------------- Ввод (аналог "ввод" в Кумире) ----------------------
/** Введённая пользователем строка целиком. */
fun ввод(): String = readlnOrNull() ?: ""

/** Ввод с подсказкой: печатает подсказку и возвращает введённую строку. */
fun ввод(подсказка: String): String {
    print(подсказка)
    return ввод()
}

/** Целое число. Если введено не число — бросает ошибку. */
fun вводЦел(): цел = ввод().trim().toInt()

/** Ввод целого с подсказкой. */
fun вводЦел(подсказка: String): цел {
    print(подсказка)
    return вводЦел()
}

/** Целое число или null, если введено не число. */
fun вводЦелИлиNull(): цел? = ввод().trim().toIntOrNull()

/** Вещественное число. Запятая и точка равнозначны: "3,5" и "3.5". */
fun вводВещ(): вещ = ввод().trim().replace(',', '.').toDouble()

/** Ввод вещественного с подсказкой. */
fun вводВещ(подсказка: String): вещ {
    print(подсказка)
    return вводВещ()
}

/** Вещественное число или null, если введено не число. */
fun вводВещИлиNull(): вещ? = ввод().trim().replace(',', '.').toDoubleOrNull()

/** Логическое значение: принимает да/нет, yes/no, true/false, 1/0. */
fun вводЛог(): лог {
    val ответ = ввод().trim().lowercase()
    return when (ответ) {
        "да", "yes", "y", "true", "1", "+" -> true
        "нет", "no", "n", "false", "0", "-" -> false
        else -> throw IllegalArgumentException("Ожидалось «да» или «нет», а введено: $ответ")
    }
}

/** Ввод логического значения с подсказкой. */
fun вводЛог(подсказка: String): лог {
    print(подсказка)
    return вводЛог()
}

// ---------------------- Циклы (аналоги "нц ... кц") ----------------------
/**
 * Аналог "нц пока <условие> ... кц".
 *     var i = 1
 *     пока({ i <= 5 }) { вывод(i); i++ }
 * Условие — это блок { ... }, потому что оно проверяется каждый раз заново.
 */
inline fun пока(условие: () -> Boolean, тело: () -> Unit) {
    while (условие()) тело()
}

/**
 * Аналог "нц для i от A до B [шаг S] ... кц".
 *     для(от = 1, до = 5) { i -> вывод(i) }
 *     для(от = 10, до = 0, шаг = -2) { i -> вывод(i) }
 */
inline fun для(от: Int, до: Int, шаг: Int = 1, тело: (Int) -> Unit) {
    if (шаг == 0) throw IllegalArgumentException("Шаг не может быть равен нулю")
    var i = от
    if (шаг > 0) {
        while (i <= до) {
            тело(i)
            i += шаг
        }
    } else {
        while (i >= до) {
            тело(i)
            i += шаг
        }
    }
}

/**
 * Аналог "нц N раз ... кц". Счётчик идёт от 1 до количества.
 *     раз(3) { i -> вывод("шаг", i) }
 */
inline fun раз(количество: Int, тело: (Int) -> Unit) {
    var i = 1
    while (i <= количество) {
        тело(i)
        i += 1
    }
}

/** Визуальная метка начала блока, как "нц" в Кумире — просто выполняет тело. */
inline fun нц(тело: () -> Unit) {
    тело()
}

/** Визуальная метка конца блока, как "кц" в Кумире — ничего не делает. */
fun кц() {
}

// ---------------------- Условия ----------------------
/**
 * Аналог "если <условие> то ... иначе ... всё".
 *     если(x > 0, тогда = { вывод("плюс") }, иначе = { вывод("минус") })
 */
inline fun <T> если(условие: Boolean, тогда: () -> T, иначе: () -> T): T =
    if (условие) тогда() else иначе()

/** Аналог "если <условие> то ... всё" (без ветки иначе). */
inline fun если(условие: Boolean, тогда: () -> Unit) {
    if (условие) тогда()
}

/**
 * Аналог "выбор ... при ... иначе ... всё".
 *     выбор(x, 1 to { вывод("один") }, 2 to { вывод("два") }, иначе = { вывод("?") })
 */
fun выбор(значение: Any?, vararg варианты: Pair<Any?, () -> Unit>, иначе: () -> Unit = {}) {
    var найдено = false
    for ((ключ, действие) in варианты) {
        if (!найдено && ключ == значение) {
            действие()
            найдено = true
        }
    }
    if (!найдено) иначе()
}

// ---------------------- Полезные мелочи ----------------------
/** Аналог abs(x). */
fun модуль(x: вещ): вещ = kotlin.math.abs(x)

/** Аналог sqrt(x). */
fun корень(x: вещ): вещ = kotlin.math.sqrt(x)

