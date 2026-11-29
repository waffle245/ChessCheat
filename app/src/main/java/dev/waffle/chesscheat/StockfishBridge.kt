package dev.waffle.chesscheat

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

class StockfishBridge(private val context: Context) {
    private var process: Process? = null
    private var writer: OutputStreamWriter? = null
    private var reader: BufferedReader? = null

    @Synchronized fun bestMove(fen: String, depth: Int): String {
        require(FenValidator.isValid(fen)) { "That FEN is not valid. Check the six FEN fields and board ranks." }
        val engine = ensureEngine()
        send("uci")
        readUntil("uciok")
        send("isready")
        readUntil("readyok")
        send("position fen $fen")
        send("go depth ${depth.coerceIn(8, 22)}")
        val output = readUntil("bestmove")
        return output.substringAfter("bestmove").trim().split(Regex("\\s+")).firstOrNull()
            ?.takeIf { it.matches(Regex("[a-h][1-8][a-h][1-8][qrbn]?")) }
            ?: throw IllegalStateException("Stockfish did not return a legal-looking move.")
    }

    private fun ensureEngine(): Process {
        process?.takeIf { it.isAlive }?.let { return it }
        val target = java.io.File(context.filesDir, "stockfish")
        if (!target.exists()) {
            context.assets.open("stockfish").use { input -> target.outputStream().use { input.copyTo(it) } }
            check(target.setExecutable(true)) { "Could not make Stockfish executable." }
        }
        context.assets.list("")?.filter { it.endsWith(".nnue") }?.forEach { asset ->
            val network = java.io.File(context.filesDir, asset)
            if (!network.exists()) context.assets.open(asset).use { input -> network.outputStream().use { input.copyTo(it) } }
        }
        return ProcessBuilder(target.absolutePath).directory(context.filesDir).redirectErrorStream(true).start().also {
            process = it
            writer = OutputStreamWriter(it.outputStream())
            reader = BufferedReader(InputStreamReader(it.inputStream()))
        }
    }

    private fun send(command: String) { writer?.apply { write(command); write("\n"); flush() } ?: error("Engine is not running.") }
    private fun readUntil(marker: String): String {
        val out = StringBuilder()
        val r = reader ?: error("Engine output is unavailable.")
        while (true) {
            val line = r.readLine() ?: throw IllegalStateException("Stockfish stopped unexpectedly.")
            out.append(line).append('\n')
            if (line.startsWith(marker)) return out.toString()
        }
    }

    @Synchronized fun close() {
        try { writer?.apply { write("quit\n"); flush() } } catch (_: Exception) {}
        process?.destroy()
        process = null; writer = null; reader = null
    }
}

object FenValidator {
    fun isValid(fen: String): Boolean {
        val fields = fen.trim().split(Regex("\\s+"))
        if (fields.size != 6) return false
        val ranks = fields[0].split("/")
        if (ranks.size != 8) return false
        if (!ranks.all { rank ->
            var count = 0
            rank.forEach { c ->
                if (c in '1'..'8') count += c.digitToInt()
                else if (c in "prnbqkPRNBQK") count++ else return@all false
            }
            count == 8
        }) return false
        if (fields[1] !in listOf("w", "b")) return false
        if (fields[2] != "-" && fields[2].any { it !in "KQkq" }) return false
        if (fields[3] != "-" && !fields[3].matches(Regex("[a-h][36]"))) return false
        return fields[4].toIntOrNull()?.let { it >= 0 } == true && fields[5].toIntOrNull()?.let { it > 0 } == true
    }
}
