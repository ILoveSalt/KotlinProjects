package tetris.core

/**
 * Стакан (игровое поле) 10x20.
 *
 * Индексация: [x] — слева направо (0..9), [y] — сверху вниз (0..19).
 * Значение [y] &lt; 0 — «зона спавна» над стаканом: там всегда пусто,
 * поэтому фигура может полностью находиться над видимой частью поля.
 */
class Board(val width: Int = WIDTH, val height: Int = HEIGHT) {

    private val cells: Array<Array<PieceType?>> = Array(height) { arrayOfNulls<PieceType>(width) }

    /** Клетка стакана или null, если координата вне поля. */
    fun cellAt(x: Int, y: Int): PieceType? = cells.getOrNull(y)?.getOrNull(x)

    fun setCell(x: Int, y: Int, type: PieceType?) {
        if (x in 0 until width && y in 0 until height) cells[y][x] = type
    }

    /** Координата внутри стакана (по Y допускается отрицательное значение — зона спавна). */
    fun isInside(x: Int, y: Int): Boolean = x >= 0 && x < width && y < height

    /** Клетка свободна: внутри поля и пуста (либо находится над полем). */
    fun isFree(x: Int, y: Int): Boolean = when {
        !isInside(x, y) -> false
        y < 0 -> true
        else -> cells[y][x] == null
    }

    /** Можно ли поставить фигуру в её текущей позиции. */
    fun canPlace(piece: Piece): Boolean = piece.cells().all { isFree(it.x, it.y) }

    /** Зафиксировать фигуру в стакане. */
    fun lock(piece: Piece) {
        for (cell in piece.cells()) setCell(cell.x, cell.y, piece.type)
    }

    /** Индексы полностью заполненных строк. */
    fun fullLines(): List<Int> = (0 until height).filter { y -> cells[y].all { it != null } }

    /**
     * Удаляет заполненные строки и опускает всё, что было выше.
     * @return количество удалённых строк (0..4 на одно падение фигуры).
     */
    fun clearLines(): Int {
        var cleared = 0
        var writeRow = height - 1
        for (readRow in height - 1 downTo 0) {
            if (cells[readRow].all { it != null }) {
                cleared++
                continue
            }
            if (writeRow != readRow) {
                System.arraycopy(cells[readRow], 0, cells[writeRow], 0, width)
            }
            writeRow--
        }
        while (writeRow >= 0) {
            cells[writeRow].fill(null)
            writeRow--
        }
        return cleared
    }

    fun clear() {
        for (row in cells) row.fill(null)
    }

    /** Копия состояния стакана (для отрисовки и передачи по сети). */
    fun snapshot(): Array<Array<PieceType?>> =
        Array(height) { y -> Array(width) { x -> cells[y][x] } }

    /** Копия состояния стакана вместе с активной фигурой. */
    fun snapshotWith(piece: Piece?): Array<Array<PieceType?>> {
        val copy = snapshot()
        piece?.cells()?.forEach { cell ->
            if (cell.y in 0 until height && cell.x in 0 until width) copy[cell.y][cell.x] = piece.type
        }
        return copy
    }

    /** Загрузить состояние (используется при тестах и при отрисовке поля соперника). */
    fun load(snapshot: Array<Array<PieceType?>>) {
        clear()
        for (y in 0 until minOf(height, snapshot.size)) {
            val row = snapshot[y]
            for (x in 0 until minOf(width, row.size)) cells[y][x] = row[x]
        }
    }

    /** Количество заполненных клеток (для отладочных проверок). */
    fun filledCount(): Int = cells.sumOf { row -> row.count { it != null } }

    companion object {
        const val WIDTH = 10
        const val HEIGHT = 20
    }
}
