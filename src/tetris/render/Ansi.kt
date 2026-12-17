package tetris.render

import tetris.core.PieceType

/** Цвет в формате truecolor (24 бита), поддерживается Windows Terminal, Linux-терминалами и консолью IntelliJ. */
data class Rgb(val r: Int, val g: Int, val b: Int)

/**
 * Управляющие последовательности ANSI: позиционирование курсора, цвет, курсор.
 *
 * Весь вывод игры идёт через [Screen], который собирает кадр в буфер и печатает
 * его одним куском — экран не мерцает.
 */
object Ansi {
    /** Управляющий символ CSI начинается с ESC и '['; функции ниже подставляют '[' сами. */
    const val ESC = "\u001B"
    const val RESET = "\u001B[0m"
    const val CLEAR_SCREEN = "\u001B[2J"
    const val HIDE_CURSOR = "\u001B[?25l"
    const val SHOW_CURSOR = "\u001B[?25h"

    /** Перевести курсор в строку [row] (с 1) и колонку [column] (с 1). */
    fun cursor(row: Int, column: Int): String = "$ESC[$row;${column}H"

    fun background(color: Rgb): String = "$ESC[48;2;${color.r};${color.g};${color.b}m"

    fun foreground(color: Rgb): String = "$ESC[38;2;${color.r};${color.g};${color.b}m"

    private val ESCAPE_PATTERN = Regex("\u001B\\[[0-9;?]*[A-Za-z]")

    /** Убрать ANSI-коды — нужен для расчёта видимой ширины строки и для отладочного вывода. */
    fun strip(text: String): String = ESCAPE_PATTERN.replace(text, "")

    fun visibleLength(text: String): Int = strip(text).length

    /** Дополнить строку пробелами до видимой ширины [width] (пробелы не занимают место в кадре). */
    fun padVisible(text: String, width: Int): String {
        val missing = width - visibleLength(text)
        return if (missing <= 0) text else text + " ".repeat(missing)
    }

    /** Отцентрировать текст в колонке видимой ширины [width]. */
    fun centerVisible(text: String, width: Int): String {
        val length = visibleLength(text)
        if (length >= width) return text
        val left = (width - length) / 2
        return " ".repeat(left) + text + " ".repeat(width - length - left)
    }
}

/**
 * Цветовая тема. В режиме [colored] = false рисуются только символы ASCII,
 * чтобы игру можно было запускать в терминалах без поддержки ANSI.
 */
class Theme(val colored: Boolean = true) {

    val pieceColors: Map<PieceType, Rgb> = mapOf(
        PieceType.I to Rgb(0, 226, 226),
        PieceType.O to Rgb(240, 214, 0),
        PieceType.T to Rgb(168, 78, 226),
        PieceType.S to Rgb(52, 208, 78),
        PieceType.Z to Rgb(232, 62, 62),
        PieceType.J to Rgb(62, 106, 226),
        PieceType.L to Rgb(240, 148, 24)
    )

    val emptyBackground: Rgb = Rgb(22, 22, 32)
    val ghostBackground: Rgb = Rgb(72, 72, 92)
    val border: Rgb = Rgb(150, 155, 180)
    val text: Rgb = Rgb(222, 222, 235)
    val accent: Rgb = Rgb(110, 214, 255)
    val warning: Rgb = Rgb(255, 122, 122)

    /** Клетка заполнена: два символа, чтобы клетка выглядела квадратной. */
    fun block(color: Rgb): String = if (colored) Ansi.background(color) + "  " + Ansi.RESET else "[]"

    /** Пустая клетка стакана. */
    fun emptyCell(): String = if (colored) Ansi.background(emptyBackground) + "  " + Ansi.RESET else "  "

    /** Тень фигуры. */
    fun ghostCell(): String = if (colored) Ansi.background(ghostBackground) + "  " + Ansi.RESET else "::"

    fun borderText(text: String): String = paint(text, border)

    fun paint(text: String, color: Rgb): String =
        if (colored) Ansi.foreground(color) + text + Ansi.RESET else text

    fun colorOf(type: PieceType): Rgb = pieceColors[type] ?: text
}
