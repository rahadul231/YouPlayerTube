package com.youplayertube.app

import android.content.Intent
import android.graphics.*
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import kotlin.math.*

/** Actual platform drawables/resources, not merely XML compilation or generated mockups. */
class LauncherIconAndroidTest {
    private val instrument get()=InstrumentationRegistry.getInstrumentation()
    private val context get()=instrument.targetContext
    private fun icon():AdaptiveIconDrawable {
        val app=context.packageManager.getApplicationInfo(context.packageName,0)
        assertTrue("Resolved launcher icon must be declared normal or round: ${context.resources.getResourceName(app.icon)}",
            app.icon==R.mipmap.ic_launcher || app.icon==R.mipmap.ic_launcher_round)
        val loaded=context.packageManager.getApplicationIcon(app)
        assertTrue("Must resolve adaptive icon on API26+",loaded is AdaptiveIconDrawable)
        return loaded as AdaptiveIconDrawable
    }
    private fun render(icon:Drawable,n:Int):Bitmap=Bitmap.createBitmap(n,n,Bitmap.Config.ARGB_8888).also {icon.setBounds(0,0,n,n);icon.draw(Canvas(it))}
    private fun red(c:Int)=Color.alpha(c)>0&&Color.red(c)>Color.green(c)+35&&Color.red(c)>Color.blue(c)+35
    private fun count(bitmap:Bitmap,predicate:(Int)->Boolean):Int {var n=0;for(y in 0 until bitmap.height)for(x in 0 until bitmap.width)if(predicate(bitmap.getPixel(x,y)))n++;return n}
    private fun save(bitmap:Bitmap,name:String){File(context.filesDir,name).outputStream().use{assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,it))}}
    private fun shape(n:Int,type:Int):Path=Path().apply {
        val f=n.toFloat()
        when(type){
            0->addCircle(f/2,f/2,f/2,Path.Direction.CW)
            1->{for(i in 0..720){val a=i*Math.PI/360;val x=cos(a);val y=sin(a);val px=(f/2+f/2*sign(x)*sqrt(abs(x))).toFloat();val py=(f/2+f/2*sign(y)*sqrt(abs(y))).toFloat();if(i==0)moveTo(px,py)else lineTo(px,py)};close()}
            2->addRoundRect(0f,0f,f,f,f*.19f,f*.19f,Path.Direction.CW)
            else->{moveTo(f/2,0f);cubicTo(f*.78f,0f,f,f*.22f,f,f*.5f);lineTo(f,f);lineTo(f*.5f,f);cubicTo(f*.22f,f,0f,f*.78f,0f,f*.5f);cubicTo(0f,f*.22f,f*.22f,0f,f*.5f,0f);close()}
        }
    }
    private fun unmasked(icon:AdaptiveIconDrawable,n:Int):Bitmap {
        icon.setBounds(0,0,n,n) // Native platform defines adaptive layer bounds/overscan.
        return Bitmap.createBitmap(n,n,Bitmap.Config.ARGB_8888).also{val c=Canvas(it);icon.background.draw(c);icon.foreground.draw(c)}
    }
    @Test fun launcherResolvesOriginalAdaptiveAndLegacyArtworkWithUnchangedEntryPoint(){
        val pm=context.packageManager;val launch=pm.getLaunchIntentForPackage(context.packageName)!!
        assertEquals("com.youplayertube.app.MainActivity",launch.component!!.className)
        assertTrue(launch.categories.contains(Intent.CATEGORY_LAUNCHER))
        assertEquals("YouPlayerTube",pm.getApplicationLabel(pm.getApplicationInfo(context.packageName,0)).toString())
        val normal=icon();val system=render(normal,432);val flat=unmasked(normal,432)
        assertTrue("No original red symbol rendered",count(system,::red)>4000)
        assertEquals("Native launcher mask clipped original geometry",count(flat,::red),count(system,::red))
        assertEquals("Original white backdrop changed",Color.WHITE,system.getPixel(216,38))
        // Original play triangle/negative space stays white, rather than becoming a solid button.
        val white=system.getPixel(216,216)
        assertTrue("Original JPEG play triangle lost",Color.red(white)>=245&&Color.green(white)>=245&&Color.blue(white)>=245)
        save(system,"launcher-native-system-mask.png")
        val round=context.getDrawable(R.mipmap.ic_launcher_round)!!
        assertTrue(round is AdaptiveIconDrawable)
        assertTrue("Legacy icon PNGs missing",context.resources.getIdentifier("ic_launcher","mipmap",context.packageName)!=0)
        for(density in listOf(160,240,320,480,640)){
            val resource=requireNotNull(context.resources.getDrawableForDensity(R.mipmap.ic_launcher,density,context.theme))
            assertTrue("Adaptive resolution lost at density$density",resource is AdaptiveIconDrawable)
            assertTrue(count(render(resource,96),::red)>200)
        }
        java.util.zip.ZipFile(context.applicationInfo.sourceDir).use { apk ->
            val entries=apk.entries().asSequence().filter { it.name.matches(Regex("res/mipmap-(mdpi|hdpi|xhdpi|xxhdpi|xxxhdpi)(-v[0-9]+)?/ic_launcher(_round)?[.]png")) }.toList()
            assertEquals("All10 legacy normal/round density PNGs must be packaged",10,entries.size)
            for(entry in entries){
                val density=entry.name.substringAfter("mipmap-").substringBefore('/').substringBefore("-v")
                val expected=mapOf("mdpi" to 48,"hdpi" to 72,"xhdpi" to 96,"xxhdpi" to 144,"xxxhdpi" to 192).getValue(density)
                val bitmap=apk.getInputStream(entry).use { requireNotNull(BitmapFactory.decodeStream(it)) }
                assertEquals(expected,bitmap.width);assertEquals(expected,bitmap.height)
                assertTrue("Legacy PNG artwork empty",count(bitmap,::red)>30);bitmap.recycle()
            }
        }
        instrument.sendStatus(2,android.os.Bundle().apply{putString("stream","LAUNCHER_ICON: all10 packaged legacy density PNGs decode with expected sizes; native adaptive + round resolve; original white/play/red geometry retained; entrypoint/package/label unchanged\n")})
    }
    @Test fun realAndroidCanvasMasksAndSmallSizesDoNotClipSymbol(){
        for(n in listOf(32,48,96,192)){
            val drawable=icon();val flat=unmasked(drawable,n);val originalRed=count(flat,::red)
            assertTrue("Small-size artwork disappeared:$n",originalRed>20)
            for(type in 0..3){
                val out=Bitmap.createBitmap(n,n,Bitmap.Config.ARGB_8888);val canvas=Canvas(out);canvas.clipPath(shape(n,type));canvas.drawBitmap(flat,0f,0f,null)
                assertEquals("Mask$type clips symbol at$n",originalRed,count(out,::red))
                save(out,"launcher-mask$type-${n}px.png");out.recycle()
            }
            flat.recycle()
        }
        instrument.sendStatus(2,android.os.Bundle().apply{putString("stream","LAUNCHER_ICON: 4 Android Canvas mask shapes x4 exact pixel sizes; red geometry unclipped (simulated alternate masks, actual platform layer bounds)\n")})
    }
    @Test fun themedIconIsVersionScopedAndKeepsOriginalPlayCutout(){
        val drawable=icon()
        if(Build.VERSION.SDK_INT<33){
            // API28 must resolve the v26 XML without unsupported monochrome children.
            val parser=context.resources.getXml(R.mipmap.ic_launcher);var mono=false
            while(parser.next()!=org.xmlpull.v1.XmlPullParser.END_DOCUMENT)if(parser.eventType==org.xmlpull.v1.XmlPullParser.START_TAG&&parser.name=="monochrome")mono=true
            parser.close();assertFalse("Old Android loaded v33 resource",mono)
            assertTrue(count(render(drawable,96),::red)>200)
            instrument.sendStatus(2,android.os.Bundle().apply{putString("stream","LAUNCHER_ICON: themed-icon platform support N/A on API${Build.VERSION.SDK_INT}; actual v26 normal-colour fallback verified\n")});return
        }
        val mono=requireNotNull(drawable.monochrome){"API33+ monochrome resource missing"}
        // Native adaptive bounds have been initialized before using the foreground-aligned layer.
        drawable.setBounds(0,0,432,432)
        val out=Bitmap.createBitmap(432,432,Bitmap.Config.ARGB_8888);mono.draw(Canvas(out))
        assertTrue("Empty themed symbol",count(out){Color.alpha(it)>128}>4000)
        assertEquals("Triangle must remain a transparent cutout",0,Color.alpha(out.getPixel(216,216)))
        assertEquals("Themed background must remain transparent",0,Color.alpha(out.getPixel(216,38)))
        mono.colorFilter=PorterDuffColorFilter(Color.rgb(30,70,100),PorterDuff.Mode.SRC_IN)
        val themed=Bitmap.createBitmap(432,432,Bitmap.Config.ARGB_8888);Canvas(themed).apply{drawColor(Color.rgb(215,235,250));mono.draw(this)}
        save(themed,"launcher-themed-concept.png")
        instrument.sendStatus(2,android.os.Bundle().apply{putString("stream","LAUNCHER_ICON: native API33+ monochrome loaded; original-derived silhouette/transparent play cutout; system tint representation only, normal original colours unchanged\n")})
    }
}
