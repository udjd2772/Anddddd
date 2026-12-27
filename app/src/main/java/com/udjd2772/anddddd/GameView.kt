package com.udjd2772.anddddd

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import kotlin.math.*

private data class StoryLine(val who:String,val text:String)
private data class Chapter(val title:String,val region:String,val intro:List<StoryLine>,val objective:String,val foe:String,val boss:String,val ending:List<StoryLine>)
private data class Foe(val name:String,var x:Float,var y:Float,var hp:Int,val maxHp:Int,val damage:Int,val boss:Boolean,var cooldown:Float=0f,var hurt:Float=0f,var swing:Float=0f,var alive:Boolean=true,var facing:Float=0f,var walking:Boolean=false,var telegraph:Boolean=false,val role:String="melee",var guarding:Boolean=false)
private data class FloatText(var x:Float,var y:Float,val text:String,var life:Float,val color:Int)
private data class Particle(var x:Float,var y:Float,var vx:Float,var vy:Float,var life:Float,val color:Int)

class GameView(context:Context):View(context) {
    private val p=Paint(Paint.ANTI_ALIAS_FLAG)
    // Dedicated 4×4 atlas for the hero. Foes and bosses use the vector fallback.
    private val heroSpriteSheet:Bitmap? = try {
        context.assets.open("hero_sprites.png").use { BitmapFactory.decodeStream(it) }
            ?.let { bitmap ->
                if (bitmap.width == 128 && bitmap.height == 160) bitmap
                else { bitmap.recycle(); null }
            }
    } catch (_:Exception) { null }
    private val save=context.getSharedPreferences("anddddd-rpg-save",Context.MODE_PRIVATE)
    private val chapters=listOf(
        Chapter("제1장 · 청운객잔의 밤","청운 마을",
            listOf(StoryLine("노인 협객","청운의 밤은 길다네. 북쪽 길에서 검은 달의 문양을 보았다는군."),
                StoryLine("주인공","사라진 사부의 흔적이 저 문양과 이어져 있다면, 더는 물러서지 않겠다."),
                StoryLine("객잔 주인","산길을 지키는 패거리가 나그네를 막고 있소. 그들을 물리치면 길이 열릴 것이오.")),
            "객잔 앞 산적과 두목을 물리쳐라","산적","산적 두목",
            listOf(StoryLine("주인공","검은 달의 표식… 사부의 낡은 서책에서 본 것과 같다."),
                StoryLine("노인 협객","잿빛 숲의 폐사찰로 가 보게. 그곳에 첫 번째 단서가 있네."))),
        Chapter("제2장 · 잿빛 숲의 맹세","잿빛 숲",
            listOf(StoryLine("숲의 길잡이","안개 속 붉은 깃발을 따라가게. 숲은 길을 기억하는 자에게만 열린다."),
                StoryLine("주인공","나를 이곳으로 부른 자가 누구든 직접 물어보겠다.")),
            "숲의 추적자와 수호자를 물리쳐라","흑월 추적자","숲의 수호자",
            listOf(StoryLine("숲의 수호자","검은 달은 오래된 봉인을 깨우려 한다. 폐사찰의 비문을 읽어라."),
                StoryLine("주인공","사부가 남긴 흔적이 하나씩 이어지고 있다."))),
        Chapter("제3장 · 무너진 백운사","백운 폐사찰",
            listOf(StoryLine("늙은 승려","봉인이 흔들린 뒤로 밤마다 그림자가 기어 나온다. 비문을 확인하게."),
                StoryLine("주인공","사부가 남긴 이름과 봉인의 열쇠를 찾겠습니다.")),
            "폐사찰의 망령과 타락한 승려를 물리쳐라","사찰 망령","타락한 승려",
            listOf(StoryLine("타락한 승려","설령의 관문에 세 개의 인장이 있다. 그것을 모아야 흑월성으로 갈 수 있다."),
                StoryLine("주인공","세 개의 인장이라… 설령으로 향하겠다."))),
        Chapter("제4장 · 설령의 세 인장","설령 관문",
            listOf(StoryLine("관문 수비대","바람이 칼날처럼 살을 베는 곳이다. 세 인장은 얼음 제단에 잠들어 있다."),
                StoryLine("주인공","사부의 검에 새겨진 문양과 같다. 이곳에서 끝을 보겠다.")),
            "설령의 수문장과 빙설 장수를 물리쳐라","설령 수문장","빙설 장수",
            listOf(StoryLine("빙설 장수","네 사부는 봉인을 지키려 용맥으로 내려갔다. 검은 달의 주인은 그의 옛 동료다."),
                StoryLine("주인공","두 사람의 과거가 이 모든 일을 시작한 것인가."))),
        Chapter("제5장 · 땅속의 용맥","용맥 동굴",
            listOf(StoryLine("봉인된 목소리","용맥의 불길은 원한을 먹고 자란다. 검을 휘두르기 전에 마음부터 다스려라."),
                StoryLine("주인공","사부가 나를 버린 것이 아니라면, 그 이유를 직접 듣겠다.")),
            "용맥의 수호수와 화염 장수를 물리쳐라","용맥 수호수","화염 장수",
            listOf(StoryLine("화염 장수","네 사부는 봉인을 지키려 성으로 갔다. 검은 달의 주인은 그의 옛 동료다."),
                StoryLine("주인공","흑월성에서 모든 진실을 확인하겠다."))),
        Chapter("제6장 · 흑월성의 새벽","흑월성",
            listOf(StoryLine("성의 문지기","마지막 문은 이미 열렸다. 안에서 기다리는 자는 네가 찾던 사람일 것이다."),
                StoryLine("주인공","이 싸움은 복수가 아니다. 강호의 내일을 위한 결말이다.")),
            "흑월 호위와 검은 달의 주인을 물리쳐라","흑월 호위","검은 달의 주인",
            listOf(StoryLine("사부","검을 내려놓아라. 내가 감춘 진실을 이제는 네가 이어가야 한다."),
                StoryLine("주인공","강호를 지키는 길은 하나가 아니오. 오늘부터 우리가 새 길을 만들겠소."),
                StoryLine("서술","긴 밤이 물러가고, 청운의 하늘에 첫 빛이 번졌다.")))
    )
    private var chapterNo=save.getInt("chapter",0).coerceIn(0,chapters.lastIndex)
    private var level=save.getInt("level",1).coerceAtLeast(1)
    private var exp=save.getInt("exp",0)
    private var gold=save.getInt("gold",0)
    private var hp=save.getInt("hp",120)
    private var mp=save.getInt("mp",80)
    private var potions=save.getInt("potions",3)
    private var cheatGod=save.getBoolean("cheat_god",false)
    private var cheatResource=save.getBoolean("cheat_resource",false)
    private var cheatSkill=save.getBoolean("cheat_skill",false)
    private var cheatStory=save.getBoolean("cheat_story",false)
    private var finished=save.getBoolean("finished",false)
    private var menu=""
    private var dialog=true
    private var lines=chapters[chapterNo].intro
    private var lineNo=0
    private var cleared=false
    private var questStarted=false
    private var foes=mutableListOf<Foe>()
    private var selectedFoe:Foe?=null
    private var texts=mutableListOf<FloatText>()
    private var particles=mutableListOf<Particle>()
    private var kills=0
    private var x=8f
    private var y=9f
    private var destX=x
    private var destY=y
    private var moving=false
    private var walkLife=0f
    private var joystick=false
    private var joyX=0f
    private var joyY=0f
    private var facing=0f
    private var walk=0f
    private var attack=0f
    private var attackWait=0f
    private var skillWait=0f
    private var hit=0f
    private var turnNo=1
    private var playerTurn=true
    private var battleLog="전투 준비"
    private var clock=0f
    private var last=0L
    private var notice=""
    private var noticeLife=0f
    private val palettes=arrayOf(
        intArrayOf(0xFF777365.toInt(),0xFF9A8D72.toInt(),0xFF4E7147.toInt()),
        intArrayOf(0xFF435D43.toInt(),0xFF69774C.toInt(),0xFF35533B.toInt()),
        intArrayOf(0xFF5B5960.toInt(),0xFF888078.toInt(),0xFF403B45.toInt()),
        intArrayOf(0xFF788891.toInt(),0xFFA8B8C1.toInt(),0xFF56636E.toInt()),
        intArrayOf(0xFF513D35.toInt(),0xFF9B593A.toInt(),0xFF3C2727.toInt()),
        intArrayOf(0xFF4F4656.toInt(),0xFF80677B.toInt(),0xFF2D2534.toInt())
    )

