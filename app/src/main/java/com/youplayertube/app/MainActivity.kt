package com.youplayertube.app

import android.os.Bundle
import android.content.res.Configuration
import com.youplayertube.app.platform.playback.LocalVideoPipController
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.youplayertube.app.ui.*

class MainActivity : ComponentActivity() {
    private val container get() = (application as YouPlayerTubeApplication).container
    private lateinit var pip: LocalVideoPipController
    private var wasInPip = false
    private lateinit var model: AppViewModel
    private lateinit var session: LocalPlaybackViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        session=ViewModelProvider(this,viewModelFactory { initializer { LocalPlaybackViewModel(applicationContext) } })[LocalPlaybackViewModel::class.java]
        model=ViewModelProvider(this,viewModelFactory { initializer {
            AppViewModel(createSavedStateHandle(),container.library,container.preferences,container.importer,container.libraryManager)
        } })[AppViewModel::class.java]
        pip = LocalVideoPipController(this,container.playback)
        restoreActive()
        setContent { YouPlayerTubeApp(model,session,pip.active,pip.message,::enterLocalVideoPip) }
    }
    private fun restoreActive() { container.playback.record?.let { model.attachPlayback(it,container.playback.player.currentPosition) } }
    override fun onStart() { super.onStart(); container.playback.markForeground(true); if (::model.isInitialized) restoreActive() }
    internal val pictureInPictureActions get() = pip.actions
    internal val pictureInPictureAspectRatio get() = pip.windowAspectRatio
    fun enterLocalVideoPip(): Boolean = pip.enter()
    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode,newConfig)
        if (isInPictureInPictureMode) wasInPip = true
        pip.onModeChanged(isInPictureInPictureMode)
    }
    override fun onStop() {
        // A visible PiP Activity is STARTED/paused. STOP means PiP is hidden/dismissed.
        if (!isChangingConfigurations) {
            if (isFinishing && ::pip.isInitialized) pip.beginWindowClose()
            container.playback.markPictureInPicture(false)
            container.playback.markForeground(false)
            // Release the finishing window's surface before Android destroys it.
            // The application player/queue and any background audio remain owned by the engine.
            if (isFinishing) container.playback.detachFinishingWindow()
        }
        super.onStop()
    }
    override fun finish() {
        if (::pip.isInitialized) {
            // App/notification-driven closure can happen during the PiP entry animation.
            // Retire this window before requesting its destruction, not after callbacks race it.
            pip.beginWindowClose()
            container.playback.markForeground(false)
            container.playback.detachFinishingWindow()
        }
        super.finish()
    }
    override fun onDestroy() {
        if (::pip.isInitialized) pip.release()
        if (isFinishing && !wasInPip && !container.playback.backgroundEnabled) container.playback.close()
        super.onDestroy()
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); restoreActive() }
}
