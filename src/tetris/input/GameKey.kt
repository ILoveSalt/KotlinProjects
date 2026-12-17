package tetris.input

/** Действия игрока, в которые превращается нажатие клавиши. */
enum class GameKey {
    LEFT,
    RIGHT,
    DOWN,
    ROTATE_CW,
    ROTATE_CCW,
    HARD_DROP,
    PAUSE,
    RESTART,
    QUIT,
    CONFIRM,
    UNKNOWN
}

/**
 * Разбор нажатий: и «сырых» байтов терминала (стрелки приходят как ESC-последовательности),
 * и текстовых строк (режим построчного ввода, помощник PowerShell).
 *
 * Поддерживается как английская, так и русская раскладка WASD.
 */
object KeyParser {

    private val WORDS = mapOf(
        "left" to GameKey.LEFT,
        "right" to GameKey.RIGHT,
        "down" to GameKey.DOWN,
        "up" to GameKey.ROTATE_CW,
        "space" to GameKey.HARD_DROP,
        "spacebar" to GameKey.HARD_DROP,
        "enter" to GameKey.CONFIRM,
        "esc" to GameKey.QUIT,
        "escape" to GameKey.QUIT
    )

    fun fromChar(char: Char): GameKey = when (char.lowercaseChar()) {
        'a', 'ф' -> GameKey.LEFT
        'd', 'в' -> GameKey.RIGHT
        's', 'ы' -> GameKey.DOWN
        'w', 'ц' -> GameKey.ROTATE_CW
        'x', 'ч' -> GameKey.ROTATE_CW
        'z', 'я' -> GameKey.ROTATE_CCW
        ' ' -> GameKey.HARD_DROP
        'p', 'з' -> GameKey.PAUSE
        'q', 'й' -> GameKey.QUIT
        'r', 'к' -> GameKey.RESTART
        '\r', '\n' -> GameKey.CONFIRM
        else -> GameKey.UNKNOWN
    }

    fun fromToken(token: String): GameKey {
        val trimmed = token.trim()
        if (trimmed.isEmpty()) return GameKey.UNKNOWN

        if (trimmed.startsWith("\u001B")) return fromEscape(trimmed)

        // Помощник на PowerShell присылает строки вида CHAR:a
        if (trimmed.startsWith("CHAR:", ignoreCase = true)) {
            val char = trimmed.substring(5).trim()
            return if (char.length == 1) fromChar(char[0]) else GameKey.UNKNOWN
        }

        // ... и вида KEY:A — имя клавиши Windows (не зависит от раскладки)
        if (trimmed.startsWith("KEY:", ignoreCase = true)) {
            val name = trimmed.substring(4).trim()
            WORDS[name.lowercase()]?.let { return it }
            return if (name.length == 1) fromChar(name[0]) else GameKey.UNKNOWN
        }

        WORDS[trimmed.lowercase()]?.let { return it }
        return if (trimmed.length == 1) fromChar(trimmed[0]) else GameKey.UNKNOWN
    }

    /** ESC-последовательность вида "\u001B[D" или "\u001BOA". */
    fun fromEscape(sequence: String): GameKey {
        val body = sequence.drop(1)
        val code = body.dropWhile { it == '[' || it == 'O' }
        return when (code.firstOrNull()) {
            'A' -> GameKey.ROTATE_CW
            'B' -> GameKey.DOWN
            'C' -> GameKey.RIGHT
            'D' -> GameKey.LEFT
            else -> GameKey.UNKNOWN
        }
    }
}
