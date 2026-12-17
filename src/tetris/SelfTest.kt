package tetris

import tetris.core.Board
import tetris.core.Cell
import tetris.core.GameState
import tetris.core.Piece
import tetris.core.PieceBag
import tetris.core.PieceType
import tetris.core.Srs
import tetris.input.GameKey
import tetris.input.KeyParser
import tetris.input.KeySource
import tetris.mode.SinglePlayerMode
import tetris.net.NetSnapshot
import tetris.net.Protocol
import tetris.render.Ansi
import tetris.render.PlayerPanel
import tetris.render.RenderMode
import tetris.render.Renderer
import tetris.render.Rendering
import tetris.render.Screen
import tetris.render.ScreenMode
import tetris.render.Theme
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import kotlin.random.Random

/**
 * Внутренние проверки логики, протокола и разметки кадра. Запуск: `--selftest`.
 *
 * Проект собирается без Gradle/Maven (в модуле нет JUnit), поэтому проверки написаны
 * на чистом Kotlin: проба бросает исключение при расхождении, результат печатается в консоль,
 * код возврата процесса — 0 при успехе и 1 при падении.
 */
object SelfTest {

    fun run(): Boolean {
        val checker = Checker()
        checker.test("SRS: спавн I-фигуры — четыре клетки в строке 1") {
            assertEquals(
                setOf(0 to 1, 1 to 1, 2 to 1, 3 to 1),
                PieceType.I.cells(0).map { it.x to it.y }.toSet()
            )
        }
        checker.test("SRS: поворот I по часовой — вертикальный столбец 2") {
            assertEquals(
                setOf(2 to 0, 2 to 1, 2 to 2, 2 to 3),
                PieceType.I.cells(1).map { it.x to it.y }.toSet()
            )
        }
        checker.test("SRS: поворот T по часовой") {
            assertEquals(
                setOf(1 to 0, 1 to 1, 2 to 1, 1 to 2),
                PieceType.T.cells(1).map { it.x to it.y }.toSet()
            )
        }
        checker.test("O-фигура не смещается при вращении") {
            assertEquals(PieceType.O.cells(0), PieceType.O.cells(1))
            assertEquals(PieceType.O.cells(0), PieceType.O.cells(3))
        }
        checker.test("Спавн: фигура видна игроку и стоит по центру стакана") {
            val state = GameState("test", seed = 1L)
            val piece = requireNotNull(state.piece) { "фигура не появилась" }
            assertEquals(GameState.SPAWN_Y, piece.y)
            assertTrue(piece.visibleCells().isNotEmpty(), "фигура должна быть видна после спавна")
            assertTrue(piece.x == 3, "ожидали x=3, получили ${piece.x}")
        }
        checker.test("Пакет бродкаста: формат ТЗ и разбор") {
            val text = Protocol.hostPacket("Bob", 5555, "uid-1")
            assertEquals("TETRIS_HOST:Bob:5555:uid-1", text)
            val packet = requireNotNull(Protocol.parseHostPacket(text)) { "пакет не разобран" }
            assertEquals("Bob", packet.nickname)
            assertEquals(5555, packet.tcpPort)
            assertEquals("uid-1", packet.uid)
        }
        checker.test("Пакет бродкаста без UID (формат из ТЗ) тоже разбирается") {
            val packet = requireNotNull(Protocol.parseHostPacket("TETRIS_HOST:Ann:4242", "10.0.0.5"))
            assertEquals("Ann", packet.nickname)
            assertEquals(4242, packet.tcpPort)
            assertEquals("Ann@10.0.0.5", packet.uid)
        }
        checker.test("Снимок поля: кодирование и декодирование 10x20") {
            val grid = emptyGrid()
            grid[19][0] = PieceType.I
            grid[10][9] = PieceType.T
            val snapshot = NetSnapshot("Bob", 1200, 8, 1, false, grid, PieceType.Z)
            val line = Protocol.encodeState(snapshot)
            val decoded = requireNotNull(Protocol.decodeState(line)) { "состояние не разобрано" }
            assertEquals(1200, decoded.score)
            assertEquals(8, decoded.lines)
            assertEquals(PieceType.I, decoded.grid[19][0])
            assertEquals(PieceType.T, decoded.grid[10][9])
            assertEquals(null, decoded.grid[0][0])
            assertEquals(PieceType.Z, decoded.nextType)
        }
        checker.test("Подсчёт очков и уровней") {
            assertEquals(100, GameState.scoreForLines(1, 1))
            assertEquals(800, GameState.scoreForLines(4, 1))
            assertEquals(1600, GameState.scoreForLines(4, 2))
            assertEquals(1, GameState.levelForLines(0))
            assertEquals(1, GameState.levelForLines(9))
            assertEquals(2, GameState.levelForLines(10))
            assertEquals(3, GameState.levelForLines(25))
        }
        checker.test("Скорость падения растёт с уровнем, но упирается в предел") {
            assertTrue(GameState.gravityForLevel(1) > GameState.gravityForLevel(5))
            assertTrue(GameState.gravityForLevel(5) > GameState.gravityForLevel(10))
            assertEquals(GameState.MIN_GRAVITY_MS, GameState.gravityForLevel(99))
        }
        checker.test("7-bag: в каждой семёрке все семь фигур по одному разу") {
            val bag = PieceBag(Random(7))
            val batch = (1..7).map { bag.next() }.toSet()
            assertEquals(PieceType.entries.toSet(), batch)
        }
        checker.test("Разбор клавиш: стрелки, WASD, русская раскладка, слова помощника") {
            assertEquals(GameKey.LEFT, KeyParser.fromToken("\u001B[D"))
            assertEquals(GameKey.RIGHT, KeyParser.fromToken("\u001B[C"))
            assertEquals(GameKey.DOWN, KeyParser.fromToken("\u001B[B"))
            assertEquals(GameKey.ROTATE_CW, KeyParser.fromToken("\u001B[A"))
            assertEquals(GameKey.LEFT, KeyParser.fromToken("a"))
            assertEquals(GameKey.LEFT, KeyParser.fromToken("ф"))
            assertEquals(GameKey.DOWN, KeyParser.fromToken("ы"))
            assertEquals(GameKey.HARD_DROP, KeyParser.fromToken("space"))
            assertEquals(GameKey.HARD_DROP, KeyParser.fromToken("KEY:Spacebar"))
            assertEquals(GameKey.LEFT, KeyParser.fromToken("KEY:A"))
            assertEquals(GameKey.QUIT, KeyParser.fromToken("esc"))
            assertEquals(GameKey.UNKNOWN, KeyParser.fromToken("KEY:D1"))
        }
        checker.test("Логика: переполнение стакана завершает партию") {
            val state = GameState("test", seed = 3L)
            // Заполняем всё, кроме последнего столбца: линии не собираются, но место для спавна занято.
            for (y in 0 until Board.HEIGHT) {
                for (x in 0 until Board.WIDTH - 1) state.board.setCell(x, y, PieceType.O)
            }
            state.tick()
            assertTrue(state.gameOver, "ожидали конец игры после заполнения стакана")
        }
        checker.test("Логика: сброс фигуры в «колодец» убирает четыре линии и начисляет очки") {
            val state = GameState("test", seed = 4L)
            for (y in Board.HEIGHT - 4 until Board.HEIGHT) {
                for (x in 1 until Board.WIDTH) state.board.setCell(x, y, PieceType.Z)
            }
            state.placePiece(PieceType.I, rotation = 1, x = -2, y = 0)
            state.hardDrop()
            assertEquals(4, state.lines)
            assertTrue(state.score >= 800, "ожидали минимум 800 очков, получили ${state.score}")
            assertEquals(0, state.board.filledCount())
            assertTrue(!state.gameOver, "партия не должна заканчиваться")
        }
        checker.test("Логика: пинок SRS позволяет повернуть I-фигуру у правой стенки") {
            val state = GameState("test", seed = 5L)
            state.placePiece(PieceType.I, rotation = 1, x = 7, y = 0)
            assertTrue(state.board.canPlace(requireNotNull(state.piece) { "нет фигуры" }))
            assertTrue(state.rotate(true), "поворот должен пройти с пинком")
            val rotated = requireNotNull(state.piece)
            assertEquals(2, rotated.rotation)
            assertEquals(6, rotated.x)
        }
        checker.test("Таблицы SRS: у O-фигуры один сдвиг, у I и T — по пять") {
            assertEquals(listOf(Cell(0, 0)), Srs.kicks(PieceType.O, 0, 1))
            assertEquals(5, Srs.kicks(PieceType.I, 0, 1).size)
            assertEquals(5, Srs.kicks(PieceType.T, 0, 1).size)
        }
        checker.test("Отрисовка: одиночный кадр — 23 строки ровно по 39 символов") {
            val frame = renderer().singlePlayer(panel("Bob"))
            assertEquals(23, frame.size)
            val expectedWidth = Renderer.frameWidth(1, Renderer.SINGLE_INDENT)
            frame.forEach { line -> assertEquals(expectedWidth, Ansi.visibleLength(line)) }
            assertTrue(frame.first().contains("[Bob]"), "нет подписи игрока")
            assertTrue(frame.any { it.contains("SCORE: 001250") }, "нет строки счёта")
            assertTrue(frame.any { it.contains("LINES: 000012") }, "нет строки линий")
            assertTrue(frame.any { it.contains("LEVEL: 01") }, "нет строки уровня")
            assertTrue(frame.any { it.contains("NEXT:") }, "нет окошка NEXT")
        }
        checker.test("Отрисовка: мультиплеер — две панели, 23 строки по 78 символов") {
            val frame = renderer().multiplayer(
                panel("YOU (HOST)"),
                panel("OPPONENT").copy(showLevel = false)
            )
            val expectedWidth = Renderer.frameWidth(2, 0)
            assertEquals(23, frame.size)
            frame.forEach { line -> assertEquals(expectedWidth, Ansi.visibleLength(line)) }
            val title = Ansi.strip(frame.first())
            assertTrue(title.contains("YOU (HOST)"), "нет заголовка своей панели")
            assertTrue(title.contains("OPPONENT"), "нет заголовка соперника")
            assertEquals(4, Ansi.strip(frame[1]).count { it == '+' }, "должны быть видны две рамки стаканов")
        }
        checker.test("Отрисовка: цветная и ASCII-темы дают одинаковую разметку") {
            val colored = renderer().singlePlayer(panel("Bob"))
            val plain = renderer(colored = false).singlePlayer(panel("Bob"))
            assertEquals(colored.size, plain.size)
            for (index in colored.indices) {
                assertEquals(Ansi.visibleLength(colored[index]), Ansi.visibleLength(plain[index]))
            }
            assertTrue(Ansi.strip(plain[1]).startsWith("  +"), "рамка должна начинаться с двух пробелов")
        }
        checker.test("Отрисовка: строки кадра без переводов строк (рисуются абсолютными координатами)") {
            val frame = renderer().multiplayer(panel("Bob"), panel("Ann"))
            frame.forEach { line ->
                assertTrue(!line.contains('\n'), "строка кадра не должна содержать перевод строки")
            }
        }
        checker.test("Интеграция: игровой цикл одиночной игры рисует кадры и выходит по Q") {
            val output = ByteArrayOutputStream()
            val screen = Screen(PrintStream(output, true, "UTF-8"))
            val keys = StubKeySource(listOf(GameKey.RIGHT, GameKey.HARD_DROP, GameKey.QUIT))
            SinglePlayerMode("Bob", keys, renderer(), screen).run()

            val drawn = output.toString("UTF-8")
            assertTrue(drawn.contains(Ansi.cursor(1, 1)), "кадр должен адресоваться абсолютными координатами")
            assertTrue(drawn.contains("SCORE:"), "в кадре должен быть HUD со счётом")
            assertTrue(drawn.contains(Ansi.HIDE_CURSOR), "курсор скрывается на время партии")
            assertTrue(drawn.contains(Ansi.SHOW_CURSOR), "курсор возвращается при выходе")
        }
        checker.test("Отрисовка: построчный режим печатает кадр блоками строк без VT-последовательностей") {
            val output = ByteArrayOutputStream()
            val screen = Screen(PrintStream(output, true, "UTF-8"), ScreenMode.SCROLL)
            val keys = StubKeySource(listOf(GameKey.RIGHT, GameKey.HARD_DROP, GameKey.QUIT))
            SinglePlayerMode("Bob", keys, renderer(colored = false), screen).run()

            val drawn = output.toString("UTF-8")
            assertTrue(!drawn.contains(Ansi.ESC), "в построчном режиме не должно быть управляющих кодов")
            val lines = drawn.split(System.lineSeparator()).filter { it.isNotBlank() }
            assertEquals(0, lines.size % Renderer.FRAME_HEIGHT, "кадры печатаются целыми блоками строк")
            assertTrue(drawn.contains("SCORE:"), "в кадре должен быть HUD со счётом")
        }
        checker.test("Выбор режима вывода: явные запросы важнее автоопределения") {
            assertEquals(ScreenMode.SCREEN, Rendering.resolve(RenderMode.SCREEN, null).mode)
            assertEquals(ScreenMode.SCROLL, Rendering.resolve(RenderMode.SCROLL, null).mode)
            // В явном полноэкранном режиме цвета включены, если пользователь не отключил их сам.
            assertTrue(Rendering.resolve(RenderMode.SCREEN, null).colored)
            assertTrue(!Rendering.resolve(RenderMode.SCREEN, false).colored)
            assertTrue(Rendering.resolve(RenderMode.SCREEN, true).colored)
            // Автоопределение даёт один из двух режимов и согласованный цвет.
            val auto = Rendering.resolve(RenderMode.AUTO, null)
            assertEquals(auto.mode == ScreenMode.SCREEN, auto.colored)
        }

        return checker.report()
    }

