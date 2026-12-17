package tetris.core

/**
 * Таблицы «пинков» (сдвигов) системы вращения SRS.
 *
 * Смещения записаны уже в экранных координатах: X — вправо, Y — вниз
 * (в классических таблицах Y направлен вверх, поэтому знаки инвертированы).
 */
object Srs {

    /** Смещения для J, L, S, T, Z. */
    private val JLSTZ: Map<Pair<Int, Int>, List<Cell>> = mapOf(
        (0 to 1) to kicks(0, 0, -1, 0, -1, -1, 0, 2, -1, 2),
        (1 to 0) to kicks(0, 0, 1, 0, 1, 1, 0, -2, 1, -2),
        (1 to 2) to kicks(0, 0, 1, 0, 1, 1, 0, -2, 1, -2),
        (2 to 1) to kicks(0, 0, -1, 0, -1, -1, 0, 2, -1, 2),
        (2 to 3) to kicks(0, 0, 1, 0, 1, -1, 0, 2, 1, 2),
        (3 to 2) to kicks(0, 0, -1, 0, -1, 1, 0, -2, -1, -2),
        (3 to 0) to kicks(0, 0, -1, 0, -1, 1, 0, -2, -1, -2),
        (0 to 3) to kicks(0, 0, 1, 0, 1, -1, 0, 2, 1, 2)
    )

    /** Смещения для I-фигуры (собственная таблица SRS). */
    private val I: Map<Pair<Int, Int>, List<Cell>> = mapOf(
        (0 to 1) to kicks(0, 0, -2, 0, 1, 0, -2, 1, 1, -2),
        (1 to 0) to kicks(0, 0, 2, 0, -1, 0, 2, -1, -1, 2),
        (1 to 2) to kicks(0, 0, -1, 0, 2, 0, -1, -2, 2, 1),
        (2 to 1) to kicks(0, 0, 1, 0, -2, 0, 1, 2, -2, -1),
        (2 to 3) to kicks(0, 0, 2, 0, -1, 0, 2, -1, -1, 2),
        (3 to 2) to kicks(0, 0, -2, 0, 1, 0, -2, 1, 1, -2),
        (3 to 0) to kicks(0, 0, 1, 0, -2, 0, 1, 2, -2, -1),
        (0 to 3) to kicks(0, 0, -1, 0, 2, 0, -1, -2, 2, 1)
    )

    private val NO_KICK = listOf(Cell(0, 0))

    /**
     * Список сдвигов, которые нужно проверить по порядку при повороте
     * из состояния [from] в состояние [to]. Первый подходящий сдвиг — победитель.
     */
    fun kicks(type: PieceType, from: Int, to: Int): List<Cell> {
        if (type == PieceType.O) return NO_KICK
        val table = if (type == PieceType.I) I else JLSTZ
        return table[(from and 3) to (to and 3)] ?: NO_KICK
    }

    /** Вспомогательная сборка списка из пар (dx, dy). */
    private fun kicks(vararg offsets: Int): List<Cell> {
        require(offsets.size % 2 == 0) { "Ожидались пары (dx, dy), получено: ${offsets.size}" }
        return List(offsets.size / 2) { index -> Cell(offsets[index * 2], offsets[index * 2 + 1]) }
    }
}
