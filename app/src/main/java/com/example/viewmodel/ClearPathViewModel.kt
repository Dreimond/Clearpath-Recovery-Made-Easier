package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ClearPathDatabase
import com.example.data.local.PreferencesStore
import com.example.data.model.AttendanceMode
import com.example.data.model.Fellowship
import com.example.data.model.Meeting
import com.example.data.model.MeetingFeedSource
import com.example.data.remote.MeetingFeedService
import com.example.data.repository.MeetingRepository
import com.example.ui.util.GeoPoint
import com.example.ui.util.LocationHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class MeetingViewMode {
    LIST,
    MAP
}

enum class TimeOfDayFilter(val label: String, val shortRange: String) {
    ALL("Any Time", "All"),
    MORNING("Morning", "5a–12p"),
    AFTERNOON("Afternoon", "12p–5p"),
    EVENING("Evening", "5p–9p"),
    LATE_NIGHT("Late Night", "9p–5a");

    fun matches(minutesFromMidnight: Int): Boolean {
        if (this == ALL) return true
        if (minutesFromMidnight == Int.MAX_VALUE) return true
        return when (this) {
            ALL -> true
            MORNING -> minutesFromMidnight in 300 until 720       // 05:00 - 11:59
            AFTERNOON -> minutesFromMidnight in 720 until 1020    // 12:00 - 16:59
            EVENING -> minutesFromMidnight in 1020 until 1260     // 17:00 - 20:59
            LATE_NIGHT -> minutesFromMidnight >= 1260 || minutesFromMidnight < 300
        }
    }
}

data class MeetingFilters(
    val query: String = "",
    val selectedDay: Int? = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1, // 0=Sun..6=Sat, null=All
    val timeOfDay: TimeOfDayFilter = TimeOfDayFilter.ALL,
    val attendanceMode: AttendanceMode? = null,
    val selectedTypes: Set<String> = emptySet(),
    val wheelchairOnly: Boolean = false,
    val startingSoonOnly: Boolean = false,
    val sortByDistance: Boolean = false
) {
    val activeFilterCount: Int
        get() {
            var count = 0
            if (timeOfDay != TimeOfDayFilter.ALL) count++
            if (attendanceMode != null) count++
            if (wheelchairOnly) count++
            if (startingSoonOnly) count++
            count += selectedTypes.size
            return count
        }
}