    init {
        setLayerType(View.LAYER_TYPE_SOFTWARE,null)
        isFocusable=true
        if(save.getBoolean("started",false) && !finished) { dialog=false; questStarted=true; spawnWave() }
        if(finished) { lines=chapters.last().ending;lineNo=lines.lastIndex;dialog=true }
    }

    fun persist() {        save.edit().putInt("chapter",chapterNo).putInt("level",level).putInt("exp",exp).putInt("gold",gold)
            .putInt("hp",hp).putInt("mp",mp).putInt("potions",potions)
            .putBoolean("cheat_god",cheatGod).putBoolean("cheat_resource",cheatResource)
            .putBoolean("cheat_skill",cheatSkill).putBoolean("cheat_story",cheatStory)
            .putBoolean("started",questStarted).putBoolean("finished",finished).apply()
    }
    private fun chapter()=chapters[chapterNo]
    private fun maxHp()=120+(level-1)*18
    private fun maxMp()=80+(level-1)*10
    private fun notify(s:String){notice=s;noticeLife=2.2f}
    private fun sx(a:Float,b:Float)=480f+(a-b)*25f
    private fun sy(a:Float,b:Float)=104f+(a+b)*12.6f

    private fun isOccupied(tx:Float,ty:Float,ignore:Foe?=null):Boolean {
        if(abs(tx-x)<0.01f&&abs(ty-y)<0.01f)return true
        return foes.any { it.alive&&it!==ignore&&abs(it.x-tx)<0.01f&&abs(it.y-ty)<0.01f }
    }

    // Keep the rendered route and movement collision rules driven by one topology.
    private fun isWalkableTile(tx:Int,ty:Int):Boolean = when(chapterNo) {
        0 -> abs(tx-ty)<=1 || (tx in 7..10&&ty in 5..12)
        1 -> abs(tx-ty-1)<=1 || (tx in 6..10&&ty in 6..10)
        // Ruins and snowfield use continuous open ground so the turn-based
        // pathfinder cannot strand actors on isolated decorative tiles.
        2 -> tx in 4..13&&ty in 4..13
        3 -> abs(tx-ty)<=1 || (tx in 7..10&&ty in 2..15)
        4 -> tx in 5..12&&ty in 4..13
        else -> abs(tx-ty)<=2 || (tx in 6..11&&ty in 6..12)
    }

    private fun isWalkable(tx:Float,ty:Float):Boolean {
        val ix=tx.roundToInt();val iy=ty.roundToInt()
        return ix in 1..17&&iy in 1..17&&abs(tx-ix)<0.01f&&abs(ty-iy)<0.01f&&isWalkableTile(ix,iy)
    }

    private fun nearestOpenTile(preferredX:Float,preferredY:Float,allowPlayerTile:Boolean=false):Pair<Float,Float>? {
        return (1..17).asSequence().flatMap { tx -> (1..17).asSequence().map { ty -> tx to ty } }
            .filter { (tx,ty) ->
                isWalkableTile(tx,ty) &&
                    ((allowPlayerTile&&abs(tx-x)<0.01f&&abs(ty-y)<0.01f)||!isOccupied(tx.toFloat(),ty.toFloat()))
            }
            .minByOrNull { (tx,ty) -> (tx-preferredX).pow(2)+(ty-preferredY).pow(2) }
            ?.let { it.first.toFloat() to it.second.toFloat() }
    }

    // Breadth-first search finds one legal step toward the player without
    // crossing blocked terrain or another living actor.
    private fun nextPathStep(foe:Foe):Pair<Float,Float>? {
        val start=foe.x.roundToInt() to foe.y.roundToInt()
        val target=x.roundToInt() to y.roundToInt()
        val queue=mutableListOf(start)
        val previous=mutableMapOf<Pair<Int,Int>,Pair<Int,Int>?>(start to null)
        var index=0
        var reached:Pair<Int,Int>?=null
        while(index<queue.size&&reached==null) {
            val current=queue[index++]
            if(abs(current.first-target.first)+abs(current.second-target.second)<=1) {
                reached=current
                break
            }
            val neighbors=listOf(
                current.first+1 to current.second,
                current.first-1 to current.second,
                current.first to current.second+1,
                current.first to current.second-1
            ).sortedBy { (nx,ny)->abs(nx-target.first)+abs(ny-target.second) }
            neighbors.forEach { next ->
                if(next !in previous&&next.first in 1..17&&next.second in 1..17&&
                    isWalkableTile(next.first,next.second)&&
                    !isOccupied(next.first.toFloat(),next.second.toFloat(),foe)) {
                    previous[next]=current
                    queue.add(next)
                }
            }
        }
        var cursor=reached?:return null
        while(previous[cursor]!=start) cursor=previous[cursor]?:return null
        return cursor.first.toFloat() to cursor.second.toFloat()
    }

    private fun spawnWave() {
        foes.clear();selectedFoe=null;kills=0;turnNo=1;playerTurn=true;battleLog="전투 시작 · 행동을 선택하라"
        if(!isWalkable(x,y)) {
            val playerTile=nearestOpenTile(x,y,true)
            if(playerTile!=null){x=playerTile.first;y=playerTile.second}
        }
        val c=chapter()
        val spawns=listOf(
            Triple(c.foe,4.4f+(chapterNo%3),5.5f),
            Triple(c.foe,11.5f,5.1f+(chapterNo%2)),
            Triple(c.boss,8f,2.7f)
        )
        spawns.forEachIndexed { index,spawn ->
            val tile=nearestOpenTile(spawn.second,spawn.third)
            if(tile!=null) {
                val boss=index==2
                val baseHp=if(boss)115+level*14 else if(index==0)45+level*7 else 48+level*7
                val damage=if(boss)15+level*2 else if(index==0)8+level else 9+level
                foes.add(Foe(spawn.first,tile.first,tile.second,baseHp,baseHp,damage,boss,role=if(boss)"boss" else if(index==0)"ranged" else "guard"))
            }
        }
        questStarted=true;persist()
    }

    override fun onDraw(c:Canvas) {
        super.onDraw(c)
        val now=System.nanoTime()
        val dt=if(last==0L) 0.016f else ((now-last)/1e9f).coerceIn(0.001f,0.05f)
        last=now;clock+=dt;update(dt)
        val scale=min(width/540f,height/960f)
        c.save();c.translate((width-540f*scale)/2f,(height-960f*scale)/2f);c.scale(scale,scale)
        c.save();c.translate(0f,278f);c.scale(0.5625f,0.5625f)
        drawBackground(c);drawMap(c);drawActors(c)
        c.restore()
        drawPortraitHud(c);drawPortraitControls(c)
        if(dialog)drawPortraitDialogue(c)
        if(menu.isNotEmpty())drawPortraitMenu(c)
        if(noticeLife>0)drawPortraitNotice(c)
        c.restore();postInvalidateDelayed(16L)
    }

    private fun update(dt:Float) {
        attack=max(0f,attack-dt);attackWait=max(0f,attackWait-dt);skillWait=max(0f,skillWait-dt)
        hit=max(0f,hit-dt);noticeLife=max(0f,noticeLife-dt)
        foes.forEach {
            it.hurt=max(0f,it.hurt-dt);it.swing=max(0f,it.swing-dt)
            if(it.walking){it.cooldown-=dt;if(it.cooldown<=0f)it.walking=false}
        }
        // Animation timers only decorate discrete turn actions; they never move actors.
        walkLife=max(0f,walkLife-dt);moving=walkLife>0f
        joystick=false;joyX=0f;joyY=0f
        texts.forEach{it.life-=dt;it.y-=dt*0.8f};texts.removeAll{it.life<=0}
        particles.forEach{it.x+=it.vx*dt;it.y+=it.vy*dt;it.vy+=1.3f*dt;it.life-=dt};particles.removeAll{it.life<=0}
        if(cheatResource){hp=maxHp();mp=maxMp()}
    }

