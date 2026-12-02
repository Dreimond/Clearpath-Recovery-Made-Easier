package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ClearPathDatabase
import com.example.data.local.PreferencesStore
import com.example.data.model.ContactRole
import com.example.data.model.MoodLevel
import com.example.data.model.RecoveryCheckIn
import com.example.data.model.RecoveryContact
import com.example.data.model.SobrietyMilestone
import com.example.data.model.SobrietyMilestones
import com.example.data.model.ThemeMode
import com.example.data.repository.RecoveryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

data class RecoveryUiState(
    val sobrietyStartEpochDay: Long? = null,
    val daysSober: Long? = null,
    val earnedMilestones: List<SobrietyMilestone> = emptyList(),
    val nextMilestone: SobrietyMilestone? = SobrietyMilestones.ALL.first(),
    val progressToNextMilestone: Float = 0f,
    val pledgedToday: Boolean = false,
    val contacts: List<RecoveryContact> = emptyList(),
    val checkIns: List<RecoveryCheckIn> = emptyList(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

class RecoveryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RecoveryRepository(
        recoveryDao = ClearPathDatabase.getInstance(application).recoveryDao(),
        preferencesStore = PreferencesStore(application)
    )

    val uiState: StateFlow<RecoveryUiState> = combine(
        repository.sobrietyStartEpochDay,
        repository.lastPledgeEpochDay,
        repository.contacts,
        repository.checkIns,
        repository.themeMode
    ) { startDay, lastPledgeDay, contacts, checkIns, themeMode ->
        val todayEpochDay = currentLocalEpochDay()
        val daysSober = startDay?.let { (todayEpochDay - it).coerceAtLeast(0L) }
        RecoveryUiState(
            sobrietyStartEpochDay = startDay,
            daysSober = daysSober,
            earnedMilestones = if (daysSober != null) SobrietyMilestones.earnedForDays(daysSober) else emptyList(),
            nextMilestone = if (daysSober != null) SobrietyMilestones.nextForDays(daysSober) else SobrietyMilestones.ALL.first(),
            progressToNextMilestone = if (daysSober != null) SobrietyMilestones.progressToNext(daysSober) else 0f,
            pledgedToday = lastPledgeDay == todayEpochDay,
            contacts = contacts,
            checkIns = checkIns,
            themeMode = themeMode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RecoveryUiState()
    )

    fun setSobrietyStartDateMillis(utcMidnightMillis: Long?) {
        viewModelScope.launch {
            if (utcMidnightMillis == null) {
                repository.setSobrietyStartEpochDay(null)
            } else {
                val epochDay = utcMidnightMillis / 86_400_000L
                val today = currentLocalEpochDay()
                repository.setSobrietyStartEpochDay(epochDay.coerceAtMost(today))
            }
        }
    }

    fun clearSobrietyDate() {
        viewModelScope.launch {
            repository.setSobrietyStartEpochDay(null)
        }
    }

    fun pledgeToday() {
        viewModelScope.launch {
            repository.recordDailyPledge(currentLocalEpochDay())
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun saveContact(
        id: Long = 0L,
        name: String,
        role: ContactRole,
        phoneNumber: String,
        note: String,
        isPrimarySponsor: Boolean
    ) {
        if (name.isBlank() || phoneNumber.isBlank()) return
        viewModelScope.launch {
            repository.saveContact(
                RecoveryContact(
                    id = id,
                    name = name.trim(),
                    role = role,
                    phoneNumber = phoneNumber.trim(),
                    note = note.trim(),
                    isPrimarySponsor = isPrimarySponsor || role == ContactRole.SPONSOR
                )
            )
        }
    }

    fun deleteContact(contactId: Long) {
        viewModelScope.launch {
            repository.deleteContact(contactId)
        }
    }

    fun addCheckIn(
        moodLevel: MoodLevel,
        gratitudeText: String,
        reflectionNote: String
    ) {
        viewModelScope.launch {
            repository.saveCheckIn(
                RecoveryCheckIn(
                    epochDay = currentLocalEpochDay(),
                    moodLevel = moodLevel,
                    gratitudeText = gratitudeText.trim(),
                    reflectionNote = reflectionNote.trim()
                )
            )
        }
    }

    fun deleteCheckIn(checkInId: Long) {
        viewModelScope.launch {
            repository.deleteCheckIn(checkInId)
        }
    }

    fun clearAllPersonalRecoveryData() {
        viewModelScope.launch {
            repository.clearAllPersonalRecoveryData()
        }
    }

    companion object {
        fun currentLocalEpochDay(): Long {
            val localCal = Calendar.getInstance()
            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(
                    localCal.get(Calendar.YEAR),
                    localCal.get(Calendar.MONTH),
                    localCal.get(Calendar.DAY_OF_MONTH)
                )
            }
            return utcCal.timeInMillis / 86_400_000L
        }
    }
}
