package com.youplayertube.app

import androidx.compose.ui.graphics.Color
import com.youplayertube.app.ui.AccessiblePalette
import kotlin.math.pow
import org.junit.Assert.*
import org.junit.Test

class AccessiblePaletteTest {
    private fun luminance(c: Color): Double {
        fun linear(x: Float)=if(x<=0.04045) x/12.92 else ((x+0.055)/1.055).pow(2.4)
        return .2126*linear(c.red)+.7152*linear(c.green)+.0722*linear(c.blue)
    }
    private fun contrast(a: Color,b: Color):Double { val x=luminance(a);val y=luminance(b);return (maxOf(x,y)+.05)/(minOf(x,y)+.05) }
    @Test fun filledButtonsAndAllActionTextMeetNormalTextAA() {
        val c=AccessiblePalette.colors
        for ((text,bg) in listOf(c.onPrimary to c.primary,c.onSurface to c.surface,c.onBackground to c.background,
            c.onSecondaryContainer to c.secondaryContainer,AccessiblePalette.actionText to c.surface,
            AccessiblePalette.actionText to c.background,c.error to c.surface,c.onSurfaceVariant to c.surface)) {
            assertTrue("Contrast ${contrast(text,bg)} must be >= 4.5",contrast(text,bg)>=4.5)
        }
    }
    @Test fun meaningfulRedIconsMeetNonTextAA() { assertTrue(contrast(AccessiblePalette.action,AccessiblePalette.surface)>=3.0) }
}
