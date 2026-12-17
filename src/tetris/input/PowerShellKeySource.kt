package tetris.input

import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

/**
 * Raw-режим в Windows без сторонних библиотек.
 *
 * Java не умеет переводить Windows-консоль в raw-режим (для этого нужен нативный вызов),
 * поэтому нажатия снимает маленький помощник на PowerShell: он вызывает
 * `[Console]::ReadKey($true)` (без эха и без Enter) и печатает «событие» строкой
 * в свой stdout, который читает игра.
 *
 * Если консоль недоступна (например, ввод/вывод перенаправлены), помощник печатает FAIL,
 * и фабрика [KeySources] автоматически переходит на построчный ввод.
 */
class PowerShellKeySource private constructor(
    private val process: Process,
    private val scriptFile: File
) : QueuedKeySource() {

    override val description: String = "PowerShell ReadKey"

    private var thread: Thread? = null

    override fun start() {
        if (!running.compareAndSet(false, true)) return
        val reader = BufferedReader(InputStreamReader(process.inputStream, Charsets.UTF_8))
        val worker = Thread({
            try {
                while (running.get()) {
                    val line = reader.readLine() ?: break
                    when (line.trim()) {
                        "", "READY" -> Unit
                        "FAIL" -> break
                        else -> publish(KeyParser.fromToken(line))
                    }
                }
            } catch (_: Throwable) {
                // помощник завершился
            }
        }, "tetris-input-powershell")
        worker.isDaemon = true
        thread = worker
        worker.start()
    }

    override fun close() {
        running.set(false)
        thread?.interrupt()
        thread = null
        runCatching { process.destroy() }
        runCatching {
            if (!process.waitFor(500, TimeUnit.MILLISECONDS)) process.destroyForcibly()
        }
        runCatching { scriptFile.delete() }
    }

    companion object {

        /** @return готовый к работе источник или null, если raw-ввод в Windows недоступен. */
        fun tryCreate(readyTimeoutMs: Long = 8000L): KeySource? {
            if (!UnixRawSource.isWindows()) return null
            val shell = locatePowerShell() ?: return null
            val script = writeHelperScript() ?: return null

            val process = try {
                ProcessBuilder(
                    shell,
                    "-NoLogo",
                    "-NoProfile",
                    "-ExecutionPolicy",
                    "Bypass",
                    "-File",
                    script.absolutePath
                )
                    .redirectInput(ProcessBuilder.Redirect.INHERIT)
                    .start()
            } catch (_: Throwable) {
                script.delete()
                return null
            }

            if (!waitForReady(process, readyTimeoutMs)) {
                runCatching { process.destroyForcibly() }
                script.delete()
                return null
            }
            return PowerShellKeySource(process, script)
        }

        /** READY печатается только если консоль реально доступна для чтения клавиш. */
        private fun waitForReady(process: Process, timeoutMs: Long): Boolean {
            val deadline = System.currentTimeMillis() + timeoutMs
            val stream = process.inputStream
            val collected = StringBuilder()
            while (System.currentTimeMillis() < deadline) {
                if (stream.available() > 0) {
                    val buffer = ByteArray(stream.available())
                    val read = stream.read(buffer)
                    if (read > 0) collected.append(String(buffer, 0, read, Charsets.UTF_8))
                    val text = collected.toString()
                    if (text.contains("READY")) return true
                    if (text.contains("FAIL")) return false
                } else if (!process.isAlive) {
                    return false
                }
                Thread.sleep(20L)
            }
            return false
        }

        private fun locatePowerShell(): String? {
            val candidates = ArrayList<String>(2)
            val systemRoot = System.getenv("SystemRoot") ?: System.getenv("windir")
            if (systemRoot != null) {
                val standard = File(
                    "$systemRoot\\System32\\WindowsPowerShell\\v1.0\\powershell.exe"
                )
                if (standard.isFile) candidates.add(standard.absolutePath)
            }
            candidates.add("powershell.exe")
            return candidates.firstOrNull()
        }

        private fun writeHelperScript(): File? = try {
            val file = File.createTempFile("tetris_keys", ".ps1")
            file.writeText(HELPER_SCRIPT.replace('¤', '$'))
            file
        } catch (_: Throwable) {
            null
        }

        /**
         * Скрипт помощника. Символ '¤' — это '$' (в Kotlin сырые строки трактуют '$' как шаблон).
         * Вывод только в ASCII: имена клавиш ConsoleKey одинаковы при любой раскладке,
         * поэтому русская раскладка не ломает управление.
         */
        private val HELPER_SCRIPT = """
¤ErrorActionPreference = 'Stop'
try { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch { }
try { ¤null = [Console]::KeyAvailable } catch { Write-Output 'FAIL'; exit 1 }
[Console]::Out.Flush()
Write-Output 'READY'
[Console]::Out.Flush()
while (¤true) {
  try {
    if ([Console]::KeyAvailable) {
      ¤k = [Console]::ReadKey(¤true)
      switch (¤k.Key) {
        'LeftArrow'  { Write-Output 'LEFT' }
        'RightArrow' { Write-Output 'RIGHT' }
        'UpArrow'    { Write-Output 'UP' }
        'DownArrow'  { Write-Output 'DOWN' }
        'Spacebar'   { Write-Output 'SPACE' }
        'Enter'      { Write-Output 'ENTER' }
        'Escape'     { Write-Output 'ESC' }
        default      { Write-Output ('KEY:' + ¤k.Key) }
      }
      [Console]::Out.Flush()
    } else {
      Start-Sleep -Milliseconds 8
    }
  } catch { Write-Output 'FAIL'; exit 1 }
}
""".trimIndent()
    }
}
