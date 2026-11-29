package dev.waffle.chesscheat

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val engine by lazy { StockfishBridge(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var fen by remember { mutableStateOf(START_FEN) }
                var depth by remember { mutableFloatStateOf(14f) }
                var status by remember { mutableStateOf("Enter a position, then tap Analyse.") }
                var bestMove by remember { mutableStateOf("") }
                var busy by remember { mutableStateOf(false) }
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("ChessCheat", style = MaterialTheme.typography.headlineMedium)
                    Text("Stockfish analysis • floating move arrow", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(value = fen, onValueChange = { fen = it }, label = { Text("Position (FEN)") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                    Text("Search depth: ${depth.toInt()}")
                    Slider(value = depth, onValueChange = { depth = it }, valueRange = 8f..22f)
                    Button(onClick = {
                        if (busy) return@Button
                        busy = true; status = "Starting Stockfish…"; bestMove = ""
                        lifecycleScope.launch {
                            try {
                                val move = withContext(Dispatchers.IO) { engine.bestMove(fen.trim(), depth.toInt()) }
                                bestMove = move
                                status = "Engine move: $move"
                            } catch (e: Exception) {
                                status = e.message ?: "Engine error"
                            } finally { busy = false }
                        }
                    }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Analysing…" else "Analyse position") }
                    if (bestMove.length >= 4) {
                        Button(onClick = { showArrow(bestMove) }, modifier = Modifier.fillMaxWidth()) { Text("Show floating arrow") }
                    }
                    OutlinedButton(onClick = { stopService(Intent(this@MainActivity, ArrowOverlayService::class.java)) }, modifier = Modifier.fillMaxWidth()) { Text("Hide arrow") }
                    Text(status)
                    Text("FEN format: paste the position from a chess analysis board. The current build does not automatically read chess.com pieces from the screen.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    private fun showArrow(uci: String) {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        val intent = Intent(this, ArrowOverlayService::class.java)
            .putExtra("from", uci.substring(0, 2))
            .putExtra("to", uci.substring(2, 4))
        startService(intent)
    }

    override fun onDestroy() {
        engine.close()
        super.onDestroy()
    }
}

private const val START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
