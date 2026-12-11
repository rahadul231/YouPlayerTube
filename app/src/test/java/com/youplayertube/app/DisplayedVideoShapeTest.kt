package com.youplayertube.app

import com.youplayertube.app.domain.*
import org.junit.Test
import org.junit.Assert.*

class DisplayedVideoShapeTest {
    @Test fun wideOutputRequestsLandscape(){assertEquals(DisplayedVideoShape.LANDSCAPE,displayedVideoShape(1920,1080))}
    @Test fun tallOutputRequestsPortrait(){assertEquals(DisplayedVideoShape.PORTRAIT,displayedVideoShape(1080,1920))}
    @Test fun squareOutputKeepsOrientation(){assertEquals(DisplayedVideoShape.SQUARE,displayedVideoShape(480,480))}
    @Test fun nonSquarePixelsAffectDisplayedShape(){assertEquals(DisplayedVideoShape.LANDSCAPE,displayedVideoShape(480,640,2f));assertEquals(DisplayedVideoShape.PORTRAIT,displayedVideoShape(640,480,.5f))}
    @Test fun pixelAspectCanProduceSquare(){assertEquals(DisplayedVideoShape.SQUARE,displayedVideoShape(320,640,2f))}
    @Test fun invalidGeometryDoesNotGuess(){for(ratio in listOf(0f,-1f,Float.NaN,Float.POSITIVE_INFINITY))assertEquals(DisplayedVideoShape.UNKNOWN,displayedVideoShape(640,480,ratio));assertEquals(DisplayedVideoShape.UNKNOWN,displayedVideoShape(0,480));assertEquals(DisplayedVideoShape.UNKNOWN,displayedVideoShape(640,-1))}
    @Test fun squareRoundingDoesNotFlipAxis(){assertEquals(DisplayedVideoShape.SQUARE,displayedVideoShape(1000,1000,1.0001f));assertEquals(DisplayedVideoShape.LANDSCAPE,displayedVideoShape(1000,1000,1.01f))}
}
