package tetris.input

import java.lang.reflect.Method

/**
 * Необязательный источник ввода на базе JLine 3 (`TerminalBuilder` в raw-режиме),
 * как рекомендует ТЗ.
 *
 * Библиотека подключается рефлексией: если jar-файлов jline нет в classpath,
 * метод просто вернёт null, и фабрика выберет другой источник. Так проект
 * остаётся без внешних зависимостей, но при желании легко переключается на JLine —
 * достаточно добавить артефакты jline-terminal / jline-reader.
 */
object JLineKeySource {

    fun tryCreate(): KeySource? = try {
        val terminalBuilderClass = Class.forName("org.jline.terminal.TerminalBuilder")
        val terminalClass = Class.forName("org.jline.terminal.Terminal")

        val builder = terminalBuilderClass.getMethod("builder").invoke(null)
        runCatching {
            builder.javaClass
                .getMethod("dumb", Boolean::class.javaPrimitiveType)
                .invoke(builder, false)
        }
        val terminal = builder.javaClass.getMethod("build").invoke(builder)
        runCatching { terminalClass.getMethod("enterRawMode").invoke(terminal) }

        val reader = terminalClass.getMethod("reader").invoke(terminal)
        val readMethod: Method = reader.javaClass
            .getMethod("read", Long::class.javaPrimitiveType)

        RawKeySource(
            description = "JLine 3 (TerminalBuilder raw)",
            characters = JLineCharSource(reader, readMethod)
        ) {
            runCatching { terminalClass.getMethod("close").invoke(terminal) }
        }
    } catch (_: Throwable) {
        null
    }
}

/** Мост к `NonBlockingReader` из JLine: отрицательные коды означают «данных пока нет». */
private class JLineCharSource(
    private val reader: Any,
    private val readMethod: Method
) : CharSource {

    override fun readChar(timeoutMs: Long): Int {
        val code = (readMethod.invoke(reader, maxOf(timeoutMs, 1L)) as? Number)?.toInt() ?: -1
        return if (code >= 0) code else -1
    }

    override fun close() {
        // терминалом владеет RawKeySource и закрывает его сам
    }
}
