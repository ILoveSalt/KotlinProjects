package tetris.render

import java.io.PrintStream

/** Способ вывода кадра. */
enum class ScreenMode {
    /**
     * Полноэкранный режим: курсор адресуется абсолютными координатами (`ESC[строка;столбецH`),
     * перерисовываются только изменившиеся строки. Требует терминала, понимающего
     * VT-последовательности (Windows Terminal, VS Code, Linux/macOS, IntelliJ с эмуляцией терминала).
     */
    SCREEN,

    /**
     * Построчный режим: кадр каждый раз печатается целым блоком строк через перевод строки,
     * без управления курсором. Нужен для консолей, которые понимают только цвета или вообще
     * ничего: иначе экран превращается в одну «горизонтальную» ленту текста.
     */
    SCROLL
}

/** Что именно просил пользователь: решить по возможностям терминала или навязать режим. */
enum class RenderMode { AUTO, SCREEN, SCROLL }

/**
 * Признаки того, что терминал поддерживает управление курсором.
 *
 * Надёжно спросить терминал об этом из JVM нельзя, поэтому используем переменные окружения,
 * которые выставляют известные терминалы и IDE. Если ни одной нет — считаем, что VT-последовательности
 * не поддерживаются, и включаем построчный режим (игра остаётся играбельной).
 */
object TerminalCapabilities {

    private val CURSOR_MARKERS = listOf(
        "TERM",                 // Linux/macOS, Git Bash
        "TERM_PROGRAM",         // VS Code, iTerm, Apple Terminal
        "WT_SESSION",           // Windows Terminal
        "TERMINAL_EMULATOR",    // IntelliJ IDEA с включённой эмуляцией терминала
        "ConEmuANSI",           // ConEmu
        "ANSICON",              // ANSICON
        "TERM_SESSION_ID",      // macOS Terminal/iTerm
        "KITTY_WINDOW_ID",
        "ALACRITTY_LOG"
    )

    fun supportsCursorControl(): Boolean = detectedMarkers().isNotEmpty()

    fun detectedMarkers(): List<String> = CURSOR_MARKERS.filter { !System.getenv(it).isNullOrBlank() }
}

/**
 * Итоговые настройки вывода: выбранный режим, наличие цветов и пояснение для игрока.
 */
data class RenderSettings(val mode: ScreenMode, val colored: Boolean, val notice: String)

object Rendering {

    fun resolve(requestedMode: RenderMode, colorChoice: Boolean?): RenderSettings {
        val cursorControl = TerminalCapabilities.supportsCursorControl()
        val mode = when (requestedMode) {
            RenderMode.SCREEN -> ScreenMode.SCREEN
            RenderMode.SCROLL -> ScreenMode.SCROLL
            RenderMode.AUTO -> if (cursorControl) ScreenMode.SCREEN else ScreenMode.SCROLL
        }
        val colored = colorChoice ?: (mode == ScreenMode.SCREEN)
        val notice = when {
            mode == ScreenMode.SCROLL && requestedMode == RenderMode.AUTO ->
                "Вывод: построчный режим — терминал не сообщил о поддержке VT-последовательностей " +
                    "(нет переменных " + TerminalCapabilities.detectedMarkers().joinToString(", ").ifEmpty { "-" } +
                    "), поэтому кадр печатается блоками строк без управления курсором и цветов.\n" +
                    "Чтобы получить полноэкранную картинку, запустите игру в Windows Terminal, VS Code, " +
                    "Linux/macOS-терминале или включите \"Emulate terminal in output console\" " +
                    "в конфигурации запуска IntelliJ, либо укажите --render=screen."

            mode == ScreenMode.SCROLL -> "Вывод: построчный режим (--render=scroll)."

            TerminalCapabilities.detectedMarkers().isNotEmpty() ->
                "Вывод: полноэкранный режим (" + TerminalCapabilities.detectedMarkers().joinToString(", ") + ")."

            else -> "Вывод: полноэкранный режим (--render=screen)."
        }
        return RenderSettings(mode, colored, notice)
    }
}

