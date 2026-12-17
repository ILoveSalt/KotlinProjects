package tetris

import tetris.input.InputMode
import tetris.render.RenderMode

/** Настройки запуска, собранные из аргументов командной строки. */
data class AppConfig(
    val inputMode: InputMode = InputMode.AUTO,
    /** null — решить по возможностям терминала; true/false — принудительно. */
    val colorChoice: Boolean? = null,
    /** Как выводить кадр: автоопределение, полный экран или построчно. */
    val render: RenderMode = RenderMode.AUTO,
    val udpPort: Int = tetris.net.Protocol.BROADCAST_PORT,
    /** Ник из аргументов: если задан, игра не спрашивает его в меню. */
    val nickname: String? = null,
    val selfTest: Boolean = false,
    val showFrame: Boolean = false,
    val help: Boolean = false
)

/** Разбор аргументов: `--input=line|auto`, `--no-color`, `--udp-port=8888`, `--nick=Bob`, `--selftest`, `--show-frame`. */
object Args {

    fun parse(args: Array<String>): AppConfig {
        var config = AppConfig()
        for (argument in args) {
            val (key, value) = split(argument)
            config = when (key) {
                "--input" -> config.copy(
                    inputMode = when (value?.lowercase()) {
                        "line" -> InputMode.LINE
                        "raw", "auto", null -> InputMode.AUTO
                        else -> InputMode.AUTO
                    }
                )

                "--no-color", "--no-colors" -> config.copy(colorChoice = false)
                "--color", "--colors" -> config.copy(colorChoice = true)
                "--render" -> config.copy(
                    render = when (value?.lowercase()) {
                        "screen", "full" -> RenderMode.SCREEN
                        "scroll", "plain", "lines" -> RenderMode.SCROLL
                        else -> RenderMode.AUTO
                    }
                )

                "--udp-port" -> value?.toIntOrNull()?.let { config.copy(udpPort = it) } ?: config
                "--nick", "--nickname" -> value?.takeIf { it.isNotBlank() }?.let { config.copy(nickname = it) } ?: config
                "--selftest" -> config.copy(selfTest = true)
                "--show-frame", "--show-frame-color" -> config.copy(showFrame = true)
                "--help", "-h" -> config.copy(help = true)

                else -> config
            }
        }
        return config
    }

    private fun split(argument: String): Pair<String, String?> {
        val index = argument.indexOf('=')
        return if (index < 0) argument.lowercase() to null
        else argument.substring(0, index).lowercase() to argument.substring(index + 1)
    }

    fun printHelp() {
        val out = System.out
        out.println("Kotlin Terminal Tetris")
        out.println("Запуск без аргументов открывает главное меню.")
        out.println()
        out.println("  --nick=ИМЯ        ник игрока (иначе спросим в меню)")
        out.println("  --input=auto|line режим ввода: raw-терминал или построчный")
        out.println("  --render=auto|screen|scroll  как рисовать кадр (по умолчанию auto)")
        out.println("  --color / --no-color         включить или отключить ANSI-цвета")
        out.println("  --udp-port=8888   порт UDP-бродкаста для поиска игроков")
        out.println("  --show-frame      напечатать демонстрационный кадр и выйти")
        out.println("  --selftest        прогнать внутренние проверки логики и выйти")
        out.println("  --help            эта справка")
    }
}
