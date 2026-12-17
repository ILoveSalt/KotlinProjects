package tetris.input

import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.atomic.AtomicBoolean

/** Источник нажатий. Игровой цикл только опрашивает очередь — он никогда не блокируется на вводе. */
interface KeySource : AutoCloseable {
    /** Человекочитаемое описание режима ввода (печатается игроку до старта). */
    val description: String

    /** Запустить фоновый поток чтения. */
    fun start()

    /** Неблокирующее чтение: null, если новых нажатий нет. */
    fun poll(): GameKey?

    /** Забрать все накопленные нажатия (обычно один-два за кадр). */
    fun drain(): List<GameKey>

    override fun close()
}

/** База для источников, складывающих нажатия в очередь. */
abstract class QueuedKeySource : KeySource {

    private val queue = LinkedBlockingQueue<GameKey>()
    protected val running = AtomicBoolean(false)

    protected fun publish(key: GameKey) {
        if (key == GameKey.UNKNOWN) return
        queue.offer(key)
    }

    override fun poll(): GameKey? = queue.poll()

    override fun drain(): List<GameKey> {
        val collected = ArrayList<GameKey>(4)
        queue.drainTo(collected)
        return collected
    }

    protected fun clearQueue() {
        queue.clear()
    }
}

/**
 * Резервный режим ввода: обычное чтение строки.
 * Работает в любой консоли (в том числе в окне Run внутри IntelliJ), но требует Enter.
 * Стрелки тоже понимаются — терминал вставляет их ESC-последовательность прямо в строку.
 */
class LineKeySource : QueuedKeySource() {

    override val description: String = "построчный ввод (клавиша + Enter)"

    private var thread: Thread? = null

    override fun start() {
        if (!running.compareAndSet(false, true)) return
        val reader = BufferedReader(InputStreamReader(System.`in`, Charsets.UTF_8))
        val worker = Thread({
            try {
                while (running.get()) {
                    val line = reader.readLine() ?: break
                    publish(KeyParser.fromToken(line))
                }
            } catch (_: Throwable) {
                // поток закрывается вместе с приложением
            }
        }, "tetris-input-line")
        worker.isDaemon = true
        thread = worker
        worker.start()
    }

    override fun close() {
        running.set(false)
        thread?.interrupt()
        thread = null
    }
}
