package com.udjd2772.anddddd

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path

/**
 * Draws the ground layer for the oblique/isometric scene.
 * Kept independent from GameView so tile geometry and surface treatment
 * can later be replaced by bitmap atlases without changing turn logic.
 */
internal object IsoTileRenderer {
    fun drawTile(c: Canvas, p: Paint, x: Float, y: Float, color: Int) {
        val outline = Path().apply {
            moveTo(x, y - 12f)
            lineTo(x + 25f, y)
            lineTo(x, y + 12f)
            lineTo(x - 25f, y)
            close()
        }
        p.color = color
        p.style = Paint.Style.FILL
        c.drawPath(outline, p)

        val highlight = shade(color, 17)
        val shadow = shade(color, -24)
        val top = Path().apply {
            moveTo(x, y - 12f)
            lineTo(x + 25f, y)
            lineTo(x, y + 2f)
            lineTo(x - 25f, y)
            close()
        }
        p.color = highlight
        c.drawPath(top, p)

        val side = Path().apply {
            moveTo(x - 25f, y)
            lineTo(x, y + 2f)
            lineTo(x, y + 12f)
            close()
        }
        p.color = shadow
        c.drawPath(side, p)

        p.color = 0x66352E2B
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1f
        c.drawPath(outline, p)
        p.style = Paint.Style.FILL
        p.color = 0x44FFFFFF
        c.drawLine(x - 20f, y - 2f, x - 2f, y + 6f, p)
        p.color = 0x33201816
        c.drawLine(x + 7f, y - 4f, x + 13f, y - 1f, p)
        p.color = 0x226F796B
        c.drawLine(x - 9f, y + 2f, x - 4f, y + 4f, p)
    }

    fun drawDetail(c: Canvas, p: Paint, x: Float, y: Float, color: Int, variant: Int) {
        p.color = Color.argb(110, Color.red(color), Color.green(color), Color.blue(color))
        when (variant) {
            0 -> {
                c.drawCircle(x - 7f, y - 2f, 2f, p)
                c.drawCircle(x + 4f, y + 2f, 1.6f, p)
            }
            1 -> {
                c.drawLine(x - 7f, y + 2f, x - 2f, y - 7f, p)
                c.drawLine(x + 1f, y + 4f, x + 6f, y - 5f, p)
            }
            else -> c.drawOval(x - 7f, y - 4f, x + 6f, y + 2f, p)
        }
    }

    private fun shade(color: Int, amount: Int): Int =
        Color.argb(
            Color.alpha(color),
            (Color.red(color) + amount).coerceIn(0, 255),
            (Color.green(color) + amount).coerceIn(0, 255),
            (Color.blue(color) + amount).coerceIn(0, 255)
        )
}