    /** Заглушка источника ввода для интеграционной проверки: отдаёт заранее заданный сценарий. */
    private class StubKeySource(private val script: List<GameKey>) : KeySource {

        override val description: String = "тестовый сценарий"

        private var index = 0

        override fun start() = Unit

        override fun poll(): GameKey? = null

        override fun drain(): List<GameKey> {
            if (script.isEmpty()) return emptyList()
            val key = script[minOf(index, script.lastIndex)]
            index++
            return listOf(key)
        }

        override fun close() = Unit
    }

    private fun renderer(colored: Boolean = true): Renderer = Renderer(Theme(colored))

    private fun panel(caption: String): PlayerPanel {
        val grid = emptyGrid()
        for (x in 0 until Board.WIDTH) grid[Board.HEIGHT - 1][x] = PieceType.I
        return PlayerPanel(
            caption = caption,
            grid = grid,
            piece = Piece(PieceType.T, 0, 3, 2),
            ghost = Piece(PieceType.T, 0, 3, 15),
            nextType = PieceType.S,
            score = 1250,
            lines = 12,
            level = 1
        )
    }

    private fun emptyGrid(): Array<Array<PieceType?>> =
        Array(Board.HEIGHT) { arrayOfNulls<PieceType>(Board.WIDTH) }

    /** Мини-раннер проб: печатает результат и считает падения. */
    private class Checker {

        private var passed = 0
        private val failures = ArrayList<String>()

        fun test(name: String, body: () -> Unit) {
            try {
                body()
                passed++
                println("  [OK]   $name")
            } catch (error: Throwable) {
                val message = error.message ?: error.javaClass.simpleName
                failures.add("$name -> $message")
                println("  [FAIL] $name -> $message")
            }
        }

        fun report(): Boolean {
            println()
            println("Проверок пройдено: $passed, провалено: ${failures.size}")
            failures.forEach { println("  ! $it") }
            return failures.isEmpty()
        }
    }

    private fun assertTrue(condition: Boolean, message: String = "проверка не прошла") {
        if (!condition) throw AssertionError(message)
    }

    private fun assertEquals(expected: Any?, actual: Any?, message: String? = null) {
        if (expected != actual) {
            throw AssertionError(
                (message?.let { "$it: " } ?: "") + "ожидали <$expected>, получили <$actual>"
            )
        }
    }
}