    private fun drawBackground(c:Canvas) {
        val sky=when(chapterNo){1->intArrayOf(0xFF17272A.toInt(),0xFF405044.toInt(),0xFF202A27.toInt());3->intArrayOf(0xFF263746.toInt(),0xFF8799A4.toInt(),0xFF35414A.toInt());4->intArrayOf(0xFF241C28.toInt(),0xFF78452F.toInt(),0xFF211B26.toInt());5->intArrayOf(0xFF171B2C.toInt(),0xFF49344D.toInt(),0xFF1C1B29.toInt());else->intArrayOf(0xFF17212D.toInt(),0xFF59605B.toInt(),0xFF252B2B.toInt())}
        p.shader=LinearGradient(0f,0f,0f,540f,sky,null,Shader.TileMode.CLAMP)
        c.drawRect(0f,0f,960f,540f,p);p.shader=null
        // Distant layered mountain silhouettes give each chapter a deep, painted horizon.
        for(layer in 0..2){
            val path=Path();val base=245f+layer*32f;path.moveTo(0f,base)
            for(i in 0..12){val xx=i*82f;val yy=base-24f-layer*7f-abs(sin(i*1.73+layer)).toFloat()*(42f-layer*7f);path.lineTo(xx,yy)}
            path.lineTo(960f,365f);path.lineTo(0f,365f);path.close()
            p.color=Color.argb(70+layer*28,18+layer*8,27+layer*8,31+layer*9);c.drawPath(path,p)
        }
        // Low ground fog and warm lantern-like ambience.
        for(i in 0..4){p.color=Color.argb(15,205,211,195);c.drawOval(-80f,260f+i*34f,1040f,340f+i*34f,p)}
        p.color=0x332C3947;c.drawOval(75f,35f,890f,480f,p)
    }
    private fun drawMap(c:Canvas) {
        val pal=palettes[chapterNo]
        for(depth in 0..34)for(tx in 0..17){val ty=depth-tx;if(ty !in 0..17)continue
            val path=isWalkableTile(tx,ty)
            val base=if(path)pal[1] else pal[0]
            val variation=((tx*17+ty*29+chapterNo*7)%9-4)*2
            IsoTileRenderer.drawTile(c,p,sx(tx.toFloat(),ty.toFloat()),sy(tx.toFloat(),ty.toFloat()),shade(base,variation))
            if(!path&&(tx*7+ty*11+chapterNo)%13==0)IsoTileRenderer.drawDetail(c,p,sx(tx.toFloat(),ty.toFloat()),sy(tx.toFloat(),ty.toFloat()),pal[2],(tx+ty)%3)
        }
        environment(c)
        val gx=sx(16f,2f);val gy=sy(16f,2f)
        p.color=0xAA0A0B10.toInt();c.drawOval(gx-30f,gy+5f,gx+30f,gy+18f,p)
        p.color=0xFF5B7181.toInt();p.style=Paint.Style.STROKE;p.strokeWidth=8f
        c.drawArc(gx-25f,gy-53f,gx+25f,gy+20f,180f,180f,false,p);p.style=Paint.Style.FILL
        p.color=0x885DAAC8.toInt();c.drawOval(gx-13f,gy-35f,gx+13f,gy+3f,p)
        for(i in 0..15){val t=clock*(0.25f+(i%4)*0.07f)+i*1.7f;val px=90f+(i*49f)%780f+sin(t)*8f;val py=95f+(i*31f)%330f+cos(t)*5f
            p.color=Color.argb(65,if(chapterNo==4)255 else 220,if(chapterNo==4)120 else 200,140);c.drawCircle(px,py,1.4f+(i%3)*0.4f,p)}
    }
    private fun environment(c:Canvas) {
        val ax=sx(3f,3f);val ay=sy(3f,3f)
        if(chapterNo==0||chapterNo==5)building(c,ax-65f,ay-43f,140f,75f,if(chapterNo==5)0xFF493748.toInt() else 0xFF6B4933.toInt())
        if(chapterNo==1){for(i in 0..9){val a=(i*2+1).toFloat();val b=(i*3%13+1).toFloat();pine(c,sx(a,b),sy(a,b),0.65f+(i%3)*0.12f)}}
        if(chapterNo==2){building(c,ax-45f,ay-57f,110f,90f,0xFF514A48.toInt());for(i in 0..3){val a=(i*3+5).toFloat();pillar(c,sx(a,3f),sy(a,3f))}}
        if(chapterNo==3){for(i in 0..9){val a=(i*2).toFloat();val b=(i*5%13).toFloat();rock(c,sx(a,b),sy(a,b),0xFF8798A4.toInt())}}
        if(chapterNo==4){for(i in 0..7){val a=(i*2+1).toFloat();val b=(i*4%13).toFloat();val px=sx(a,b);val py=sy(a,b);p.color=0x88F36A28.toInt();c.drawOval(px-18f,py-4f,px+18f,py+5f,p);p.color=0x99FFB44C.toInt();c.drawOval(px-7f,py-4f,px+7f,py+5f,p);rock(c,px,py-6f,0xFF544552.toInt())}}
        for(i in 0..6){val a=(i*3%15+1).toFloat();val b=(i*5%15+1).toFloat();val px=sx(a,b);val py=sy(a,b)
            when(chapterNo){0->if(i%2==0)crate(c,px,py)else shrub(c,px,py);1->pine(c,px,py,0.52f);2->rubble(c,px,py);3->rock(c,px,py,0xFFB5C5CF.toInt());4->rock(c,px,py,0xFF6E586B.toInt());else->shrub(c,px,py)}
        }
        if(chapterNo==0){lantern(c,sx(4f,5f),sy(4f,5f));lantern(c,sx(12f,5f),sy(12f,5f))}
    }
    private fun building(c:Canvas,x:Float,y:Float,w:Float,h:Float,color:Int) {
        p.color=0x99000000.toInt();c.drawOval(x-8f,y+h-7f,x+w+20f,y+h+14f,p)
        polygon(c,floatArrayOf(x,y,x+w/2,y-40f,x+w,y,x+w/2,y+40f),0xFF352B2C.toInt())
        polygon(c,floatArrayOf(x,y,x+w/2,y+40f,x+w/2,y+h+30f,x,y+h),shade(color,-16))
        polygon(c,floatArrayOf(x+w/2,y+40f,x+w,y,x+w,y+h,x+w/2,y+h+30f),shade(color,8))
        polygon(c,floatArrayOf(x-18f,y+2f,x+w/2,y-64f,x+w+18f,y+2f,x+w/2,y+56f),0xFF49302F.toInt())
        polygon(c,floatArrayOf(x-18f,y+2f,x+w/2,y-64f,x+w/2,y-48f,x,y+12f),0xFFAA694B.toInt())
        polygon(c,floatArrayOf(x+w/2,y-64f,x+w+18f,y+2f,x+w,y+12f,x+w/2,y-48f),0xFF55353A.toInt())
        // Roof ridge, curved eaves, ceramic tile lines and carved timber supports.
        p.color=0xFFD39A62.toInt();p.strokeWidth=2.2f;p.strokeCap=Paint.Cap.ROUND
        c.drawLine(x+w/2,y-62f,x+w/2,y-42f,p);c.drawLine(x-13f,y+1f,x+w/2,y-59f,p);c.drawLine(x+w+13f,y+1f,x+w/2,y-59f,p)
        p.color=0x66402A2A.toInt();p.strokeWidth=1.4f
        for(i in 1..5){val t=i/6f;c.drawLine(x-10f+(w*.5f+10f)*t,y+2f-62f*t,x+w/2+(w*.5f+10f)*t,y+2f-62f*t,p)}
        for(i in 1..4){p.color=0x55311F1D;c.drawLine(x+i*w/5,y+8f,x+i*w/5,y+h-5f,p);p.color=0xFFB17A4D.toInt();c.drawRect(x+i*w/5-2f,y+13f,x+i*w/5+2f,y+h-8f,p)}
        p.color=0xFF241C20.toInt();c.drawRect(x+w*.42f,y+h-12f,x+w*.61f,y+h+30f,p)
        p.color=0xFFB47A48.toInt();c.drawRect(x+w*.40f,y+h-15f,x+w*.63f,y+h-10f,p)
        p.color=0xFFFFC16A.toInt();c.drawRect(x+w*.46f,y+h-4f,x+w*.57f,y+h+4f,p)
    }
    private fun pine(c:Canvas,x:Float,y:Float,s:Float) {
        p.color=0x99000000.toInt();c.drawOval(x-18*s,y,x+18*s,y+8*s,p)
        p.color=0xFF68472F.toInt();c.drawRect(x-4*s,y-15*s,x+5*s,y+13*s,p)
        polygon(c,floatArrayOf(x,y-88*s,x-18*s,y-52*s,x-10*s,y-55*s,x-29*s,y-26*s,x-13*s,y-31*s,x-34*s,y-5*s,x+34*s,y-5*s,x+13*s,y-31*s,x+29*s,y-26*s,x+10*s,y-55*s,x+18*s,y-52*s),0xFF1E4434.toInt())
        polygon(c,floatArrayOf(x,y-88*s,x-18*s,y-52*s,x-2*s,y-57*s,x+2*s,y-28*s,x+34*s,y-5*s,x-34*s,y-5*s),0xFF2F6547.toInt())
        p.color=0xFF648756.toInt();p.strokeWidth=2f;c.drawLine(x-2*s,y-67*s,x-10*s,y-35*s,p);c.drawLine(x+3*s,y-49*s,x+14*s,y-24*s,p)
        p.color=0xFF9AA66B.toInt();c.drawCircle(x-8*s,y-51*s,2.2f*s,p);c.drawCircle(x+10*s,y-28*s,2f*s,p)
    }
    private fun lantern(c:Canvas,x:Float,y:Float) {
        p.color=0xFF342923.toInt();p.strokeWidth=3f;c.drawLine(x,y-28f,x,y-5f,p)
        p.color=0xFFFFB34F.toInt();c.drawRoundRect(x-8f,y-20f,x+8f,y-4f,4f,4f,p)
        p.color=0x66FF8A31;c.drawCircle(x,y-12f,17f,p)
    }
    private fun pillar(c:Canvas,x:Float,y:Float) {
        p.color=0x99000000.toInt();c.drawOval(x-12f,y,x+14f,y+7f,p)
        p.color=0xFF888078.toInt();c.drawRect(x-8f,y-42f,x+8f,y,p)
        p.color=0xFFB6A994.toInt();c.drawRect(x-12f,y-45f,x+12f,y-39f,p)
    }
    private fun rock(c:Canvas,x:Float,y:Float,color:Int) {
        polygon(c,floatArrayOf(x-22f,y,x-9f,y-28f,x+12f,y-23f,x+24f,y+1f),color)
        polygon(c,floatArrayOf(x-9f,y-28f,x+12f,y-23f,x+5f,y-16f,x-8f,y-20f),shade(color,35))
    }
    private fun crate(c:Canvas,x:Float,y:Float) {
        polygon(c,floatArrayOf(x,y-17f,x+17f,y-8f,x,y+2f,x-17f,y-8f),0xFF9B663A.toInt())
        polygon(c,floatArrayOf(x-17f,y-8f,x,y+2f,x,y+25f,x-17f,y+15f),0xFF5D3D2B.toInt())
        polygon(c,floatArrayOf(x+17f,y-8f,x,y+2f,x,y+25f,x+17f,y+15f),0xFF80502F.toInt())
        p.color=0xFFC18A4E.toInt();p.strokeWidth=2f;c.drawLine(x-12f,y-9f,x,y-1f,p);c.drawLine(x+12f,y-9f,x,y-1f,p)
    }
    private fun shrub(c:Canvas,x:Float,y:Float) {
        p.color=0x77000000;c.drawOval(x-20f,y-2f,x+21f,y+9f,p)
        p.color=0xFF244531.toInt();c.drawCircle(x-9f,y-8f,13f,p);c.drawCircle(x+5f,y-13f,15f,p);c.drawCircle(x+15f,y-5f,9f,p)
        p.color=0xFF356344.toInt();c.drawCircle(x-13f,y-13f,8f,p);c.drawCircle(x+1f,y-20f,10f,p);c.drawCircle(x+12f,y-13f,8f,p)
        p.color=0xFF789957.toInt();c.drawCircle(x-7f,y-19f,4f,p);c.drawCircle(x+8f,y-22f,3f,p)
        p.color=0xFFB4A56A.toInt();c.drawCircle(x+15f,y-10f,2f,p)
    }
    private fun rubble(c:Canvas,x:Float,y:Float) {
        polygon(c,floatArrayOf(x-22f,y,x-10f,y-16f,x+3f,y-13f,x+12f,y-2f,x+3f,y+5f),0xFF77716B.toInt())
        polygon(c,floatArrayOf(x-10f,y-16f,x+3f,y-13f,x-1f,y-5f,x-15f,y-6f),0xFFA39A8C.toInt())
    }

