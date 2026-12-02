package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Accessible
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AttendanceMode
import com.example.data.model.Fellowship
import com.example.data.model.Meeting
import com.example.ui.components.MeetingCard
import com.example.ui.components.MeetingFiltersSheet
import com.example.ui.components.MeetingsMapView
import com.example.ui.util.IntentActions
import com.example.ui.util.LocationHelper
import com.example.viewmodel.MeetingViewMode
import com.example.viewmodel.MeetingsUiState
import com.example.viewmodel.TimeOfDayFilter
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeetingsScreen(
    uiState: MeetingsUiState,
    onSelectFellowship: (Fellowship) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectViewMode: (MeetingViewMode) -> Unit,
    onSelectDay: (Int?) -> Unit,
    onSelectTimeOfDay: (TimeOfDayFilter) -> Unit,
    onSelectAttendanceMode: (AttendanceMode?) -> Unit,
    onToggleMeetingType: (String) -> Unit,
    onToggleWheelchair: () -> Unit,
    onToggleStartingSoon: () -> Unit,
    onClearFilters: () -> Unit,
    onOpenFeedSelector: () -> Unit,
    onRefresh: () -> Unit,
    onLocationPermissionResult: (Boolean) -> Unit,
    onToggleNearMe: () -> Unit,
    onSelectMeeting: (Meeting) -> Unit,
    onToggleSave: (Meeting) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val todayIndex = remember { Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1 }
    var showFiltersSheet by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        onLocationPermissionResult(granted)
    }

    val requestLocationOrToggle: () -> Unit = {
        if (LocationHelper.hasLocationPermission(context)) {
            onToggleNearMe()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    // Count extra filters beyond quick chips so user always knows what's active in the Filters sheet
    val activeFilterBadgeCount = remember(uiState.filters) {
        var count = 0
        if (uiState.filters.wheelchairOnly) count++
        if (uiState.filters.startingSoonOnly) count++
        if (uiState.filters.timeOfDay != TimeOfDayFilter.ALL) count++
        if (uiState.filters.attendanceMode != null) count++
        count += uiState.filters.selectedTypes.size
        count
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideSplitLayout = maxWidth >= 840.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Streamlined top controls container (reclaims vertical space for meetings list)
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    // Row 0: A.A. | N.A. Fellowship Switcher
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fellowship_switcher")
                    ) {
                        Fellowship.entries.forEachIndexed { index, fellowship ->
                            SegmentedButton(
                                selected = uiState.activeFellowship == fellowship,
                                onClick = { onSelectFellowship(fellowship) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = Fellowship.entries.size
                                ),
                                modifier = Modifier.testTag("fellowship_tab_${fellowship.name.lowercase()}")
                            ) {
                                Text(
                                    text = "${fellowship.shortLabel} Meetings",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Row 1: Directory selector + concise Geolocation Near Me / Locate pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            onClick = onOpenFeedSelector,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("directory_selector_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = stringResource(R.string.cd_feed_selector),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = uiState.activeFeed.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = uiState.activeFeed.regionLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        FilterChip(
                            selected = uiState.userLocation != null && uiState.filters.sortByDistance,
                            onClick = requestLocationOrToggle,
                            label = {
                                Text(
                                    text = when {
                                        uiState.isLocating -> "Locating…"
                                        uiState.userLocation != null -> stringResource(R.string.action_near_me)
                                        else -> stringResource(R.string.action_locate)
                                    },
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            leadingIcon = {
                                if (uiState.isLocating) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.MyLocation,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("geolocation_near_me_button")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Row 2: Search Bar + List/Map Segmented Toggle
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = uiState.filters.query,
                            onValueChange = onSearchChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.meetings_search_placeholder),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            trailingIcon = {
                                if (uiState.filters.query.isNotEmpty()) {
                                    IconButton(onClick = { onSearchChange("") }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Clear,
                                            contentDescription = stringResource(R.string.cd_clear_search)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("meetings_search_input")
                        )

                        if (!isWideSplitLayout) {
                            SingleChoiceSegmentedButtonRow(
                                modifier = Modifier.testTag("meetings_view_mode_toggle")
                            ) {
                                SegmentedButton(
                                    selected = uiState.viewMode == MeetingViewMode.LIST,
                                    onClick = { onSelectViewMode(MeetingViewMode.LIST) },
                                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                    icon = {},
                                    modifier = Modifier.testTag("view_mode_list_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                                        contentDescription = stringResource(R.string.view_mode_list),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                SegmentedButton(
                                    selected = uiState.viewMode == MeetingViewMode.MAP,
                                    onClick = { onSelectViewMode(MeetingViewMode.MAP) },
                                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                    icon = {},
                                    modifier = Modifier.testTag("view_mode_map_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Map,
                                        contentDescription = stringResource(R.string.view_mode_map),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.locationStatusNote != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = uiState.locationStatusNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Row 3: Single streamlined Quick-Filter strip + Filters Sheet launcher
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .testTag("quick_filter_row")
                    ) {
                        FilterChip(
                            selected = activeFilterBadgeCount > 0,
                            onClick = { showFiltersSheet = true },
                            label = {
                                Text(
                                    text = if (activeFilterBadgeCount > 0) {
                                        "${stringResource(R.string.action_filters)} ($activeFilterBadgeCount)"
                                    } else {
                                        stringResource(R.string.action_filters)
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("open_filters_sheet_chip")
                        )

                        // Quick Day toggle chip
                        val activeDay = uiState.filters.selectedDay
                        FilterChip(
                            selected = activeDay != null,
                            onClick = {
                                if (activeDay == todayIndex) onSelectDay(null) else onSelectDay(todayIndex)
                            },
                            label = {
                                val dayText = when (activeDay) {
                                    null -> "All Days"
                                    todayIndex -> "Today (${Meeting.dayShortName(todayIndex)})"
                                    else -> Meeting.dayShortName(activeDay)
                                }
                                Text(dayText, maxLines = 1, softWrap = false)
                            },
                            modifier = Modifier.testTag("day_chip_today")
                        )

                        FilterChip(
                            selected = uiState.filters.startingSoonOnly,
                            onClick = onToggleStartingSoon,
                            label = {
                                Text(
                                    text = stringResource(R.string.filter_starting_soon),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onTertiaryContainer
                            ),
                            modifier = Modifier.testTag("filter_starting_soon_chip")
                        )

                        FilterChip(
                            selected = uiState.filters.wheelchairOnly,
                            onClick = onToggleWheelchair,
                            label = { Text("Wheelchair", maxLines = 1, softWrap = false) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Accessible,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("filter_wheelchair_chip")
                        )

                        if (uiState.filters.timeOfDay != TimeOfDayFilter.ALL) {
                            FilterChip(
                                selected = true,
                                onClick = { onSelectTimeOfDay(uiState.filters.timeOfDay) },
                                label = { Text(uiState.filters.timeOfDay.label, maxLines = 1, softWrap = false) },
                                trailingIcon = {
                                    Icon(Icons.Rounded.Clear, contentDescription = null, modifier = Modifier.size(15.dp))
                                }
                            )
                        }

                        if (uiState.filters.attendanceMode != null) {
                            FilterChip(
                                selected = true,
                                onClick = { onSelectAttendanceMode(uiState.filters.attendanceMode) },
                                label = { Text(uiState.filters.attendanceMode.label, maxLines = 1, softWrap = false) },
                                trailingIcon = {
                                    Icon(Icons.Rounded.Clear, contentDescription = null, modifier = Modifier.size(15.dp))
                                }
                            )
                        }
                    }

                    // Result summary + Clear / Refresh row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp)
                    ) {
                        Text(
                            text = buildString {
                                append("${uiState.filteredMeetings.size} meetings")
                                if (uiState.userLocation != null && uiState.filters.sortByDistance) {
                                    append(" • nearest first")
                                }
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (uiState.filters.activeFilterCount > 0 || uiState.filters.query.isNotBlank()) {
                            TextButton(
                                onClick = onClearFilters,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("clear_filters_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.action_clear_filters),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("refresh_meetings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.action_refresh),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Content Area: Split pane on tablets, or List / Map view on phones
            when {
                uiState.errorMessage != null && uiState.allMeetingsCount == 0 && !uiState.isLoading -> {
                    MeetingsErrorState(
                        errorMessage = uiState.errorMessage,
                        onRetry = onRefresh,
                        onSwitchFeed = onOpenFeedSelector,
                        onOpenAaOrg = { IntentActions.openUrl(context, "https://www.aa.org/find-aa") },
                        onOpenNaOrg = { IntentActions.openUrl(context, "https://www.na.org/meetingsearch/") },
                        onOpenOiaa = { IntentActions.openUrl(context, "https://aa-intergroup.org/meetings/") }
                    )
                }

                uiState.isLoading && uiState.allMeetingsCount == 0 -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Loading ${uiState.activeFeed.name}...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                isWideSplitLayout -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            MeetingsListContent(
                                uiState = uiState,
                                onSelectMeeting = onSelectMeeting,
                                onToggleSave = onToggleSave,
                                onClearFilters = onClearFilters,
                                onSwitchFeed = onOpenFeedSelector
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            MeetingsMapView(
                                meetings = uiState.filteredMeetings,
                                userLocation = uiState.userLocation,
                                savedIds = uiState.savedIds,
                                onSelectMeetingDetail = onSelectMeeting,
                                onDirections = { IntentActions.openDirections(context, it) },
                                onToggleSave = onToggleSave,
                                onRequestLocation = requestLocationOrToggle
                            )
                        }
                    }
                }

                uiState.viewMode == MeetingViewMode.MAP -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        MeetingsMapView(
                            meetings = uiState.filteredMeetings,
                            userLocation = uiState.userLocation,
                            savedIds = uiState.savedIds,
                            onSelectMeetingDetail = onSelectMeeting,
                            onDirections = { IntentActions.openDirections(context, it) },
                            onToggleSave = onToggleSave,
                            onRequestLocation = requestLocationOrToggle
                        )
                    }
                }

                else -> {
                    MeetingsListContent(
                        uiState = uiState,
                        onSelectMeeting = onSelectMeeting,
                        onToggleSave = onToggleSave,
                        onClearFilters = onClearFilters,
                        onSwitchFeed = onOpenFeedSelector
                    )
                }
            }
        }
    }

    if (showFiltersSheet) {
        MeetingFiltersSheet(
            fellowship = uiState.activeFellowship,
            filters = uiState.filters,
            todayIndex = todayIndex,
            resultCount = uiState.filteredMeetings.size,
            onSelectDay = onSelectDay,
            onSelectTimeOfDay = onSelectTimeOfDay,
            onSelectAttendanceMode = onSelectAttendanceMode,
            onToggleMeetingType = onToggleMeetingType,
            onToggleWheelchair = onToggleWheelchair,
            onToggleStartingSoon = onToggleStartingSoon,
            onClearFilters = onClearFilters,
            onDismiss = { showFiltersSheet = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MeetingsListContent(
    uiState: MeetingsUiState,
    onSelectMeeting: (Meeting) -> Unit,
    onToggleSave: (Meeting) -> Unit,
    onClearFilters: () -> Unit,
    onSwitchFeed: () -> Unit
) {
    if (uiState.filteredMeetings.isEmpty()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.meetings_empty_title),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.meetings_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onClearFilters,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_clear_filters),
                        maxLines = 1,
                        softWrap = false
                    )
                }
                OutlinedButton(
                    onClick = onSwitchFeed,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = "Change Directory",
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("meetings_list")
        ) {
            if (uiState.errorMessage != null) {
                item(key = "offline_banner") {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Showing saved offline directory cache. Tap refresh when connected.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            items(
                items = uiState.filteredMeetings,
                key = { it.id }
            ) { meeting ->
                val dist = uiState.userLocation?.let {
                    meeting.distanceMilesFrom(it.latitude, it.longitude)
                }
                MeetingCard(
                    meeting = meeting,
                    isSaved = meeting.id in uiState.savedIds,
                    distanceMiles = dist,
                    onClick = { onSelectMeeting(meeting) },
                    onToggleSave = { onToggleSave(meeting) }
                )
            }
            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MeetingsErrorState(
    errorMessage: String,
    onRetry: () -> Unit,
    onSwitchFeed: () -> Unit,
    onOpenAaOrg: () -> Unit,
    onOpenNaOrg: () -> Unit,
    onOpenOiaa: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CloudOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.meetings_error_title),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.meetings_error_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(18.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("error_retry_button")
            ) {
                Text(
                    text = stringResource(R.string.action_retry),
                    maxLines = 1,
                    softWrap = false
                )
            }
            OutlinedButton(
                onClick = onSwitchFeed,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    text = "Switch Directory",
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            AssistChip(
                onClick = onOpenAaOrg,
                label = {
                    Text(
                        text = stringResource(R.string.meetings_open_aa_org),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            )
            AssistChip(
                onClick = onOpenNaOrg,
                label = {
                    Text(
                        text = stringResource(R.string.meetings_open_na_org),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            )
            AssistChip(
                onClick = onOpenOiaa,
                label = {
                    Text(
                        text = stringResource(R.string.meetings_open_oiaa),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            )
        }
    }
}
