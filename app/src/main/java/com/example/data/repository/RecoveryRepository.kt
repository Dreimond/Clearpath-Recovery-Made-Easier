package com.example.data.repository

import com.example.data.local.PreferencesStore
import com.example.data.local.RecoveryDao
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.RecoveryCheckIn
import com.example.data.model.RecoveryContact
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecoveryRepository(
    private val recoveryDao: RecoveryDao,
    private val preferencesStore: PreferencesStore
) {
    val sobrietyStartEpochDay: Flow<Long?> = preferencesStore.sobrietyStartEpochDay
    val lastPledgeEpochDay: Flow<Long?> = preferencesStore.lastPledgeEpochDay
    val themeMode: Flow<ThemeMode> = preferencesStore.themeMode

    val contacts: Flow<List<RecoveryContact>> = recoveryDao.observeContacts().map { list ->
        list.map { it.toDomain() }
    }

    val checkIns: Flow<List<RecoveryCheckIn>> = recoveryDao.observeCheckIns().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun setSobrietyStartEpochDay(epochDay: Long?) {
        preferencesStore.setSobrietyStartEpochDay(epochDay)
    }

    suspend fun recordDailyPledge(epochDay: Long) {
        preferencesStore.setLastPledgeEpochDay(epochDay)
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        preferencesStore.setThemeMode(mode)
    }

    suspend fun saveContact(contact: RecoveryContact) {
        if (contact.isPrimarySponsor) {
            recoveryDao.clearOtherPrimarySponsors(contact.id)
        }
        recoveryDao.upsertContact(contact.toEntity())
    }

    suspend fun deleteContact(contactId: Long) {
        recoveryDao.deleteContact(contactId)
    }

    suspend fun saveCheckIn(checkIn: RecoveryCheckIn) {
        recoveryDao.insertCheckIn(checkIn.toEntity())
    }

    suspend fun deleteCheckIn(checkInId: Long) {
        recoveryDao.deleteCheckIn(checkInId)
    }

    suspend fun clearAllPersonalRecoveryData() {
        recoveryDao.deleteAllContacts()
        recoveryDao.deleteAllCheckIns()
        preferencesStore.clearPersonalRecoveryPreferences()
    }
}
