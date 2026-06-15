package com.spellbattles.wallpaper

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural "magic" renderer: a drifting field of glowing particles, slowly rotating arcane
 * circles, periodic spell bursts and a breathing gradient background. Fully offline and
 * deterministic for a given seed, so every variation looks unique but reproducible.
 *
 * A single instance is owned by either the live wallpaper engine or the in-app preview view;
 * instances are never shared across threads.
 */
class SpellRenderer {

    private var width = 0
    private var height = 0

    // Configurable state (mirrors the saved preferences).
    private var seed = 1L
    private var palette = SpellPalette.byIndex(SpellPalette.ARCANE)
    private var targetAmbient = 80
    private var speedFactor = 1f
    private var touchEnabled = true

    private var rng = Random(seed)
    private var time = 0f
    private var spellTimer = 3f

    private val particles = ArrayList<Particle>()
    private val runes = ArrayList<Rune>()

    // Reusable paints / matrices.
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val runeGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val runePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val glowMatrix = Matrix()
    // One cached glow shader per palette particle colour (unit radius, tinted, fading to transparent).
    private var glowShaders: Array<RadialGradient> = emptyArray()

    /** Update mutable configuration; reseeds and rebuilds layout only when the seed changes. */
    fun configure(seed: Long, paletteIndex: Int, intensity: Int, speed: Int, touch: Boolean) {
        val seedChanged = seed != this.seed || particles.isEmpty()
        this.seed = seed
        this.palette = SpellPalette.byIndex(paletteIndex)
        this.targetAmbient = lerpInt(intensity, 18, 170)
        this.speedFactor = lerp(speed / 100f, 0.4f, 1.9f)
        this.touchEnabled = touch
        buildGlowShaders()
        if (seedChanged) {
            rng = Random(seed)
            particles.clear()
            buildRunes()
        }
    }

    private fun buildGlowShaders() {
        glowShaders = Array(palette.particleColors.size) { i ->
            val c = palette.particleColors[i]
            val transparent = c and 0x00FFFFFF
            RadialGradient(0f, 0f, 1f, c, transparent, Shader.TileMode.CLAMP)
        }
    }

    fun resize(w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        val firstLayout = width == 0 || height == 0
        width = w
        height = h
        if (firstLayout || runes.isEmpty()) buildRunes()
    }

    fun setTouchEnabled(enabled: Boolean) {
        touchEnabled = enabled
    }

    fun isTouchEnabled(): Boolean = touchEnabled

    /** Cast a spell burst at the given point (used by touch and the auto timer). */
    fun castSpell(x: Float, y: Float) {
        val count = 24 + rng.nextInt(18)
        for (i in 0 until count) {
            val p = obtain()
            val angle = rng.nextFloat() * (Math.PI * 2).toFloat()
            val speed = (120f + rng.nextFloat() * 320f)
            p.ambient = false
            p.x = x
            p.y = y
            p.vx = cos(angle) * speed
            p.vy = sin(angle) * speed
            p.radius = 2.5f + rng.nextFloat() * 4.5f
            p.maxLife = 0.7f + rng.nextFloat() * 1.1f
            p.life = p.maxLife
            p.baseAlpha = 1f
            p.colorIndex = rng.nextInt(palette.particleColors.size)
            p.twinklePhase = rng.nextFloat() * 6.28f
            p.twinkleSpeed = 6f + rng.nextFloat() * 6f
            p.active = true
        }
    }

