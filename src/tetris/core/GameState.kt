package tetris.core

import kotlin.random.Random

/**
 * Полное состояние партии: стакан, активная фигура, очередь фигур, счёт, линии, уровень.
 *
 * Логика намеренно не знает ничего про консоль и сеть: её дёргает игровой цикл
 * (например, [tetris.mode.SinglePlayerMode]), а рендер и сеть читают состояние.
 */
class GameState(val nickname: String, seed: Long = System.nanoTime()) {

    val board = Board()

    private var bag = newBag(seed)

    /**
     * Активная фигура. Сеттер `internal` нужен внутренним проверкам (см. [tetris.SelfTest]),
     * игровой код меняет фигуру только через методы ниже.
     */
    var piece: Piece? = null
        internal set

    var nextType: PieceType = bag.next()
        private set

    var score: Int = 0
        private set

    var lines: Int = 0
        private set

    var level: Int = 1
        private set

    var gameOver: Boolean = false
        private set

    var paused: Boolean = false

    init {
        restart()
    }

    /** Начать партию заново. */
    fun restart() {
        val newSeed = System.nanoTime()
        board.clear()
        bag = newBag(newSeed)
        nextType = bag.next()
        score = 0
        lines = 0
        level = 1
        gameOver = false
        paused = false
        spawn()
    }

    /** Интервал падения фигуры в миллисекундах для текущего уровня. */
    val gravityIntervalMs: Long
        get() = gravityForLevel(level)

    /** Одна ступенька гравитации: фигура падает на одну клетку или фиксируется на дне. */
    fun tick() {
        if (paused || gameOver) return
        val current = piece ?: return
        val dropped = current.moved(dy = 1)
        if (board.canPlace(dropped)) piece = dropped else lockAndSpawn()
    }

    /** Сдвиг по горизонтали. @return получилось ли сдвинуть. */
    fun moveHorizontal(dx: Int): Boolean {
        if (paused || gameOver) return false
        val current = piece ?: return false
        val moved = current.moved(dx = dx)
        if (!board.canPlace(moved)) return false
        piece = moved
        return true
    }

    /**
     * Мягкий сброс (клавиша «вниз»): на клетку вниз, +1 очко за клетку.
     * Если падать больше некуда — фигура фиксируется.
     */
    fun softDrop(): Boolean {
        if (paused || gameOver) return false
        val current = piece ?: return false
        val dropped = current.moved(dy = 1)
        if (board.canPlace(dropped)) {
            piece = dropped
            score += SCORE_PER_SOFT_DROP_CELL
            return true
        }
        lockAndSpawn()
        return false
    }

    /** Жёсткий сброс (пробел): фигура падает до дна, +2 очка за клетку. */
    fun hardDrop() {
        if (paused || gameOver) return
        val current = piece ?: return
        var target = current
        var cells = 0
        while (board.canPlace(target.moved(dy = 1))) {
            target = target.moved(dy = 1)
            cells++
        }
        piece = target
        score += cells * SCORE_PER_HARD_DROP_CELL
        lockAndSpawn()
    }

    /** Поворот фигуры с пинками SRS. */
    fun rotate(clockwise: Boolean): Boolean {
        if (paused || gameOver) return false
        val current = piece ?: return false
        val from = current.rotation
        val to = if (clockwise) (from + 1) and 3 else (from + 3) and 3
        for (kick in Srs.kicks(current.type, from, to)) {
            val candidate = Piece(current.type, to, current.x + kick.x, current.y + kick.y)
            if (board.canPlace(candidate)) {
                piece = candidate
                return true
            }
        }
        return false
    }

    /** Тень фигуры — место, где она окажется после падения. */
    fun ghost(): Piece? {
        val current = piece ?: return null
        var projected = current
        while (board.canPlace(projected.moved(dy = 1))) projected = projected.moved(dy = 1)
        return projected
    }

    fun togglePause() {
        if (gameOver) return
        paused = !paused
    }

    /** Стакан вместе с активной фигурой — то, что уходит в сеть и в панель соперника. */
    fun snapshotGrid(): Array<Array<PieceType?>> = board.snapshotWith(piece)

    /** Поставить фигуру жёстко на указанную позицию (используется в проверках). */
    internal fun placePiece(type: PieceType, rotation: Int, x: Int, y: Int) {
        piece = Piece(type, rotation, x, y)
    }

    private fun spawn() {
        val type = nextType
        nextType = bag.next()
        val spawned = Piece(type, 0, spawnX(type), SPAWN_Y)
        piece = spawned
        if (!board.canPlace(spawned)) {
            piece = null
            gameOver = true
        }
    }

    /** Горизонтальная позиция спавна: фигура по центру стакана (как в SRS). */
    private fun spawnX(type: PieceType): Int = (board.width - type.boxSize) / 2

    private fun lockAndSpawn() {
        val current = piece ?: return
        board.lock(current)
        piece = null
        val cleared = board.clearLines()
        if (cleared > 0) {
            score += scoreForLines(cleared, level)
            lines += cleared
            level = levelForLines(lines)
        }
        spawn()
    }

    private fun newBag(seed: Long): PieceBag = PieceBag(Random(seed))

    companion object {
        /** Очки за одновременное удаление 1/2/3/4 линий (до умножения на уровень). */
        val LINE_SCORES = intArrayOf(0, 100, 300, 500, 800)

        /** За каждые [LINES_PER_LEVEL] линий уровень растёт на единицу. */
        const val LINES_PER_LEVEL = 10

        const val SCORE_PER_SOFT_DROP_CELL = 1
        const val SCORE_PER_HARD_DROP_CELL = 2

        const val BASE_GRAVITY_MS = 800L
        const val GRAVITY_STEP_MS = 65L
        const val MIN_GRAVITY_MS = 70L

        /** Начальная позиция по Y: строка фигуры попадает в первую видимую строку стакана. */
        const val SPAWN_Y = -1

        fun scoreForLines(clearedLines: Int, level: Int): Int =
            LINE_SCORES[clearedLines.coerceIn(0, 4)] * level

        fun levelForLines(totalLines: Int): Int = 1 + totalLines.coerceAtLeast(0) / LINES_PER_LEVEL

        fun gravityForLevel(level: Int): Long =
            (BASE_GRAVITY_MS - (level - 1).toLong() * GRAVITY_STEP_MS).coerceAtLeast(MIN_GRAVITY_MS)
    }
}