    private fun drawActors(c:Canvas) {
        val actors=mutableListOf<Pair<Float,Any>>()
        actors.add((x+y) to this)
        foes.filter{it.alive}.forEach{actors.add((it.x+it.y) to it)}
        actors.sortedBy{it.first}.forEach{val a=it.second
            if(a is Foe)drawFighter(c,a.x,a.y,a.name,a.boss,a.hurt,a.swing,false,a.facing,a.walking)
            else drawFighter(c,x,y,"주인공",false,hit,attack,true,facing,moving)
        }
        foes.filter{it.alive&&it.telegraph}.forEach {
            CombatEffectRenderer.drawBossTelegraph(c,p,sx(it.x,it.y),sy(it.x,it.y),clock)
        }
        selectedFoe?.takeIf{it.alive}?.let {
            val bx=sx(it.x,it.y);val by=sy(it.x,it.y)
            p.color=0xFFFFD36A.toInt();p.style=Paint.Style.STROKE;p.strokeWidth=2.5f
            c.drawOval(bx-31f,by-2f,bx+31f,by+12f,p);p.style=Paint.Style.FILL
        }
        texts.forEach{val px=sx(it.x,it.y);val py=sy(it.x,it.y)-35f;p.color=it.color;p.textSize=17f;p.typeface=Typeface.DEFAULT_BOLD;p.setShadowLayer(4f,1f,2f,Color.BLACK);c.drawText(it.text,px,py,p);p.clearShadowLayer()}
        particles.forEach{CombatEffectRenderer.drawParticle(c,p,sx(it.x,it.y),sy(it.x,it.y)-20f,it.vx,it.vy,it.life,it.color)}
    }

