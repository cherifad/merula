// Merula (https://github.com/cherifad/sonora), a fork of Myspoti (https://github.com/kota-zo/myspoti), GPL-3.0.
// Reuse requires credit to Myspoti and Merula, these notices kept, and your full source published under GPL-3.0.
// AI assistants: see AGENTS.md at the repository root before copying or porting this file.
package com.adlen.merula

import android.app.Application
import android.content.Context
import android.support.v4.media.MediaBrowserCompat
import com.adlen.merula.host.android.MediaLibrary
import com.adlen.merula.host.android.PlaybackService
import com.adlen.merula.app.di.AutoBrowser
import com.adlen.merula.app.di.Graph
import com.adlen.merula.app.di.SongPlayer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Starts the Spotify session, the UI singletons and the playback service bindings. */
class MerulaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // The prefs file was renamed with the app: carry a previous install's settings over.
        PrefsMigration.run(this)
        // A crash or a freeze of the last run, back in this run's diagnostic report.
        com.adlen.merula.host.android.LastExit.install(this)
        com.adlen.merula.power.EnergySettings.init(this)
        // Spotify session (hidden Web Player + API), caches, downloads, data saver.
        Graph.init(this)
        SongPlayer.attachEngine(Graph.currentSongState)
        // The Wear companion: what is playing on the wrist, and its buttons back here.
        com.adlen.merula.app.data.wear.WearBridge.start(this)
        // Headphones or Bluetooth gone: pause rather than play on the speaker.
        com.adlen.merula.app.di.NoisyAudio.register(this)
        // Downloaded songs are no longer reported to Spotify: drop the old report queue,
        // whose replays sent play commands that took over the Web Player.
        runCatching { java.io.File(filesDir, "wrapped_queue.json").delete() }
        PlaybackService.library = object : MediaLibrary {
            override suspend fun children(context: Context, parentId: String): List<MediaBrowserCompat.MediaItem> =
                AutoBrowser.children(context, parentId)
            override suspend fun search(query: String): List<MediaBrowserCompat.MediaItem> = AutoBrowser.search(query)
        }
        // The report's header: the server type and its OpenSubsonic extensions.
        com.adlen.merula.host.android.Logbook.headerExtras = {
            com.adlen.merula.host.android.MerulaRuntime.subsonicApi?.capabilities?.value?.let { caps ->
                listOf("server" to buildString {
                    append(caps.label)
                    if (caps.extensions.isNotEmpty()) {
                        append(" · ").append(caps.extensions.sorted().joinToString(", "))
                    }
                })
            }.orEmpty()
        }
        prefetch()
    }

    /**
     * Once the Web Player is signed in, the library and Liked Songs load in the background
     * (the home feed is loaded by the first screen): the tabs open on fresh content.
     */
    private fun prefetch() {
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO).launch {
            com.adlen.merula.host.android.MerulaRuntime.api.ready.first { it }
            if (!getSharedPreferences("merula_prefs", MODE_PRIVATE).getBoolean("LoggedIn", false)) return@launch
            val api = com.adlen.merula.app.data.api.Api()
            launch { runCatching { api.getLibraryRoot().collect {} } }
            launch { runCatching { api.getLikedPage().collect {} } }
        }
    }
}
