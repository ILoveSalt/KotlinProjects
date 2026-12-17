package tetris

import tetris.core.Board
import tetris.core.Piece
import tetris.core.PieceType
import tetris.input.KeySource
import tetris.input.KeySources
import tetris.mode.MultiplayerMode
import tetris.mode.SinglePlayerMode
import tetris.net.Protocol
import tetris.render.Ansi
import tetris.render.PlayerPanel
import tetris.render.Renderer
import tetris.render.Rendering
import tetris.render.Screen
import tetris.render.Theme
import kotlin.system.exitProcess

/**
 * Точка входа.
 *
 * Без аргументов открывается главное меню (Singleplayer / Multiplayer / Exit),
 * как в п.2 ТЗ. Служебные режимы (`--selftest`, `--show-frame`) нужны для проверки
 * логики и разметки кадра без интерактивного терминала.
 */
fun main(args: Array<String>) {
    val config = Args.parse(args)
    if (config.help) {
        Args.printHelp()
        return
    }
    if (config.selfTest) {
        exitProcess(if (SelfTest.run()) 0 else 1)
    }
    if (config.showFrame) {
        FrameDemo.print(config)
        return
    }
    TetrisApp(config).run()
}

/**
 * Приложение целиком: меню → режим → возврат в меню.
 * Меню печатается обычным текстом, полноэкранный режим включается только на время партии.
 */
class TetrisApp(private val config: AppConfig) {

    /** Итоговые настройки вывода (режим кадра и цвета) — выбираются по возможностям терминала. */
    private val renderSettings = Rendering.resolve(config.render, config.colorChoice)

    private val theme = Theme(renderSettings.colored)
    private val renderer = Renderer(theme)
    private val screen = Screen(System.out, renderSettings.mode)

    /** Сообщение о выбранном режиме ввода, показываем его после старта партии. */
    private var inputNotice: String? = null

    fun run() {
        // Курсор возвращаем даже при Ctrl+C.
        Runtime.getRuntime().addShutdownHook(Thread { screen.failSafe() })

        println("=== KOTLIN TERMINAL TETRIS ===")
        println("Терминальный тетрис на Kotlin: одиночная игра и мультиплеер по LAN")
        println(renderSettings.notice)
        println()

        while (true) {
            when (askMainMenu()) {
                1 -> playSingleplayer()
                2 -> playMultiplayer()
                else -> break
            }
            println()
        }
        println("Выход. Хорошей игры!")
    }

    private fun askMainMenu(): Int {
        while (true) {
            println("=== KOTLIN TERMINAL TETRIS ===")
            println("1. Singleplayer")
            println("2. Multiplayer")
            println("3. Exit")
            print("> ")
            System.out.flush()

            val answer = readlnOrNull()?.trim() ?: return EXIT
            when (answer.lowercase()) {
                "1" -> return 1
                "2" -> return 2
                "3", "q", "exit", "" -> return EXIT
                else -> println("Не понял ответ \"$answer\": введите 1, 2 или 3.\n")
            }
        }
    }

    private fun askMultiplayerMenu(): Int {
        while (true) {
            println("=== MULTIPLAYER MENU ===")
            println("1. Fast Game (Auto-match via LAN)")
            println("2. Back to Main Menu")
            print("> ")
            System.out.flush()

            val answer = readlnOrNull()?.trim() ?: return BACK
            when (answer.lowercase()) {
                "1" -> return 1
                "2", "b", "q", "" -> return BACK
                else -> println("Не понял ответ \"$answer\": введите 1 или 2.\n")
            }
        }
    }

    private fun askNickname(): String {
        config.nickname?.let { return Protocol.sanitize(it).take(MAX_NICKNAME_LENGTH).ifBlank { DEFAULT_NICKNAME } }
        while (true) {
            print("Enter your nickname: ")
            System.out.flush()
            val answer = readlnOrNull()?.trim().orEmpty()
            if (answer.isEmpty()) {
                println("Имя не указано — играем как \"$DEFAULT_NICKNAME\".")
                return DEFAULT_NICKNAME
            }
            val clean = Protocol.sanitize(answer).take(MAX_NICKNAME_LENGTH)
            if (clean.isNotBlank()) return clean
            println("Такой ник использовать нельзя (в нём только служебные символы). Попробуйте ещё раз.")
        }
    }

