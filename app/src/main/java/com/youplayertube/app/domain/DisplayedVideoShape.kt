package com.youplayertube.app.domain

import kotlin.math.abs

enum class DisplayedVideoShape { LANDSCAPE, PORTRAIT, SQUARE, UNKNOWN }

/** Display/output dimensions, after decoder rotation; never rotate them a second time. */
fun displayedVideoShape(width:Int, height:Int, pixelRatio:Float=1f):DisplayedVideoShape {
    if(width<=0||height<=0||!pixelRatio.isFinite()||pixelRatio<=0) return DisplayedVideoShape.UNKNOWN
    val aspect=width.toDouble()*pixelRatio/height
    return when {
        abs(aspect-1.0)<=0.001 -> DisplayedVideoShape.SQUARE
        aspect>1.0 -> DisplayedVideoShape.LANDSCAPE
        else -> DisplayedVideoShape.PORTRAIT
    }
}
