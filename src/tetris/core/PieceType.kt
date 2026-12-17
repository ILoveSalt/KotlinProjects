package tetris.core

/** Клетка внутри бокса фигуры (координаты относительно верхнего левого угла бокса). */
data class Cell(val x: Int, val y: Int)

/**
 * Семь классических тетромино.
 *
 * Матрица задана в состоянии "спавн" (0 поворотов). Для I используется бокс 4x4,
 * для остальных — 3x3. Это в точности соответствует системе вращения SRS,
 * поэтому повороты получаются обычным поворотом матрицы по часовой стрелке.
 *
 * Состояние "в воздухе" (фигура ещё не опустилась) хранится в [Piece].
 */
enum class PieceType(private val base: Array<BooleanArray>) {

    I(
        arrayOf(
            booleanArrayOf(false, false, false, false),
            booleanArrayOf(true, true, true, true),
            booleanArrayOf(false, false, false, false),
            booleanArrayOf(false, false, false, false)
        )
    ),

    O(
        arrayOf(
            booleanArrayOf(false, true, true),
            booleanArrayOf(false, true, true),
            booleanArrayOf(false, false, false)
        )
    ),

    T(
        arrayOf(
            booleanArrayOf(false, true, false),
            booleanArrayOf(true, true, true),
            booleanArrayOf(false, false, false)
        )
    ),

    S(
        arrayOf(
            booleanArrayOf(false, true, true),
            booleanArrayOf(true, true, false),
            booleanArrayOf(false, false, false)
        )
    ),

    Z(
        arrayOf(
            booleanArrayOf(true, true, false),
            booleanArrayOf(false, true, true),
            booleanArrayOf(false, false, false)
        )
    ),

    J(
        arrayOf(
            booleanArrayOf(true, false, false),
            booleanArrayOf(true, true, true),
            booleanArrayOf(false, false, false)
        )
    ),

    L(
        arrayOf(
            booleanArrayOf(false, false, true),
            booleanArrayOf(true, true, true),
            booleanArrayOf(false, false, false)
        )
    );

    /** Размер бокса фигуры: 4 для I, 3 для остальных. */
    val boxSize: Int get() = base.size

    /** Клетки фигуры для каждого из четырёх поворотов (0..3). */
    private val rotationCells: List<List<Cell>> by lazy { buildRotationCells() }

    /** Клетки фигуры в заданном повороте. Значение поворота нормализуется по модулю 4. */
    fun cells(rotation: Int): List<Cell> = rotationCells[rotation and 3]

    private fun buildRotationCells(): List<List<Cell>> {
        val spawn = cellsOf(base)
        // O-фигура при повороте не должна смещаться, поэтому у неё все повороты одинаковы.
        if (this == O) return List(4) { spawn }

        val result = ArrayList<List<Cell>>(4)
        var current = base
        repeat(4) {
            result.add(cellsOf(current))
            current = rotateClockwise(current)
        }
        return result
    }

    private fun cellsOf(matrix: Array<BooleanArray>): List<Cell> {
        val cells = ArrayList<Cell>(4)
        for (y in matrix.indices) {
            for (x in matrix[y].indices) {
                if (matrix[y][x]) cells.add(Cell(x, y))
            }
        }
        return cells
    }

    private fun rotateClockwise(source: Array<BooleanArray>): Array<BooleanArray> {
        val n = source.size
        return Array(n) { row -> BooleanArray(n) { column -> source[n - 1 - column][row] } }
    }

    companion object {
        /** ASCII-имя фигуры для отладочных выводов. */
        fun shortName(type: PieceType): String = when (type) {
            I -> "I"; O -> "O"; T -> "T"; S -> "S"; Z -> "Z"; J -> "J"; L -> "L"
        }
    }
}