    fun update(dtSeconds: Float) {
        if (width == 0 || height == 0) return
        val dt = dtSeconds.coerceIn(0f, 0.05f)
        time += dt

        // Periodic auto spell burst at a random location.
        spellTimer -= dt
        if (spellTimer <= 0f) {
            castSpell(rng.nextFloat() * width, rng.nextFloat() * height * 0.85f + height * 0.05f)
            spellTimer = 2.5f + rng.nextFloat() * 4.5f
        }

        // Top up ambient particles toward the target.
        var ambientCount = 0
        for (p in particles) if (p.active && p.ambient) ambientCount++
        while (ambientCount < targetAmbient) {
            spawnAmbient()
            ambientCount++
        }

        // Integrate.
        for (p in particles) {
            if (!p.active) continue
            p.x += p.vx * dt * speedFactor
            p.y += p.vy * dt * speedFactor
            p.twinklePhase += p.twinkleSpeed * dt
            if (p.ambient) {
                // Gentle horizontal sway.
                p.x += sin(time * 0.6f + p.twinklePhase) * 6f * dt
                if (p.y < -30f || p.x < -40f || p.x > width + 40f) p.active = false
            } else {
                p.vy += 60f * dt // slight gravity on burst sparks
                p.life -= dt
                if (p.life <= 0f) p.active = false
            }
        }

        for (r in runes) {
            r.rotation += r.rotSpeed * dt * speedFactor
            r.pulse = 0.45f + 0.35f * (0.5f + 0.5f * sin(time * r.pulseSpeed + r.phase))
        }
    }

    fun draw(canvas: Canvas) {
        drawBackground(canvas)
        drawRunes(canvas)
        drawParticles(canvas)
    }

    // --- internals -------------------------------------------------------------------------

    private fun drawBackground(canvas: Canvas) {
        if (width == 0 || height == 0) {
            canvas.drawColor(palette.bgBottom)
            return
        }
        // Slow breathing hue/brightness shift.
        val breathe = 0.5f + 0.5f * sin(time * 0.18f)
        val top = shiftColor(palette.bgTop, hue = 8f * sin(time * 0.07f), value = 0.9f + 0.18f * breathe)
        val bottom = shiftColor(palette.bgBottom, hue = -6f * sin(time * 0.05f), value = 0.92f + 0.14f * breathe)
        bgPaint.shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(), top, bottom, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
    }

    private fun drawParticles(canvas: Canvas) {
        for (p in particles) {
            if (!p.active) continue
            val color = palette.particleColors[p.colorIndex % palette.particleColors.size]
            val twinkle = 0.55f + 0.45f * sin(p.twinklePhase)
            val lifeFade = if (p.ambient) 1f else (p.life / p.maxLife).coerceIn(0f, 1f)
            val alpha = (p.baseAlpha * twinkle * lifeFade).coerceIn(0f, 1f)
            if (alpha <= 0.02f) continue

            val glowRadius = p.radius * 4.2f
            if (glowShaders.isNotEmpty()) {
                val shader = glowShaders[p.colorIndex % glowShaders.size]
                shader.setLocalMatrix(glowMatrix.apply {
                    reset()
                    setTranslate(p.x, p.y)
                    preScale(glowRadius, glowRadius)
                })
                glowPaint.shader = shader
                glowPaint.alpha = (alpha * 130).toInt()
                canvas.drawCircle(p.x, p.y, glowRadius, glowPaint)
            }

            corePaint.color = color
            corePaint.alpha = (alpha * 255).toInt()
            canvas.drawCircle(p.x, p.y, p.radius, corePaint)
        }
    }

