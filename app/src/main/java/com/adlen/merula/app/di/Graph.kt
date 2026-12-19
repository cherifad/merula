package com.adlen.merula.app.di

import android.app.Application
import com.adlen.merula.host.android.MerulaRuntime
import com.adlen.merula.subsonic.SubsonicConfig
import com.adlen.merula.subsonic.SubsonicSettings
import com.adlen.merula.app.data.api.Api
import com.adlen.merula.app.ui.repository.AppRepository

/** Manual replacement for Spotui's Hilt graph: app-wide singletons. */
object Graph {
    lateinit var app: Application
        private set

    fun init(application: Application) {
        app = application
        // The data saver first: on a metered network with it on, nothing may go out, not even the page.
        com.adlen.merula.app.data.DataSaver.init(application)
        // The Subsonic backend (porting spike): no Web Player, no Spotify session.
        // The setup screen replaces the placeholder on first run.
        val subsonic = SubsonicSettings.load(application)
        MerulaRuntime.startSubsonic(
            application,
            subsonic ?: SubsonicConfig("http://127.0.0.1/", "", ""),
        )
        // The streaming quality the user chose, set on the player at every page load.
        com.adlen.merula.app.data.preferences.applyStreamingQuality(application)
        // The crossfade length (0 = off), in the player from the first song on.
        com.adlen.merula.app.data.preferences.applyCrossfade(com.adlen.merula.app.data.preferences.getCrossfadeSeconds(application))
        com.adlen.merula.app.data.local.ListenHistory.init(application)
        // Downloaded songs (private storage), and the downloads left unfinished last time.
        // Supporter thank-yous (accent colour) before any screen draws.
        com.adlen.merula.app.data.api.SupportReminder.init(application)
        com.adlen.merula.app.data.upload.LocalUploadIndex.init(application)
        com.adlen.merula.app.data.offline.OfflineStore.init(application)
        com.adlen.merula.app.data.offline.OfflineMode.init(application)
        com.adlen.merula.app.data.offline.OfflineCollections.init(application)
        SongPlayer.startLibraryOutbox(application)
        com.adlen.merula.app.data.offline.OfflineCollections.refreshAll(application)
        com.adlen.merula.app.data.local.LocalPlaylists.init(application)
        com.adlen.merula.app.data.local.LibraryOrder.init(application)
        runCatching { com.adlen.merula.app.data.DataSaverGlide.install(application) }
        com.adlen.merula.app.data.offline.OfflineDownloader.resumePending()
        // Episodes have their own queue and their own file: resumed the same way.
        com.adlen.merula.app.data.offline.PodcastDownloader.resumePending()
    }

    val api: Api by lazy { Api(app) }
    val repository: AppRepository by lazy { AppRepository(api) }
    val currentSongState: CurrentSongState by lazy { CurrentSongState() }
}
