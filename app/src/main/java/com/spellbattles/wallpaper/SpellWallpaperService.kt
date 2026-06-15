package com.spellbattles.wallpaper

import android.content.SharedPreferences
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder

/** Live wallpaper that draws the procedural magic scene via [SpellRenderer]. */
class SpellWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = SpellEngine()

    private inner class SpellEngine : WallpaperService.Engine() {

        private val handler = Handler(Looper.getMainLooper())
        private val renderer = SpellRenderer()
        private var visible = false
        private var lastFrameMs = 0L

        private val frameRunnable = Runnable { drawFrame() }

        private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            loadConfig()
        }

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)
            loadConfig()
            WallpaperPrefs.get(this@SpellWallpaperService)
                .registerOnSharedPreferenceChangeListener(prefsListener)
        }

        private fun loadConfig() {
            val ctx = this@SpellWallpaperService
            renderer.configure(
                seed = WallpaperPrefs.seed(ctx),
                paletteIndex = WallpaperPrefs.palette(ctx),
                intensity = WallpaperPrefs.intensity(ctx),
                speed = WallpaperPrefs.speed(ctx),
                touch = WallpaperPrefs.touchEnabled(ctx)
            )
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) {
                lastFrameMs = 0L
                drawFrame()
            } else {
                handler.removeCallbacks(frameRunnable)
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            renderer.resize(width, height)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            visible = false
            handler.removeCallbacks(frameRunnable)
        }

        override fun onTouchEvent(event: MotionEvent) {
            super.onTouchEvent(event)
            if (renderer.isTouchEnabled() &&
                (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE)
            ) {
                renderer.castSpell(event.x, event.y)
            }
        }

        override fun onDestroy() {
            super.onDestroy()
            handler.removeCallbacks(frameRunnable)
            WallpaperPrefs.get(this@SpellWallpaperService)
                .unregisterOnSharedPreferenceChangeListener(prefsListener)
        }

        private fun drawFrame() {
            if (!visible) return
            val holder = surfaceHolder
            val now = SystemClock.uptimeMillis()
            val dt = if (lastFrameMs == 0L) 0.016f else (now - lastFrameMs) / 1000f
            lastFrameMs = now

            var canvas: Canvas? = null
            try {
                canvas = holder.lockHardwareCanvas()
                if (canvas != null) {
                    renderer.update(dt)
                    renderer.draw(canvas)
                }
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: Exception) {
                        // Surface may have gone away; ignore and stop.
                    }
                }
            }

            handler.removeCallbacks(frameRunnable)
            if (visible) handler.postDelayed(frameRunnable, FRAME_DELAY_MS)
        }
    }

    private companion object {
        const val FRAME_DELAY_MS = 16L
    }
}
