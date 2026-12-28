package app.hafiz.quran.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import app.hafiz.quran.MainActivity
import app.hafiz.quran.R
import java.io.File

class AudioPlayerService : Service() {
    private val binder = LocalBinder()

    private lateinit var player: ExoPlayer
    private lateinit var mediaSession: MediaSession

    var reciter: Reciter = Reciter.HUSARY
        private set

    var playlist: List<MediaItem> = emptyList()
        private set

    var onVerseChanged: ((Int) -> Unit)? = null

    inner class LocalBinder : Binder() {
        fun service(): AudioPlayerService = this@AudioPlayerService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        player = ExoPlayer.Builder(this).build()
        player.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                updateNotification()
                onVerseChanged?.invoke(player.currentMediaItemIndex)
            }
        })
        mediaSession = MediaSession.Builder(this, player).build()
        createChannel()
    }

    fun setPlaylist(items: List<MediaItem>, startIndex: Int = 0) {
        playlist = items
        player.setMediaItems(items, startIndex, 0L)
        player.prepare()
    }

    fun play() {
        player.play()
        startForeground(NOTIFICATION_ID, buildNotification())
    }

    fun pause() = player.pause()

    fun isPlaying(): Boolean = player.isPlaying

    fun currentVerseIndex(): Int = player.currentMediaItemIndex

    fun seekToVerse(index: Int) {
        if (index in playlist.indices) {
            player.seekTo(index, 0L)
            player.play()
        }
    }

    fun setSpeed(speed: Float) {
        player.setPlaybackParameters(player.playbackParameters.withSpeed(speed))
    }

    fun setReciter(newReciter: Reciter, verses: List<Pair<Int, Int>>) {
        reciter = newReciter
        val items = verses.map { (surah, number) ->
            val file = downloadedFile(this, newReciter, surah, number)
            MediaItem.fromUri(file?.toURI()?.toString() ?: newReciter.url(surah, number))
        }
        val current = player.currentMediaItemIndex.coerceAtLeast(0)
        setPlaylist(items, current)
        if (player.isPlaying) player.play()
    }

    private fun createChannel() {
        val channel = NotificationChannel(CHANNEL_ID, getString(R.string.player_title), NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val intent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(if (reciter == Reciter.HUSARY) R.string.player_husary else R.string.player_shuraim))
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(intent)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, buildNotification())
    }

    override fun onDestroy() {
        mediaSession.release()
        player.release()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "hafiz_audio"
        const val NOTIFICATION_ID = 1001

        fun verseFileName(surah: Int, number: Int): String = "%03d%03d.mp3".format(surah, number)

        fun downloadedFile(context: Context, reciter: Reciter, surah: Int, number: Int): File? {
            val file = File(File(context.filesDir, "audio/${reciter.name}"), verseFileName(surah, number))
            return if (file.exists()) file else null
        }
    }
}

enum class Reciter {
    HUSARY, SHURAIM;

    fun url(surah: Int, number: Int): String {
        val name = "%03d%03d.mp3".format(surah, number)
        return when (this) {
            HUSARY -> "https://mirrors.quranicaudio.com/everyayah/Husary_64kbps/$name"
            SHURAIM -> "https://verses.quran.foundation/Shuraym/mp3/$name"
        }
    }
}
