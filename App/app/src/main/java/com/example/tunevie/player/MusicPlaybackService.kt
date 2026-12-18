package com.example.tunevie.player

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer
import com.example.tunevie.data.remote.LocalSong
import java.io.File
import androidx.media3.common.Player
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class MusicPlaybackService : MediaSessionService() {

    private lateinit var player: ExoPlayer

    private lateinit var mediaSession: MediaSession

    override fun onCreate()
    {
        super.onCreate()
        player =
            ExoPlayer.Builder(this)
                .setHandleAudioBecomingNoisy(true)
                .build()

        mediaSession = MediaSession.Builder(this, player).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession
    {
        return mediaSession
    }

    override fun onDestroy()
    {
        mediaSession.release()

        player.release()

        super.onDestroy()
    }
}