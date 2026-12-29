package app.hafiz.quran.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import app.hafiz.quran.domain.ActionType
import app.hafiz.quran.domain.AppLanguage
import app.hafiz.quran.domain.Surah
import app.hafiz.quran.domain.VerseText
import kotlinx.coroutines.launch

@Composable
fun SurahListScreen(
    onSurah: (Int) -> Unit,
    onJuz: (Int) -> Unit,
    viewModel: AppViewModel = viewModel(),
) {
    var surahs by remember { mutableStateOf<List<Surah>>(emptyList()) }
    var tab by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        surahs = viewModel.repository.surahs()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.Button(onClick = { tab = 0 }, modifier = Modifier.weight(1f)) {
                Text(androidx.compose.ui.res.stringResource(R.string.surahs_title))
            }
            androidx.compose.material3.Button(onClick = { tab = 1 }, modifier = Modifier.weight(1f)) {
                Text(androidx.compose.ui.res.stringResource(R.string.surahs_juz))
            }
        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            if (tab == 0) {
                items(surahs) { surah ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                            .clickable { onSurah(surah.id) },
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = "${surah.id}",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Column(modifier = Modifier.padding(horizontal = 12.dp).weight(1f)) {
                                Text(surah.name, fontWeight = FontWeight.Bold)
                                Text("${surah.versesCount} ${androidx.compose.ui.res.stringResource(R.string.reader_verses)}")
                            }
                            Text(surah.nameAr, fontSize = 22.sp)
                        }
                    }
                }
            } else {
                items(30) { index ->
                    val juz = index + 1
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                            .clickable { onJuz(juz) },
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            text = "${androidx.compose.ui.res.stringResource(R.string.surahs_juz)} $juz",
                            modifier = Modifier.padding(16.dp),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReaderScreen(
    surahId: Int? = null,
    juz: Int? = null,
    onListen: () -> Unit,
    onMemorize: () -> Unit,
    onRecord: () -> Unit = {},
    onLoop: () -> Unit = {},
    onEar: () -> Unit = {},
    viewModel: AppViewModel = viewModel(),
) {
    val profile by viewModel.activeProfile.collectAsState()
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    var verses by remember { mutableStateOf<List<VerseText>>(emptyList()) }
    var title by remember { mutableStateOf("") }
    var showTranslation by remember { mutableStateOf(true) }
    var showTranslit by remember { mutableStateOf(false) }
    var textScale by remember { mutableFloatStateOf(1f) }
    var bookmarks by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(surahId, juz) {
        verses = if (surahId != null) {
            viewModel.repository.surahVerses(surahId)
        } else {
            viewModel.repository.versesInJuz(juz ?: 1)
        }
        title = surahId?.let { id ->
            viewModel.repository.surahs().firstOrNull { it.id == id }?.name ?: ""
        } ?: "${context.getString(R.string.surahs_juz)} $juz"
        profile?.id?.let { bookmarks = viewModel.repository.bookmarks(it).toSet() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(androidx.compose.ui.res.stringResource(R.string.reader_translation))
                Switch(checked = showTranslation, onCheckedChange = { showTranslation = it })
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(androidx.compose.ui.res.stringResource(R.string.reader_transliteration))
                Switch(checked = showTranslit, onCheckedChange = { showTranslit = it })
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("A", fontSize = 14.sp)
            androidx.compose.material3.Slider(
                value = textScale,
                onValueChange = { textScale = it },
                valueRange = 0.85f..1.40f,
                modifier = Modifier.weight(1f),
            )
            Text("A", fontSize = 26.sp)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(verses) { verse ->
                VerseCard(
                    verse = verse,
                    textScale = textScale,
                    showTranslation = showTranslation,
                    showTranslit = showTranslit,
                    language = profile?.language ?: AppLanguage.FR,
                    bookmarked = verse.key in bookmarks,
                    onBookmark = {
                        profile?.id?.let { id ->
                            scope.launch {
                                viewModel.repository.toggleBookmark(id, verse.key)
                                bookmarks = viewModel.repository.bookmarks(id).toSet()
                            }
                        }
                    },
                    onRead = {
                        profile?.id?.let { id ->
                            scope.launch {
                                viewModel.repository.recordAction(id, verse.key, ActionType.READ_OR_LISTEN)
                            }
                        }
                    },
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.Button(onClick = onListen, modifier = Modifier.weight(1f)) {
                Text(androidx.compose.ui.res.stringResource(R.string.reader_listen))
            }
            androidx.compose.material3.Button(onClick = onMemorize, modifier = Modifier.weight(1f)) {
                Text(androidx.compose.ui.res.stringResource(R.string.reader_memorize))
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            app.hafiz.quran.ui.ReliefButton(
                onClick = onRecord,
                text = "🎙️ ${androidx.compose.ui.res.stringResource(R.string.reader_record)}",
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            app.hafiz.quran.ui.ReliefButton(
                onClick = onLoop,
                text = "🔁 ${androidx.compose.ui.res.stringResource(R.string.memorize_loop)}",
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            app.hafiz.quran.ui.ReliefButton(
                onClick = onEar,
                text = "👂 ${androidx.compose.ui.res.stringResource(R.string.memorize_ear)}",
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun VerseCard(
    verse: VerseText,
    textScale: Float,
    showTranslation: Boolean,
    showTranslit: Boolean,
    language: AppLanguage,
    bookmarked: Boolean,
    onBookmark: () -> Unit,
    onRead: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().clickable { onRead() },
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${verse.surah}:${verse.number}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
                androidx.compose.material3.Icon(
                    painter = androidx.compose.ui.res.painterResource(R.drawable.ic_bookmark),
                    contentDescription = null,
                    tint = if (bookmarked) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp).clickable { onBookmark() },
                )
            }
            Text(
                text = verse.arabic,
                fontFamily = app.hafiz.quran.ui.theme.AmiriQuran,
                fontSize = (28 * textScale).sp,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            )
            if (showTranslit) {
                Text(text = verse.transliteration, fontSize = 14.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
            }
            if (showTranslation) {
                language.let { lang ->
                    verse.translations[lang]?.let { translation ->
                        Text(
                            text = translation,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }
        }
    }
}