/**
 * Кадровый буфер терминала.
 *
 * Идея: игра рисует кадр целиком (список готовых строк), [Screen] сравнивает его
 * с предыдущим кадром и в режиме [ScreenMode.SCREEN] перерисовывает только изменившиеся
 * строки, адресуя их абсолютными координатами. Вся разница уходит на экран одним вызовом
 * `print` и одним `flush` — именно поэтому картинка не мерцает.
 *
 * В режиме [ScreenMode.SCROLL] ничего этого нет: кадр печатается целиком блоками строк,
 * чтобы игра выглядела вертикально даже в консоли без VT-последовательностей.
 */
class Screen(
    private val out: PrintStream = System.out,
    val mode: ScreenMode = ScreenMode.SCREEN
) {

    private var previous: List<String> = emptyList()
    private var frameWidth: Int = 0
    private var active: Boolean = false

    val isActive: Boolean get() = active

    /** Первый вход в полноэкранный режим: очистка экрана и скрытие курсора. */
    fun begin() {
        if (mode == ScreenMode.SCREEN) {
            out.print(Ansi.HIDE_CURSOR + Ansi.CLEAR_SCREEN)
            out.flush()
        }
        previous = emptyList()
        active = true
    }

    /**
     * Показать кадр.
     * @param lines строки кадра сверху вниз (могут содержать ANSI-коды).
     * @param width желаемая видимая ширина строк; строки дополняются пробелами,
     *              чтобы «хвосты» прошлого кадра не оставались на экране.
     */
    fun draw(lines: List<String>, width: Int = 0) {
        if (mode == ScreenMode.SCROLL) {
            drawScrolled(lines)
            return
        }

        val prepared = if (width > 0) lines.map { Ansi.padVisible(it, width) } else lines
        val targetWidth = maxOf(width, prepared.maxOfOrNull { Ansi.visibleLength(it) } ?: 0, frameWidth)
        frameWidth = targetWidth

        val buffer = StringBuilder()
        if (!active) {
            buffer.append(Ansi.HIDE_CURSOR).append(Ansi.CLEAR_SCREEN)
            previous = emptyList()
            active = true
        }
        for ((index, line) in prepared.withIndex()) {
            if (previous.getOrNull(index) == line) continue
            buffer.append(Ansi.cursor(index + 1, 1)).append(line)
        }
        // Строки, которых в новом кадре нет, нужно стереть.
        for (index in prepared.size until previous.size) {
            buffer.append(Ansi.cursor(index + 1, 1)).append(" ".repeat(frameWidth))
        }
        previous = prepared

        if (buffer.isNotEmpty()) {
            out.print(buffer.toString())
            out.flush()
        }
    }

    /**
     * Построчный вывод: кадр печатается блоком строк без единой VT-последовательности.
     * Кадр повторяется только когда он изменился, поэтому вывод не «заливает» консоль.
     */
    private fun drawScrolled(lines: List<String>) {
        if (active && lines == previous) return
        previous = lines
        active = true
        out.println()
        for (line in lines) out.println(line)
        out.flush()
    }

    /** Выйти из полноэкранного режима: вернуть курсор и сбросить цвета. */
    fun end() {
        if (!active) return
        when (mode) {
            ScreenMode.SCREEN -> {
                val finishRow = previous.size + 2
                out.print(Ansi.RESET + Ansi.SHOW_CURSOR + Ansi.cursor(finishRow, 1) + System.lineSeparator())
            }

            ScreenMode.SCROLL -> out.println()
        }
        out.flush()
        previous = emptyList()
        active = false
    }

    /** Аварийное восстановление терминала (например, из shutdown-hook при Ctrl+C). */
    fun failSafe() {
        previous = emptyList()
        if (mode == ScreenMode.SCREEN) {
            out.print(Ansi.RESET + Ansi.SHOW_CURSOR)
            out.flush()
        }
    }

    /** Обычный вывод (меню, подсказки) — используется вне полноэкранного режима. */
    fun printlnLine(text: String = "") {
        out.println(text)
    }
}
