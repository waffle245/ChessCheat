package dev.waffle.chesscheat

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class ArrowOverlayView(context: Context) : View(context) {
    private val shaft = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xDD22C55E.toInt(); strokeWidth = 12f; strokeCap = Paint.Cap.ROUND; style = Paint.Style.STROKE }
    private val head = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xDD22C55E.toInt(); style = Paint.Style.FILL }
    private var from = "e2"
    private var to = "e4"

    fun setMove(source: String, destination: String) { from = source; to = destination; invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // Default overlay assumes a centered, square board occupying 82% of the screen width.
        val board = width * 0.82f
        val left = (width - board) / 2f
        val top = (height - board) / 2f
        fun center(square: String): Pair<Float, Float> {
            val file = square[0] - 'a'
            val rank = square[1].digitToInt()
            val x = left + (file + 0.5f) * board / 8f
            val y = top + (8 - rank + 0.5f) * board / 8f
            return x to y
        }
        val (x1, y1) = center(from); val (x2, y2) = center(to)
        canvas.drawLine(x1, y1, x2, y2, shaft)
        val angle = atan2((y2 - y1).toDouble(), (x2 - x1).toDouble()).toFloat()
        val length = 34f
        val wing = 0.55f
        val path = Path().apply {
            moveTo(x2, y2)
            lineTo(x2 - length * cos(angle - wing), y2 - length * sin(angle - wing))
            lineTo(x2 - length * cos(angle + wing), y2 - length * sin(angle + wing))
            close()
        }
        canvas.drawPath(path, head)
    }
}
