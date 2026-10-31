package app.viora.mobile.playback

import android.content.Intent
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class VioraPlaybackService : MediaSessionService() {
    private lateinit var player: ExoPlayer
    private lateinit var session: MediaSession

    override fun onCreate() {
        super.onCreate()
        player = ExoPlayer.Builder(this).build()
        session = MediaSession.Builder(this, player).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession = session

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY -> {
                val uri = intent.getStringExtra(EXTRA_URI)?.let(Uri::parse)
                if (uri != null) {
                    val metadata = MediaMetadata.Builder()
                        .setTitle(intent.getStringExtra(EXTRA_TITLE) ?: "Unknown track")
                        .setArtist(intent.getStringExtra(EXTRA_ARTIST) ?: "")
                        .build()
                    player.setMediaItem(MediaItem.Builder().setUri(uri).setMediaMetadata(metadata).build())
                    player.prepare()
                    player.play()
                }
            }
            ACTION_PAUSE -> player.pause()
            ACTION_RESUME -> player.play()
            ACTION_STOP -> { player.stop(); player.clearMediaItems() }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onDestroy() {
        session.release()
        player.release()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "app.viora.mobile.PLAY"
        const val ACTION_PAUSE = "app.viora.mobile.PAUSE"
        const val ACTION_RESUME = "app.viora.mobile.RESUME"
        const val ACTION_STOP = "app.viora.mobile.STOP"
        const val EXTRA_URI = "uri"
        const val EXTRA_TITLE = "title"
        const val EXTRA_ARTIST = "artist"
    }
}