    private fun playSingleplayer() {
        val nickname = askNickname()
        val keys = startKeySource()
        try {
            SinglePlayerMode(nickname, keys, renderer, screen).run()
        } finally {
            keys.close()
        }
        println("Партия окончена, возврат в главное меню.")
    }

    private fun playMultiplayer() {
        val nickname = askNickname()
        if (askMultiplayerMenu() == BACK) return

        val keys = startKeySource()
        try {
            MultiplayerMode(nickname, config.udpPort, keys, renderer, screen).run()
        } finally {
            keys.close()
        }
        println("Партия окончена, возврат в главное меню.")
    }

    /** Подбираем источник нажатий и рассказываем игроку, какой режим ввода включился. */
    private fun startKeySource(): KeySource {
        inputNotice = null
        val keys = KeySources.create(config.inputMode) { message -> inputNotice = message }
        inputNotice?.let { println(it) }
        println("Подсказка по управлению: ←/→ или A/D — движение, ↓/S — ускорить,")
        println("↑/W или X — поворот, Z — поворот против часовой, пробел — сброс,")
        println("P — пауза, R — заново, Q или Esc — выход в меню.")
        return keys
    }

    private companion object {
        const val EXIT = 0
        const val BACK = 2
        const val MAX_NICKNAME_LENGTH = 12
        const val DEFAULT_NICKNAME = "Player"
    }
}

/** Служебный режим `--show-frame`: печатает готовый кадр, чтобы глазами проверить разметку. */
private object FrameDemo {

    fun print(config: AppConfig) {
        val colored = config.colorChoice ?: true
        val theme = Theme(colored)
        val renderer = Renderer(theme)

        val single = renderer.singlePlayer(demoPanel("Bob", showLevel = true))
        val multi = renderer.multiplayer(
            demoPanel("YOU (HOST)", showLevel = false),
            demoPanel("OPPONENT", showLevel = false)
        )

        val out = System.out
        out.println()
        // Заодно показываем, какой режим вывода игра выберет на этой машине.
        out.println(Rendering.resolve(config.render, config.colorChoice).notice)
        out.println()
        out.println(
            if (colored) "Демонстрационный кадр (ANSI-цвета включены):"
            else "Демонстрационный кадр (только ASCII, --no-color):"
        )
        out.println()
        out.println("Singleplayer: строк ${single.size}, видимая ширина ${Ansi.visibleLength(single.first())}")
        single.forEach { out.println(it + Ansi.RESET) }
        out.println()
        out.println("Multiplayer: строк ${multi.size}, видимая ширина ${Ansi.visibleLength(multi.first())}")
        multi.forEach { out.println(it + Ansi.RESET) }
        out.println()
    }

    private fun demoPanel(caption: String, showLevel: Boolean): PlayerPanel {
        val grid = Array(Board.HEIGHT) { arrayOfNulls<PieceType>(Board.WIDTH) }
        for (x in 0 until Board.WIDTH) grid[Board.HEIGHT - 1][x] = PieceType.J
        grid[Board.HEIGHT - 1][4] = null
        grid[Board.HEIGHT - 1][5] = null
        for (x in 0 until 7) grid[Board.HEIGHT - 2][x] = PieceType.S
        grid[Board.HEIGHT - 2][2] = null
        grid[Board.HEIGHT - 3][0] = PieceType.Z
        grid[Board.HEIGHT - 4][1] = PieceType.O

        return PlayerPanel(
            caption = caption,
            grid = grid,
            piece = Piece(PieceType.T, 0, 3, 4),
            ghost = Piece(PieceType.T, 0, 3, Board.HEIGHT - 5),
            nextType = PieceType.L,
            score = 1250,
            lines = 12,
            level = 1,
            showLevel = showLevel,
            status = listOf("P - pause", "Q - menu")
        )
    }
}
