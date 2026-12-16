package com.example.ui.components.voiceglow

import android.graphics.BlurMaskFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Shader
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Sound-reactive glow from voice-glow, rendered as a Compose overlay.
 *
 * The caller supplies [level] from its audio meter (0..1); this composable
 * does not request microphone permission. Put the original control UI in
 * [content], just as the React VoiceBeam wraps arbitrary child content.
 *
 * ```kotlin
 * VoiceBeam(level = meterLevel, type = VoiceBeamType.Pill, cornerRadius = 24.dp) {
 *     VoiceControls()
 * }
 * ```
 */
@Composable
fun VoiceBeam(
    modifier: Modifier = Modifier,
    level: Float = 0f,
    frequencyBands: List<Float>? = null,
    active: Boolean = true,
    type: VoiceBeamType = VoiceBeamType.Default,
    theme: VoiceBeamTheme = VoiceBeamTheme.Dark,
    colorVariant: VoiceBeamColorVariant = VoiceBeamColorVariant.Colorful,
    cornerRadius: Dp = 16.dp,
    options: VoiceBeamOptions = VoiceBeamOptions(),
    content: @Composable BoxScope.() -> Unit
) {
    val engine = remember { VoiceBeamEngine() }
    var frame by remember { mutableStateOf(VoiceBeamFrame()) }
    val latestLevel by rememberUpdatedState(level)
    val latestFrequencyBands by rememberUpdatedState(frequencyBands)

    LaunchedEffect(active, type, theme, options) {
        var previous = 0L
        var keepRunning = true
        while (keepRunning) withFrameNanos { now ->
            val dt = if (previous == 0L) 1f / 60f else ((now - previous) / 1e9f).coerceAtMost(.05f)
            previous = now
            frame = engine.step(latestLevel.coerceIn(0f, 1f), latestFrequencyBands, dt, active, type, theme, options)
            keepRunning = active || frame.presence > .002f
        }
    }

    Box(modifier.clip(RoundedCornerShape(cornerRadius)).fillMaxSize()) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
            if (frame.presence <= .002f) return@Canvas
            val w = size.width
            val h = size.height
            val g = VoiceBeamGeometry.resolve(type, theme, options)
            val colors = VoiceBeamPalettes.colors(colorVariant, theme, options.colors)
            val base = frame.presence * frame.glow * g.strength
            val fade = (70f * g.softness).coerceIn(40f, 95f) / 100f
            val mask = ellipseMask(w, h, frame, g, 170f, 64f, .45f, .3f)
            val strokeMask = ellipseMask(w, h, frame, g, 170f, 64f, .45f, -1f)
            val bloomMask = ellipseMask(w, h, frame, g, 200f, 130f, .35f, -1f)

            // Layer order mirrors styles.ts: inner light, edge stroke,
            // blurred bloom, then the independent chromatic band.
            drawLobes(g, frame, colors, base * theme.innerOpacity * g.innerOpacity,
                .46f, .9f * g.innerScale, .9f * g.innerScale * g.innerHeight, fade, mask, 0f)
            drawLobes(g, frame, colors, base * theme.strokeOpacity * g.strokeOpacity,
                1f, g.strokeScale, g.strokeScale, fade, strokeMask, 2f)
            drawLobes(g, frame, colors, base * theme.bloomOpacity * g.bloomOpacity,
                if (theme == VoiceBeamTheme.Dark) .9f else .7f,
                1.15f * g.bloomScale, 1.5f * g.bloomScale * g.bloomHeight,
                min(.95f, fade + .02f), bloomMask, 0f)
            if (theme == VoiceBeamTheme.Light) drawCoreWash(w, h, frame, g)
            drawBand(w, h, frame, g, theme)
        }
        content()
    }
}

enum class VoiceBeamType { Default, Pill, Mobile }
enum class VoiceBeamTheme { Dark, Light }
private val VoiceBeamTheme.strokeOpacity get() = if (this == VoiceBeamTheme.Dark) 1.16f else 1.2f
private val VoiceBeamTheme.innerOpacity get() = if (this == VoiceBeamTheme.Dark) .47f else .85f
private val VoiceBeamTheme.bloomOpacity get() = if (this == VoiceBeamTheme.Dark) .89f else .5f
enum class VoiceBeamColorVariant { Colorful, Mono, Ocean, Sunset, Forest, Candy, Ice, Gold }