    private fun drawSprite(c:Canvas,bx:Float,by:Float,name:String,boss:Boolean,hurt:Float,swing:Float,hero:Boolean,angle:Float,walking:Boolean):Boolean {
        if(!hero)return false
        val sheet=heroSpriteSheet ?: return false
        val dx=cos(angle);val dy=sin(angle)
        val direction=if(abs(dx)>abs(dy)){if(dx<0)1 else 2}else{if(dy>0)0 else 3}
        val swingLife=attack
        val swingDuration=0.34f
        val swingProgress=(swingLife/swingDuration).coerceIn(0f,1f)
        // Use both attack cells in sequence instead of freezing on the final pose.
        val frame=when {
            swingLife>0f -> if(swingProgress>0.5f)3 else 2
            walking -> if((clock*7f).toInt()%2==0)1 else 2
            else -> 0
        }
        val source=Rect(frame*32,direction*40,(frame+1)*32,(direction+1)*40)
        val previousPaint=Paint(p)
        val bob=if(walking)sin(clock*10f)*1.5f else sin(clock*2.0+bx*.01).toFloat()*.45f
        val half=if(boss)33f else 28f
        p.isFilterBitmap=false;p.alpha=255;p.color=Color.WHITE
        p.color=0x88000000.toInt();c.drawOval(bx-half*.53f,by+2f,bx+half*.53f,by+10f,p)
        p.color=Color.WHITE
        c.drawBitmap(sheet,source,RectF(bx-half,by-70f+bob,bx+half,by+8f+bob),p)
        // A short directional blade trail makes the attack frame readable even
        // when the source atlas has only a single attack pose.
        if(swingLife>0f){
            val oldColor=p.color;val oldAlpha=p.alpha;val oldStyle=p.style
            val oldWidth=p.strokeWidth;val oldCap=p.strokeCap
            val progress=swingProgress
            c.save()
            c.rotate(angle*180f/Math.PI.toFloat(),bx,by-34f+bob)
            p.style=Paint.Style.STROKE;p.strokeCap=Paint.Cap.ROUND
            p.color=if(hero)0xFFFFE6A1.toInt() else 0xFFFFA98A.toInt()
            p.alpha=(210f*progress).toInt();p.strokeWidth=5f
            c.drawArc(bx-8f,by-65f+bob,bx+57f,by-3f+bob,205f,112f,false,p)
            p.color=Color.WHITE;p.alpha=(150f*progress).toInt();p.strokeWidth=1.8f
            c.drawArc(bx-5f,by-62f+bob,bx+53f,by-6f+bob,210f,100f,false,p)
            c.restore()
            p.color=oldColor;p.alpha=oldAlpha;p.style=oldStyle
            p.strokeWidth=oldWidth;p.strokeCap=oldCap
        }
        if(hurt>0f){p.color=0x44FFFFFF;c.drawOval(bx-half*.75f,by-65f,bx+half*.75f,by+3f,p)}
        if(!hero&&boss){p.color=0xFFFFD68A.toInt();p.textSize=11f;p.textAlign=Paint.Align.CENTER;c.drawText(name,bx,by-78f,p);p.textAlign=Paint.Align.LEFT}
        p.set(previousPaint)
        return true
    }

    private fun drawFighter(c:Canvas,wx:Float,wy:Float,name:String,boss:Boolean,hurt:Float,swing:Float,hero:Boolean,angle:Float,walking:Boolean) {
        val bx=sx(wx,wy);val by=sy(wx,wy)
        if(drawSprite(c,bx,by,name,boss,hurt,swing,hero,angle,walking)) return
        val bob=if(hero&&moving)sin(walk)*2f else sin(clock*2f+wx)*.7f
        val scale=if(boss)1.22f else 1f
        val robe=if(hero)0xFF315F9A.toInt() else if(boss)0xFF632F45.toInt() else 0xFF8D3833.toInt()
        c.save();c.translate(bx,by+bob);c.scale(scale,scale)
        p.color=0x88000000.toInt();c.drawOval(-15f,0f,16f,9f,p)
        val stride=if(hero&&moving)sin(walk)*4f else 0f
        p.color=0xFF312A28.toInt();c.drawRoundRect(-9f+stride,-1f,-2f+stride,12f,3f,3f,p);c.drawRoundRect(2f-stride,-1f,9f-stride,12f,3f,3f,p)
        polygon(c,floatArrayOf(-13f,-30f,13f,-30f,17f,-2f,0f,5f,-17f,-2f),robe)
        polygon(c,floatArrayOf(-12f,-29f,0f,-25f,0f,1f,-16f,-3f),shade(robe,-22))
        polygon(c,floatArrayOf(0f,-25f,12f,-29f,17f,-2f,0f,5f),shade(robe,12))
        p.color=0xFFBE9B5B.toInt();c.drawRect(-12f,-19f,13f,-15f,p)
        p.color=0xFF3A2D2C.toInt();c.drawRect(-2f,-20f,3f,-14f,p)
        p.color=0xFFE2C68C.toInt();c.drawCircle(1f,-17f,2.3f,p)
        val arm=if(hero&&moving)sin(walk)*5f else 0f
        p.color=shade(robe,-7);p.strokeWidth=7f;p.strokeCap=Paint.Cap.ROUND
        c.drawLine(-10f,-25f,-15f+arm,-9f,p);c.drawLine(10f,-25f,15f-arm,-10f,p)
        p.color=0xFFE2B891.toInt();c.drawCircle(-15f+arm,-8f,4f,p);c.drawCircle(15f-arm,-9f,4f,p)
        p.color=0xFFE6BD98.toInt();c.drawOval(-7f,-47f,7f,-30f,p)
        p.color=0xFF26252A.toInt();c.drawOval(-8f,-50f,8f,-39f,p);c.drawOval(-9f,-43f,-5f,-31f,p)
        p.color=0xFFBFA16B.toInt();c.drawRect(-8f,-39f,8f,-36f,p)
        p.color=0xFF322A28.toInt();c.drawCircle(-3f,-39f,1f,p);c.drawCircle(3f,-39f,1f,p)
        if(hero||swing>0f){c.save();val swingDuration=if(hero)0.34f else 0.48f
            val swingProgress=(swing/swingDuration).coerceIn(0f,1f)
            c.rotate(if(swing>0f)(1f-swingProgress)*50f else 15f,12f,-16f);p.color=0xFFC7D5DB.toInt();p.strokeWidth=3f;c.drawLine(15f,-12f,29f,-37f,p);p.color=0xFFFFE7A5.toInt();p.strokeWidth=1.4f;c.drawLine(16f,-13f,30f,-38f,p);p.color=0xFFAD864B.toInt();p.strokeWidth=4f;c.drawLine(11f,-13f,19f,-8f,p);c.restore()}
        if(hurt>0){p.color=0x77FFFFFF;c.drawCircle(0f,-24f,26f,p)}
        if(!hero){p.color=0xFF221D21.toInt();c.drawRoundRect(-19f,-61f,19f,-55f,3f,3f,p);p.color=0xFFE1B35F.toInt();c.drawRoundRect(-18f,-60f,-18f+36f*(if(boss)1f else .72f),-56f,2f,2f,p)
            if(boss)polygon(c,floatArrayOf(-8f,-53f,-15f,-66f,-4f,-60f,0f,-70f,5f,-60f,15f,-66f,8f,-52f),0xFFC39A56.toInt())}
        c.restore()
        if(!hero&&boss){p.color=0xFFFFD68A.toInt();p.textSize=11f;p.textAlign=Paint.Align.CENTER;c.drawText(name,bx,by-79f,p);p.textAlign=Paint.Align.LEFT}
    }

