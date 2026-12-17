package tetris.input

/** Режим чтения клавиш. */
enum class InputMode {
    /** Пробуем raw-терминал, при неудаче переходим на построчный ввод. */
    AUTO,

    /** Всегда построчный ввод (клавиша + Enter) — удобно для отладки и IDE-консоли. */
    LINE
}

/**
 * Выбор источника нажатий.
 *
 * Порядок попыток: JLine (если библиотека есть) → stty (Linux/macOS) →
 * PowerShell-помощник (Windows) → построчный ввод. Первый успешно
 * запустившийся источник и используется; о выбранном режиме игроку сообщают.
 */
object KeySources {

    private const val LINE_LABEL = "построчный ввод"

    fun create(mode: InputMode, onNotice: (String) -> Unit = {}): KeySource {
        val factories: List<Pair<String, () -> KeySource?>> = when (mode) {
            InputMode.LINE -> listOf(LINE_LABEL to { LineKeySource() })
            InputMode.AUTO -> listOf(
                "JLine 3" to { JLineKeySource.tryCreate() },
                "stty" to { UnixRawSource.tryCreate() },
                "PowerShell" to { PowerShellKeySource.tryCreate() },
                LINE_LABEL to { LineKeySource() }
            )
        }

        for ((label, factory) in factories) {
            val source = runCatching { factory() }.getOrNull() ?: continue
            val started = runCatching {
                source.start()
                true
            }.getOrElse { false }

            if (started) {
                onNotice(
                    if (label == LINE_LABEL) {
                        "Режим ввода: $LINE_LABEL — нажимайте клавишу и подтверждайте Enter" +
                            " (стрелки тоже работают: нажмите стрелку и Enter)"
                    } else {
                        "Режим ввода: raw-терминал ($label) — управление реагирует мгновенно"
                    }
                )
                return source
            }
            runCatching { source.close() }
        }

        val fallback = LineKeySource()
        fallback.start()
        onNotice("Не удалось включить raw-режим, оставлен построчный ввод")
        return fallback
    }
}
