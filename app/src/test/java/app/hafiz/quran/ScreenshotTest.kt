package app.hafiz.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.hafiz.quran.domain.Guide
import app.hafiz.quran.domain.Stats
import app.hafiz.quran.domain.ThemeId
import app.hafiz.quran.ui.Confetti
import app.hafiz.quran.ui.GoalProgressBar
import app.hafiz.quran.ui.JannahGarden
import app.hafiz.quran.ui.Mascot
import app.hafiz.quran.ui.ReliefButton
import app.hafiz.quran.ui.SectionCard
import app.hafiz.quran.ui.StatCard
import app.hafiz.quran.ui.theme.HafizTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotTest {

    @Test
    fun mascot_fille() {
        captureRoboImage(filePath = "build/screenshots/01-mascotte-fille.png") {
            HafizTheme(ThemeId.LIGHT) {
                Mascot(guide = Guide.GIRL, modifier = Modifier.size(220.dp), celebrating = true)
            }
        }
    }

    @Test
    fun mascot_garcon() {
        captureRoboImage(filePath = "build/screenshots/02-mascotte-garcon.png") {
            HafizTheme(ThemeId.LIGHT) {
                Mascot(guide = Guide.BOY, modifier = Modifier.size(220.dp))
            }
        }
    }

    @Test
    fun jardin_niveau_10() {
        val stats = Stats(
            totalPoints = 1200,
            versesLearned = (1..60).map { "verse-$it" }.toSet(),
            surahsCompleted = setOf(1, 2, 3),
            bestStreak = 12,
        )
        captureRoboImage(filePath = "build/screenshots/03-jardin-niveau-10.png") {
            HafizTheme(ThemeId.LIGHT) {
                JannahGarden(stats = stats, badgesCount = 6, modifier = Modifier.size(411.dp, 240.dp))
            }
        }
    }

    @Test
    fun jardin_debutant() {
        captureRoboImage(filePath = "build/screenshots/04-jardin-debutant.png") {
            HafizTheme(ThemeId.LIGHT) {
                JannahGarden(stats = Stats(), badgesCount = 0, modifier = Modifier.size(411.dp, 240.dp))
            }
        }
    }

    @Test
    fun accueil_header() {
        captureRoboImage(filePath = "build/screenshots/06-accueil-header.png") {
            HafizTheme(ThemeId.LIGHT) {
                Box(
                    modifier = Modifier
                        .size(411.dp, 330.dp)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF58A700), Color(0xFFD7F5C4)),
                            ),
                        )
                        .padding(16.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Bonjour Ali !",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            app.hafiz.quran.ui.PointsChip(320)
                        }
                        Mascot(guide = Guide.GIRL, modifier = Modifier.size(150.dp), celebrating = true)
                    }
                }
            }
        }
    }

    @Test
    fun icone_app() {
        captureRoboImage(filePath = "build/screenshots/07-icone.png") {
            HafizTheme(ThemeId.LIGHT) {
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(48.dp)),
                ) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(R.drawable.ic_launcher_background),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                    )
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    @Test
    fun design_showcase() {
        captureRoboImage(filePath = "build/screenshots/05-design.png") {
            HafizTheme(ThemeId.LIGHT) {
                Column(
                    modifier = Modifier.size(411.dp, 891.dp).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatCard("⭐", "320", "points", Modifier.weight(1f))
                        StatCard("🔥", "7", "Jours d'affilée", Modifier.weight(1f))
                        StatCard("🏆", "4/10", "Niveau", Modifier.weight(1f))
                    }
                    SectionCard {
                        GoalProgressBar(current = 7, goal = 10)
                    }
                    SectionCard {
                        ReliefButton(onClick = {}, text = "📖 Lire")
                        ReliefButton(onClick = {}, text = "🎧 Écouter", modifier = Modifier.padding(top = 8.dp))
                    }
                    Confetti(modifier = Modifier.size(411.dp, 200.dp))
                }
            }
        }
    }
}
