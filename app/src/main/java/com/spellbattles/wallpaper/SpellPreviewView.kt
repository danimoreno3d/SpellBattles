package com.spellbattles.wallpaper

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

/** A live, in-app preview of the wallpaper, reusing [SpellRenderer]. */
class SpellPreviewView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val renderer = SpellRenderer()
    private var lastFrameNanos = 0L

    init {
        // Load the saved configuration so the preview matches the wallpaper.
        renderer.configure(
            seed = WallpaperPrefs.seed(context),
            paletteIndex = WallpaperPrefs.palette(context),
            intensity = WallpaperPrefs.intensity(context),
            speed = WallpaperPrefs.speed(context),
            touch = WallpaperPrefs.touchEnabled(context)
        )
    }

    fun configure(seed: Long, paletteIndex: Int, intensity: Int, speed: Int, touch: Boolean) {
        renderer.configure(seed, paletteIndex, intensity, speed, touch)
        if (width > 0 && height > 0) renderer.resize(width, height)
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        renderer.resize(w, h)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (renderer.isTouchEnabled() &&
            (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE)
        ) {
            renderer.castSpell(event.x, event.y)
            return true
        }
        return super.onTouchEvent(event)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val now = System.nanoTime()
        val dt = if (lastFrameNanos == 0L) 0.016f else (now - lastFrameNanos) / 1_000_000_000f
        lastFrameNanos = now
        renderer.update(dt)
        renderer.draw(canvas)
        postInvalidateOnAnimation()
    }
}
