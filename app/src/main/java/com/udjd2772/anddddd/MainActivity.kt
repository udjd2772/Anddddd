package com.udjd2772.anddddd

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.MotionEvent
import android.view.View
import kotlin.math.min
import kotlin.math.sqrt

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = 5894 or 1024 or 512
        setContentView(RpgView())
    }
}

private class RpgView : View {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var heroX = 235f
    private var heroY = 185f
    private var goalX = heroX
    private var goalY = heroY
    private var moving = false
    private var cheat = false
    private var invincible = false
    private var fullResources = false
    private var storyUnlock = false
    private var instantSkills = false
    private var hp = 100
    private var mp = 80
    private var effect = 0
    private var line = 0
    private val dialogue = arrayOf("강호에 다시 어둠이 드리우고 있다...", "낯선 협객이 길을 막아섰다. 무공으로 돌파하자!", "오래된 비급의 흔적이 이곳에 남아 있다.")

    constructor(context: android.content.Context) : super(context) {
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
    }

    private fun box(c: Canvas, x: Float, y: Float, w: Float, h: Float, color: Int) {
        paint.color = color
        paint.style = Paint.Style.FILL
        c.drawRect(x, y, x + w, y + h, paint)
    }
    private fun poly(c: Canvas, a: FloatArray, color: Int) {
        val path = Path()
        path.moveTo(a[0], a[1])
        var i = 2
        while (i < a.size) { path.lineTo(a[i], a[i + 1]); i += 2 }
        path.close()
        paint.color = color
        paint.style = Paint.Style.FILL
        c.drawPath(path, paint)
    }
    private fun label(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int = Color.WHITE) {
        paint.color = color
        paint.textSize = size
        paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
        c.drawText(s, x, y, paint)
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val scale = min(width / 480f, height / 360f)
        val ox = (width - 480f * scale) / 2f
        val oy = (height - 360f * scale) / 2f
        c.save()
        c.translate(ox, oy)
        c.scale(scale, scale)
        box(c, 0f, 0f, 480f, 360f, Color.rgb(25, 28, 30))
        // Isometric courtyard tiles.
        for (r in -2..12) for (col in -2..16) {
            val x = col * 32f - r * 16f + 90f
            val y = r * 16f + col * 8f + 28f
            val shade = if ((r + col) % 2 == 0) 0xFF777064.toInt() else 0xFF686257.toInt()
            poly(c, floatArrayOf(x,y,x+32,y+16,x,y+32,x-32,y+16), shade)
        }
        // Original placeholder architecture and vegetation.
        box(c, 0f, 0f, 480f, 24f, 0xFF38271E.toInt())
        for (i in 0..5) {
            box(c, 18f + i * 78f, 20f, 10f, 52f, 0xFF80502F.toInt())
            box(c, 20f + i * 78f, 23f, 5f, 43f, 0xFFB07A4D.toInt())
        }
        tree(c, 65f, 128f); tree(c, 414f, 215f)
        crate(c, 350f, 95f); crate(c, 382f, 116f)
        fighter(c, 320f, 150f, 0xFF9D3434.toInt(), false)
        fighter(c, heroX, heroY, 0xFF315F9B.toInt(), true)
        if (effect > 0) {
            paint.color = 0xCCFFB347.toInt()
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 5f
            c.drawCircle(heroX + 38f, heroY - 8f, 16f + (effect % 5) * 3f, paint)
            paint.style = Paint.Style.FILL
            label(c, "30", heroX + 50f, heroY - 30f, 13f, Color.YELLOW)
            effect--
        }
        // Status and dialogue UI modeled after the reference composition.
        box(c, 8f, 7f, 150f, 34f, 0xDD17171B.toInt())
        label(c, "HP " + hp + "   MP " + mp, 17f, 29f, 13f)
        box(c, 350f, 7f, 122f, 29f, 0xDD17171B.toInt())
        label(c, "MENU · CHEAT", 359f, 26f, 11f)
        box(c, 8f, 270f, 464f, 82f, 0xEE151A30.toInt())
        paint.color = 0xFFB18F52.toInt()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        c.drawRect(8f,270f,472f,352f,paint)
        paint.style = Paint.Style.FILL
        box(c, 15f, 278f, 47f, 58f, 0xFF69483E.toInt())
        label(c, "俠", 27f, 316f, 26f, 0xFFF4D7A3.toInt())
        label(c, dialogue[line], 73f, 300f, 12f)
        label(c, "터치 이동   ·   공격 버튼   ·   대화창 터치", 73f, 326f, 10f, Color.LTGRAY)
        box(c, 385f, 310f, 78f, 29f, 0xFF732F26.toInt())
        label(c, "공격", 409f, 330f, 13f)
        if (cheat) drawCheats(c)
        if (moving) {
            val dx = goalX - heroX
            val dy = goalY - heroY
            val d = sqrt(dx * dx + dy * dy)
            if (d > 2f) { heroX += dx / d * min(2.8f,d); heroY += dy / d * min(2.8f,d) }
            else moving = false
        }
        c.restore()
        postInvalidateDelayed(33)
    }