    private fun drawPortraitHud(c:Canvas) {
        panel(c,14f,14f,512f,132f,0xE6111821.toInt())
        p.color=0xFFE0D2B4.toInt();p.textSize=20f;p.typeface=Typeface.DEFAULT_BOLD
        c.drawText("강호행록 · "+chapter().region,30f,44f,p)
        p.textSize=13f;p.color=0xFFC8C5BB.toInt();c.drawText("Lv."+level+"   EXP "+exp+"/100   은전 "+gold,30f,68f,p)
        bar(c,30f,82f,300f,11f,hp.toFloat()/maxHp(),0xFFB53F3D.toInt())
        bar(c,30f,101f,300f,8f,mp.toFloat()/maxMp(),0xFF448EC4.toInt())
        p.color=0xFFF1D8A0.toInt();p.textSize=12f;c.drawText("HP "+hp+"/"+maxHp()+"   MP "+mp+"/"+maxMp(),30f,128f,p)
        panel(c,14f,158f,512f,88f,0xCC111821.toInt())
        p.color=0xFFE9D8B2.toInt();p.textSize=15f;c.drawText(chapter().title,28f,184f,p)
        p.color=0xFFB9C0C8.toInt();p.textSize=12f;wrap(c,if(cleared)"임무 완료 · 다음 장으로" else chapter().objective,28f,207f,480f,16f)
        p.color=0xFFFFE2A8.toInt();p.textSize=12f;c.drawText("턴 "+turnNo+" · "+if(playerTurn)"아군 행동" else "적 행동",28f,235f,p)
        panel(c,14f,610f,512f,62f,0xCC111821.toInt())
        p.color=0xFFFFE2A8.toInt();p.textSize=14f;wrap(c,battleLog,28f,635f,480f,18f)
        p.color=0xFFBFC6CB.toInt();p.textSize=11f;c.drawText("전장을 터치해 한 칸 이동 · 이동도 한 턴 소모",28f,658f,p)
    }
    private fun drawPortraitControls(c:Canvas) {
        panel(c,14f,690f,512f,245f,0xDD111821.toInt())
        p.color=0xFFE5D7BD.toInt();p.textSize=13f;c.drawText("행동 선택",30f,718f,p)
        button(c,94f,875f,"물약",0xFF4B7548.toInt());button(c,270f,875f,"무공",0xFF426A9D.toInt());button(c,446f,875f,"공격",0xFF9E443D.toInt())
        button(c,446f,775f,"방어",0xFF65717C.toInt());button(c,94f,775f,"가방",0xFF806347.toInt());button(c,270f,775f,"설정",0xFF596779.toInt())
    }
    private fun drawPortraitDialogue(c:Canvas) {
        panel(c,20f,300f,500f,360f,0xF0121721.toInt())
        p.color=0xFFC5A66E.toInt();p.style=Paint.Style.STROKE;p.strokeWidth=2f;c.drawRoundRect(20f,300f,520f,660f,12f,12f,p);p.style=Paint.Style.FILL
        portrait(c,100f,590f,lines.getOrNull(lineNo)?.who?:"서술")
        p.color=0xFFE8C887.toInt();p.textSize=19f;p.typeface=Typeface.DEFAULT_BOLD;c.drawText(lines.getOrNull(lineNo)?.who?:"서술",175f,365f,p)
        p.color=0xFFF2EFE6.toInt();p.textSize=17f;p.typeface=Typeface.DEFAULT;wrap(c,lines.getOrNull(lineNo)?.text?:"",175f,410f,320f,30f)
        p.color=0xFFB8B4AA.toInt();p.textSize=12f;c.drawText("화면을 눌러 계속",300f,625f,p)
    }
    private fun drawPortraitMenu(c:Canvas) {
        panel(c,30f,270f,480f,420f,0xF0161D28.toInt())
        p.color=0xFFE4C58C.toInt();p.textSize=22f;p.typeface=Typeface.DEFAULT_BOLD;c.drawText(when(menu){"cheat"->"비전 설정";"bag"->"행낭";else->"강호 수첩"},58f,315f,p)
        p.color=0xFFE7E3D9.toInt();p.textSize=16f;p.typeface=Typeface.DEFAULT
        when(menu) {
            "cheat"->{menuItem(c,385f,"무적",cheatGod);menuItem(c,450f,"체력·내공 무한",cheatResource);menuItem(c,515f,"무공 대기시간 제거",cheatSkill);menuItem(c,580f,"스토리 임무 즉시 해금",cheatStory)}
            "bag"->{c.drawText("회복단 × "+potions,58f,390f,p);c.drawText("은전 "+gold,58f,445f,p);c.drawText("내공 "+mp+" / "+maxMp(),58f,500f,p)}
            else->{wrap(c,chapter().objective,58f,390f,420f,24f);c.drawText("진행 상황 "+kills+" / 3",58f,465f,p);c.drawText("이야기 장수 "+(chapterNo+1)+" / "+chapters.size,58f,520f,p)}
        }
        panel(c,370f,610f,112f,54f,0xFF734A37.toInt());p.color=Color.WHITE;p.textSize=15f;c.drawText("닫기",402f,644f,p)
    }
    private fun drawPortraitNotice(c:Canvas) {
        panel(c,55f,520f,430f,58f,0xE8192029.toInt());p.color=0xFFFFE6B1.toInt();p.textSize=14f;p.textAlign=Paint.Align.CENTER
        c.drawText(notice,270f,555f,p);p.textAlign=Paint.Align.LEFT
    }
    private fun drawHud(c:Canvas) {
        panel(c,18f,15f,300f,78f,0xDD111821.toInt())
        p.color=0xFFE0D2B4.toInt();p.textSize=18f;p.typeface=Typeface.DEFAULT_BOLD;c.drawText("강호행록 · "+chapter().region,34f,42f,p)
        p.textSize=12f;p.color=0xFFC8C5BB.toInt();c.drawText("Lv.$level   EXP $exp/100   은전 $gold",35f,63f,p)
        bar(c,35f,72f,210f,8f,hp.toFloat()/maxHp(),0xFFB53F3D.toInt());bar(c,35f,84f,210f,5f,mp.toFloat()/maxMp(),0xFF448EC4.toInt())
        p.color=0xFFF1D8A0.toInt();p.textSize=10f;c.drawText("HP $hp / "+maxHp(),255f,80f,p);c.drawText("MP $mp / "+maxMp(),255f,91f,p)
        panel(c,660f,15f,282f,76f,0xDD111821.toInt())
        p.color=0xFFE9D8B2.toInt();p.textSize=15f;c.drawText(chapter().title,677f,41f,p)
        p.color=0xFFB9C0C8.toInt();p.textSize=11f;c.drawText(if(cleared)"임무 완료 · 다음 장으로" else chapter().objective,677f,63f,p);c.drawText("턴 $turnNo · "+if(playerTurn)"아군 행동" else "적 행동",677f,81f,p)
        panel(c,330f,15f,300f,50f,0xDD111821.toInt());p.color=0xFFFFE2A8.toInt();p.textSize=13f;c.drawText(battleLog,346f,45f,p)
    }
    private fun drawControls(c:Canvas) {
        panel(c,18f,414f,250f,76f,0xAA111821.toInt())
        p.color=0xFFE5D7BD.toInt();p.textSize=13f;c.drawText("지도 터치 · 한 칸 이동",34f,443f,p)
        p.color=0xFFBFC6CB.toInt();p.textSize=11f;c.drawText("이동도 한 턴을 소모합니다",34f,465f,p)
        button(c,700f,452f,"물약",0xFF4B7548.toInt());button(c,790f,452f,"무공",0xFF426A9D.toInt());button(c,880f,452f,"공격",0xFF9E443D.toInt());button(c,925f,350f,"방어",0xFF65717C.toInt())
        panel(c,17f,108f,208f,39f,0xAA111821.toInt());p.color=0xFFD9D0BF.toInt();p.textSize=13f;c.drawText("목표 · "+chapter().region+" 탐색",29f,133f,p)
        p.color=0xCCFFFFFF.toInt();p.textSize=10f;c.drawText("턴제 전투 · 행동 선택",28f,160f,p)
        panel(c,824f,101f,118f,38f,0xAA111821.toInt());p.color=0xFFF0D69C.toInt();p.textSize=12f;c.drawText("가방 / 설정",840f,126f,p)
    }
    private fun drawDialogue(c:Canvas) {
        panel(c,240f,365f,704f,158f,0xF0121721.toInt())
        p.color=0xFFC5A66E.toInt();p.style=Paint.Style.STROKE;p.strokeWidth=2f;c.drawRoundRect(240f,365f,944f,523f,10f,10f,p);p.style=Paint.Style.FILL
        panel(c,256f,378f,112f,130f,0xFF493B36.toInt());portrait(c,312f,490f,lines.getOrNull(lineNo)?.who?:"서술")
        p.color=0xFFE8C887.toInt();p.textSize=18f;p.typeface=Typeface.DEFAULT_BOLD;c.drawText(lines.getOrNull(lineNo)?.who?:"서술",390f,402f,p)
        p.color=0xFFF2EFE6.toInt();p.textSize=17f;p.typeface=Typeface.DEFAULT
        wrap(c,lines.getOrNull(lineNo)?.text?:"",390f,435f,520f,26f)
        p.color=0xFFB8B4AA.toInt();p.textSize=11f;c.drawText("화면을 눌러 계속",793f,506f,p)
        panel(c,875f,473f,50f,31f,0xFF83513A.toInt());p.color=Color.WHITE;p.textSize=12f;c.drawText("다음",887f,494f,p)
    }
    private fun portrait(c:Canvas,bx:Float,by:Float,who:String) {
        val robe=when{who.contains("주인공")->0xFF315F9A.toInt();who.contains("사부")->0xFF7B6A4D.toInt();who.contains("승려")->0xFF8A7652.toInt();who.contains("장수")||who.contains("수호")->0xFF873F43.toInt();else->0xFF6A5145.toInt()}
        p.color=0xFF211F28.toInt();c.drawOval(bx-42f,by-87f,bx+42f,by+28f,p);p.color=robe;c.drawRoundRect(bx-35f,by-58f,bx+35f,by+31f,22f,22f,p)
        p.color=0xFFE7BD97.toInt();c.drawOval(bx-19f,by-108f,bx+19f,by-61f,p);p.color=0xFF28252B.toInt();c.drawArc(bx-21f,by-115f,bx+21f,by-66f,180f,180f,true,p)
        p.color=0xFFB79A64.toInt();c.drawRect(bx-20f,by-72f,bx+20f,by-67f,p);p.color=0xFF2B2526.toInt();c.drawCircle(bx-7f,by-85f,2f,p);c.drawCircle(bx+7f,by-85f,2f,p)
    }
    private fun drawMenu(c:Canvas) {
        panel(c,275f,90f,410f,365f,0xF0161D28.toInt())
        p.color=0xFFE4C58C.toInt();p.textSize=24f;p.typeface=Typeface.DEFAULT_BOLD;c.drawText(when(menu){"cheat"->"비전 설정";"bag"->"행낭";else->"강호 수첩"},310f,132f,p)
        p.color=0xFFE7E3D9.toInt();p.textSize=17f;p.typeface=Typeface.DEFAULT
        when(menu){
            "cheat"->{menuItem(c,166f,"무적",cheatGod);menuItem(c,211f,"체력·내공 무한",cheatResource);menuItem(c,256f,"무공 대기시간 제거",cheatSkill);menuItem(c,301f,"스토리 임무 즉시 해금",cheatStory)}
            "bag"->{c.drawText("회복단 × $potions",310f,176f,p);c.drawText("은전 $gold",310f,218f,p);c.drawText("내공 $mp / "+maxMp(),310f,260f,p);c.drawText("수련 단계 $level",310f,302f,p)}
            else->{c.drawText(chapter().objective,310f,178f,p);c.drawText("진행 상황 $kills / 3",310f,220f,p);c.drawText("이야기 장수 "+(chapterNo+1)+" / "+chapters.size,310f,262f,p)}
        }
        panel(c,585f,390f,80f,42f,0xFF734A37.toInt());p.color=Color.WHITE;p.textSize=14f;c.drawText("닫기",607f,417f,p)
    }
    private fun menuItem(c:Canvas,y:Float,label:String,on:Boolean){p.color=if(on)0xFF8FD49A.toInt() else 0xFFE6E0D5.toInt();c.drawText((if(on)"[ON] " else "[OFF] ")+label,310f,y,p)}
    private fun drawNotice(c:Canvas){panel(c,310f,174f,340f,44f,0xE8192029.toInt());p.color=0xFFFFE6B1.toInt();p.textSize=14f;p.textAlign=Paint.Align.CENTER;c.drawText(notice,480f,202f,p);p.textAlign=Paint.Align.LEFT}
    private fun panel(c:Canvas,x:Float,y:Float,w:Float,h:Float,color:Int){p.color=color;p.style=Paint.Style.FILL;c.drawRoundRect(x,y,x+w,y+h,9f,9f,p);p.color=0x557D8A94;c.drawRoundRect(x+1f,y+1f,x+w-1f,y+h-1f,8f,8f,p)}
    private fun button(c:Canvas,x:Float,y:Float,label:String,color:Int){p.color=0x77000000;c.drawCircle(x,y+3f,51f,p);p.color=color;c.drawCircle(x,y,48f,p);p.color=0xAAFFFFFF.toInt();p.style=Paint.Style.STROKE;p.strokeWidth=2f;c.drawCircle(x,y,47f,p);p.style=Paint.Style.FILL;p.color=Color.WHITE;p.textSize=13f;p.textAlign=Paint.Align.CENTER;c.drawText(label,x,y+5f,p);p.textAlign=Paint.Align.LEFT}
    private fun bar(c:Canvas,x:Float,y:Float,w:Float,h:Float,ratio:Float,color:Int){p.color=0xFF252B32.toInt();c.drawRoundRect(x,y,x+w,y+h,h/2,h/2,p);p.color=color;c.drawRoundRect(x,y,x+w*ratio.coerceIn(0f,1f),y+h,h/2,h/2,p)}
    private fun wrap(c:Canvas,text:String,x:Float,y:Float,width:Float,lineHeight:Float){var s="";var row=0;text.forEach{ch->if(p.measureText(s+ch)>width&&s.isNotEmpty()){c.drawText(s,x,y+row*lineHeight,p);row++;s=ch.toString()}else s+=ch};if(s.isNotEmpty())c.drawText(s,x,y+row*lineHeight,p)}
    private fun polygon(c:Canvas,a:FloatArray,color:Int){val path=Path();path.moveTo(a[0],a[1]);var i=2;while(i<a.size){path.lineTo(a[i],a[i+1]);i+=2};path.close();p.color=color;p.style=Paint.Style.FILL;c.drawPath(path,p)}
    private fun shade(color:Int,n:Int)=Color.argb(Color.alpha(color),(Color.red(color)+n).coerceIn(0,255),(Color.green(color)+n).coerceIn(0,255),(Color.blue(color)+n).coerceIn(0,255))
    private fun addText(a:Float,b:Float,s:String,color:Int){texts.add(FloatText(a,b,s,.9f,color))}
    private fun burst(a:Float,b:Float,color:Int){repeat(13){i->val angle=i*Math.PI*2/13;val speed=1.2f+(i%4)*.35f;particles.add(Particle(a,b,cos(angle).toFloat()*speed,sin(angle).toFloat()*speed,.45f+(i%3)*.06f,color))}}
    private fun nearest():Foe?=foes.filter{it.alive}.minByOrNull{val dx=it.x-x;val dy=it.y-y;dx*dx+dy*dy}?.let{if((it.x-x).pow(2)+(it.y-y).pow(2)<13f)it else null}

