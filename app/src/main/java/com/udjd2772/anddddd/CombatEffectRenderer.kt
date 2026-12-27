package com.udjd2772.anddddd

import android.graphics.Canvas
import android.graphics.Paint
import kotlin.math.sin

/**
 * Battlefield telegraph for a boss ultimate. It remains visible for the full
 * warning turn and is removed only when the boss resolves the technique.
 */
internal object CombatEffectRenderer {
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
