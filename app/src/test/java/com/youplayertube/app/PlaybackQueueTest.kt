package com.youplayertube.app

import com.youplayertube.app.domain.*
import org.junit.Test
import org.junit.Assert.*

class PlaybackQueueTest {
    private fun item(id:String,kind:MediaKind=MediaKind.AUDIO)=MediaRecord(id,LocalUri("content://files/$id"),id,kind,10)
    @Test fun selectionOrderAndIdentityAreIndependentOfTitlesAndLibrarySorting() {
        val b=item("b");val a=item("a");val c=item("c",MediaKind.VIDEO)
        val queue=LocalPlaybackQueue.of(listOf(b,a,c))
        assertEquals(listOf("b","a","c"),queue.items.map{it.id})
        assertEquals(listOf(b,a,c),queue.items)
    }
    @Test fun duplicateSelectionKeepsOneItemInFirstSelectionOrder() {
        assertEquals(listOf("b","a"),LocalPlaybackQueue.of(listOf(item("b"),item("a"),item("b"))).items.map{it.id})
    }
    @Test fun movingAndRemovingOnlyChangesTheQueueCopy() {
        val source=mutableListOf(item("a"),item("b"),item("c"))
        val original=LocalPlaybackQueue.of(source)
        val moved=original.moved("c",0)
        assertEquals(listOf("c","a","b"),moved.items.map{it.id})
        assertEquals(listOf("a","b","c"),source.map{it.id})
        assertEquals(listOf("c","b"),moved.without("a").items.map{it.id})
        assertEquals(listOf("a","b","c"),original.items.map{it.id})
        source.clear();assertEquals(3,original.items.size)
    }
    @Test fun boundariesReflectCurrentIdentityAfterReordering() {
        val items=listOf(item("a"),item("b"),item("c"))
        var state=PlaybackQueueState(items,"a")
        assertFalse(state.hasPrevious);assertTrue(state.hasNext)
        state=PlaybackQueueState(LocalPlaybackQueue.of(items).moved("a",2).items,"a")
        assertEquals(2,state.currentIndex);assertTrue(state.hasPrevious);assertFalse(state.hasNext)
        assertFalse(PlaybackQueueState(items,null).hasNext)
    }
    @Test fun boundsAndInvalidMovesAreRejectedWithoutChangingPlan() {
        val queue=LocalPlaybackQueue.of(listOf(item("a"),item("b")))
        for ((id,to) in listOf("missing" to 0,"a" to -1,"b" to 2)) {
            try {queue.moved(id,to);fail("Invalid move accepted")}catch(_:IllegalArgumentException){}
        }
        assertEquals(listOf("a","b"),queue.items.map{it.id})
    }
    @Test fun youtubeRemoteAndUnknownTypesCannotBecomeLocalQueueItems() {
        val references=listOf(
            MediaRecord("yt",YouTubeReference(YouTubeVideoId("abcdefghijk")),"YouTube",MediaKind.VIDEO,0),
            MediaRecord("remote",AuthorizedRemote("https://example.com/media",DownloadRights.PLAYBACK_ONLY),"Remote",MediaKind.AUDIO,0,remotePersistenceConfirmed=true,rightsNote="Authorized"),item("unknown",MediaKind.UNKNOWN))
        for(item in references)try{LocalPlaybackQueue.of(listOf(item));fail("Provider boundary lost")}catch(_:IllegalArgumentException){}
    }
    @Test fun maximumIsEnforcedAndEmptyQueueHasNoTransportActions() {
        assertEquals(100,LocalPlaybackQueue.of((0..99).map{item("$it")}).items.size)
        try{LocalPlaybackQueue.of((0..100).map{item("$it")});fail("Unbounded queue")}catch(_:IllegalArgumentException){}
        assertTrue(LocalPlaybackQueue.of(emptyList()).items.isEmpty())
        assertFalse(PlaybackQueueState().hasPrevious);assertFalse(PlaybackQueueState().hasNext)
    }
}