data class MeetingsUiState(
    val activeFeed: MeetingFeedSource = MeetingFeedSource.AA_FEEDS.first(),
    val activeFellowship: Fellowship = Fellowship.AA,
    val customFeedUrl: String = "",
    val viewMode: MeetingViewMode = MeetingViewMode.LIST,
    val filters: MeetingFilters = MeetingFilters(),
    val allMeetingsCount: Int = 0,
    val filteredMeetings: List<Meeting> = emptyList(),
    val savedMeetings: List<Meeting> = emptyList(),
    val savedIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val lastSyncMillis: Long = 0L,
    val userLocation: GeoPoint? = null,
    val isLocating: Boolean = false,
    val locationStatusNote: String? = null,
    val selectedMeeting: Meeting? = null,
    val showFeedSelectorSheet: Boolean = false,
    val showCrisisSheet: Boolean = false,
    val worldwideNaServiceBodies: List<MeetingFeedSource> = emptyList(),
    val isLoadingNaServiceBodies: Boolean = false,
    val naServiceBodiesError: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class ClearPathViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MeetingRepository = MeetingRepository(
        feedService = MeetingFeedService(),
        meetingDao = ClearPathDatabase.getInstance(application).meetingDao(),
        preferencesStore = PreferencesStore(application)
    )

    private val _filters = MutableStateFlow(MeetingFilters())
    private val _viewMode = MutableStateFlow(MeetingViewMode.LIST)
    private val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _userLocation = MutableStateFlow<GeoPoint?>(null)
    private val _isLocating = MutableStateFlow(false)
    private val _locationStatusNote = MutableStateFlow<String?>(null)
    private val _selectedMeeting = MutableStateFlow<Meeting?>(null)
    private val _showFeedSelectorSheet = MutableStateFlow(false)
    private val _showCrisisSheet = MutableStateFlow(false)
    private val _dynamicNaGpsFeed = MutableStateFlow<MeetingFeedSource?>(null)
    private val _dynamicSelectedFeed = MutableStateFlow<MeetingFeedSource?>(null)
    private val _worldwideNaServiceBodies = MutableStateFlow<List<MeetingFeedSource>>(emptyList())
    private val _isLoadingNaServiceBodies = MutableStateFlow(false)
    private val _naServiceBodiesError = MutableStateFlow<String?>(null)

    private var hasAutoMatchedFeedToLocation = false

    private val activeFeedFlow: StateFlow<MeetingFeedSource> = combine(
        repository.selectedFeedId,
        repository.customFeedUrl,
        _dynamicNaGpsFeed,
        _dynamicSelectedFeed,
        _worldwideNaServiceBodies
    ) { feedId, customUrl, naGpsFeed, dynamicFeed, serviceBodies ->
        resolveFeedSource(feedId, customUrl, naGpsFeed, dynamicFeed, serviceBodies)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MeetingFeedSource.AA_FEEDS.first()
    )

    private val cachedMeetingsFlow: StateFlow<List<Meeting>> = activeFeedFlow
        .flatMapLatest { feed -> repository.observeMeetingsForFeed(feed.id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val savedMeetingsFlow: StateFlow<List<Meeting>> = repository.observeSavedMeetings()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val savedIdsFlow: StateFlow<Set<String>> = repository.observeSavedIds()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val uiState: StateFlow<MeetingsUiState> = combine(
        combine(
            activeFeedFlow,
            repository.customFeedUrl,
            _viewMode,
            _filters,
            cachedMeetingsFlow
        ) { feed, customUrl, viewMode, filters, cached ->
            CoreSnapshot(feed, customUrl, viewMode, filters, cached)
        },
        combine(
            savedMeetingsFlow,
            savedIdsFlow,
            _isLoading,
            _errorMessage,
            repository.lastSyncMillis
        ) { saved, savedIds, loading, error, syncMillis ->
            SyncSnapshot(saved, savedIds, loading, error, syncMillis)
        },
        combine(
            _userLocation,
            _isLocating,
            _locationStatusNote,
            _selectedMeeting,
            combine(_showFeedSelectorSheet, _showCrisisSheet) { feedSheet, crisisSheet ->
                feedSheet to crisisSheet
            }
        ) { loc, locating, locNote, selected, sheets ->
            InteractionSnapshot(loc, locating, locNote, selected, sheets.first, sheets.second)
        },
        combine(
            _worldwideNaServiceBodies,
            _isLoadingNaServiceBodies,
            _naServiceBodiesError
        ) { bodies, loadingBodies, bodiesError ->
            WorldwideNaSnapshot(bodies, loadingBodies, bodiesError)
        }
    ) { core, sync, interaction, naCatalog ->
        val filtered = applyFilters(
            meetings = core.cached,
            filters = core.filters,
            userLocation = interaction.userLocation
        )
        MeetingsUiState(
            activeFeed = core.feed,
            activeFellowship = core.feed.fellowship,
            customFeedUrl = core.customUrl,
            viewMode = core.viewMode,
            filters = core.filters,
            allMeetingsCount = core.cached.size,
            filteredMeetings = filtered,
            savedMeetings = sync.savedMeetings,
            savedIds = sync.savedIds,
            isLoading = sync.isLoading,
            errorMessage = sync.errorMessage,
            lastSyncMillis = sync.lastSyncMillis,
            userLocation = interaction.userLocation,
            isLocating = interaction.isLocating,
            locationStatusNote = interaction.locationStatusNote,
            selectedMeeting = interaction.selectedMeeting,
            showFeedSelectorSheet = interaction.showFeedSheet,
            showCrisisSheet = interaction.showCrisisSheet,
            worldwideNaServiceBodies = naCatalog.serviceBodies,
            isLoadingNaServiceBodies = naCatalog.isLoading,
            naServiceBodiesError = naCatalog.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MeetingsUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            activeFeedFlow.collect { feed ->
                val hasCache = repository.hasCachedMeetings(feed.id)
                if (!hasCache) {
                    refreshActiveFeed(feed)
                }
            }
        }
        // If location permission is already granted from a prior session, acquire location quietly
        if (LocationHelper.hasLocationPermission(application)) {
            refreshUserLocation(autoSelectClosestFeed = false)
        }
    }

    fun refreshCurrentFeed() {
        refreshActiveFeed(activeFeedFlow.value)
    }

    private fun refreshActiveFeed(source: MeetingFeedSource) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.refreshFeed(source)
            result.onFailure { err ->
                _errorMessage.value = err.message ?: "Unable to connect to the meeting directory."
            }
            _isLoading.value = false
        }
    }

    fun selectFellowship(fellowship: Fellowship) {
        val current = activeFeedFlow.value
        if (current.fellowship == fellowship) return

        // Clear fellowship-specific type filters like Big Book / Basic Text when switching
        _filters.update {
            it.copy(selectedTypes = it.selectedTypes - setOf("B", "BT", "JFT"))
        }

        val loc = _userLocation.value
        if (fellowship == Fellowship.NA) {
            if (loc != null) {
                val gpsFeed = MeetingFeedSource.buildNaGpsFeed(loc.latitude, loc.longitude)
                _dynamicNaGpsFeed.value = gpsFeed
                viewModelScope.launch {
                    repository.selectFeed(MeetingFeedSource.NA_NEARBY_GPS_FEED_ID)
                    refreshActiveFeed(gpsFeed)
                }
                return
            }
            val matchingRegional = if (current.centerLat != null && current.centerLng != null) {
                findClosestRegionalFeedId(GeoPoint(current.centerLat, current.centerLng), Fellowship.NA)
            } else {
                null
            }
            val targetId = matchingRegional ?: if (current.id == "oiaa_online") {
                "na_virtual"
            } else {
                MeetingFeedSource.NA_FEEDS.first().id
            }
            selectOfficialFeed(targetId)
        } else {
            val matchingRegional = when {
                loc != null -> findClosestRegionalFeedId(loc, Fellowship.AA)
                current.centerLat != null && current.centerLng != null ->
                    findClosestRegionalFeedId(GeoPoint(current.centerLat, current.centerLng), Fellowship.AA)
                else -> null
            }
            val targetId = matchingRegional ?: if (current.id == "na_virtual") {
                "oiaa_online"
            } else {
                MeetingFeedSource.AA_FEEDS.first().id
            }
            selectOfficialFeed(targetId)
        }
    }

    fun selectOfficialFeed(feedId: String) {
        viewModelScope.launch {
            _showFeedSelectorSheet.value = false
            _dynamicSelectedFeed.value = null
            repository.selectFeed(feedId)
            val source = resolveFeedSource(
                feedId = feedId,
                customUrl = uiState.value.customFeedUrl,
                naGpsFeed = _dynamicNaGpsFeed.value,
                dynamicFeed = null,
                serviceBodies = _worldwideNaServiceBodies.value
            )
            refreshActiveFeed(source)
        }
    }

    fun selectDynamicFeed(source: MeetingFeedSource) {
        viewModelScope.launch {
            _showFeedSelectorSheet.value = false
            _dynamicSelectedFeed.value = source
            repository.selectFeed(source.id)
            refreshActiveFeed(source)
        }
    }

    fun loadWorldwideNaServiceBodies(forceRefresh: Boolean = false) {
        if (_isLoadingNaServiceBodies.value) return
        if (!forceRefresh && _worldwideNaServiceBodies.value.isNotEmpty()) return
        viewModelScope.launch {
            _isLoadingNaServiceBodies.value = true
            _naServiceBodiesError.value = null
            repository.fetchWorldwideNaServiceBodies()
                .onSuccess { bodies ->
                    _worldwideNaServiceBodies.value = bodies
                }
                .onFailure { err ->
                    _naServiceBodiesError.value =
                        err.message ?: "Unable to sync worldwide N.A. directories."
                }
            _isLoadingNaServiceBodies.value = false
        }
    }

    fun applyCustomFeedUrl(rawUrl: String) {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return
        val normalized = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val inferredFellowship = if (normalized.contains("bmlt", ignoreCase = true) ||
            normalized.contains("GetSearchResults", ignoreCase = true)
        ) {
            Fellowship.NA
        } else {
            Fellowship.AA
        }
        viewModelScope.launch {
            _showFeedSelectorSheet.value = false
            repository.saveCustomFeedUrl(normalized)
            val source = MeetingFeedSource(
                id = PreferencesStore.CUSTOM_FEED_ID,
                name = "Custom ${inferredFellowship.shortLabel} Directory",
                regionLabel = normalized.removePrefix("https://").removePrefix("http://").substringBefore("/"),
                url = normalized,
                fellowship = inferredFellowship,
                isCustom = true
            )
            refreshActiveFeed(source)
        }
    }

    fun setViewMode(mode: MeetingViewMode) {
        _viewMode.value = mode
    }

    fun updateSearchQuery(query: String) {
        _filters.update { it.copy(query = query) }
    }

    fun selectDay(day: Int?) {
        _filters.update { it.copy(selectedDay = day) }
    }

    fun selectTimeOfDay(timeOfDay: TimeOfDayFilter) {
        _filters.update {
            val next = if (it.timeOfDay == timeOfDay) TimeOfDayFilter.ALL else timeOfDay
            it.copy(timeOfDay = next)
        }
    }

    fun selectAttendanceMode(mode: AttendanceMode?) {
        _filters.update {
            val next = if (it.attendanceMode == mode) null else mode
            it.copy(attendanceMode = next)
        }
    }

    fun toggleMeetingType(code: String) {
        _filters.update { current ->
            val updated = current.selectedTypes.toMutableSet()
            if (!updated.add(code)) {
                updated.remove(code)
            }
            current.copy(selectedTypes = updated)
        }
    }

    fun toggleWheelchairOnly() {
        _filters.update { it.copy(wheelchairOnly = !it.wheelchairOnly) }
    }

    fun toggleStartingSoon() {
        val today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1
        _filters.update {
            val next = !it.startingSoonOnly
            it.copy(
                startingSoonOnly = next,
                selectedDay = if (next) today else it.selectedDay
            )
        }
    }

    fun clearAllFilters() {
        _filters.update {
            it.copy(
                query = "",
                timeOfDay = TimeOfDayFilter.ALL,
                attendanceMode = null,
                selectedTypes = emptySet(),
                wheelchairOnly = false,
                startingSoonOnly = false
            )
        }
    }

    fun toggleSortByDistance() {
        val currentLoc = _userLocation.value
        if (currentLoc == null) {
            refreshUserLocation(autoSelectClosestFeed = true)
        } else {
            _filters.update { it.copy(sortByDistance = !it.sortByDistance) }
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) {
            refreshUserLocation(autoSelectClosestFeed = true)
        } else {
            _locationStatusNote.value = "Location off — search by city, neighborhood, or choose a regional directory."
        }
    }

    fun refreshUserLocation(autoSelectClosestFeed: Boolean = true) {
        viewModelScope.launch {
            _isLocating.value = true
            _locationStatusNote.value = null
            val point = LocationHelper.getCurrentLocation(getApplication())
            _isLocating.value = false
            if (point != null) {
                _userLocation.value = point
                _filters.update { it.copy(sortByDistance = true) }
                val activeFellowship = activeFeedFlow.value.fellowship
                if (activeFellowship == Fellowship.NA && autoSelectClosestFeed) {
                    val gpsFeed = MeetingFeedSource.buildNaGpsFeed(point.latitude, point.longitude)
                    _dynamicNaGpsFeed.value = gpsFeed
                    repository.selectFeed(MeetingFeedSource.NA_NEARBY_GPS_FEED_ID)
                    refreshActiveFeed(gpsFeed)
                } else if (autoSelectClosestFeed && !hasAutoMatchedFeedToLocation) {
                    hasAutoMatchedFeedToLocation = true
                    val closestFeedId = findClosestRegionalFeedId(point, activeFellowship)
                    if (closestFeedId != null && closestFeedId != activeFeedFlow.value.id) {
                        selectOfficialFeed(closestFeedId)
                    }
                }
            } else {
                _locationStatusNote.value = "Could not determine GPS fix. Try again or pick a regional directory."
            }
        }
    }

    fun openMeetingDetail(meeting: Meeting) {
        _selectedMeeting.value = meeting
    }

    fun closeMeetingDetail() {
        _selectedMeeting.value = null
    }

    fun toggleSaveMeeting(meeting: Meeting) {
        val currentlySaved = meeting.id in savedIdsFlow.value
        viewModelScope.launch {
            repository.toggleSaveMeeting(meeting, currentlySaved)
        }
    }

    fun removeSavedMeeting(meetingId: String) {
        viewModelScope.launch {
            repository.removeSavedMeeting(meetingId)
        }
    }

    fun openFeedSelector() {
        _showFeedSelectorSheet.value = true
        if (_worldwideNaServiceBodies.value.isEmpty() && !_isLoadingNaServiceBodies.value) {
            loadWorldwideNaServiceBodies()
        }
    }

    fun closeFeedSelector() {
        _showFeedSelectorSheet.value = false
    }

    fun openCrisisSheet() {
        _showCrisisSheet.value = true
    }

    fun closeCrisisSheet() {
        _showCrisisSheet.value = false
    }

    private fun resolveFeedSource(
        feedId: String,
        customUrl: String,
        naGpsFeed: MeetingFeedSource?,
        dynamicFeed: MeetingFeedSource?,
        serviceBodies: List<MeetingFeedSource>
    ): MeetingFeedSource {
        if (feedId == MeetingFeedSource.NA_NEARBY_GPS_FEED_ID) {
            return naGpsFeed ?: MeetingFeedSource.NA_FEEDS.first()
        }
        if (dynamicFeed != null && dynamicFeed.id == feedId) {
            return dynamicFeed
        }
        if (feedId.startsWith(MeetingFeedSource.NA_BMLT_SERVICE_BODY_PREFIX)) {
            serviceBodies.firstOrNull { it.id == feedId }?.let { return it }
            val serviceBodyId = feedId.removePrefix(MeetingFeedSource.NA_BMLT_SERVICE_BODY_PREFIX)
            return MeetingFeedSource.buildNaServiceBodyFeed(
                serviceBodyId = serviceBodyId,
                name = "N.A. Service Body #$serviceBodyId",
                regionLabel = "BMLT Worldwide N.A. Directory"
            )
        }
        if (feedId == PreferencesStore.CUSTOM_FEED_ID && customUrl.isNotBlank()) {
            val host = customUrl.removePrefix("https://").removePrefix("http://").substringBefore("/")
            val fellowship = if (customUrl.contains("bmlt", ignoreCase = true) ||
                customUrl.contains("GetSearchResults", ignoreCase = true)
            ) {
                Fellowship.NA
            } else {
                Fellowship.AA
            }
            return MeetingFeedSource(
                id = PreferencesStore.CUSTOM_FEED_ID,
                name = "Custom ${fellowship.shortLabel} Directory",
                regionLabel = host.ifBlank { "Custom Directory" },
                url = customUrl,
                fellowship = fellowship,
                isCustom = true
            )
        }
        return MeetingFeedSource.OFFICIAL_FEEDS.firstOrNull { it.id == feedId }
            ?: MeetingFeedSource.AA_FEEDS.first()
    }

    private fun findClosestRegionalFeedId(point: GeoPoint, fellowship: Fellowship): String? {
        val regionalFeeds = MeetingFeedSource.OFFICIAL_FEEDS.filter {
            it.fellowship == fellowship && it.centerLat != null && it.centerLng != null
        }
        val nearest = regionalFeeds.minByOrNull { feed ->
            distanceMiles(point.latitude, point.longitude, feed.centerLat!!, feed.centerLng!!)
        } ?: return null
        val miles = distanceMiles(
            point.latitude,
            point.longitude,
            nearest.centerLat!!,
            nearest.centerLng!!
        )
        // Auto-switch if user is within 250 miles of one of the regional hubs
        return if (miles <= 250.0) nearest.id else null
    }

    private fun distanceMiles(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 3958.8
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return r * 2 * atan2(sqrt(a), sqrt(1 - a))
    }

    private fun applyFilters(
        meetings: List<Meeting>,
        filters: MeetingFilters,
        userLocation: GeoPoint?
    ): List<Meeting> {
        val q = filters.query.trim().lowercase(Locale.US)
        val nowCal = Calendar.getInstance()
        val nowMinutes = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)

        val filtered = meetings.filter { meeting ->
            val matchesDay = filters.selectedDay == null ||
                meeting.days.isEmpty() ||
                filters.selectedDay in meeting.days

            val matchesTime = filters.timeOfDay.matches(meeting.timeMinutesFromMidnight)

            val matchesStartingSoon = !filters.startingSoonOnly || (
                meeting.timeMinutesFromMidnight != Int.MAX_VALUE &&
                    meeting.timeMinutesFromMidnight in (nowMinutes - 10)..(nowMinutes + 120)
                )

            val matchesAttendance = filters.attendanceMode == null ||
                meeting.attendanceMode == filters.attendanceMode ||
                (filters.attendanceMode == AttendanceMode.ONLINE && meeting.attendanceMode == AttendanceMode.HYBRID) ||
                (filters.attendanceMode == AttendanceMode.IN_PERSON && meeting.attendanceMode == AttendanceMode.HYBRID)

            val upperTypes = meeting.types.map { it.uppercase(Locale.US) }.toSet()

            val matchesWheelchair = !filters.wheelchairOnly ||
                "X" in upperTypes ||
                "WCHR" in upperTypes ||
                meeting.notes.contains("wheelchair", ignoreCase = true) ||
                meeting.locationNotes.contains("wheelchair", ignoreCase = true)

            val matchesTypes = filters.selectedTypes.isEmpty() ||
                filters.selectedTypes.all { wanted ->
                    val u = wanted.uppercase(Locale.US)
                    when (u) {
                        "S" -> "S" in upperTypes || "ES" in upperTypes
                        "ST" -> "ST" in upperTypes || "12X12" in upperTypes || "STEP" in upperTypes
                        else -> u in upperTypes
                    }
                }

            val matchesQuery = q.isEmpty() ||
                meeting.name.contains(q, ignoreCase = true) ||
                meeting.location.contains(q, ignoreCase = true) ||
                meeting.address.contains(q, ignoreCase = true) ||
                meeting.city.contains(q, ignoreCase = true) ||
                meeting.region.contains(q, ignoreCase = true) ||
                meeting.postalCode.contains(q, ignoreCase = true) ||
                meeting.groupName.contains(q, ignoreCase = true)

            matchesDay && matchesTime && matchesStartingSoon && matchesAttendance && matchesWheelchair && matchesTypes && matchesQuery
        }

        return if (filters.sortByDistance && userLocation != null) {
            filtered.sortedWith(
                compareBy<Meeting> {
                    it.distanceMilesFrom(userLocation.latitude, userLocation.longitude) ?: Double.MAX_VALUE
                }.thenBy { it.timeMinutesFromMidnight }
            )
        } else {
            filtered.sortedWith(
                compareBy<Meeting> { it.timeMinutesFromMidnight }.thenBy { it.name.lowercase(Locale.US) }
            )
        }
    }

    private data class CoreSnapshot(
        val feed: MeetingFeedSource,
        val customUrl: String,
        val viewMode: MeetingViewMode,
        val filters: MeetingFilters,
        val cached: List<Meeting>
    )

    private data class SyncSnapshot(
        val savedMeetings: List<Meeting>,
        val savedIds: Set<String>,
        val isLoading: Boolean,
        val errorMessage: String?,
        val lastSyncMillis: Long
    )

    private data class InteractionSnapshot(
        val userLocation: GeoPoint?,
        val isLocating: Boolean,
        val locationStatusNote: String?,
        val selectedMeeting: Meeting?,
        val showFeedSheet: Boolean,
        val showCrisisSheet: Boolean
    )

    private data class WorldwideNaSnapshot(
        val serviceBodies: List<MeetingFeedSource>,
        val isLoading: Boolean,
        val errorMessage: String?
    )
}
