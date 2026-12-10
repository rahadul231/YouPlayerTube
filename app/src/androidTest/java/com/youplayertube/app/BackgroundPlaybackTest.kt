package com.youplayertube.app

import android.app.NotificationManager
import android.app.Notification
import android.content.Intent
import android.media.session.MediaController
import android.media.session.MediaSession
import android.os.ParcelFileDescriptor
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.*
import com.youplayertube.app.platform.playback.LocalMediaService
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.Assert.*

class BackgroundPlaybackTest {
 private val instrument get()=InstrumentationRegistry.getInstrumentation()
 private val context get()=instrument.targetContext
 private val container get()=(context.applicationContext as YouPlayerTubeApplication).container
 private fun waitFor(label:String,condition:()->Boolean) {
  val end=System.currentTimeMillis()+15_000
  while(System.currentTimeMillis()<end) { if(condition())return; Thread.sleep(100) }
  fail(label)
 }
 private fun onMain(check:()->Boolean):Boolean { var result=false; instrument.runOnMainSync { result=check() };return result }
 private fun shell(s:String) { ParcelFileDescriptor.AutoCloseInputStream(instrument.uiAutomation.executeShellCommand(s)).use { it.readBytes() } }
 private fun notification()=context.getSystemService(NotificationManager::class.java).activeNotifications.firstOrNull { it.id==LocalMediaService.ID }
 @Test fun enabledHomeScreenOffMediaControlsReturnSinglePlayerAndExplicitStop() {
  shell("input keyevent 224");shell("wm dismiss-keyguard")
  runBlocking { container.preferences.setBackgroundPlayback(true) }
  try {
   ActivityScenario.launch(MainActivity::class.java).use { scenario ->
    waitFor("setting not loaded") { onMain { container.playback.backgroundEnabled } }
    val item=MediaRecord("background-fixture",LocalUri("content://com.youplayertube.app.test.fixtures/tone-long.wav"),"Background test audio",MediaKind.AUDIO,1)
    scenario.onActivity { ViewModelProvider(it)[AppViewModel::class.java].play(item) }
    waitFor("playback not started") { onMain { container.playback.player.isPlaying } }
    val original=container.playback.player
    waitFor("media notification missing") { notification()!=null }
    assertTrue(notification()!!.notification.actions.any { it.title.toString()=="Stop" })
    val token=notification()!!.notification.extras.getParcelable<MediaSession.Token>(Notification.EXTRA_MEDIA_SESSION)!!
    val controller=MediaController(context,token)
    scenario.moveToState(Lifecycle.State.CREATED)
    var before=0L; instrument.runOnMainSync { before=original.currentPosition }
    Thread.sleep(500)
    assertTrue(onMain { original.isPlaying && original.currentPosition>before })
    shell("input keyevent 223")
    Thread.sleep(500)
    assertTrue("screen-off audio stopped",onMain { original.isPlaying })
    controller.transportControls.pause()
    waitFor("media pause failed") { onMain { !original.playWhenReady } }
    controller.transportControls.play()
    waitFor("media play failed") { onMain { original.isPlaying } }
    val audio=context.getSystemService(android.media.AudioManager::class.java)
    val focus=android.media.AudioFocusRequest.Builder(android.media.AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        .setAudioAttributes(android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_VOICE_COMMUNICATION).build())
        .setOnAudioFocusChangeListener({ },android.os.Handler(android.os.Looper.getMainLooper())).build()
    assertEquals(android.media.AudioManager.AUDIOFOCUS_REQUEST_GRANTED,audio.requestAudioFocus(focus))
    try { waitFor("transient focus interruption did not suppress audio") { onMain { !original.isPlaying } } }
    finally { audio.abandonAudioFocusRequest(focus) }
    waitFor("focus return did not resume") { onMain { original.isPlaying } }
    // Actual becoming-noisy broadcasts are system-protected; physical unplug remains a phone check.
    controller.transportControls.pause()
    waitFor("pause before return failed") { onMain { !original.playWhenReady } }
    shell("input keyevent 224");shell("wm dismiss-keyguard")
    scenario.moveToState(Lifecycle.State.RESUMED)
    scenario.onActivity {
     assertSame(original,ViewModelProvider(it)[LocalPlaybackViewModel::class.java].player)
     assertEquals(item.id,ViewModelProvider(it)[AppViewModel::class.java].state.value.playing?.id)
    }
    controller.transportControls.play();waitFor("resume failed") { onMain { original.isPlaying } }
    notification()!!.notification.actions.first { it.title.toString()=="Stop" }.actionIntent.send()
    waitFor("Stop left notification") { notification()==null }
    assertTrue(onMain { container.playback.record==null && !original.playWhenReady })
   }
  } finally {
   shell("input keyevent 224");shell("wm dismiss-keyguard")
   instrument.runOnMainSync { container.playback.close() }
   runBlocking { container.preferences.setBackgroundPlayback(false) }
   waitFor("setting cleanup") { onMain { !container.playback.backgroundEnabled } }
  }
 }
 @Test fun disabledBackgroundPausesAndDoesNotPostPlaybackNotification() {
  runBlocking { container.preferences.setBackgroundPlayback(false) }
  ActivityScenario.launch(MainActivity::class.java).use { scenario ->
   waitFor("disabled setting not loaded") { onMain { !container.playback.backgroundEnabled } }
   scenario.onActivity { ViewModelProvider(it)[AppViewModel::class.java].play(MediaRecord("disabled-fixture",LocalUri("content://com.youplayertube.app.test.fixtures/tone-long.wav"),"Disabled test",MediaKind.AUDIO,1)) }
   waitFor("not playing") { onMain { container.playback.player.isPlaying } }
   scenario.moveToState(Lifecycle.State.CREATED)
   assertTrue(onMain { !container.playback.player.playWhenReady })
   assertNull(notification())
  }
 }
 @Test fun importedVideoAudioContinuesBehindHomeAndDisablingStopsBackgroundPolicy() {
  runBlocking { container.preferences.setBackgroundPlayback(true) }
  try {
   ActivityScenario.launch(MainActivity::class.java).use { scenario ->
    waitFor("setting") { onMain { container.playback.backgroundEnabled } }
    scenario.onActivity { ViewModelProvider(it)[AppViewModel::class.java].play(MediaRecord("bg-video",LocalUri("content://com.youplayertube.app.test.fixtures/clip-wide.mp4"),"Background video",MediaKind.VIDEO,1)) }
    waitFor("video not ready") { onMain { container.playback.player.isPlaying && container.playback.player.videoSize.width>0 } }
    val original=container.playback.player
    scenario.moveToState(Lifecycle.State.CREATED)
    waitFor("offscreen video must be disabled while audio continues") {
     onMain { original.isPlaying && original.trackSelectionParameters.disabledTrackTypes.contains(androidx.media3.common.C.TRACK_TYPE_VIDEO) }
    }
    var pos=0L; instrument.runOnMainSync { pos=original.currentPosition }
    Thread.sleep(500)
    assertTrue(onMain { original.isPlaying && original.currentPosition>pos })
    scenario.moveToState(Lifecycle.State.RESUMED)
    waitFor("return must restore actual video without resetting position or player") {
     onMain { original===container.playback.player && original.isPlaying && original.videoSize.width>0 &&
      original.currentTracks.isTypeSelected(androidx.media3.common.C.TRACK_TYPE_VIDEO) &&
      original.currentPosition>pos && original.playerError==null }
    }
    scenario.moveToState(Lifecycle.State.CREATED)
    runBlocking { container.preferences.setBackgroundPlayback(false) }
    waitFor("disabled policy did not pause") { onMain { !container.playback.backgroundEnabled && !container.playback.player.playWhenReady } }
    waitFor("disable left notification") { notification()==null }
   }
  } finally {
   instrument.runOnMainSync { container.playback.close() }
   runBlocking { container.preferences.setBackgroundPlayback(false) }
  }
 }
 @Test fun notificationPlayRestartsAnEndedFileAndStopRemovesSession() {
  runBlocking { container.preferences.setBackgroundPlayback(true) }
  try {
   ActivityScenario.launch(MainActivity::class.java).use { scenario ->
    waitFor("setting") { onMain { container.playback.backgroundEnabled } }
    scenario.onActivity { ViewModelProvider(it)[AppViewModel::class.java].play(MediaRecord("ended-bg",LocalUri("content://com.youplayertube.app.test.fixtures/tone.wav"),"End restart",MediaKind.AUDIO,1)) }
    waitFor("file did not end") { onMain { container.playback.player.playbackState==androidx.media3.common.Player.STATE_ENDED } }
    waitFor("Play action missing") { notification()?.notification?.actions?.any { it.title.toString()=="Play" }==true }
    notification()!!.notification.actions.first { it.title.toString()=="Play" }.actionIntent.send()
    waitFor("ended item did not restart") { onMain { container.playback.player.isPlaying && container.playback.player.currentPosition<1900 } }
    notification()!!.notification.actions.first { it.title.toString()=="Stop" }.actionIntent.send()
    waitFor("Stop") { notification()==null }
   }
  } finally { instrument.runOnMainSync { container.playback.close() };runBlocking { container.preferences.setBackgroundPlayback(false) } }
 }
 @Test fun removingActiveLibraryEntryEndsBackgroundPlaybackAndNotificationWithoutDeletingFile() {
  val item=MediaRecord("remove-background",LocalUri("content://com.youplayertube.app.test.fixtures/tone-long.wav"),"Remove playing test",MediaKind.AUDIO,1)
  runBlocking { container.library.save(item);container.preferences.setBackgroundPlayback(true) }
  try {
   ActivityScenario.launch(MainActivity::class.java).use { scenario ->
    waitFor("setting") { onMain { container.playback.backgroundEnabled } }
    scenario.onActivity { ViewModelProvider(it)[AppViewModel::class.java].play(item) }
    waitFor("playback") { onMain { container.playback.player.isPlaying } }
    waitFor("notification") { notification()!=null }
    scenario.moveToState(Lifecycle.State.CREATED)
    assertTrue(runBlocking { container.libraryManager.remove(item.id).changed })
    waitFor("removal left notification") { notification()==null }
    assertTrue(onMain { container.playback.currentId==null && !container.playback.player.playWhenReady })
    assertNull(runBlocking { container.library.find(item.id) })
    context.contentResolver.openInputStream(android.net.Uri.parse((item.source as LocalUri).uri))!!.use { assertTrue(it.read()>=0) }
   }
  } finally {
   instrument.runOnMainSync { container.playback.close() }
   runBlocking { container.library.removeMetadata(item.id);container.preferences.setBackgroundPlayback(false) }
  }
 }

}
