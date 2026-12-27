package com.udjd2772.anddddd

import android.graphics.Canvas
import android.graphics.Paint
import kotlin.math.sin

/**
 * Battlefield telegraph for a boss ultimate. It remains visible for the full
 * warning turn and is removed only when the boss resolves the technique.
 */
internal object CombatEffectRenderer {
    fun drawParticle(
        c: Canvas, p: Paint, x: Float, y: Float,
        velocityX: Float, velocityY: Float, life: Float, color: Int
    ) {
        val alpha = (life.coerceIn(0f, 1f) * 255f).toInt()
        val length = (3f + life * 8f)
        val magnitude = kotlin.math.sqrt(velocityX * velocityX + velocityY * velocityY)
            .coerceAtLeast(0.001f)
        val dx = velocityX / magnitude
        val dy = velocityY / magnitude
        val oldColor = p.color
        val oldAlpha = p.alpha
        val oldStyle = p.style
        val oldWidth = p.strokeWidth
        val oldCap = p.strokeCap

        p.color = color
        p.alpha = (alpha * 0.32f).toInt()
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = 4f
        c.drawLine(x - dx * length, y - dy * length,
            x + dx * length * 0.35f, y + dy * length * 0.35f, p)

        p.alpha = alpha
        p.strokeWidth = 1.6f
        c.drawLine(x - dx * length, y - dy * length,
            x + dx * length * 0.35f, y + dy * length * 0.35f, p)

        p.style = Paint.Style.FILL
        c.drawCircle(x, y, 1.2f + life * 1.8f, p)

        p.color = oldColor
        p.alpha = oldAlpha
        p.style = oldStyle
        p.strokeWidth = oldWidth
        p.strokeCap = oldCap
    }

    fun drawBossTelegraph(c: Canvas, p: Paint, x: Float, y: Float, time: Float) {
        val pulse = (sin(time * 5f) + 1f) * 0.5f
        val radius = 31f + pulse * 5f

        val oldStyle = p.style
        val oldWidth = p.strokeWidth
        val oldAlpha = p.alpha
        val oldCap = p.strokeCap

        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = 2.5f
        p.alpha = 210
        p.color = 0xFFFF684F.toInt()
        c.drawOval(x - radius, y - 8f, x + radius, y + 12f, p)

        p.strokeWidth = 1.5f
        p.alpha = 150
        p.color = 0xFFFFD28A.toInt()
        c.drawArc(x - radius - 7f, y - 13f, x + radius + 7f, y + 17f,
            195f + time * 24f, 105f, false, p)
        c.drawArc(x - radius - 7f, y - 13f, x + radius + 7f, y + 17f,
            15f + time * 24f, 105f, false, p)

        p.style = Paint.Style.FILL
        p.alpha = (75 + pulse * 65f).toInt()
        p.color = 0xFFFF573D.toInt()
        c.drawCircle(x, y - 4f, 4f + pulse * 2f, p)

        p.style = oldStyle
        p.strokeWidth = oldWidth
        p.alpha = oldAlpha
        p.strokeCap = oldCap
    }
}
