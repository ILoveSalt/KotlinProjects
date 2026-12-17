package tetris.core

/**
 * Фигура на поле: тип, поворот (0..3) и позиция верхнего левого угла бокса.
 *
 * [y] может быть отрицательным — это «зона спавна» над видимой частью стакана.
 */
data class Piece(
    val type: PieceType,
    val rotation: Int,
    val x: Int,
    val y: Int
) {
    /** Все клетки фигуры в координатах стакана. */
    fun cells(): List<Cell> = type.cells(rotation).map { Cell(it.x + x, it.y + y) }

    /** Клетки, попадающие в видимую часть стакана (для отрисовки). */
    fun visibleCells(): List<Cell> = cells().filter { it.y >= 0 }

    /** Копия фигуры со смещением. */
    fun moved(dx: Int = 0, dy: Int = 0): Piece = copy(x = x + dx, y = y + dy)

    /** Строка фигуры (для отладки/тестов). */
    fun describe(): String = "Piece(${PieceType.shortName(type)}, r=$rotation, x=$x, y=$y)"
}
