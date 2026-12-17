package tetris.net

import tetris.core.Board
import tetris.core.PieceType

/** Данные, которыми игроки обмениваются по TCP: ник, счёт, линии, уровень, флаг конца игры и стакан. */
data class NetSnapshot(
    val nickname: String,
    val score: Int,
    val lines: Int,
    val level: Int,
    val gameOver: Boolean,
    val grid: Array<Array<PieceType?>>,
    /** Следующая фигура соперника — чтобы правая панель показывала его NEXT. */
    val nextType: PieceType? = null
)

/** Информация об игроке, найденном через UDP-бродкаст. */
data class HostPacket(
    val nickname: String,
    val tcpPort: Int,
    val uid: String
)

/**
 * Протокол обмена.
 *
 * UDP-бродкаст (как в ТЗ):  `TETRIS_HOST:[NICKNAME]:[TCP_PORT]:[UID]`
 * TCP-строка состояния:     `S|nick|score|lines|level|gameOver|200символов_стакана|NEXT`
 *
 * Стакан кодируется 200 символами: '0' — пусто, '1'..'7' — порядковый номер типа фигуры.
 * UID нужен для того, чтобы игроки детерминированно выбрали, кто «хост», а кто «клиент»
 * (иначе оба открыли бы TCP-соединение друг к другу).
 */
object Protocol {

    const val BROADCAST_PORT = 8888
    const val UID_PREFIX = "TETRIS_HOST"
    const val STATE_PREFIX = "S"
    const val HELLO_PREFIX = "HELLO"
    const val BYE_PREFIX = "BYE"

    private const val HOST_SEPARATOR = ':'
    private const val STATE_SEPARATOR = '|'
    private const val EMPTY_CELL = '0'
    private const val FIRST_TYPE = '1'
    private const val GRID_SIZE = Board.WIDTH * Board.HEIGHT

    /** Пакет бродкаста — ровно в формате ТЗ: `TETRIS_HOST:[NICKNAME]:[TCP_PORT]:[UID]`. */
    fun hostPacket(nickname: String, tcpPort: Int, uid: String): String =
        "$UID_PREFIX$HOST_SEPARATOR${sanitize(nickname)}$HOST_SEPARATOR$tcpPort$HOST_SEPARATOR$uid"

    /** Разбор пакета бродкаста. [senderAddress] нужен, если узел старой версии не прислал UID. */
    fun parseHostPacket(text: String, senderAddress: String = ""): HostPacket? {
        val parts = text.trim().split(HOST_SEPARATOR)
        if (parts.size < 3 || parts[0] != UID_PREFIX) return null
        val nickname = parts[1].takeIf { it.isNotBlank() } ?: return null
        val tcpPort = parts[2].toIntOrNull() ?: return null
        if (tcpPort !in 1..65535) return null
        val uid = parts.getOrNull(3)?.takeIf { it.isNotBlank() } ?: "$nickname@$senderAddress"
        return HostPacket(nickname, tcpPort, uid)
    }

    fun encodeHello(nickname: String): String = "$HELLO_PREFIX$STATE_SEPARATOR${sanitize(nickname)}"

    fun encodeBye(): String = BYE_PREFIX

    /** Строка состояния для отправки сопернику. */
    fun encodeState(snapshot: NetSnapshot): String = buildString(256) {
        append(STATE_PREFIX).append(STATE_SEPARATOR)
        append(sanitize(snapshot.nickname)).append(STATE_SEPARATOR)
        append(snapshot.score).append(STATE_SEPARATOR)
        append(snapshot.lines).append(STATE_SEPARATOR)
        append(snapshot.level).append(STATE_SEPARATOR)
        append(if (snapshot.gameOver) '1' else '0').append(STATE_SEPARATOR)
        append(encodeGrid(snapshot.grid)).append(STATE_SEPARATOR)
        append(encodeType(snapshot.nextType))
    }

    fun decodeState(line: String): NetSnapshot? {
        val parts = line.trim().split(STATE_SEPARATOR)
        if (parts.size < 7 || parts[0] != STATE_PREFIX) return null
        return NetSnapshot(
            nickname = parts[1],
            score = parts[2].toIntOrNull() ?: return null,
            lines = parts[3].toIntOrNull() ?: return null,
            level = parts[4].toIntOrNull() ?: return null,
            gameOver = parts[5] == "1",
            grid = decodeGrid(parts[6]),
            nextType = decodeType(parts.getOrNull(7))
        )
    }

    /** Символ типа фигуры: '0' — пусто, '1'..'7' — порядковый номер в [PieceType]. */
    fun encodeType(type: PieceType?): Char = if (type == null) EMPTY_CELL else FIRST_TYPE + type.ordinal

    fun decodeType(text: String?): PieceType? = decodeType(text?.firstOrNull())

    fun decodeType(digit: Char?): PieceType? {
        if (digit == null || digit == EMPTY_CELL) return null
        return PieceType.entries.getOrNull(digit - FIRST_TYPE)
    }

    fun encodeGrid(grid: Array<Array<PieceType?>>): String = buildString(GRID_SIZE) {
        for (y in 0 until Board.HEIGHT) {
            for (x in 0 until Board.WIDTH) {
                append(encodeType(grid.getOrNull(y)?.getOrNull(x)))
            }
        }
    }

    fun decodeGrid(text: String): Array<Array<PieceType?>> {
        val grid = Array(Board.HEIGHT) { arrayOfNulls<PieceType>(Board.WIDTH) }
        for (y in 0 until Board.HEIGHT) {
            for (x in 0 until Board.WIDTH) {
                val index = y * Board.WIDTH + x
                grid[y][x] = decodeType(text.getOrNull(index))
            }
        }
        return grid
    }

    /** Ник не должен содержать разделители протокола. */
    fun sanitize(nickname: String): String =
        nickname
            .filter { it != STATE_SEPARATOR && it != HOST_SEPARATOR && it != '\n' && it != '\r' }
            .trim()
}
