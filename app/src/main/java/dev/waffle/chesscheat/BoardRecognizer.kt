package dev.waffle.chesscheat

/**
 * FEN validation and UCI-square conversion used by the first build.
 * Full visual piece recognition is intentionally not claimed by this version:
 * chess.com themes and piece sets require a trained/selected recognition model.
 */
object BoardRecognizer {
    fun validateFen(fen: String): Boolean = FenValidator.isValid(fen)
    fun uciSquares(move: String): Pair<String, String>? {
        if (!move.matches(Regex("[a-h][1-8][a-h][1-8][qrbn]?"))) return null
        return move.substring(0, 2) to move.substring(2, 4)
    }
}