    private fun strike(skill:Boolean) {
        if(dialog||cleared||!playerTurn)return
        val target=selectedFoe?.takeIf{it.alive}
            ?:foes.filter{it.alive}.minByOrNull{(it.x-x).pow(2)+(it.y-y).pow(2)}
        if(target==null){notify("공격할 적이 없다.");return}
        val distance=kotlin.math.sqrt((target.x-x).pow(2)+(target.y-y).pow(2))
        if(distance>2.25f){notify("공격 사거리 밖이다. 이동해 접근하라.");return}
        if(skill&&!cheatSkill&&!cheatResource&&mp<18){notify("내공이 부족하다.");return}
        if(skill&&!cheatSkill&&!cheatResource)mp-=18
        selectedFoe=target
        facing=atan2(target.y-y,target.x-x);attack=.34f
        val rawDamage=(if(skill)44 else 23)+level*4
        val damage=if(target.guarding)max(1,rawDamage/2)else rawDamage
        target.guarding=false
        target.hp-=damage;target.hurt=.45f
        addText(target.x,target.y-.5f,"-$damage",if(skill)0xFFFFC36A.toInt() else Color.WHITE)
        burst(target.x,target.y,if(skill)0xFFFF9D42.toInt() else 0xFFC9D9E8.toInt())
        battleLog=(if(skill)"무공" else "일반 공격")+" · $damage 피해"
        if(target.hp<=0)defeat(target)
        finishPlayerTurn()
    }
    private fun defend() {
        if(dialog||cleared||!playerTurn)return
        battleLog="방어 자세 · 이번 적 턴 피해 감소"
        notify("방어 태세를 취했다.")
        finishPlayerTurn(true)
    }
    private fun finishPlayerTurn(defending:Boolean=false) {
        // A killing blow that ends the encounter must not grant a free enemy phase.
        if(cleared||foes.none{it.alive}){playerTurn=true;return}
        playerTurn=false
        var attackers=0
        var approaches=0
        foes.filter{it.alive}.forEach { foe ->
            val dx=x-foe.x; val dy=y-foe.y
            val distance=kotlin.math.sqrt(dx*dx+dy*dy)
            val bossTechnique=foe.boss&&foe.telegraph
            val attackRange=if(bossTechnique)2.35f else 1.65f
            if(foe.boss&&!foe.telegraph&&turnNo%3==2&&distance<=2.35f) {
                foe.telegraph=true
                foe.facing=atan2(y-foe.y,x-foe.x)
                notify(foe.name+" · 강력한 기술을 준비한다!")
                battleLog="보스 예고 · 다음 적 턴에 필살기"
            } else if(foe.role=="guard"&&turnNo%2==0) {
                foe.guarding=true
                foe.facing=atan2(y-foe.y,x-foe.x)
                battleLog=foe.name+" · 방어 태세"
                approaches++
            } else if((foe.role=="ranged"&&distance<=4.2f)||(foe.role!="ranged"&&distance<=attackRange)) {
                val baseDamage=if(bossTechnique)foe.damage*2 else if(foe.role=="ranged")max(1,foe.damage*3/4)else foe.damage
                val damage=if(defending)max(1,baseDamage/3)else baseDamage
                if(!cheatGod){hp=(hp-damage).coerceAtLeast(0);addText(x,y-.4f,"-$damage",0xFFFF7970.toInt())}
                foe.facing=atan2(y-foe.y,x-foe.x);foe.swing=.48f;attackers++
                if(bossTechnique){foe.telegraph=false;notify(foe.name+" · 필살기!");burst(x,y,0xFFFF7043.toInt())}
            } else {
                // Enemies spend one discrete action following the shortest legal tile path.
                val destination=nextPathStep(foe)
                if(destination!=null){foe.x=destination.first;foe.y=destination.second
                    foe.facing=atan2(y-foe.y,x-foe.x);foe.walking=true;foe.cooldown=.32f}
                approaches++
            }        }
        if(hp<=0&&!cheatGod){hp=max(1,maxHp()/2);x=8f;y=9f;notify("기력을 잃고 후퇴했다. 절반의 기력으로 복귀한다.")}
        turnNo++
        playerTurn=true
        if(cheatResource){hp=maxHp();mp=maxMp()}
        battleLog=when{attackers>0&&approaches>0->"적 행동 · 공격 ${attackers} / 접근 ${approaches}";attackers>0->"적 행동 · ${attackers}명 공격";else->"적 행동 · ${approaches}명 접근"}
        persist()
    }
    private fun defeat(e:Foe) {
        e.alive=false;if(selectedFoe===e)selectedFoe=null;kills++
        val reward=if(e.boss)90 else 30;exp+=reward;gold+=if(e.boss)80 else 18
        if(gold%100<if(e.boss)80 else 18)potions++
        notify(e.name+" 격파 · 경험치 +$reward")
        if(exp>=100){exp-=100;level++;hp=maxHp();mp=maxMp();notify("수련 단계 상승! Lv.$level")}
        persist()
        if(foes.none{it.alive}){cleared=true;dialog=true;lines=chapter().ending;lineNo=0;persist()}
    }
    private fun potion(){
        if(dialog||cleared||!playerTurn)return
        if(potions<=0){notify("회복단이 없다.");return}
        if(hp>=maxHp()&&mp>=maxMp()){notify("기력이 충분하다.");return}
        potions--;hp=min(maxHp(),hp+65);mp=min(maxMp(),mp+35)
        notify("회복단을 사용했다.");battleLog="회복단 사용 · HP/MP 회복"
        finishPlayerTurn()
    }
    private fun nextChapter(){
        if(chapterNo>=chapters.lastIndex){finished=true;dialog=false;notify("강호행록 완결");persist();return}
        chapterNo++;x=8f;y=9f;destX=x;destY=y;cleared=false;questStarted=false;foes.clear();dialog=true;lines=chapter().intro;lineNo=0;persist()
    }
    private fun advance(){if(lineNo<lines.lastIndex){lineNo++;return};if(cleared)nextChapter()else{dialog=false;if(cheatStory){cleared=true;dialog=true;lines=chapter().ending;lineNo=0}else if(!questStarted)spawnWave()}}
    private fun worldTap(px:Float,py:Float){
        if(px !in 0f..960f||py !in 175f..355f||dialog||cleared||!questStarted||!playerTurn)return
        val tapped=foes.filter{it.alive}.firstOrNull {
            val fx=sx(it.x,it.y);val fy=sy(it.x,it.y)-31f
            val dx=px-fx;val dy=py-fy
            dx*dx+dy*dy<=42f*42f
        }
        if(tapped!=null){selectedFoe=tapped;notify(tapped.name+" 선택");return}
        val u=(px-480f)/25f;val v=(py-104f)/12.6f
        destX=((u+v)/2f).coerceIn(1f,17f);destY=((v-u)/2f).coerceIn(1f,17f)
        val dx=destX-x;val dy=destY-y
        if(abs(dx)+abs(dy)<0.5f){notify("이미 그 위치에 있다.");return}
        facing=atan2(dy,dx)
        val stepX=if(dx>0f)1f else -1f
        val stepY=if(dy>0f)1f else -1f
        val primaryX=abs(dx)>=abs(dy)
        val candidates=if(primaryX)listOfNotNull(
            if(abs(dx)>0.5f)x+stepX to y else null,
            if(abs(dy)>0.5f)x to y+stepY else null)
            else listOfNotNull(
            if(abs(dy)>0.5f)x to y+stepY else null,
            if(abs(dx)>0.5f)x+stepX to y else null)
        val destination=candidates.firstOrNull { (nx,ny)->
            isWalkable(nx,ny)&&!isOccupied(nx,ny)
        }
        if(destination==null){notify("이동할 칸이 막혀 있다.");return}
        x=destination.first;y=destination.second
        moving=true;walkLife=.32f;walk+=1f;battleLog="이동 · 한 칸 전진"
        finishPlayerTurn()
    }

