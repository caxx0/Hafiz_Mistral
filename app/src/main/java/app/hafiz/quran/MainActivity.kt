package app.hafiz.quran

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.Lifecycle.Event
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.hafiz.quran.domain.ThemeId
import app.hafiz.quran.services.ReminderScheduler
import app.hafiz.quran.ui.BottomNavBar
import app.hafiz.quran.ui.theme.HafizTheme
import app.hafiz.quran.ui.screens.EarScreen
import app.hafiz.quran.ui.screens.FamilyScreen
import app.hafiz.quran.ui.screens.HomeScreen
import app.hafiz.quran.ui.screens.LoopScreen
import app.hafiz.quran.ui.screens.MemorizationScreen
import app.hafiz.quran.ui.screens.PlayerScreen
import app.hafiz.quran.ui.screens.ProfilesScreen
import app.hafiz.quran.ui.screens.ProgressScreen
import app.hafiz.quran.ui.screens.RecorderScreen
import app.hafiz.quran.ui.screens.ReaderScreen
import app.hafiz.quran.ui.screens.SettingsScreen
import app.hafiz.quran.ui.screens.SurahListScreen
import app.hafiz.quran.widgets.refreshWidgets
import kotlinx.coroutines.flow.first

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HafizRoot()
        }
    }
}

@Composable
fun HafizRoot(viewModel: AppViewModel = viewModel()) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val navController = rememberNavController()
    val profile by viewModel.activeProfile.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    var backgroundSince by remember { mutableLongStateOf(0L) }
    val currentRoute by navController.currentBackStackEntryAsState()
    val route = currentRoute?.destination?.route
    val topLevelRoutes = setOf("home", "surahs", "progress", "family", "settings")

    LaunchedEffect(Unit) {
        viewModel.repository.ensureDataLoaded()
        ReminderScheduler.schedule(context, viewModel.settings.reminderTime.first())
        refreshWidgets(context)
    }

    LaunchedEffect(profile?.language) {
        val language = profile?.language ?: return@LaunchedEffect
        val desired = LocaleListCompat.forLanguageTags(language.tag)
        if (AppCompatDelegate.getApplicationLocales() != desired) {
            AppCompatDelegate.setApplicationLocales(desired)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Event.ON_PAUSE -> backgroundSince = System.currentTimeMillis()
                Event.ON_RESUME -> {
                    refreshWidgets(context)
                    val current = viewModel.activeProfile.value
                    if (current?.pinHash != null && backgroundSince > 0 &&
                        System.currentTimeMillis() - backgroundSince >= 60_000L
                    ) {
                        viewModel.selectProfile(null)
                        navController.navigate("profiles") { popUpTo(0) }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    HafizTheme(theme = profile?.theme ?: ThemeId.SYSTEM) {
        Scaffold(
            bottomBar = {
                if (route in topLevelRoutes) {
                    BottomNavBar(
                        currentRoute = route ?: "home",
                        onNavigate = { target ->
                            navController.navigate(target) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "profiles",
                modifier = Modifier.padding(innerPadding),
            ) {
                composable("profiles") {
                    ProfilesScreen(
                        onSelected = { navController.navigate("home") { popUpTo("profiles") { inclusive = true } } },
                        onOnboarding = { },
                        viewModel = viewModel,
                    )
                }
                composable("home") {
                    HomeScreen(
                        onRead = { navController.navigate("surahs") },
                        onListen = { navController.navigate("surahs") },
                        onMemorize = { navController.navigate("surahs") },
                        onProgress = { navController.navigate("progress") },
                        viewModel = viewModel,
                    )
                }
                composable("surahs") {
                    SurahListScreen(
                        onSurah = { navController.navigate("reader/$it") },
                        onJuz = { navController.navigate("juz/$it") },
                        viewModel = viewModel,
                    )
                }
                composable("reader/{surahId}") { entry ->
                    val surahId = entry.arguments?.getString("surahId")?.toInt() ?: 1
                    ReaderScreen(
                        surahId = surahId,
                        onListen = { navController.navigate("player/$surahId") },
                        onMemorize = { navController.navigate("memorize/$surahId") },
                        onRecord = { navController.navigate("recorder/$surahId") },
                        onLoop = { navController.navigate("loop/$surahId") },
                        onEar = { navController.navigate("ear/$surahId") },
                        viewModel = viewModel,
                    )
                }
                composable("juz/{juz}") { entry ->
                    val juz = entry.arguments?.getString("juz")?.toInt() ?: 1
                    ReaderScreen(
                        juz = juz,
                        onListen = { navController.navigate("surahs") },
                        onMemorize = { navController.navigate("surahs") },
                        viewModel = viewModel,
                    )
                }
                composable("player/{surahId}") { entry ->
                    val surahId = entry.arguments?.getString("surahId")?.toInt() ?: 1
                    PlayerScreen(surahId = surahId, viewModel = viewModel)
                }
                composable("memorize/{surahId}") { entry ->
                    val surahId = entry.arguments?.getString("surahId")?.toInt() ?: 1
                    MemorizationScreen(
                        surahId = surahId,
                        onBack = { navController.popBackStack() },
                        viewModel = viewModel,
                    )
                }
                composable("recorder/{surahId}") { entry ->
                    val surahId = entry.arguments?.getString("surahId")?.toInt() ?: 1
                    RecorderScreen(surahId = surahId, viewModel = viewModel)
                }
                composable("loop/{surahId}") { entry ->
                    val surahId = entry.arguments?.getString("surahId")?.toInt() ?: 1
                    LoopScreen(surahId = surahId, viewModel = viewModel)
                }
                composable("ear/{surahId}") { entry ->
                    val surahId = entry.arguments?.getString("surahId")?.toInt() ?: 1
                    EarScreen(surahId = surahId, viewModel = viewModel)
                }
                composable("progress") { ProgressScreen(viewModel = viewModel) }
                composable("family") { FamilyScreen(viewModel = viewModel) }
                composable("settings") { SettingsScreen(viewModel = viewModel) }
            }
        }
    }
}