/** Main response and geometry options corresponding to VoiceBeam's public props. */
data class VoiceBeamOptions(
    val sensitivity: Float = 3.1f,
    val threshold: Float = .015f,
    val attack: Float = .325f,
    val release: Float = .86f,
    val idle: Float? = null,
    val breatheDuration: Float = 5.2f,
    val bands: Boolean = true,
    val scale: Float? = null,
    val reach: Float? = null,
    val spread: Float? = null,
    val flow: Float? = null,
    val bend: Float? = null,
    val bandStrength: Float? = null,
    val bandWidth: Float? = null,
    val strength: Float? = null,
    val colors: List<Color>? = null
)

private data class VoiceBeamGeometry(
    var scale: Float = 1f, var glowSize: Float = 1f, var reach: Float = 1.2f, var spread: Float = 1.05f,
    var flow: Float = 48f, var bend: Float = 60f, var bandStrength: Float = 1.55f, var bandWidth: Float = 2.15f,
    var bandPosition: Float = .35f, var bandCurve: Float = 1.75f, var bandSpread: Float = .87f,
    var bandSkew: Float = .12f, var bandOffset: Float = -27f, var bandTail: Float = .59f,
    var bandTailPosition: Float = .67f, var bandTailCurve: Float = 2.4f, var bandTailOverflow: Float = 15f,
    var bandAberration: Float = .89f, var glowWidth: Float = .65f, var glowHeight: Float = 1.25f,
    var lobeSpacing: Float = .85f, var rangeWidth: Float = .75f, var rangeHeight: Float = 1f,
    var softness: Float = 1.07f, var coreSize: Float = 1f, var coreLight: Float = 0f,
    var coreLightWidth: Float = 1f, var coreLightHeight: Float = 1f, var strokeScale: Float = 1f,
    var innerScale: Float = 1f, var innerHeight: Float = 1f, var bloomScale: Float = 1f,
    var bloomHeight: Float = 1f, var innerOpacity: Float = 1f, var strokeOpacity: Float = 1f,
    var bloomOpacity: Float = 1f, var strength: Float = 1f
) {
    companion object {
        fun resolve(type: VoiceBeamType, theme: VoiceBeamTheme, o: VoiceBeamOptions): VoiceBeamGeometry {
            val g = VoiceBeamGeometry()
            if (theme == VoiceBeamTheme.Light) g.strength = .8f
            if (theme == VoiceBeamTheme.Light && type == VoiceBeamType.Default) {
                g.reach = 1.8f; g.spread = .8f; g.bandStrength = 1.7f; g.coreLight = 1.8f
            }
            when (type) {
                VoiceBeamType.Default -> Unit
                VoiceBeamType.Pill -> {
                    if(theme==VoiceBeamTheme.Light) g.coreLight=1.8f
                    g.scale=.45f; g.glowSize=.95f; g.strokeOpacity=1.2f; g.innerOpacity=.85f
                    g.reach=1.35f; g.spread=1.1f; g.flow=0f; g.bend=23f
                    g.bandStrength=if(theme==VoiceBeamTheme.Dark)1.55f else 2f; g.bandWidth=1.85f
                    g.bandCurve=1.95f; g.bandSpread=.38f; g.bandOffset=-16f; g.bandTail=0f; g.glowHeight=.95f
                    g.lobeSpacing=.45f; g.rangeWidth=.8f; g.rangeHeight=.7f; g.softness=.88f; g.coreSize=.25f
                    g.strokeScale=1.25f; g.innerScale=.95f; g.bloomScale=1.05f; g.bloomHeight=2.25f
                }
                VoiceBeamType.Mobile -> {
                    if(theme==VoiceBeamTheme.Light) g.coreLight=1.8f
                    g.scale=1.25f; g.spread=.45f; g.reach=3f; g.flow=60f; g.bend=70f; g.bandWidth=2.4f
                    g.bandCurve=1.55f; g.bandSpread=.9f; g.bandOffset=-50f; g.bandTail=.62f
                    g.bandTailPosition=.42f; g.bandTailCurve=2.7f; g.bandTailOverflow=22f
                    g.bandStrength=if(theme==VoiceBeamTheme.Dark)1.8f else 1.7f; g.glowWidth=1.15f; g.glowHeight=2.1f
                    g.lobeSpacing=1.35f; g.rangeWidth=1.25f; g.rangeHeight=1.2f; g.softness=1.1f; g.strength=1f
                }
            }
            o.scale?.let { g.scale=it }; o.reach?.let { g.reach=it }; o.spread?.let { g.spread=it }
            o.flow?.let { g.flow=it }; o.bend?.let { g.bend=it }; o.bandStrength?.let { g.bandStrength=it }
            o.bandWidth?.let { g.bandWidth=it }
            val s=g.scale.coerceAtLeast(.05f); g.scale=s; g.flow*=s; g.bend*=s; g.bandWidth*=s; g.bandOffset*=s
            g.bandTailOverflow*=s; g.glowWidth*=s; g.glowHeight*=s; g.lobeSpacing*=s; g.rangeWidth*=s; g.rangeHeight*=s; g.glowSize*=s
            g.strength=(o.strength ?: g.strength).coerceIn(0f,1f)
            return g
        }
    }
}

