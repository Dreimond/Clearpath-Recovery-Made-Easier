package com.example.data.repository

import com.example.data.local.MeetingDao
import com.example.data.local.PreferencesStore
import com.example.data.local.toCachedEntity
import com.example.data.local.toDomain
import com.example.data.local.toSavedEntity
import com.example.data.model.Meeting
import com.example.data.model.MeetingFeedSource
import com.example.data.remote.MeetingFeedService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MeetingRepository(
    private val feedService: MeetingFeedService,
    private val meetingDao: MeetingDao,
    private val preferencesStore: PreferencesStore
) {
    val selectedFeedId: Flow<String> = preferencesStore.selectedFeedId
    val customFeedUrl: Flow<String> = preferencesStore.customFeedUrl
    val lastSyncMillis: Flow<Long> = preferencesStore.lastSyncMillis

    fun observeMeetingsForFeed(feedId: String): Flow<List<Meeting>> =
        meetingDao.observeCachedMeetings(feedId).map { list -> list.map { it.toDomain() } }

    fun observeSavedMeetings(): Flow<List<Meeting>> =
        meetingDao.observeSavedMeetings().map { list -> list.map { it.toDomain() } }

    fun observeSavedIds(): Flow<Set<String>> =
        meetingDao.observeSavedMeetingIds().map { it.toSet() }

    suspend fun selectFeed(feedId: String) {
        preferencesStore.setSelectedFeed(feedId)
    }

    suspend fun saveCustomFeedUrl(url: String) {
        preferencesStore.setCustomFeedUrl(url)
    }

    suspend fun refreshFeed(source: MeetingFeedSource): Result<Int> {
        val result = feedService.fetchMeetings(source.id, source.url)
        return result.fold(
            onSuccess = { fetched ->
                val scopedMeetings = source.filterMeetingsForLocalScope(fetched)
                meetingDao.replaceFeedCache(source.id, scopedMeetings.map { it.toCachedEntity() })
                preferencesStore.setLastSyncMillis(System.currentTimeMillis())
                Result.success(scopedMeetings.size)
            },
            onFailure = { error ->
                Result.failure(error)
            }
        )
    }

    suspend fun fetchWorldwideNaServiceBodies(): Result<List<MeetingFeedSource>> {
        return feedService.fetchBmltServiceBodies()
    }

    suspend fun hasCachedMeetings(feedId: String): Boolean {
        return meetingDao.getCachedCount(feedId) > 0
    }

    suspend fun toggleSaveMeeting(meeting: Meeting, currentlySaved: Boolean) {
        if (currentlySaved) {
            meetingDao.removeSavedMeeting(meeting.id)
        } else {
            meetingDao.saveMeeting(meeting.toSavedEntity())
        }
    }

    suspend fun removeSavedMeeting(meetingId: String) {
        meetingDao.removeSavedMeeting(meetingId)
    }
}