    private fun tree(c: Canvas, x: Float, y: Float) {
        box(c,x-4,y-30,9f,35f,0xFF684027.toInt())
        paint.color = 0xFF205B30.toInt(); c.drawCircle(x,y-42,23f,paint)
        paint.color = 0xFF347A3B.toInt(); c.drawCircle(x-10,y-49,14f,paint); c.drawCircle(x+10,y-51,13f,paint)
    }
    private fun crate(c: Canvas,x:Float,y:Float) {
        poly(c,floatArrayOf(x,y,x+19,y+9,x,y+19,x-19,y+9),0xFF89542F.toInt())
        poly(c,floatArrayOf(x-19,y+9,x,y+19,x,y+39,x-19,y+29),0xFF59351F.toInt())
        poly(c,floatArrayOf(x+19,y+9,x,y+19,x,y+39,x+19,y+29),0xFFAD7040.toInt())
    }
    private fun fighter(c:Canvas,x:Float,y:Float,robe:Int,hero:Boolean) {
        paint.color = 0x77000000; c.drawOval(x-10,y+5,x+12,y+12,paint)
        box(c,x-6,y-16,12f,22f,robe)
        poly(c,floatArrayOf(x-6,y-13,x+6,y-13,x+10,y+6,x-10,y+6),robe)
        paint.color = 0xFFE2B88F.toInt(); c.drawCircle(x,y-23,6f,paint)
        box(c,x-7,y-30,14f,4f,0xFF281B18.toInt())
        if (hero) { box(c,x+5,y-10,2f,23f,0xFFD0D0DC.toInt()); box(c,x+2,y-8,8f,2f,0xFFDCB450.toInt()) }
    }
    private fun drawCheats(c:Canvas) {
        box(c,95f,58f,290f,225f,0xF5161824.toInt())
        paint.color = 0xFFC09D5B.toInt(); paint.style = Paint.Style.STROKE; paint.strokeWidth = 2f
        c.drawRect(95f,58f,385f,283f,paint); paint.style = Paint.Style.FILL
        label(c,"CHEAT MODE",112f,84f,18f,0xFFF5D389.toInt())
        label(c,(if(invincible) "[ON] " else "[OFF] ") + "무적",115f,119f,14f)
        label(c,(if(fullResources) "[ON] " else "[OFF] ") + "체력·내공 최대",115f,153f,14f)
        label(c,(if(storyUnlock) "[ON] " else "[OFF] ") + "스토리 구간 해금",115f,187f,14f)
        label(c,(if(instantSkills) "[ON] " else "[OFF] ") + "무공 대기시간 제거",115f,221f,13f)
        label(c,"각 항목 터치 · 바깥을 눌러 닫기",115f,258f,11f,Color.LTGRAY)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val scale = min(width / 480f, height / 360f)
        val x = (e.x - (width - 480f * scale) / 2f) / scale
        val y = (e.y - (height - 360f * scale) / 2f) / scale
        if (e.action == MotionEvent.ACTION_DOWN) {
            if (cheat) {
                when {
                    y in 90f..135f -> invincible = !invincible
                    y in 136f..170f -> { fullResources = !fullResources; if(fullResources){hp=100;mp=80} }
                    y in 171f..205f -> storyUnlock = !storyUnlock
                    y in 206f..240f -> instantSkills = !instantSkills
                    else -> cheat = false
                }
            } else if (x > 340f && y < 45f) cheat = true
            else if (x > 370f && y > 300f) {
                effect = 18
                if (!invincible) hp = (hp - 2).coerceAtLeast(1)
                mp = if (instantSkills) 80 else (mp - 8).coerceAtLeast(0)
                if (fullResources) { hp=100; mp=80 }
            } else if (y > 270f) line = if (storyUnlock) dialogue.lastIndex else (line + 1) % dialogue.size
            else { goalX=x.coerceIn(20f,460f); goalY=y.coerceIn(75f,255f); moving=true }
            invalidate()
        }
        return true
    }
}