private data class VoiceBeamFrame(
    val presence:Float=0f, val level:Float=0f, val glow:Float=.4f, val height:Float=.8f, val width:Float=1f,
    val cx:Float=0f, val cy:Float=0f, val maskWidth:Float=1f, val lift:Float=0f, val bendA:Float=0f,
    val lobeX:List<Float> = List(7){0f}, val lobeL:List<Float> = List(7){1f}
)

private class VoiceBeamEngine {
    private var level=0f; private val bands=FloatArray(3); private var phase=0f; private var t=0f; private var presence=0f
    fun step(raw:Float,frequencyBands:List<Float>?,dt:Float,active:Boolean,type:VoiceBeamType,theme:VoiceBeamTheme,o:VoiceBeamOptions):VoiceBeamFrame {
        t+=dt; presence=(presence+(if(active)dt/.6f else -dt/.5f)).coerceIn(0f,1f)
        val g=VoiceBeamGeometry.resolve(type,theme,o)
        // Apply the public gain before the gate; the previous Android port
        // accepted sensitivity but never used it, leaving normal speech dim.
        val source=(raw.coerceIn(0f,1f)*o.sensitivity.coerceAtLeast(0f)).coerceIn(0f,1f)
        level=follow(level,shape(source,o.threshold),dt,o.attack,o.release)
        val rb=FloatArray(3) { i ->
            val measured=frequencyBands?.getOrNull(i)
            if(measured!=null) (measured*o.sensitivity.coerceAtLeast(0f)).coerceIn(0f,1f)
            else when(i) { 0 -> source; 1 -> source*(.72f+.28f*sin(t*9.1f)); else -> source*(.6f+.4f*sin(t*13.7f+2)) }
        }
        for(i in 0..2) bands[i]=follow(bands[i],shape(rb[i],o.threshold*.6f),dt,o.attack,o.release*1.15f)
        val breathe=.5f+.5f*sin((2*PI*t/max(.2f,o.breatheDuration)).toFloat())
        val eff=level+(1-level)*(o.idle?:.18f)*breathe
        val span=252f*g.lobeSpacing
        if(g.flow!=0f) phase=((phase+g.flow*eff*dt)%span+span)%span
        val morph=0f; val width=.85f+g.spread*eff; val height=.5f+g.reach*eff
        val rawX=floatArrayOf(0f,-36f,36f,-72f,72f,-108f,108f); val x=ArrayList<Float>(7); val lift=ArrayList<Float>(7)
        val bandIndex=intArrayOf(0,1,1,2,2,1,1)
        for(i in 0..6){val xx=wrap(rawX[i]*g.lobeSpacing+phase,span); val a=if(o.bands).6f+.7f*bands[bandIndex[i]] else 1f
            x+=xx; lift+=a*max(0f,1f-(xx/(span/2+4)).pow(2))}
        return VoiceBeamFrame(presence*presence*(3-2*presence),level,.15f+.85f*eff,height,width,
            lobeX=x.toList(),lobeL=lift.toList(),lift=g.bend*eff,bendA=eff)
    }
    private fun shape(v:Float,gate:Float):Float { if(v<=gate)return 0f; val x=(v-gate)/max(.001f,1-gate); return ((1-exp((-3*x).toDouble()).toFloat())/(1-exp(-3.0).toFloat())).coerceIn(0f,1f) }
    private fun follow(a:Float,b:Float,dt:Float,attack:Float,release:Float):Float { val tau=if(b>a)attack else release; return a+(b-a)*(1-exp((-dt/max(.001f,tau)).toDouble()).toFloat()) }
    private fun wrap(x:Float,span:Float):Float { val half=span/2; return (((x+half)%span+span)%span)-half }
}

