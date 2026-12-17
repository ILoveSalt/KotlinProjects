package tetris.mode

import tetris.core.GameState
import tetris.input.GameKey
import tetris.input.KeySource
import tetris.render.PlayerPanel
import tetris.render.Renderer
import tetris.render.Screen

/** Общие настройки игрового цикла. */
internal object GameLoop {
    /** ~60 кадров в секунду: отрисовка и опрос клавиатуры. */
    const val FRAME_INTERVAL_MS = 16L

    /** Ограничение шага времени, чтобы после паузы окна фигура не «прыгала» вниз. */
    const val MAX_STEP_MS = 120L
}

/**
 * Одиночный режим (Singleplayer).
 *
 * Игровой цикл забрать нажатия из очереди → применить гравитацию → нарисовать кадр.
 * Чтение клавиатуры живёт в собственном потоке [KeySource], поэтому цикл никогда
 * не блокируется на вводе.
 */
class SinglePlayerMode(
    private val nickname: String,
    private val keys: KeySource,
    private val renderer: Renderer,
    private val screen: Screen
) {

    fun run() {
        val state = GameState(nickname)
        var gravityAccumulatorMs = 0L
        var lastFrameNanos = System.nanoTime()
        var running = true

        screen.begin()
        try {
            while (running) {
                val now = System.nanoTime()
                val deltaMs = minOf((now - lastFrameNanos) / 1_000_000L, GameLoop.MAX_STEP_MS)
                lastFrameNanos = now

                for (key in keys.drain()) {
                    when (key) {
                        GameKey.LEFT -> state.moveHorizontal(-1)
                        GameKey.RIGHT -> state.moveHorizontal(1)
                        GameKey.DOWN -> {
                            state.softDrop()
                            gravityAccumulatorMs = 0
                        }

                        GameKey.HARD_DROP -> {
                            state.hardDrop()
                            gravityAccumulatorMs = 0
                        }

                        GameKey.ROTATE_CW -> state.rotate(true)
                        GameKey.ROTATE_CCW -> state.rotate(false)
                        GameKey.PAUSE -> state.togglePause()
                        GameKey.RESTART -> {
                            state.restart()
                            gravityAccumulatorMs = 0
                        }

                        GameKey.QUIT -> running = false
                        // Enter завершает партию только на экране проигрыша — чтобы не выйти случайно.
                        GameKey.CONFIRM -> if (state.gameOver) running = false
                        GameKey.UNKNOWN -> Unit
                    }
                }

                if (!state.paused && !state.gameOver) {
                    gravityAccumulatorMs += deltaMs
                    while (gravityAccumulatorMs >= state.gravityIntervalMs) {
                        gravityAccumulatorMs -= state.gravityIntervalMs
                        state.tick()
                    }
                }

                screen.draw(renderer.singlePlayer(panel(state)))
                Thread.sleep(GameLoop.FRAME_INTERVAL_MS)
            }
        } finally {
            screen.end()
        }
    }

    private fun panel(state: GameState): PlayerPanel = PlayerPanel(
        caption = state.nickname,
        grid = state.board.snapshot(),
        piece = state.piece,
        ghost = state.ghost(),
        nextType = state.nextType,
        score = state.score,
        lines = state.lines,
        level = state.level,
        showLevel = true,
        gameOver = state.gameOver,
        status = statusOf(state)
    )

    private fun statusOf(state: GameState): List<String> = when {
        state.gameOver -> listOf("GAME OVER", "", "R - restart", "Q - menu")
        state.paused -> listOf("PAUSED", "", "P - resume", "Q - menu")
        else -> listOf("P - pause", "Q - menu", "", "arrows/WASD")
    }
}
