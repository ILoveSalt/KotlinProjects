package tetris.net

import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/** Результат матчмейкинга: готовая связь, своя роль и данные соперника. */
data class MatchResult(
    val link: GameLink,
    val role: NetworkRole,
    val opponentNickname: String,
    val opponentAddress: String
)

/**
 * «Fast Game» — автоматический поиск соперника в локальной сети.
 *
 * Схема из ТЗ:
 * 1. узел открывает UDP-сокет на порту [udpPort] и раз в секунду бродкастит
 *    пакет `TETRIS_HOST:[NICKNAME]:[TCP_PORT]:[UID]` на 255.255.255.255;
 * 2. поймав чужой бродкаст, узел прекращает рассылку и поднимает TCP-соединение;
 * 3. далее по TCP каждые 100 мс уходит снимок поля (ник, счёт, линии, стакан 10x20).
 *
 * Чтобы два узла не открыли соединение навстречу друг другу, роль выбирается
 * детерминированно по UID: узел с большим UID становится CLIENT и подключается
 * к узлу с меньшим UID (он остаётся HOST и ждёт accept).
 */
class MatchmakingSession(
    private val nickname: String,
    private val udpPort: Int = Protocol.BROADCAST_PORT,
    private val searchTimeoutMs: Long = 120_000L
) {

    val uid: String = UUID.randomUUID().toString()

    val startedAtMillis: Long = System.currentTimeMillis()

    private val finished = AtomicBoolean(false)
    private val started = AtomicBoolean(false)
    private val cancelled = AtomicBoolean(false)
    private val status = AtomicReference("Открываю сокеты...")
    private val matchResult = AtomicReference<MatchResult?>(null)
    private val localPortRef = AtomicReference(0)

    private var worker: Thread? = null

    /** TCP-порт, который узел сообщает в бродкасте. */
    val localTcpPort: Int get() = localPortRef.get()

    fun start() {
        if (!started.compareAndSet(false, true)) return
        val thread = Thread({ runMatchmaking() }, "tetris-matchmaking")
        thread.isDaemon = true
        worker = thread
        thread.start()
    }

    fun statusText(): String = status.get()

    /** Готовый матч или null, пока поиск не завершён. */
    fun pollResult(): MatchResult? = matchResult.get()

    fun isFinished(): Boolean = finished.get()

    fun cancel() {
        cancelled.set(true)
    }

    fun dispose() {
        cancel()
        worker?.interrupt()
    }

    private fun runMatchmaking() {
        var server: ServerSocket? = null
        var udp: DatagramSocket? = null
        try {
            server = ServerSocket(0)
            localPortRef.set(server.localPort)
            udp = DatagramSocket(null).apply {
                reuseAddress = true
                broadcast = true
                soTimeout = UDP_POLL_TIMEOUT_MS
                bind(InetSocketAddress(udpPort))
            }
            status.set("UDP-порт $udpPort, TCP-порт ${server.localPort}. Ищу игроков...")

            val peer = discoverPeer(udp) ?: run {
                status.set(if (cancelled.get()) "Поиск отменён" else "Игроки в сети не найдены")
                return
            }
            if (cancelled.get()) return

            // Обмен бродкастами прекращён — дальше только TCP (см. п.2 ТЗ).
            runCatching { udp.close() }
            udp = null

            val socket = establishTcp(server, peer) ?: run {
                status.set("Не удалось установить TCP-соединение с ${peer.nickname}")
                return
            }
            server = null

            val role = if (uid > peer.uid) NetworkRole.CLIENT else NetworkRole.HOST
            val link = GameLink(
                socket = socket,
                role = role,
                localNickname = nickname,
                opponentNickname = peer.nickname,
                opponentAddress = peer.address
            )
            link.start()
            status.set("Соединение с ${peer.nickname} (${peer.address}) установлено как ${role.name}")
            matchResult.set(MatchResult(link, role, peer.nickname, peer.address))
        } catch (error: Throwable) {
            status.set("Ошибка сети: ${error.javaClass.simpleName}: ${error.message}")
        } finally {
            runCatching { udp?.close() }
            runCatching { server?.close() }
            finished.set(true)
        }
    }

    private companion object {
        const val UDP_POLL_TIMEOUT_MS = 200
        const val BROADCAST_INTERVAL_MS = 1000L
        const val CONNECT_TIMEOUT_MS = 2000
        const val CONNECT_RETRY_MS = 400L
        const val ACCEPT_POLL_MS = 400
    }

    /** Найденный в сети игрок. */
    private data class Peer(val nickname: String, val uid: String, val address: String, val tcpPort: Int, val inet: InetAddress)

    /**
     * Пункт 1 из ТЗ: рассылаем бродкаст раз в секунду и одновременно слушаем чужой.
     * @return найденный игрок или null (таймаут/отмена).
     */
    private fun discoverPeer(udp: DatagramSocket): Peer? {
        val broadcastAddress = InetAddress.getByName("255.255.255.255")
        val buffer = ByteArray(512)
        val deadline = System.currentTimeMillis() + searchTimeoutMs
        var nextBroadcastAt = 0L

        while (!cancelled.get() && System.currentTimeMillis() < deadline) {
            val now = System.currentTimeMillis()
            if (now >= nextBroadcastAt) {
                val packetText = Protocol.hostPacket(nickname, localPortRef.get(), uid)
                val payload = packetText.toByteArray(Charsets.UTF_8)
                runCatching {
                    udp.send(DatagramPacket(payload, payload.size, broadcastAddress, udpPort))
                }
                status.set(
                    "Ищу игроков в сети... Разослано: \"$packetText\" (${(now - startedAtMillis) / 1000} c)"
                )
                nextBroadcastAt = now + BROADCAST_INTERVAL_MS
            }

            val packet = DatagramPacket(buffer, buffer.size)
            try {
                udp.receive(packet)
            } catch (_: java.net.SocketTimeoutException) {
                continue
            } catch (_: Throwable) {
                continue
            }

            val text = String(packet.data, 0, packet.length, Charsets.UTF_8)
            val address = packet.address?.hostAddress ?: ""
            val parsed = Protocol.parseHostPacket(text, address) ?: continue
            if (parsed.uid == uid) continue

            val role = if (uid > parsed.uid) "CLIENT" else "HOST"
            status.set("Найден игрок ${parsed.nickname} ($address) — роль $role, устанавливаю TCP...")
            return Peer(parsed.nickname, parsed.uid, address, parsed.tcpPort, packet.address)
        }
        return null
    }

    /**
     * Пункт 2 из ТЗ: CLIENT подключается к TCP-порту из бродкаста, HOST принимает соединение.
     * @return подключённый сокет или null.
     */
    private fun establishTcp(server: ServerSocket, peer: Peer): Socket? {
        val deadline = System.currentTimeMillis() + searchTimeoutMs
        val iAmClient = uid > peer.uid

        if (iAmClient) {
            while (!cancelled.get() && System.currentTimeMillis() < deadline) {
                try {
                    val socket = Socket()
                    socket.connect(InetSocketAddress(peer.inet, peer.tcpPort), CONNECT_TIMEOUT_MS)
                    socket.tcpNoDelay = true
                    runCatching { server.close() }
                    return socket
                } catch (_: Throwable) {
                    status.set("Соперник ${peer.nickname} пока не принимает соединение, повтор...")
                    Thread.sleep(CONNECT_RETRY_MS)
                }
            }
            runCatching { server.close() }
            return null
        }

        server.soTimeout = ACCEPT_POLL_MS
        while (!cancelled.get() && System.currentTimeMillis() < deadline) {
            try {
                val socket = server.accept()
                socket.tcpNoDelay = true
                runCatching { server.close() }
                return socket
            } catch (_: java.net.SocketTimeoutException) {
                // ждём дальше
            } catch (_: Throwable) {
                return null
            }
        }
        runCatching { server.close() }
        return null
    }
}
