package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.MeetingFeedSource
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "clearpath_prefs")

class PreferencesStore(private val context: Context) {

    private val keySelectedFeedId = stringPreferencesKey("selected_feed_id")
    private val keyCustomFeedUrl = stringPreferencesKey("custom_feed_url")
    private val keyLastSyncMillis = longPreferencesKey("last_sync_millis")
    private val keySobrietyStartEpochDay = longPreferencesKey("sobriety_start_epoch_day")
    private val keyLastPledgeEpochDay = longPreferencesKey("last_pledge_epoch_day")
    private val keyThemeMode = stringPreferencesKey("theme_mode")

    val selectedFeedId: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[keySelectedFeedId] ?: MeetingFeedSource.OFFICIAL_FEEDS.first().id
    }

    val customFeedUrl: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[keyCustomFeedUrl] ?: ""
    }

    val lastSyncMillis: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[keyLastSyncMillis] ?: 0L
    }

    val sobrietyStartEpochDay: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[keySobrietyStartEpochDay]
    }

    val lastPledgeEpochDay: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[keyLastPledgeEpochDay]
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[keyThemeMode] ?: ThemeMode.SYSTEM.name
        runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    suspend fun setSelectedFeed(feedId: String) {
        context.dataStore.edit { prefs ->
            prefs[keySelectedFeedId] = feedId
        }
    }

    suspend fun setCustomFeedUrl(url: String) {
        context.dataStore.edit { prefs ->
            prefs[keyCustomFeedUrl] = url.trim()
            prefs[keySelectedFeedId] = CUSTOM_FEED_ID
        }
    }

    suspend fun setLastSyncMillis(millis: Long) {
        context.dataStore.edit { prefs ->
            prefs[keyLastSyncMillis] = millis
        }
    }

    suspend fun setSobrietyStartEpochDay(epochDay: Long?) {
        context.dataStore.edit { prefs ->
            if (epochDay == null) {
                prefs.remove(keySobrietyStartEpochDay)
            } else {
                prefs[keySobrietyStartEpochDay] = epochDay
            }
        }
    }

    suspend fun setLastPledgeEpochDay(epochDay: Long?) {
        context.dataStore.edit { prefs ->
            if (epochDay == null) {
                prefs.remove(keyLastPledgeEpochDay)
            } else {
                prefs[keyLastPledgeEpochDay] = epochDay
            }
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[keyThemeMode] = mode.name
        }
    }

    suspend fun clearPersonalRecoveryPreferences() {
        context.dataStore.edit { prefs ->
            prefs.remove(keySobrietyStartEpochDay)
            prefs.remove(keyLastPledgeEpochDay)
        }
    }

    companion object {
        const val CUSTOM_FEED_ID = "custom_feed"
    }
}
