package com.youplayertube.app

import com.youplayertube.app.domain.*
import org.junit.Assert.*
import org.junit.Test

class VideoPictureInPictureTest {
    private fun record(source: MediaSource, kind: MediaKind) = MediaRecord("pip",source,"PiP",kind,1, remotePersistenceConfirmed = source is AuthorizedRemote, rightsNote = if (source is AuthorizedRemote) "Authorized test fixture" else null)
    @Test fun localVideoOnlyExcludesAudioAndProviderReferences() {
        assertTrue(supportsLocalVideoPip(record(LocalUri("content://media/video/1"),MediaKind.VIDEO)))
        assertFalse(supportsLocalVideoPip(record(LocalUri("content://media/audio/1"),MediaKind.AUDIO)))
        assertFalse(supportsLocalVideoPip(record(YouTubeReference(YouTubeVideoId("abcdefghijk")),MediaKind.VIDEO)))
        assertFalse(supportsLocalVideoPip(record(AuthorizedRemote("https://example.com/clip",DownloadRights.PLAYBACK_ONLY),MediaKind.VIDEO)))
        assertFalse(supportsLocalVideoPip(null))
    }
    @Test fun portraitAndWideKeepOriginalShape() {
        assertEquals(144f/256,pipAspectRatio(144,256),0.0001f)
        assertEquals(256f/144,pipAspectRatio(256,144),0.0001f)
    }
    @Test fun nonSquarePixelsAreAppliedBeforeSizingWindow() {
        assertEquals(2f,pipAspectRatio(100,100,2f),0.0001f)
    }
    @Test fun extremeShapesUsePlatformBoundsWithFitInside() {
        assertEquals(2.39f,pipAspectRatio(10_000,1),0.0001f)
        assertEquals(1f/2.39f,pipAspectRatio(1,10_000),0.0001f)
    }
    @Test fun unavailableDimensionsUseSafeWindowAndRejectInvalidPixelRatios() {
        for (ratio in listOf(0f,-1f,Float.NaN,Float.POSITIVE_INFINITY))
            assertEquals(16f/9,pipAspectRatio(100,100,ratio),0.0001f)
        assertEquals(16f/9,pipAspectRatio(0,0),0.0001f)
    }
}
