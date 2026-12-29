package app.hafiz.quran.ui.screens

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import app.hafiz.quran.AppViewModel
import app.hafiz.quran.R
import app.hafiz.quran.domain.ActionType
import app.hafiz.quran.domain.VerseText
import app.hafiz.quran.services.AudioPlayerService
import app.hafiz.quran.services.Reciter
import app.hafiz.quran.ui.ReliefButton
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PlayerScreen(
    surahId: Int,
    viewModel: AppViewModel = viewModel(),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile by viewModel.activeProfile.collectAsState()
    var verses by remember { mutableStateOf<List<VerseText>>(emptyList()) }
    var service by remember { mutableStateOf<AudioPlayerService?>(null) }
    var playing by remember { mutableStateOf(false) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var speed by remember { mutableStateOf(1f) }
    var reciter by remember { mutableStateOf(Reciter.HUSARY) }
    var downloadProgress by remember { mutableStateOf<String?>(null) }

    val intent = remember { Intent(context, AudioPlayerService::class.java) }
    val connection = remember {
        object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                service = (binder as AudioPlayerService.LocalBinder).service()
            }
            override fun onServiceDisconnected(name: ComponentName?) {
                service = null
            }
        }
    }

    LaunchedEffect(Unit) {
        verses = viewModel.repository.surahVerses(surahId)
        context.startService(intent)
        context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
    }
    DisposableEffect(Unit) {
        onDispose { context.unbindService(connection) }
    }

    LaunchedEffect(service, verses) {
        val s = service ?: return@LaunchedEffect
        if (verses.isEmpty()) return@LaunchedEffect
        if (s.playlist.isEmpty()) {
            s.setPlaylist(verses.map { verse ->
                val file = AudioPlayerService.downloadedFile(context, reciter, verse.surah, verse.number)
                MediaItem.fromUri(file?.toURI()?.toString() ?: reciter.url(verse.surah, verse.number))
            })
        }
        s.onVerseChanged = { index -> currentIndex = index }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.player_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = if (verses.isNotEmpty()) "${verses[currentIndex.coerceAtMost(verses.lastIndex)].surah}:${verses[currentIndex.coerceAtMost(verses.lastIndex)].number}" else "",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 16.dp),
        )
        if (verses.isNotEmpty()) {
            Text(
                text = verses[currentIndex.coerceAtMost(verses.lastIndex)].arabic,
                fontFamily = app.hafiz.quran.ui.theme.AmiriQuran,
                fontSize = 24.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReliefButton(
                onClick = {
                    service?.let { s ->
                        if (s.isPlaying()) {
                            s.pause()
                            playing = false
                        } else {
                            s.play()
                            playing = true
                            verses.getOrNull(currentIndex)?.let { verse ->
                                profile?.id?.let { id ->
                                    scope.launch {
                                        viewModel.repository.recordAction(id, verse.key, ActionType.READ_OR_LISTEN)
                                    }
                                }
                            }
                        }
                    }
                },
                text = if (playing) "⏸" else "▶",
                modifier = Modifier.weight(1f),
            )
            ReliefButton(
                onClick = {
                    service?.seekToVerse(currentIndex - 1)
                    currentIndex = (currentIndex - 1).coerceAtLeast(0)
                },
                text = "⏮",
                modifier = Modifier.weight(1f),
            )
            ReliefButton(
                onClick = {
                    service?.seekToVerse(currentIndex + 1)
                    currentIndex = (currentIndex + 1).coerceAtMost((verses.size - 1).coerceAtLeast(0))
                },
                text = "⏭",
                modifier = Modifier.weight(1f),
            )
        }

        Text(
            text = androidx.compose.ui.res.stringResource(R.string.player_speed),
            modifier = Modifier.padding(top = 16.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0.75f, 1f, 1.25f).forEach { value ->
                ReliefButton(
                    onClick = {
                        speed = value
                        service?.setSpeed(value)
                    },
                    text = "${value}×",
                    modifier = Modifier.weight(1f),
                    containerColor = if (speed == value) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (speed == value) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 16.dp)) {
            Reciter.entries.forEach { r ->
                ReliefButton(
                    onClick = {
                        reciter = r
                        service?.setReciter(r, verses.map { it.surah to it.number })
                    },
                    text = androidx.compose.ui.res.stringResource(
                        if (r == Reciter.HUSARY) R.string.player_husary else R.string.player_shuraim,
                    ),
                    modifier = Modifier.weight(1f),
                    containerColor = if (reciter == r) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (reciter == r) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        ReliefButton(
            onClick = {
                scope.launch {
                    downloadProgress = "0%"
                    val total = verses.size
                    var done = 0
                    withContext(Dispatchers.IO) {
                        verses.forEach { verse ->
                            val dir = File(context.filesDir, "audio/${reciter.name}")
                            dir.mkdirs()
                            val target = File(dir, AudioPlayerService.verseFileName(verse.surah, verse.number))
                            if (!target.exists()) {
                                try {
                                    java.net.URL(reciter.url(verse.surah, verse.number)).openStream().use { input ->
                                        target.outputStream().use { output -> input.copyTo(output) }
                                    }
                                } catch (e: Exception) {
                                    target.delete()
                                }
                            }
                            done += 1
                            downloadProgress = "$done/$total"
                        }
                    }
                    downloadProgress = null
                }
            },
            text = androidx.compose.ui.res.stringResource(R.string.player_download),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        )
        downloadProgress?.let { Text(text = it) }
        ReliefButton(
            onClick = {
                scope.launch {
                    withContext(Dispatchers.IO) {
                        File(context.filesDir, "audio/${reciter.name}").deleteRecursively()
                    }
                }
            },
            text = androidx.compose.ui.res.stringResource(R.string.player_delete_download),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.player_offline),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