private data class VoiceLobe(val x:Float,val w:Float,val h:Float,val band:Int)
private val voiceLobes=listOf(VoiceLobe(0f,74f,46f,0),VoiceLobe(-36f,54f,40f,1),VoiceLobe(36f,54f,40f,1),VoiceLobe(-72f,48f,32f,2),VoiceLobe(72f,48f,32f,2),VoiceLobe(-108f,42f,26f,1),VoiceLobe(108f,42f,26f,1))

private fun DrawScope.ellipseMask(w:Float,h:Float,f:VoiceBeamFrame,g:VoiceBeamGeometry,mw:Float,mh:Float,mid:Float,tail:Float):Path {
    val rx=mw*g.rangeWidth*f.width*f.maskWidth; val ry=mh*g.rangeHeight*f.height+f.lift
    val cx=w/2+f.cx*f.width; val cy=h+f.cy
    return Path().apply { addOval(Rect(Offset(cx-rx,cy-ry),Size(rx*2,ry*2))) }
}

private fun DrawScope.drawLobes(g:VoiceBeamGeometry,f:VoiceBeamFrame,colors:List<Color>,opacity:Float,alpha:Float,sw:Float,sh:Float,fade:Float,mask:Path,y:Float) {
    clipPath(mask) {
        for(i in voiceLobes.indices.reversed()) {
            val l=voiceLobes[i]; val rx=(l.w*sw).roundToInt().toFloat()*f.width; val ry=l.h*sh*f.height*f.lobeL[i]
            if(rx<=0f||ry<=0f) continue
            val cx=size.width/2+f.lobeX[i]*f.width
            val cy=size.height+y
            val color=colors[i%colors.size].copy(alpha=(opacity*alpha).coerceIn(0f,1f))
            // Source shader interpolates color to transparent linearly from
            // the center to the configured radial-gradient fade stop.
            // The source uses explicit ellipse radii. Scale a circular radial
            // shader vertically while drawing so its fade follows rx/ry rather
            // than the max-radius approximation used by the first port.
            val brush=Brush.radialGradient(0f to color,fade.coerceIn(.01f,.99f) to color.copy(alpha=0f),center=Offset(cx,cy),radius=rx)
            drawContext.transform.scale(1f,ry/rx,Offset(cx,cy))
            drawCircle(brush,radius=rx,center=Offset(cx,cy), blendMode = BlendMode.Screen)
            drawContext.transform.scale(1f,rx/ry,Offset(cx,cy))
        }
    }
}