    override fun onTouchEvent(e:MotionEvent):Boolean {
        val scale=min(width/540f,height/960f);val px=(e.x-(width-540f*scale)/2f)/scale;val py=(e.y-(height-960f*scale)/2f)/scale
        when(e.action){
            MotionEvent.ACTION_DOWN->{
                if(dialog)advance()
                else if(menu.isNotEmpty()){
                    when(menu){
                        "cheat"->when{py in 350f..415f->cheatGod=!cheatGod;py in 416f..480f->cheatResource=!cheatResource;py in 481f..545f->cheatSkill=!cheatSkill;py in 546f..610f->cheatStory=!cheatStory;else->menu=""}
                        "bag"->{if(py>600f)menu="" else if(py in 340f..420f)potion()}
                        else->if(px>570f&&py>380f)menu="" else menu=""
                    };persist()
                }else if(py in 760f..835f&&px>330f)defend()
                else if(py>835f){if(px>365f)strike(false)else if(px>180f)strike(true)else potion()}
                else if(py in 690f..850f&&px in 25f..165f)menu="bag"
                else if(py in 690f..850f&&px in 180f..350f)menu="cheat"
                else if(px>350f&&py in 105f..175f)menu="quest"
                else if(px>350f&&py in 20f..95f)menu="cheat"
                else if(py in 275f..590f)worldTap(px/0.5625f,(py-278f)/0.5625f)
            }
            MotionEvent.ACTION_MOVE->{ /* Tap-to-move is a single discrete turn action. */ }
            MotionEvent.ACTION_UP,MotionEvent.ACTION_CANCEL->{joystick=false;joyX=0f;joyY=0f}
        }
        invalidate();return true
    }
}