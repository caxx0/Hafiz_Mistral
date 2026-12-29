package app.hafiz.quran.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import app.hafiz.quran.R
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

@Composable
fun LottieFileAnimation(
    rawRes: Int,
    modifier: Modifier = Modifier,
    iterations: Int = LottieConstants.IterateForever,
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(rawRes))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = iterations,
    )
    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier,
    )
}

@Composable
fun LottieConfetti(modifier: Modifier = Modifier) {
    LottieFileAnimation(rawRes = R.raw.lottie_confetti, modifier = modifier, iterations = 1)
}

@Composable
fun LottieFireworks(modifier: Modifier = Modifier) {
    LottieFileAnimation(rawRes = R.raw.lottie_fireworks, modifier = modifier)
}
