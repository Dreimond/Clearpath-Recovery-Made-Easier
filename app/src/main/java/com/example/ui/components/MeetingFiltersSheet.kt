package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessible
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AttendanceMode
import com.example.data.model.Fellowship
import com.example.data.model.Meeting
import com.example.viewmodel.MeetingFilters
import com.example.viewmodel.TimeOfDayFilter

val MEETING_TYPE_FILTER_OPTIONS = listOf(
    "O" to "Open",
    "C" to "Closed",
    "BE" to "Newcomer",
    "B" to "Big Book",
    "ST" to "Step Study",
    "D" to "Discussion",
    "SP" to "Speaker",
    "W" to "Women",
    "M" to "Men",
    "LGBTQ" to "LGBTQ+",
    "S" to "Spanish"
)

val NA_MEETING_TYPE_FILTER_OPTIONS = listOf(
    "O" to "Open",
    "C" to "Closed",
    "BE" to "Newcomer",
    "BT" to "Basic Text",
    "JFT" to "Just for Today",
    "ST" to "Step Study",
    "D" to "Discussion",
    "SP" to "Speaker",
    "W" to "Women",
    "M" to "Men",
    "LGBTQ" to "LGBTQ+",
    "S" to "Spanish"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MeetingFiltersSheet(
    fellowship: Fellowship = Fellowship.AA,
    filters: MeetingFilters,
    todayIndex: Int,
    resultCount: Int,
    onSelectDay: (Int?) -> Unit,
    onSelectTimeOfDay: (TimeOfDayFilter) -> Unit,
    onSelectAttendanceMode: (AttendanceMode?) -> Unit,
    onToggleMeetingType: (String) -> Unit,
    onToggleWheelchair: () -> Unit,
    onToggleStartingSoon: () -> Unit,
    onClearFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val typeOptions = if (fellowship == Fellowship.NA) {
        NA_MEETING_TYPE_FILTER_OPTIONS
    } else {
        MEETING_TYPE_FILTER_OPTIONS
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = stringResource(R.string.filters_sheet_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Narrow meetings by day, schedule, accessibility, format, or focus.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))
                FilterSectionTitle("Day of Week")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterChip(
                        selected = filters.selectedDay == todayIndex,
                        onClick = { onSelectDay(todayIndex) },
                        label = { Text("Today (${Meeting.dayShortName(todayIndex)})", maxLines = 1, softWrap = false) },
                        modifier = Modifier.testTag("sheet_day_today")
                    )
                    FilterChip(
                        selected = filters.selectedDay == null,
                        onClick = { onSelectDay(null) },
                        label = { Text("All Days", maxLines = 1, softWrap = false) },
                        modifier = Modifier.testTag("sheet_day_all")
                    )
                    (0..6).filter { it != todayIndex }.forEach { day ->
                        FilterChip(
                            selected = filters.selectedDay == day,
                            onClick = { onSelectDay(day) },
                            label = { Text(Meeting.dayShortName(day), maxLines = 1, softWrap = false) },
                            modifier = Modifier.testTag("sheet_day_$day")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                FilterSectionTitle("Accessibility & Timing")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterChip(
                        selected = filters.startingSoonOnly,
                        onClick = onToggleStartingSoon,
                        label = { Text(stringResource(R.string.filter_starting_soon), maxLines = 1, softWrap = false) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ),
                        modifier = Modifier.testTag("sheet_filter_starting_soon")
                    )
                    FilterChip(
                        selected = filters.wheelchairOnly,
                        onClick = onToggleWheelchair,
                        label = { Text(stringResource(R.string.filter_wheelchair), maxLines = 1, softWrap = false) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Accessible, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("sheet_filter_wheelchair")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                FilterSectionTitle(stringResource(R.string.filter_time_of_day))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(
                        TimeOfDayFilter.MORNING,
                        TimeOfDayFilter.AFTERNOON,
                        TimeOfDayFilter.EVENING,
                        TimeOfDayFilter.LATE_NIGHT
                    ).forEach { slot ->
                        val isSelected = filters.timeOfDay == slot
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectTimeOfDay(slot) },
                            label = { Text("${slot.label} (${slot.shortRange})", maxLines = 1, softWrap = false) },
                            leadingIcon = if (isSelected) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.testTag("filter_time_${slot.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                FilterSectionTitle("Attendance")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterChip(
                        selected = filters.attendanceMode == AttendanceMode.IN_PERSON,
                        onClick = { onSelectAttendanceMode(AttendanceMode.IN_PERSON) },
                        label = { Text("In-Person", maxLines = 1, softWrap = false) },
                        leadingIcon = {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("filter_in_person_chip")
                    )
                    FilterChip(
                        selected = filters.attendanceMode == AttendanceMode.ONLINE,
                        onClick = { onSelectAttendanceMode(AttendanceMode.ONLINE) },
                        label = { Text("Online", maxLines = 1, softWrap = false) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("filter_online_chip")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                FilterSectionTitle(stringResource(R.string.filter_meeting_type))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    typeOptions.forEach { (code, label) ->
                        val selected = code in filters.selectedTypes
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleMeetingType(code) },
                            label = { Text(label, maxLines = 1, softWrap = false) },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.testTag("filter_type_${code.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                OutlinedButton(
                    onClick = onClearFilters,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("sheet_reset_filters_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_reset),
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("sheet_apply_filters_button")
                ) {
                    Text(
                        text = "Show $resultCount Meetings",
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}