private fun DrawScope.drawBand(w:Float,h:Float,f:VoiceBeamFrame,g:VoiceBeamGeometry,theme:VoiceBeamTheme) {
    val center=w/2+f.cx*f.width; val half=170f*g.rangeWidth*f.width*f.maskWidth
    val apex=min(h*.82f*min(1f,g.scale),(64f*g.rangeHeight*f.height+f.lift)*g.bandPosition); val base=h-g.bandOffset
    // Motion morph is zero for the default voice state; the corner tail
    // therefore remains at the preset value at every audio level.
    val tail=g.bandTail
    val over=if(tail>.001f)g.bandTailOverflow else 0f; val x0=if(tail>.001f)-over else center-half; val x1=if(tail>.001f)w+over else center+half
    val pts=(0..56).map { i ->
        val x=x0+(x1-x0)*i/56f; val t=((x-center)/max(1f,half)).coerceIn(-1f,1f)
        val s=max(.05f,g.bandSpread*(if(t<0)1-g.bandSkew else 1+g.bandSkew)); val v=exp((-abs(t/s).pow(g.bandCurve)).toDouble()).toFloat(); val end=exp((-(1/s).pow(g.bandCurve)).toDouble()).toFloat()
        val bell=max(0f,(v-end)/(1-end)); val edge=if(x<center)center else w-center
        val start=edge*g.bandTailPosition; val u=if(abs(x-center)<=start)0f else ((abs(x-center)-start)/max(1f,edge-start)).coerceIn(0f,1f)
        val hook=tail*u.pow(max(.5f,g.bandTailCurve)); Offset(x,base-apex*(bell+hook))
    }
    val path=Path().apply{moveTo(pts.first().x,pts.first().y);pts.drop(1).forEach{lineTo(it.x,it.y)}}
    val colors=if(theme==VoiceBeamTheme.Dark) listOf(Color(0xFFFF4650),Color(0xFF5AFF96),Color(0xFF508CFF),Color.White) else listOf(Color(0xFFFF7AB6),Color(0xFF7EC4FF),Color(0xFF2DFFAB),Color(0xFFC58BFF))
    val strength=(.6f*g.bandStrength*f.bendA).coerceIn(0f,1f); val split=g.bandAberration*(.35f+.65f*f.level); val dx=4*split*g.scale; val dy=(4+12*split)*g.scale
    val offsets=listOf(Offset(dx,-dy),Offset(dx*.35f,-dy*.35f),Offset(-dx,dy),Offset.Zero); val ramp=listOf(1f,.72f,.46f,.22f); val alpha=listOf(.16f,.2f,.26f,.34f)
    val thickness=14*g.bandWidth*(1+.35f*f.level)
    val blur=3.5f*g.bandWidth/2
    val fadeStop=if(g.bandTail>0f).015f else .18f
    drawIntoCanvas { canvas ->
        fun stroke(path:Path,color:Color,width:Float,blurRadius:Float) {
            val paint= Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color=android.graphics.Color.WHITE; style= Paint.Style.STROKE; strokeWidth=width
                strokeCap= Paint.Cap.ROUND; strokeJoin= Paint.Join.ROUND
                val solid=color.toArgb()
                val clear=color.copy(alpha=0f).toArgb()
                shader=LinearGradient(
                    pts.first().x,0f,pts.last().x,0f,
                    intArrayOf(clear,solid,solid,clear),
                    floatArrayOf(0f,fadeStop,1f-fadeStop,1f),
                    Shader.TileMode.CLAMP
                )
                if (blurRadius > 0f) maskFilter= BlurMaskFilter(blurRadius, BlurMaskFilter.Blur.NORMAL)
                xfermode = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
            }
            canvas.nativeCanvas.drawPath(path.asAndroidPath(),paint)
        }
        // Scale up the brightness/strength significantly for Android Canvas compositing
        val boostedStrength = min(1f, strength * 2.5f)
        // Low, wide halo first, then the four chromatic/core ridges.
        if (blur*3 > 0f) stroke(path,colors[3].copy(alpha=min(1f, boostedStrength*.42f*.3f*2.5f)),thickness*2.2f,blur*3)
        for(i in 0..3) for(j in 0..3) {
            val shifted=Path().apply { moveTo(pts[0].x+offsets[i].x,pts[0].y+offsets[i].y); pts.drop(1).forEach { lineTo(it.x+offsets[i].x,it.y+offsets[i].y) } }
            val ridgeAlpha=min(1f, boostedStrength*.42f*alpha[j]*(if(i==1).55f else if(i==3).9f else 1f) * 3f)
            stroke(shifted,colors[i].copy(alpha=ridgeAlpha),max(.6f,thickness*ramp[j]),blur)
        }
    }
}

/** Light-theme epicentre wash from VoiceGlowBand.drawCoreWash. */
private fun DrawScope.drawCoreWash(w:Float,h:Float,f:VoiceBeamFrame,g:VoiceBeamGeometry) {
    val light=g.coreLight.coerceIn(0f,3f)
    if(light<=0f) return
    val boost=(light-1f).coerceIn(0f,2f); val grow=1f+.3f*boost
    val opacity=f.presence*min(1f,f.glow*min(1f,light)*(1.6f+1.4f*boost))
    if(opacity<=.005f) return
    val rx=120f*g.coreLightWidth*grow*g.scale*f.width
    val ry=70f*g.coreLightHeight*grow*g.scale*f.height+f.lift
    if(rx<=0f||ry<=0f) return
    val cx=w/2+f.cx*f.width; val cy=h+f.cy
    // Compose's radial shader is circular; draw into an oval so its shader is
    // scaled with the same x/y radii as the source CSS radial gradient.
    val b1=boost.coerceAtMost(1f); val b2=(boost-1f).coerceAtLeast(0f)
    val solid=(.45f*b1+.27f*b2).coerceIn(0f,1f)
    val mid=(.40f+.25f*b1+.15f*b2).coerceIn(solid,1f)
    val midAlpha=(.55f+.35f*b1+.1f*b2).coerceIn(0f,1f)
    val end=(.72f+.14f*b1+.08f*b2).coerceIn(mid,1f)
    drawContext.transform.scale(1f,ry/rx,Offset(cx,cy))
    drawCircle(Brush.radialGradient(
        0f to Color.White, solid to Color.White,
        mid to Color.White.copy(alpha=midAlpha), end to Color.Transparent,
        center=Offset(cx,cy), radius=rx
    ),radius=rx,center=Offset(cx,cy))
    drawContext.transform.scale(1f,rx/ry,Offset(cx,cy))
}

