package app.hafiz.quran

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.hafiz.quran.data.BackupRepository
import app.hafiz.quran.data.QuranRepository
import app.hafiz.quran.data.SettingsStore
import app.hafiz.quran.domain.Profile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {
    val repository = QuranRepository(application)
    val backupRepository = BackupRepository(application)
    val settings = SettingsStore(application)

    val profiles: StateFlow<List<Profile>> = repository.profiles.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList(),
    )

    val activeProfileId: StateFlow<Long?> = settings.activeProfileId.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        null,
    )

    val activeProfile: StateFlow<Profile?> = combine(profiles, activeProfileId) { list, id ->
        list.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun selectProfile(id: Long?) {
        viewModelScope.launch { settings.setActiveProfile(id) }
    }
}
