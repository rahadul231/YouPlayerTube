package com.youplayertube.app

import android.os.Bundle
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
    private lateinit var model: AppViewModel
    private lateinit var session: LocalPlaybackViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        session=ViewModelProvider(this,viewModelFactory { initializer { LocalPlaybackViewModel(applicationContext) } })[LocalPlaybackViewModel::class.java]
        model=ViewModelProvider(this,viewModelFactory { initializer {
            AppViewModel(createSavedStateHandle(),container.library,container.preferences,container.importer)
        } })[AppViewModel::class.java]
        restoreActive()
        setContent { YouPlayerTubeApp(model,session) }
    }
    private fun restoreActive() { container.playback.record?.let { model.attachPlayback(it,container.playback.player.currentPosition) } }
    override fun onStart() { super.onStart(); container.playback.markForeground(true); if (::model.isInitialized) restoreActive() }
    override fun onStop() { if (!isChangingConfigurations) container.playback.markForeground(false); super.onStop() }
    override fun onDestroy() {
        if (isFinishing && !container.playback.backgroundEnabled) container.playback.close()
        super.onDestroy()
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); restoreActive() }
}
