package tetris.net

import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.Socket
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/** Роль узла в паре: HOST ждёт TCP-соединение, CLIENT его открывает. */
enum class NetworkRole { HOST, CLIENT }

/**
 * Готовая парная связь по TCP.
 *
 * Приём идёт в отдельном потоке (последний снимок складывается в [AtomicReference]),
 * отправка — из игрового цикла, поэтому обмен данными не блокирует ни игру, ни ввод.
 */
class GameLink(
    private val socket: Socket,
    val role: NetworkRole,
    val localNickname: String,
    val opponentNickname: String,
    val opponentAddress: String
) : AutoCloseable {

    private val reader = BufferedReader(InputStreamReader(socket.getInputStream(), Charsets.UTF_8))
    private val writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), Charsets.UTF_8))
    private val latestSnapshot = AtomicReference<NetSnapshot?>(null)
    private val running = AtomicBoolean(false)
    private val sendLock = Any()

    /** Соперник отключился (или связь оборвалась). */
    @Volatile
    var opponentDisconnected: Boolean = false
        private set

    private var receiver: Thread? = null

    fun start() {
        socket.tcpNoDelay = true
        running.set(true)
        sendLine(Protocol.encodeHello(localNickname))

        val worker = Thread({
            try {
                while (running.get()) {
                    val line = reader.readLine() ?: break
                    if (line.startsWith(Protocol.BYE_PREFIX)) break
                    Protocol.decodeState(line)?.let { latestSnapshot.set(it) }
                }
            } catch (_: Throwable) {
                // связь оборвалась — это штатный сценарий при выходе соперника
            } finally {
                opponentDisconnected = true
                running.set(false)
            }
        }, "tetris-net-rx")
        worker.isDaemon = true
        receiver = worker
        worker.start()
    }

    /** Последний полученный снимок поля соперника. */
    fun opponentSnapshot(): NetSnapshot? = latestSnapshot.get()

    /** Отправить своё состояние (не реже, чем раз в 100 мс — требование ТЗ). */
    fun send(snapshot: NetSnapshot) {
        if (!running.get()) return
        sendLine(Protocol.encodeState(snapshot))
    }

    override fun close() {
        sendLine(Protocol.encodeBye())
        running.set(false)
        runCatching { socket.close() }
        receiver?.interrupt()
        receiver = null
    }

    private fun sendLine(line: String) {
        synchronized(sendLock) {
            try {
                writer.write(line)
                writer.write("\n")
                writer.flush()
            } catch (_: Throwable) {
                opponentDisconnected = true
                running.set(false)
            }
        }
    }
}
