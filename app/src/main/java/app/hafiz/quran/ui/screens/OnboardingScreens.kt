package app.hafiz.quran.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.hafiz.quran.AppViewModel
import app.hafiz.quran.domain.AppLanguage
import app.hafiz.quran.domain.Guide
import app.hafiz.quran.domain.Profile
import app.hafiz.quran.domain.Pin
import app.hafiz.quran.domain.isValidPin
import app.hafiz.quran.ui.Mascot
import app.hafiz.quran.ui.ReliefButton
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope

@Composable
fun OnboardingScreen(onDone: (Long) -> Unit, viewModel: AppViewModel = viewModel()) {
    var step by remember { mutableStateOf(0) }
    var language by remember { mutableStateOf(AppLanguage.FR) }
    var guide by remember { mutableStateOf(Guide.GIRL) }
    var firstName by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Mascot(
            guide = guide,
            modifier = Modifier.size(160.dp),
            celebrating = step == 2 && firstName.isNotBlank(),
        )
        when (step) {
            0 -> {
                Text(
                    text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.onboarding_language_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
                AppLanguage.entries.forEach { lang ->
                    ReliefButton(
                        onClick = { language = lang },
                        text = lang.name.lowercase().replaceFirstChar { it.uppercase() },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        containerColor = if (language == lang) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (language == lang) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ReliefButton(
                    onClick = { step = 1 },
                    text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.onboarding_next),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                )
            }
            1 -> {
                Text(
                    text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.onboarding_guide_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
                Guide.entries.forEach { g ->
                    ReliefButton(
                        onClick = { guide = g },
                        text = androidx.compose.ui.res.stringResource(
                            if (g == Guide.GIRL) app.hafiz.quran.R.string.guide_girl
                            else app.hafiz.quran.R.string.guide_boy,
                        ),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        containerColor = if (guide == g) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (guide == g) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ReliefButton(
                    onClick = { step = 2 },
                    text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.onboarding_next),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                )
            }
            else -> {
                Text(
                    text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.onboarding_name_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text(androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.profiles_name_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                ReliefButton(
                    onClick = {
                        scope.launch {
                            val id = viewModel.repository.createProfile(
                                firstName = firstName.trim(),
                                guide = guide,
                                language = language,
                                theme = app.hafiz.quran.domain.ThemeId.SYSTEM,
                                pin = null,
                            )
                            viewModel.selectProfile(id)
                            onDone(id)
                        }
                    },
                    enabled = firstName.isNotBlank(),
                    text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.onboarding_start),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                )
            }
        }
    }
}

@Composable
fun ProfilesScreen(
    onSelected: (Long) -> Unit,
    onOnboarding: () -> Unit,
    viewModel: AppViewModel = viewModel(),
) {
    val profiles by viewModel.profiles.collectAsState()
    val scope = rememberCoroutineScope()
    var creating by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var guide by remember { mutableStateOf(Guide.GIRL) }
    var pin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var pendingProfile by remember { mutableStateOf<Profile?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (creating) {
            Text(
                text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.profiles_add),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.profiles_name_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = pin,
                onValueChange = { if (it.length <= 4) pin = it },
                label = { Text(androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.profiles_pin_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                singleLine = true,
            )
            RowOptionsGuide(guide) { guide = it }
            ReliefButton(
                onClick = {
                    scope.launch {
                        val id = viewModel.repository.createProfile(
                            firstName = name.trim(),
                            guide = guide,
                            language = AppLanguage.FR,
                            theme = app.hafiz.quran.domain.ThemeId.SYSTEM,
                            pin = pin.takeIf { isValidPin(it) },
                        )
                        viewModel.selectProfile(id)
                        onSelected(id)
                    }
                },
                enabled = name.isNotBlank() && (pin.isEmpty() || isValidPin(pin)),
                text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.profiles_create),
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            )
            ReliefButton(
                onClick = { creating = false },
                text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.common_cancel),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else if (pendingProfile != null) {
            val profile = pendingProfile!!
            Text(
                text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.pin_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            OutlinedTextField(
                value = pin,
                onValueChange = { if (it.length <= 4) { pin = it; pinError = false } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                isError = pinError,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            if (pinError) {
                Text(
                    text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.pin_error),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            ReliefButton(
                onClick = {
                    val salt = profile.pinSalt
                    val hash = profile.pinHash
                    if (salt != null && hash != null && Pin.verify(pin, salt, hash)) {
                        viewModel.selectProfile(profile.id)
                        onSelected(profile.id)
                    } else {
                        pinError = true
                    }
                },
                enabled = isValidPin(pin),
                text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.pin_title),
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            )
        } else if (profiles.isEmpty()) {
            OnboardingScreen(
                onDone = { id ->
                    viewModel.selectProfile(id)
                    onSelected(id)
                },
                viewModel = viewModel,
            )
        } else {
            Text(
                text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.profiles_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            profiles.forEach { profile ->
                ReliefButton(
                    onClick = {
                        if (profile.pinHash != null) {
                            pin = ""
                            pendingProfile = profile
                        } else {
                            viewModel.selectProfile(profile.id)
                            onSelected(profile.id)
                        }
                    },
                    text = profile.firstName,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                )
            }
            ReliefButton(
                onClick = { creating = true },
                text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.profiles_add),
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (profiles.size < 8) {
                ReliefButton(
                    onClick = onOnboarding,
                    text = androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.onboarding_start),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun RowOptionsGuide(guide: Guide, onSelect: (Guide) -> Unit) {
    Guide.entries.forEach { g ->
        ReliefButton(
            onClick = { onSelect(g) },
            text = androidx.compose.ui.res.stringResource(
                if (g == Guide.GIRL) app.hafiz.quran.R.string.guide_girl
                else app.hafiz.quran.R.string.guide_boy,
            ),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            containerColor = if (guide == g) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (guide == g) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