    private fun drawRunes(canvas: Canvas) {
        val baseColor = palette.runeColor
        for (r in runes) {
            val alpha = (r.pulse * 255).toInt().coerceIn(0, 255)
            if (alpha <= 2) continue
            canvas.save()
            canvas.rotate(Math.toDegrees(r.rotation.toDouble()).toFloat(), r.cx, r.cy)

            runeGlowPaint.color = baseColor
            runeGlowPaint.alpha = (alpha * 0.35f).toInt()
            runeGlowPaint.strokeWidth = r.stroke * 3.5f

            runePaint.color = baseColor
            runePaint.alpha = alpha
            runePaint.strokeWidth = r.stroke

            // Concentric circles.
            canvas.drawCircle(r.cx, r.cy, r.radius, runeGlowPaint)
            canvas.drawCircle(r.cx, r.cy, r.radius, runePaint)
            canvas.drawCircle(r.cx, r.cy, r.radius * 0.72f, runePaint)

            // Inner polygon (star-like sigil).
            val sides = r.sides
            var prevX = 0f
            var prevY = 0f
            for (i in 0..sides) {
                val a = (i.toFloat() / sides) * (Math.PI * 2).toFloat()
                val rad = r.radius * 0.72f
                val px = r.cx + cos(a) * rad
                val py = r.cy + sin(a) * rad
                if (i > 0) {
                    // Connect with a skip to form a star.
                    canvas.drawLine(prevX, prevY, px, py, runePaint)
                }
                prevX = px
                prevY = py
            }

            // Radial ticks around the outer circle.
            val ticks = sides * 2
            for (i in 0 until ticks) {
                val a = (i.toFloat() / ticks) * (Math.PI * 2).toFloat()
                val x1 = r.cx + cos(a) * r.radius
                val y1 = r.cy + sin(a) * r.radius
                val x2 = r.cx + cos(a) * (r.radius + r.stroke * 6f)
                val y2 = r.cy + sin(a) * (r.radius + r.stroke * 6f)
                canvas.drawLine(x1, y1, x2, y2, runePaint)
            }

            canvas.restore()
        }
    }

    private fun spawnAmbient() {
        val p = obtain()
        p.ambient = true
        p.x = rng.nextFloat() * width
        p.y = height + rng.nextFloat() * 60f
        p.vx = (rng.nextFloat() - 0.5f) * 16f
        p.vy = -(14f + rng.nextFloat() * 34f)
        p.radius = 1.2f + rng.nextFloat() * 3.2f
        p.maxLife = 1f
        p.life = 1f
        p.baseAlpha = 0.4f + rng.nextFloat() * 0.6f
        p.colorIndex = rng.nextInt(palette.particleColors.size)
        p.twinklePhase = rng.nextFloat() * 6.28f
        p.twinkleSpeed = 1.2f + rng.nextFloat() * 2.8f
        p.active = true
    }

    private fun obtain(): Particle {
        for (p in particles) if (!p.active) return p
        val p = Particle()
        particles.add(p)
        return p
    }

    private fun buildRunes() {
        runes.clear()
        if (width == 0 || height == 0) return
        val count = 2 + rng.nextInt(2) // 2..3
        val minDim = min(width, height).toFloat()
        for (i in 0 until count) {
            runes.add(
                Rune(
                    cx = width * (0.2f + rng.nextFloat() * 0.6f),
                    cy = height * (0.15f + rng.nextFloat() * 0.7f),
                    radius = minDim * (0.12f + rng.nextFloat() * 0.16f),
                    rotation = rng.nextFloat() * 6.28f,
                    rotSpeed = (if (rng.nextBoolean()) 1 else -1) * (0.05f + rng.nextFloat() * 0.18f),
                    phase = rng.nextFloat() * 6.28f,
                    pulseSpeed = 0.3f + rng.nextFloat() * 0.5f,
                    stroke = minDim * 0.0022f + 1f,
                    sides = 5 + rng.nextInt(3) // 5..7
                )
            )
        }
    }

    private fun shiftColor(color: Int, hue: Float, value: Float): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[0] = (hsv[0] + hue + 360f) % 360f
        hsv[2] = (hsv[2] * value).coerceIn(0f, 1f)
        return Color.HSVToColor(Color.alpha(color), hsv)
    }

    private fun lerp(t: Float, from: Float, to: Float): Float = from + (to - from) * t.coerceIn(0f, 1f)
    private fun lerpInt(percent: Int, from: Int, to: Int): Int =
        from + ((to - from) * (percent.coerceIn(0, 100) / 100f)).toInt()

    private class Rune(
        val cx: Float,
        val cy: Float,
        val radius: Float,
        var rotation: Float,
        val rotSpeed: Float,
        val phase: Float,
        val pulseSpeed: Float,
        val stroke: Float,
        val sides: Int
    ) {
        var pulse = 0.5f
    }
}
