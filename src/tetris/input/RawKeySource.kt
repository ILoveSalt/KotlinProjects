package tetris.input

import java.io.InputStream
import java.util.concurrent.TimeUnit

/** Источник отдельных символов терминала: в raw-режиме стрелки приходят ESC-последовательностями. */
interface CharSource : AutoCloseable {
    /** Следующий символ или -1, если за [timeoutMs] ничего не пришло. */
    fun readChar(timeoutMs: Long): Int

    override fun close()
}

/**
 * Чтение из произвольного потока через опрос `available()`.
 * Поток не «залипает» в блокирующем read(), поэтому его можно корректно остановить.
 */
class StreamCharSource(private val input: InputStream) : CharSource {

    override fun readChar(timeoutMs: Long): Int {
        val deadline = System.currentTimeMillis() + timeoutMs
        do {
            if (input.available() > 0) return input.read()
            Thread.sleep(POLL_STEP_MS)
        } while (System.currentTimeMillis() < deadline)
        return -1
    }

    override fun close() {
        // поток не закрываем: System.in понадобится меню и следующей партии
    }

    private companion object {
        const val POLL_STEP_MS = 4L
    }
}

/**
 * Неблокирующий источник нажатий поверх «сырого» символьного потока.
 *
 * Фоновый поток опрашивает [characters], собирает ESC-последовательности в строку
 * и переводит их в [GameKey]. Игровой цикл читает готовые нажатия из очереди и
 * никогда не ждёт ввода.
 */
class RawKeySource(
    override val description: String,
    private val characters: CharSource,
    private val onClose: () -> Unit = {}
) : QueuedKeySource() {

    private var thread: Thread? = null

    override fun start() {
        if (!running.compareAndSet(false, true)) return
        val worker = Thread({ readLoop() }, "tetris-input-raw")
        worker.isDaemon = true
        thread = worker
        worker.start()
    }

    override fun close() {
        running.set(false)
        thread?.interrupt()
        thread = null
        runCatching { characters.close() }
        runCatching { onClose() }
    }

    private fun readLoop() {
        try {
            while (running.get()) {
                val first = characters.readChar(POLL_TIMEOUT_MS)
                if (first < 0) continue
                if (first == ESC_CODE) {
                    publishEscape()
                    continue
                }
                val char = decodeCharacter(first) ?: continue
                publish(KeyParser.fromChar(char))
            }
        } catch (_: InterruptedException) {
            // штатное завершение
        } catch (_: Throwable) {
            // терминал закрылся — поток просто заканчивает работу
        }
    }

    /** Прочитали ESC: добираем остальные байты последовательности (стрелки, Home, PgUp и т.п.). */
    private fun publishEscape() {
        val sequence = StringBuilder().append(ESC_CHAR)
        var guard = 0
        while (guard < MAX_ESCAPE_LENGTH) {
            val next = characters.readChar(ESCAPE_WAIT_MS)
            if (next < 0) break
            sequence.append(next.toChar())
            if (KeyParser.fromEscape(sequence.toString()) != GameKey.UNKNOWN) break
            guard++
        }
        val sequenceText = sequence.toString()
        // Одиночный Esc (без «хвоста») трактуем как выход в меню.
        publish(if (sequenceText.length == 1) GameKey.QUIT else KeyParser.fromEscape(sequenceText))
    }

    /** Склеиваем UTF-8 символ (нужно для русской раскладки WASD). */
    private fun decodeCharacter(first: Int): Char? {
        if (first < 0x80) return first.toChar()
        val length = when {
            first and 0xE0 == 0xC0 -> 2
            first and 0xF0 == 0xE0 -> 3
            first and 0xF8 == 0xF0 -> 4
            else -> return null
        }
        val bytes = ByteArray(length)
        bytes[0] = first.toByte()
        for (index in 1 until length) {
            val next = characters.readChar(UTF8_TAIL_WAIT_MS)
            if (next < 0) return null
            bytes[index] = next.toByte()
        }
        return String(bytes, Charsets.UTF_8).firstOrNull()
    }

    private companion object {
        const val ESC_CODE = 0x1B
        const val ESC_CHAR = '\u001B'
        const val POLL_TIMEOUT_MS = 60L
        const val ESCAPE_WAIT_MS = 30L
        const val UTF8_TAIL_WAIT_MS = 10L
        const val MAX_ESCAPE_LENGTH = 8
    }
}

/** Готовые «сырые» источники для UNIX-подобных систем. */
object UnixRawSource {

    /** Перевести терминал в raw-режим через stty. Возвращает null, если это невозможно. */
    fun tryCreate(): KeySource? {
        if (isWindows()) return null
        if (!runStty("raw", "-echo")) return null
        return RawKeySource("stty raw", StreamCharSource(System.`in`)) { runStty("sane") }
    }

    private fun runStty(vararg arguments: String): Boolean = try {
        val process = ProcessBuilder(listOf("stty") + arguments)
            .redirectInput(ProcessBuilder.Redirect.INHERIT)
            .redirectErrorStream(true)
            .start()
        val finished = process.waitFor(STTY_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        if (!finished) {
            process.destroy()
            false
        } else {
            process.inputStream.read(ByteArray(64))
            process.exitValue() == 0
        }
    } catch (_: Throwable) {
        false
    }

    fun isWindows(): Boolean = System.getProperty("os.name").orEmpty().lowercase().contains("win")

    private const val STTY_TIMEOUT_SECONDS = 2L
}