private object VoiceBeamPalettes {
    private val dark=mapOf(
        VoiceBeamColorVariant.Colorful to listOf(0xFFFF4678,0xFF3CBEFF,0xFFAF46FF,0xFF3CDC82,0xFFFF9628,0xFF5A64FF,0xFF28C8BE),
        VoiceBeamColorVariant.Mono to listOf(0xFFD7D7D7,0xFFB4B4B4,0xFFBEBEBE,0xFFA0A0A0,0xFFAAAAAA,0xFF969696,0xFF9B9B9B),
        VoiceBeamColorVariant.Ocean to listOf(0xFF508CFF,0xFF28C8E6,0xFF785AFF,0xFF1EAAD2,0xFFA050F0,0xFF3C6EFF,0xFF28BEB4),
        VoiceBeamColorVariant.Sunset to listOf(0xFFFF6E3C,0xFFFFB428,0xFFFF3C5A,0xFFFFD250,0xFFF0468C,0xFFFF8C32,0xFFE6326E),
        VoiceBeamColorVariant.Forest to listOf(0xFF46DC78,0xFF28C8B4,0xFF8CE650,0xFF1EAA8C,0xFFBEEB46,0xFF32BE6E,0xFF1E9678),
        VoiceBeamColorVariant.Candy to listOf(0xFFFF5AAA,0xFFFF78DC,0xFFD250FF,0xFFFF96BE,0xFFB46EFF,0xFFFF468C,0xFFE664F0),
        VoiceBeamColorVariant.Ice to listOf(0xFF96E6FF,0xFF5AC8FF,0xFFBEF0FF,0xFF78BEFF,0xFFA0DCFA,0xFF50AAFF,0xFFC8EBFF),
        VoiceBeamColorVariant.Gold to listOf(0xFFFFC846,0xFFFFAA28,0xFFFFDC6E,0xFFF0961E,0xFFFFEB8C,0xFFE6A028,0xFFFAD25A)
    )
    private val light=mapOf(
        VoiceBeamColorVariant.Colorful to listOf(0xFFFFC915,0xFF7EC4FF,0xFFB428E6,0xFFEB64A0,0xFFFFB07A,0xFF9AA0FF,0xFF7FD9EE),
        VoiceBeamColorVariant.Mono to listOf(0xFF3C3C3C,0xFF5A5A5A,0xFF555555,0xFF6E6E6E,0xFF696969,0xFF7D7D7D,0xFF787878),
        VoiceBeamColorVariant.Ocean to listOf(0xFF2864F0,0xFF14A0C8,0xFF5A3CE6,0xFF1482B4,0xFF8232DC,0xFF2850E6,0xFF149696),
        VoiceBeamColorVariant.Sunset to listOf(0xFFEB501E,0xFFE6960A,0xFFE61E46,0xFFE1AF1E,0xFFD7286E,0xFFEB6E14,0xFFCD1E5A),
        VoiceBeamColorVariant.Forest to listOf(0xFF1EAA50,0xFF149682,0xFF5AB41E,0xFF148264,0xFF82B414,0xFF1E9650,0xFF14785A),
        VoiceBeamColorVariant.Candy to listOf(0xFFEB288C,0xFFE646BE,0xFFB428E6,0xFFEB64A0,0xFF9646E6,0xFFE61E6E,0xFFC83CD2),
        VoiceBeamColorVariant.Ice to listOf(0xFF1EA0DC,0xFF1482D2,0xFF3CB4E6,0xFF2878DC,0xFF32A0DC,0xFF146EDC,0xFF46AAE6),
        VoiceBeamColorVariant.Gold to listOf(0xFFC88C0A,0xFFBE7800,0xFFD2A01E,0xFFB46E00,0xFFCDAA28,0xFFAF7305,0xFFC39614)
    )
    fun colors(variant:VoiceBeamColorVariant,theme:VoiceBeamTheme,custom:List<Color>?):List<Color> {
        val vals=(if(theme==VoiceBeamTheme.Dark)dark else light).getValue(variant)
        val base=vals.map{Color(it.toInt())}
        return base.mapIndexed{i,c->custom?.getOrNull(i)?:c}
    }
}
