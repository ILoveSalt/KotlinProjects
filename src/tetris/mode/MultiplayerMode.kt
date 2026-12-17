package tetris.mode

import tetris.core.Board
import tetris.core.GameState
import tetris.core.PieceType
import tetris.input.GameKey
import tetris.input.KeySource
import tetris.net.MatchResult
import tetris.net.MatchmakingSession
import tetris.net.NetSnapshot
import tetris.net.NetworkRole
import tetris.render.Ansi
import tetris.render.PlayerPanel
import tetris.render.Renderer
import tetris.render.Screen

/**
 * Мультиплеер: поиск соперника по LAN (UDP-бродкаст) и партия по TCP.
 *
 * Экран поиска, обмен снимками и отрисовка двух панелей идут в одном игровом цикле,
 * а сеть и клавиатура работают в отдельных потоках — как требует ТЗ.
 */
class MultiplayerMode(
    private val nickname: String,
    private val udpPort: Int,
    private val keys: KeySource,
    private val renderer: Renderer,
    private val screen: Screen
) {

    fun run() {
        val session = MatchmakingSession(nickname, udpPort)
        session.start()
        screen.begin()
        try {
            val match = waitForOpponent(session) ?: return
            playMatch(match)
        } finally {
            session.dispose()
            screen.end()
        }
    }

    /** Экран «Fast Game»: показываем статус поиска, ждём UDP-ответ или отмену. */
    private fun waitForOpponent(session: MatchmakingSession): MatchResult? {
        while (true) {
            session.pollResult()?.let { return it }

            for (key in keys.drain()) {
                if (key == GameKey.QUIT) {
                    session.cancel()
                    return null
                }
            }

            if (session.isFinished()) {
                showMessage(
                    listOf(
                        "=== MULTIPLAYER: FAST GAME ===",
                        "",
                        session.statusText(),
                        "",
                        "Нажмите Q или Enter, чтобы вернуться в меню"
                    )
                )
                return null
            }

            screen.draw(searchFrame(session))
            Thread.sleep(GameLoop.FRAME_INTERVAL_MS)
        }
    }

    private fun searchFrame(session: MatchmakingSession): List<String> = listOf(
        "=== MULTIPLAYER: FAST GAME ===",
        "",
        "Никнейм:            ${nickname}",
        "Идентификатор:      ${session.uid}",
        "UDP-порт бродкаста: ${udpPort}",
        "TCP-порт:           ${session.localTcpPort}",
        "",
        "Статус:",
        session.statusText(),
        "",
        "Пакет поиска: TETRIS_HOST:${nickname}:${session.localTcpPort}:${session.uid}",
        "Рассылка: 255.255.255.255:${udpPort} каждую секунду",
        "",
        "Esc / Q — отменить поиск"
    )

    /** Сама партия: слева свой стакан, справа — стакан соперника (обмен раз в 100 мс). */
    private fun playMatch(match: MatchResult) {
        val link = match.link
        val state = GameState(nickname)
        val roleTitle = if (match.role == NetworkRole.HOST) "YOU (HOST)" else "YOU (CLIENT)"

        var gravityAccumulatorMs = 0L
        var sendAccumulatorMs = SEND_INTERVAL_MS
        var lastFrameNanos = System.nanoTime()
        var running = true
        var opponentSeen = false
        var result: List<String>? = null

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
                    GameKey.QUIT -> running = false
                    GameKey.CONFIRM -> if (state.gameOver) running = false
                    GameKey.RESTART, GameKey.UNKNOWN -> Unit
                }
            }

            if (!state.paused && !state.gameOver) {
                gravityAccumulatorMs += deltaMs
                while (gravityAccumulatorMs >= state.gravityIntervalMs) {
                    gravityAccumulatorMs -= state.gravityIntervalMs
                    state.tick()
                }
            }

            sendAccumulatorMs += deltaMs
            if (sendAccumulatorMs >= SEND_INTERVAL_MS) {
                sendAccumulatorMs = 0
                link.send(snapshotOf(state))
            }

            val opponent = link.opponentSnapshot()
            if (opponent != null) opponentSeen = true
            val opponentOver = opponent?.gameOver == true
            val opponentLeft = link.opponentDisconnected

            // Партия закончена, когда выбыли оба игрока либо соперник потерял связь.
            if (opponentLeft || (state.gameOver && opponentOver)) {
                result = resultLines(
                    match = match,
                    roleTitle = roleTitle,
                    myScore = state.score,
                    myLines = state.lines,
                    opponent = opponent,
                    opponentLeft = opponentLeft
                )
                running = false
            }

            screen.draw(
                renderer.multiplayer(
                    myPanel(state, roleTitle, opponentOver),
                    opponentPanel(opponent, opponentOver, opponentLeft, opponentSeen)
                )
            )
            Thread.sleep(GameLoop.FRAME_INTERVAL_MS)
        }

        link.close()
        result?.let { showMessage(it) }
    }

    private fun myPanel(state: GameState, roleTitle: String, opponentOver: Boolean): PlayerPanel = PlayerPanel(
        caption = roleTitle,
        grid = state.board.snapshot(),
        piece = state.piece,
        ghost = state.ghost(),
        nextType = state.nextType,
        score = state.score,
        lines = state.lines,
        level = state.level,
        showLevel = false,
        gameOver = state.gameOver,
        status = when {
            state.gameOver -> listOf("GAME OVER", "Q - result")
            state.paused -> listOf("PAUSED", "P - resume")
            opponentOver -> listOf("P - pause", "rival out!")
            else -> listOf("P - pause", "Q - menu", "", "arrows/WASD")
        }
    )

    private fun opponentPanel(
        opponent: NetSnapshot?,
        opponentOver: Boolean,
        opponentLeft: Boolean,
        opponentSeen: Boolean
    ): PlayerPanel = PlayerPanel(
        caption = "OPPONENT",
        grid = opponent?.grid ?: emptyGrid,
        nextType = opponent?.nextType,
        score = opponent?.score ?: 0,
        lines = opponent?.lines ?: 0,
        level = opponent?.level ?: 1,
        showLevel = false,
        gameOver = opponentOver,
        status = when {
            opponentLeft -> listOf("DISCONNECTED")
            opponentOver -> listOf("GAME OVER")
            !opponentSeen -> listOf("waiting...")
            else -> emptyList()
        }
    )

    private fun snapshotOf(state: GameState): NetSnapshot = NetSnapshot(
        nickname = nickname,
        score = state.score,
        lines = state.lines,
        level = state.level,
        gameOver = state.gameOver,
        grid = state.snapshotGrid(),
        nextType = state.nextType
    )

    private fun resultLines(
        match: MatchResult,
        roleTitle: String,
        myScore: Int,
        myLines: Int,
        opponent: NetSnapshot?,
        opponentLeft: Boolean
    ): List<String> {
        val opponentScore = opponent?.score ?: 0
        val opponentLines = opponent?.lines ?: 0
        val verdict = when {
            myScore > opponentScore -> "ИТОГ: победа за вами!"
            myScore < opponentScore -> "ИТОГ: победил ${match.opponentNickname}."
            myLines > opponentLines -> "ИТОГ: ничья по очкам, больше линий у вас — победа ваша!"
            myLines < opponentLines -> "ИТОГ: ничья по очкам, больше линий у соперника."
            else -> "ИТОГ: ничья."
        }
        return listOf(
            "=== MATCH RESULT ===",
            "",
            "$roleTitle $nickname: $myScore очков, $myLines линий",
            "OPPONENT ${match.opponentNickname} (${match.opponentAddress}): $opponentScore очков, $opponentLines линий",
            if (opponentLeft) "Связь с соперником потеряна." else "Оба стакана переполнены.",
            "",
            verdict,
            "",
            "Нажмите Q или Enter, чтобы вернуться в меню"
        )
    }

    /** Текстовый экран (результат, ошибка поиска) с ожиданием Q/Enter. */
    private fun showMessage(lines: List<String>) {
        keys.drain()
        screen.draw(lines, lines.maxOfOrNull { Ansi.visibleLength(it) } ?: SEARCH_FRAME_WIDTH)
        while (true) {
            for (key in keys.drain()) {
                if (key == GameKey.QUIT || key == GameKey.CONFIRM) return
            }
            Thread.sleep(GameLoop.FRAME_INTERVAL_MS)
        }
    }

    private val emptyGrid: Array<Array<PieceType?>> = Array(Board.HEIGHT) { arrayOfNulls(Board.WIDTH) }

    private companion object {
        const val SEND_INTERVAL_MS = 100L
        const val SEARCH_FRAME_WIDTH = 72
    }
}
