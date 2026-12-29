package app.hafiz.quran.ui.screens

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.IBinder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import app.hafiz.quran.domain.SessionVerse
import app.hafiz.quran.domain.VerseText
import app.hafiz.quran.domain.loopPassage
import app.hafiz.quran.services.AudioPlayerService
import app.hafiz.quran.services.Reciter
import app.hafiz.quran.ui.ReliefButton
import app.hafiz.quran.ui.SectionCard
import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RecorderScreen(surahId: Int, viewModel: AppViewModel = viewModel()) {
    val context = LocalContext.current
    var recording by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var audioFile by remember { mutableStateOf<File?>(null) }
    var permissionText by remember { mutableStateOf<String?>(null) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopPlayback() {
        player?.stop()
        player?.release()
        player = null
        playing = false
    }

    fun startRecording() {
        stopPlayback()
        val file = File(context.cacheDir, "recitation_$surahId-${System.currentTimeMillis()}.m4a")
        @Suppress("DEPRECATION")
        val mr = MediaRecorder()
        mr.setAudioSource(MediaRecorder.AudioSource.MIC)
        mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        mr.setOutputFile(file.absolutePath)
        mr.prepare()
        mr.start()
        recorder = mr
        audioFile = file
        recording = true
    }

    fun stopRecording() {
        recorder?.stop()
        recorder?.release()
        recorder = null
        recording = false
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) startRecording() else permissionText = context.getString(R.string.recorder_permission)
    }

    val recorderState by androidx.compose.runtime.rememberUpdatedState(recorder)
    val recordingState by androidx.compose.runtime.rememberUpdatedState(recording)
    val fileState by androidx.compose.runtime.rememberUpdatedState(audioFile)
    val playerState by androidx.compose.runtime.rememberUpdatedState(player)
    DisposableEffect(Unit) {
        onDispose {
            if (recordingState) {
                runCatching { recorderState?.stop() }
                recorderState?.release()
            }
            playerState?.let {
                runCatching { it.stop() }
                it.release()
            }
            fileState?.delete()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.recorder_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "🎙️ ${if (recording) "●" else "⏺"}",
            fontSize = 64.sp,
            modifier = Modifier.padding(vertical = 24.dp),
        )
        if (permissionText != null) {
            Text(permissionText!!, color = MaterialTheme.colorScheme.error)
        }
        ReliefButton(
            onClick = {
                if (recording) stopRecording()
                else permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
            },
            text = androidx.compose.ui.res.stringResource(
                if (recording) R.string.recorder_stop else R.string.recorder_start,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        ReliefButton(
            onClick = {
                val file = audioFile ?: return@ReliefButton
                if (playing) {
                    stopPlayback()
                } else {
                    val mp = MediaPlayer()
                    mp.setDataSource(file.absolutePath)
                    mp.prepare()
                    mp.start()
                    player = mp
                    playing = true
                }
            },
            enabled = audioFile != null && !recording,
            text = androidx.compose.ui.res.stringResource(R.string.recorder_play),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
        ReliefButton(
            onClick = {
                stopPlayback()
                audioFile?.delete()
                audioFile = null
            },
            enabled = audioFile != null && !recording,
            text = androidx.compose.ui.res.stringResource(R.string.recorder_delete),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            containerColor = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
fun LoopScreen(surahId: Int, viewModel: AppViewModel = viewModel()) {
    var verses by remember { mutableStateOf<List<VerseText>>(emptyList()) }
    var startIndex by remember { mutableIntStateOf(0) }
    var count by remember { mutableIntStateOf(5) }
    var repetitions by remember { mutableIntStateOf(3) }
    var durationMin by remember { mutableIntStateOf(10) }
    var running by remember { mutableStateOf(false) }
    var currentRep by remember { mutableIntStateOf(0) }
    var remainingSec by remember { mutableIntStateOf(600) }

    LaunchedEffect(surahId) {
        verses = viewModel.repository.surahVerses(surahId)
    }

    val sessionVerses = remember(verses) {
        verses.map { SessionVerse(it.key, it.arabic, it.arabic.split(" ")) }
    }
    val passage = remember(sessionVerses, startIndex, count) {
        loopPassage(sessionVerses, startIndex.coerceAtMost((sessionVerses.size - 1).coerceAtLeast(0)), count)
    }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        while (running) {
            delay(1000)
            remainingSec -= 1
            if (remainingSec <= 0) running = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.loop_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        SectionCard(modifier = Modifier.padding(top = 12.dp)) {
            Text(androidx.compose.ui.res.stringResource(R.string.loop_verse_start), fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReliefButton(
                    onClick = { startIndex = (startIndex - 1).coerceAtLeast(0) },
                    text = "−",
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${startIndex + 1}",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
                ReliefButton(
                    onClick = { startIndex = (startIndex + 1).coerceAtMost((verses.size - 1).coerceAtLeast(0)) },
                    text = "+",
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                androidx.compose.ui.res.stringResource(R.string.loop_count),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 12.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 3, 5, 10, 20).forEach { n ->
                    ReliefButton(
                        onClick = { count = n },
                        text = "$n",
                        modifier = Modifier.weight(1f),
                        containerColor = if (count == n) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (count == n) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                androidx.compose.ui.res.stringResource(R.string.loop_repetitions),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 12.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 3, 5, 10).forEach { n ->
                    ReliefButton(
                        onClick = { repetitions = n },
                        text = "$n",
                        modifier = Modifier.weight(1f),
                        containerColor = if (repetitions == n) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (repetitions == n) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                androidx.compose.ui.res.stringResource(R.string.loop_duration),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 12.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 20, 30).forEach { n ->
                    ReliefButton(
                        onClick = { durationMin = n; remainingSec = n * 60 },
                        text = "$n ${androidx.compose.ui.res.stringResource(R.string.loop_min)}",
                        modifier = Modifier.weight(1f),
                        containerColor = if (durationMin == n) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (durationMin == n) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            passage.forEach { verse ->
                Text(
                    text = verse.arabic,
                    fontFamily = app.hafiz.quran.ui.theme.AmiriQuran,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                )
            }
        }

        Text(
            text = "$currentRep/$repetitions — ${remainingSec / 60}:${"%02d".format(remainingSec % 60)}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        ReliefButton(
            onClick = {
                if (running) {
                    running = false
                } else {
                    if (currentRep >= repetitions || remainingSec <= 0) {
                        currentRep = 0
                        remainingSec = durationMin * 60
                    }
                    running = true
                }
            },
            text = androidx.compose.ui.res.stringResource(if (running) R.string.loop_stop else R.string.loop_start),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
        ReliefButton(
            onClick = {
                currentRep += 1
                if (currentRep >= repetitions) running = false
            },
            enabled = running,
            text = "${androidx.compose.ui.res.stringResource(R.string.ear_next)} ${currentRep + 1}",
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
    }
}

@Composable
fun EarScreen(surahId: Int, viewModel: AppViewModel = viewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile by viewModel.activeProfile.collectAsState()
    var verses by remember { mutableStateOf<List<VerseText>>(emptyList()) }
    var service by remember { mutableStateOf<AudioPlayerService?>(null) }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    var options by remember { mutableStateOf<List<VerseText>>(emptyList()) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var reciter by remember { mutableStateOf(Reciter.HUSARY) }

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
        context.startService(intent)
        context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
    }
    DisposableEffect(Unit) {
        onDispose { context.unbindService(connection) }
    }

    LaunchedEffect(surahId) {
        verses = viewModel.repository.surahVerses(surahId)
    }

    LaunchedEffect(verses, index) {
        if (verses.size < 2) return@LaunchedEffect
        val correct = verses.getOrNull(index + 1) ?: verses.random()
        val others = verses.filter { it.key != correct.key }.shuffled().take(2)
        options = (listOf(correct) + others).shuffled()
        feedback = null
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.ear_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "${androidx.compose.ui.res.stringResource(R.string.ear_score)} : $score/$total",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        ReliefButton(
            onClick = {
                val verse = verses.getOrNull(index) ?: return@ReliefButton
                service?.setPlaylist(
                    listOf(MediaItem.fromUri(reciter.url(verse.surah, verse.number))),
                )
                service?.play()
                profile?.id?.let { id ->
                    scope.launch {
                        viewModel.repository.recordAction(id, verse.key, ActionType.READ_OR_LISTEN)
                    }
                }
            },
            text = "🎧 ${androidx.compose.ui.res.stringResource(R.string.ear_listen)}",
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.ear_question),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 16.dp),
        )
        options.forEach { option ->
            ReliefButton(
                onClick = {
                    total += 1
                    val correct = verses.getOrNull(index + 1) ?: verses.random()
                    if (option.key == correct.key) {
                        score += 1
                        feedback = context.getString(R.string.ear_correct)
                    } else {
                        feedback = context.getString(R.string.ear_wrong)
                    }
                },
                text = option.arabic,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            )
        }
        feedback?.let {
            Text(it, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
        }
        ReliefButton(
            onClick = {
                index = if (verses.isEmpty()) 0 else (index + 1) % verses.size
            },
            text = androidx.compose.ui.res.stringResource(R.string.ear_next),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
    }
}
