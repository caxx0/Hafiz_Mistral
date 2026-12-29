package app.hafiz.quran.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.hafiz.quran.AppViewModel
import app.hafiz.quran.R
import app.hafiz.quran.domain.MemorizationSession
import app.hafiz.quran.domain.ReviewRating
import app.hafiz.quran.domain.SessionStep
import app.hafiz.quran.domain.SessionVerse
import app.hafiz.quran.domain.VerseText
import app.hafiz.quran.ui.Mascot
import app.hafiz.quran.ui.ReliefButton
import java.time.LocalDate
import kotlin.random.Random
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemorizationScreen(
    surahId: Int,
    onBack: () -> Unit,
    viewModel: AppViewModel = viewModel(),
) {
    val profile by viewModel.activeProfile.collectAsState()
    val scope = rememberCoroutineScope()
    var session by remember { mutableStateOf<MemorizationSession?>(null) }
    var sessionVerses by remember { mutableStateOf<List<SessionVerse>>(emptyList()) }
    var tick by remember { mutableIntStateOf(0) }
    var length by remember { mutableIntStateOf(3) }
    var chooseOptions by remember { mutableStateOf<List<Pair<String, Boolean>>>(emptyList()) }
    var shuffledWords by remember { mutableStateOf<List<String>>(emptyList()) }
    var answer by remember { mutableStateOf<List<Pair<Int, String>>>(emptyList()) }

    LaunchedEffect(surahId) {
        val verses = viewModel.repository.surahVerses(surahId)
        sessionVerses = verses.map { v ->
            SessionVerse(v.key, v.arabic, v.arabic.split(" ").filter { it.isNotBlank() })
        }
    }

    fun startSession() {
        val selected = sessionVerses.take(length.coerceAtMost(sessionVerses.size))
        session = MemorizationSession(selected, Random.Default)
        tick += 1
    }

    val current = session
    if (current == null) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = androidx.compose.ui.res.stringResource(R.string.memorize_session_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            listOf(1, 3, 5, 10, 20).forEach { n ->
                ReliefButton(
                    onClick = { length = n; startSession() },
                    text = "$n",
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                )
            }
        }
        return
    }

    if (current.step == SessionStep.DONE) {
        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
            app.hafiz.quran.ui.LottieConfetti(modifier = Modifier.fillMaxSize())
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
            Mascot(
                guide = profile?.guide ?: app.hafiz.quran.domain.Guide.GIRL,
                modifier = Modifier.size(160.dp),
                celebrating = true,
            )
            Text(
                text = androidx.compose.ui.res.stringResource(R.string.memorize_done),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 16.dp),
            )
            Text(text = androidx.compose.ui.res.stringResource(R.string.memorize_done_message))
                ReliefButton(
                    onClick = onBack,
                    text = androidx.compose.ui.res.stringResource(R.string.common_back),
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                )
            }
        }
        return
    }

    val verse = current.currentVerse
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "${androidx.compose.ui.res.stringResource(R.string.memorize_session_title)} — ${current.currentIndex + 1}/${sessionVerses.take(length).size}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        when (current.step) {
            SessionStep.LISTEN -> {
                Text(
                    text = verse.arabic,
                    fontFamily = app.hafiz.quran.ui.theme.AmiriQuran,
                    fontSize = 26.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
                Text(androidx.compose.ui.res.stringResource(R.string.memorize_listen))
                ReliefButton(
                    onClick = { current.listenDone(); tick += 1 },
                    text = androidx.compose.ui.res.stringResource(R.string.onboarding_next),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                )
            }
            SessionStep.HIDDEN_WORDS -> {
                Text(androidx.compose.ui.res.stringResource(R.string.memorize_hidden))
                val hidden = current.hiddenWordIndices()
                val words = verse.words.mapIndexed { index, word ->
                    if (index in hidden) "____" else word
                }
                Text(
                    text = words.joinToString(" "),
                    fontFamily = app.hafiz.quran.ui.theme.AmiriQuran,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
                ReliefButton(
                    onClick = { current.hiddenStageDone(); tick += 1 },
                    text = androidx.compose.ui.res.stringResource(R.string.onboarding_next),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                )
            }
            SessionStep.CHOOSE_NEXT -> {
                Text(androidx.compose.ui.res.stringResource(R.string.memorize_choose_next))
                if (chooseOptions.isEmpty()) {
                    val correctVerse = sessionVerses.getOrNull(current.currentIndex + 1)
                        ?: sessionVerses.random()
                    val others = sessionVerses.filter { it.key != correctVerse.key }.shuffled().take(2)
                    chooseOptions = (listOf(correctVerse) + others).shuffled().map { it.arabic to (it.key == correctVerse.key) }
                }
                chooseOptions.forEach { (text, correct) ->
                    ReliefButton(
                        onClick = {
                            current.chooseNextDone(correct)
                            chooseOptions = emptyList()
                            tick += 1
                        },
                        text = text,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    )
                }
            }
            SessionStep.ORDER_WORDS -> {
                Text(androidx.compose.ui.res.stringResource(R.string.memorize_order))
                if (shuffledWords.isEmpty()) {
                    shuffledWords = verse.words.shuffled()
                    answer = emptyList()
                }
                Text(
                    text = answer.joinToString(" ") { it.second }.ifBlank { "…" },
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
                val used = answer.map { it.first }.toSet()
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    shuffledWords.mapIndexed { index, word -> index to word }
                        .filter { (index, _) -> index !in used }
                        .forEach { (index, word) ->
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { answer = answer + (index to word) },
                            ) {
                                Text(word, modifier = Modifier.padding(8.dp))
                            }
                        }
                }
                ReliefButton(
                    onClick = {
                        val correct = answer.map { it.second } == verse.words
                        current.orderWordsDone(correct)
                        shuffledWords = emptyList()
                        answer = emptyList()
                        tick += 1
                    },
                    enabled = answer.size == verse.words.size,
                    text = androidx.compose.ui.res.stringResource(R.string.common_save),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                )
            }
            SessionStep.RECITE -> {
                Text(androidx.compose.ui.res.stringResource(R.string.memorize_recite))
                Text(verse.arabic, fontFamily = app.hafiz.quran.ui.theme.AmiriQuran, fontSize = 24.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 16.dp))
                ReliefButton(
                    onClick = { current.reciteDone(); tick += 1 },
                    text = androidx.compose.ui.res.stringResource(R.string.memorize_recite),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                )
            }
            SessionStep.EVALUATE -> {
                Text(androidx.compose.ui.res.stringResource(R.string.memorize_evaluate))
                fun evaluateAndSave(rating: ReviewRating) {
                    val card = current.evaluate(rating, LocalDate.now())
                    val profileId = profile?.id
                    if (profileId != null) {
                        scope.launch {
                            viewModel.repository.rateReview(profileId, card, rating)
                            if (rating == ReviewRating.KNOWS) {
                                viewModel.repository.recordAction(
                                    profileId,
                                    card.verseKey,
                                    app.hafiz.quran.domain.ActionType.LEARN,
                                )
                            }
                        }
                    }
                    tick += 1
                }
                ReliefButton(
                    onClick = { evaluateAndSave(ReviewRating.AGAIN) },
                    text = androidx.compose.ui.res.stringResource(R.string.rating_again),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                )
                ReliefButton(
                    onClick = { evaluateAndSave(ReviewRating.HESITANT) },
                    text = androidx.compose.ui.res.stringResource(R.string.rating_hesitant),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
                ReliefButton(
                    onClick = { evaluateAndSave(ReviewRating.KNOWS) },
                    enabled = current.canEvaluateKnows(),
                    text = androidx.compose.ui.res.stringResource(R.string.rating_knows),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }
            SessionStep.DONE -> Unit
        }
    }
}
