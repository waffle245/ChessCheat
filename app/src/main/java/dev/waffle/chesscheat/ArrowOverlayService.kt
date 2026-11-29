package dev.waffle.chesscheat

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager

class ArrowOverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var arrowView: ArrowOverlayView? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val from = intent?.getStringExtra("from") ?: return START_NOT_STICKY
        val to = intent.getStringExtra("to") ?: return START_NOT_STICKY
        if (from.length != 2 || to.length != 2) return START_NOT_STICKY
        removeArrow()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        arrowView = ArrowOverlayView(this).apply { setMove(from, to) }
        val type = if (android.os.Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.START; format = PixelFormat.TRANSLUCENT }
        windowManager?.addView(arrowView, params)
        return START_NOT_STICKY
    }

    private fun removeArrow() {
        try { arrowView?.let { windowManager?.removeView(it) } } catch (_: Exception) {}
        arrowView = null
    }
    override fun onDestroy() { removeArrow(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
