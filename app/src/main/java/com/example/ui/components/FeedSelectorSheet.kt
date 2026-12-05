package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Fellowship
import com.example.data.model.MeetingFeedSource
import com.example.data.model.WorldRegion
import com.example.data.repository.GlobalRegistriesCatalog
import com.example.data.repository.GlobalRegistry
import com.example.ui.util.IntentActions

private enum class DirectorySheetTab {
    LIVE_FEEDS,
    ALL_NA_WORLDWIDE,
    GLOBAL_REGISTRIES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedSelectorSheet(
    activeFeedId: String,
    activeFellowship: Fellowship = Fellowship.AA,
    currentCustomUrl: String,
    worldwideNaServiceBodies: List<MeetingFeedSource> = emptyList(),
    isLoadingNaServiceBodies: Boolean = false,
    naServiceBodiesError: String? = null,
    onSelectOfficialFeed: (String) -> Unit,
    onSelectDynamicFeed: (MeetingFeedSource) -> Unit = {},
    onRetryLoadNaServiceBodies: () -> Unit = {},
    onApplyCustomFeed: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableStateOf(DirectorySheetTab.LIVE_FEEDS) }
    var customUrlInput by remember(currentCustomUrl) { mutableStateOf(currentCustomUrl) }
    var searchQuery by remember { mutableStateOf("") }
    var fellowshipFilter by remember(activeFellowship) { mutableStateOf<Fellowship?>(activeFellowship) }
    var regionFilter by remember { mutableStateOf<WorldRegion?>(null) }
    var ruralOnlyFilter by remember { mutableStateOf(false) }

    val filteredFeeds = remember(searchQuery, fellowshipFilter, regionFilter, ruralOnlyFilter, activeFeedId) {
        val q = searchQuery.trim()
        MeetingFeedSource.OFFICIAL_FEEDS
            .filter { feed ->
                val matchesFellowship = fellowshipFilter == null || feed.fellowship == fellowshipFilter
                val matchesRegion = regionFilter == null || feed.worldRegion == regionFilter
                val matchesRural = !ruralOnlyFilter || feed.isRuralOrStatewide
                val matchesQuery = q.isEmpty() ||
                    feed.name.contains(q, ignoreCase = true) ||
                    feed.regionLabel.contains(q, ignoreCase = true) ||
                    feed.worldRegion.label.contains(q, ignoreCase = true) ||
                    feed.fellowship.shortLabel.contains(q, ignoreCase = true) ||
                    feed.fellowship.fullName.contains(q, ignoreCase = true) ||
                    (feed.isRuralOrStatewide && ("rural".contains(q, ignoreCase = true) || "statewide".contains(q, ignoreCase = true)))
                matchesFellowship && matchesRegion && matchesRural && matchesQuery
            }
            .sortedWith(
                compareBy<MeetingFeedSource>(
                    { if (q.isEmpty() && regionFilter == null && !ruralOnlyFilter && it.id == activeFeedId) 0 else 1 },
                    { if (it.worldRegion == WorldRegion.WORLDWIDE) 0 else 1 },
                    { it.regionLabel.lowercase() },
                    { it.name.lowercase() }
                )
            )
    }

    val filteredNaServiceBodies = remember(worldwideNaServiceBodies, searchQuery, regionFilter, activeFeedId) {
        val q = searchQuery.trim()
        worldwideNaServiceBodies.filter { feed ->
            val matchesRegion = regionFilter == null || feed.worldRegion == regionFilter
            val matchesQuery = q.isEmpty() ||
                feed.name.contains(q, ignoreCase = true) ||
                feed.regionLabel.contains(q, ignoreCase = true) ||
                feed.worldRegion.label.contains(q, ignoreCase = true)
            matchesRegion && matchesQuery
        }
    }

    val filteredRegistries = remember(searchQuery, fellowshipFilter, regionFilter) {
        val q = searchQuery.trim()
        GlobalRegistriesCatalog.allRegistries.filter { reg ->
            val matchesFellowship = fellowshipFilter == null || reg.fellowship == fellowshipFilter
            val matchesRegion = regionFilter == null || reg.worldRegion == regionFilter
            val matchesQuery = q.isEmpty() ||
                reg.name.contains(q, ignoreCase = true) ||
                reg.countryOrArea.contains(q, ignoreCase = true) ||
                reg.description.contains(q, ignoreCase = true) ||
                reg.worldRegion.label.contains(q, ignoreCase = true) ||
                reg.fellowship.shortLabel.contains(q, ignoreCase = true) ||
                reg.fellowship.fullName.contains(q, ignoreCase = true)
            matchesFellowship && matchesRegion && matchesQuery
        }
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
            // Fixed header with Live Feeds / Global Registries toggle, fellowship & world region filters, and search
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = stringResource(R.string.meetings_feed_selector_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.meetings_feed_selector_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Mode Switcher: Built-in Feeds vs All Worldwide N.A. (BMLT 1,200+) vs Global Registries
                val naLiveLabel = if (worldwideNaServiceBodies.isNotEmpty()) {
                    "All N.A. (${worldwideNaServiceBodies.size})"
                } else {
                    "All N.A. (1.2k+)"
                }
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("directory_sheet_mode_switcher")
                ) {
                    SegmentedButton(
                        selected = selectedTab == DirectorySheetTab.LIVE_FEEDS,
                        onClick = { selectedTab = DirectorySheetTab.LIVE_FEEDS },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                        modifier = Modifier.testTag("directory_tab_live_feeds")
                    ) {
                        Text(
                            text = "Feeds (${MeetingFeedSource.OFFICIAL_FEEDS.size})",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    SegmentedButton(
                        selected = selectedTab == DirectorySheetTab.ALL_NA_WORLDWIDE,
                        onClick = {
                            selectedTab = DirectorySheetTab.ALL_NA_WORLDWIDE
                            if (worldwideNaServiceBodies.isEmpty() && !isLoadingNaServiceBodies) {
                                onRetryLoadNaServiceBodies()
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                        modifier = Modifier.testTag("directory_tab_all_na_worldwide")
                    ) {
                        Text(
                            text = naLiveLabel,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    SegmentedButton(
                        selected = selectedTab == DirectorySheetTab.GLOBAL_REGISTRIES,
                        onClick = { selectedTab = DirectorySheetTab.GLOBAL_REGISTRIES },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                        modifier = Modifier.testTag("directory_tab_global_registries")
                    ) {
                        Text(
                            text = "Global (${GlobalRegistriesCatalog.allRegistries.size})",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Fellowship filter chips (shown on Built-in Feeds and Global Registries tabs)
                if (selectedTab != DirectorySheetTab.ALL_NA_WORLDWIDE) {
                    val totalAll = if (selectedTab == DirectorySheetTab.LIVE_FEEDS) {
                        MeetingFeedSource.OFFICIAL_FEEDS.size
                    } else {
                        GlobalRegistriesCatalog.allRegistries.size
                    }
                    val totalAa = if (selectedTab == DirectorySheetTab.LIVE_FEEDS) {
                        MeetingFeedSource.AA_FEEDS.size
                    } else {
                        GlobalRegistriesCatalog.aaRegistries.size
                    }
                    val totalNa = if (selectedTab == DirectorySheetTab.LIVE_FEEDS) {
                        MeetingFeedSource.NA_FEEDS.size
                    } else {
                        GlobalRegistriesCatalog.naRegistries.size
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = fellowshipFilter == null,
                            onClick = { fellowshipFilter = null },
                            label = {
                                Text(
                                    text = "All ($totalAll)",
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            modifier = Modifier.testTag("feed_filter_all")
                        )
                        FilterChip(
                            selected = fellowshipFilter == Fellowship.AA,
                            onClick = { fellowshipFilter = Fellowship.AA },
                            label = {
                                Text(
                                    text = "A.A. ($totalAa)",
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            modifier = Modifier.testTag("feed_filter_aa")
                        )
                        FilterChip(
                            selected = fellowshipFilter == Fellowship.NA,
                            onClick = { fellowshipFilter = Fellowship.NA },
                            label = {
                                Text(
                                    text = "N.A. ($totalNa)",
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            modifier = Modifier.testTag("feed_filter_na")
                        )
                    }
                }

                // World Region + Rural & Statewide filter chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("feed_world_region_chips")
                ) {
                    FilterChip(
                        selected = regionFilter == null && !ruralOnlyFilter,
                        onClick = {
                            regionFilter = null
                            ruralOnlyFilter = false
                        },
                        label = { Text("All Regions", maxLines = 1, softWrap = false) }
                    )
                    if (selectedTab == DirectorySheetTab.LIVE_FEEDS) {
                        FilterChip(
                            selected = ruralOnlyFilter,
                            onClick = { ruralOnlyFilter = !ruralOnlyFilter },
                            label = { Text("Rural & Statewide", maxLines = 1, softWrap = false) },
                            modifier = Modifier.testTag("region_chip_rural_statewide")
                        )
                    }
                    WorldRegion.entries.forEach { region ->
                        FilterChip(
                            selected = regionFilter == region,
                            onClick = { regionFilter = if (regionFilter == region) null else region },
                            label = { Text(region.label, maxLines = 1, softWrap = false) },
                            modifier = Modifier.testTag("region_chip_${region.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = when (selectedTab) {
                                DirectorySheetTab.LIVE_FEEDS ->
                                    "Search city, state, Area 01–93 (${MeetingFeedSource.OFFICIAL_FEEDS.size} feeds)..."
                                DirectorySheetTab.ALL_NA_WORLDWIDE ->
                                    "Search all ${worldwideNaServiceBodies.size.takeIf { it > 0 } ?: 1200}+ N.A. zones, regions & areas..."
                                DirectorySheetTab.GLOBAL_REGISTRIES ->
                                    "Search country or global A.A./N.A. registry..."
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.cd_clear_search))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("feed_search_input")
                )

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Smooth lazy scrolling list
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                if (selectedTab == DirectorySheetTab.LIVE_FEEDS) {
                    if (filteredFeeds.isEmpty()) {
                        item(key = "empty_search_feeds") {
                            EmptyDirectorySearchCard(
                                query = searchQuery,
                                hint = "Try switching to Global Registries for national A.A./N.A. portals, clearing region filters, or entering a custom TSML/BMLT URL below."
                            )
                        }
                    } else {
                        items(
                            items = filteredFeeds,
                            key = { it.id }
                        ) { feed ->
                            LiveFeedOptionCard(
                                feed = feed,
                                isSelected = feed.id == activeFeedId,
                                onClick = { onSelectOfficialFeed(feed.id) }
                            )
                        }
                    }

                    item(key = "custom_feed_section") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = stringResource(R.string.meetings_custom_feed_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = customUrlInput,
                                onValueChange = { customUrlInput = it },
                                placeholder = { Text(stringResource(R.string.meetings_custom_feed_hint)) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_feed_url_input")
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { onApplyCustomFeed(customUrlInput) },
                                enabled = customUrlInput.isNotBlank(),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("custom_feed_apply_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.meetings_custom_feed_apply),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                } else if (selectedTab == DirectorySheetTab.ALL_NA_WORLDWIDE) {
                    when {
                        isLoadingNaServiceBodies && worldwideNaServiceBodies.isEmpty() -> {
                            item(key = "loading_na_service_bodies") {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            strokeWidth = 2.5.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Syncing all worldwide N.A. service bodies…",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Loading 1,200+ official Zones, Regions, and Areas directly from the BMLT Aggregator.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        naServiceBodiesError != null && worldwideNaServiceBodies.isEmpty() -> {
                            item(key = "error_na_service_bodies") {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "Could not load worldwide N.A. index",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = naServiceBodiesError,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        FilledTonalButton(
                                            onClick = onRetryLoadNaServiceBodies,
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("retry_na_service_bodies_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Retry Sync", maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }
                        filteredNaServiceBodies.isEmpty() -> {
                            item(key = "empty_na_service_bodies") {
                                EmptyDirectorySearchCard(
                                    query = searchQuery,
                                    hint = "Try searching by state, country, county, or clearing the world region filter."
                                )
                            }
                        }
                        else -> {
                            items(
                                items = filteredNaServiceBodies,
                                key = { it.id }
                            ) { serviceBodyFeed ->
                                LiveFeedOptionCard(
                                    feed = serviceBodyFeed,
                                    isSelected = serviceBodyFeed.id == activeFeedId,
                                    onClick = { onSelectDynamicFeed(serviceBodyFeed) }
                                )
                            }
                        }
                    }
                } else {
                    if (filteredRegistries.isEmpty()) {
                        item(key = "empty_search_registries") {
                            EmptyDirectorySearchCard(
                                query = searchQuery,
                                hint = "Try clearing the region or fellowship filter, or open A.A. World Services / NAWS Global Locator for 180+ countries."
                            )
                        }
                    } else {
                        items(
                            items = filteredRegistries,
                            key = { it.id }
                        ) { registry ->
                            GlobalRegistryOptionCard(
                                registry = registry,
                                onLoadLiveFeed = registry.liveFeedId?.let { liveId ->
                                    { onSelectOfficialFeed(liveId) }
                                },
                                onOpenWebsite = { IntentActions.openUrl(context, registry.url) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveFeedOptionCard(
    feed: MeetingFeedSource,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isWorldwideOnline = feed.worldRegion == WorldRegion.WORLDWIDE
    OutlinedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("feed_option_${feed.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Icon(
                imageVector = if (isWorldwideOnline) Icons.Rounded.Language else Icons.Rounded.Public,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FellowshipBadge(fellowship = feed.fellowship)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = feed.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = feed.regionLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (feed.isRuralOrStatewide) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Rural / Area",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun GlobalRegistryOptionCard(
    registry: GlobalRegistry,
    onLoadLiveFeed: (() -> Unit)?,
    onOpenWebsite: () -> Unit
) {
    OutlinedCard(
        onClick = onOpenWebsite,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("registry_option_${registry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FellowshipBadge(fellowship = registry.fellowship)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = registry.worldRegion.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = registry.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = registry.countryOrArea,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = registry.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (onLoadLiveFeed != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilledTonalButton(
                        onClick = onLoadLiveFeed,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "Load Live Feed",
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenWebsite,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "Official Site",
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onOpenWebsite,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = "Open Official Registry",
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FellowshipBadge(fellowship: Fellowship) {
    Surface(
        color = if (fellowship == Fellowship.NA) {
            MaterialTheme.colorScheme.tertiaryContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        contentColor = if (fellowship == Fellowship.NA) {
            MaterialTheme.colorScheme.onTertiaryContainer
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        },
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = fellowship.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun EmptyDirectorySearchCard(
    query: String,
    hint: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (query.isNotBlank()) "No matches for \"$query\"" else "No directories in this filter",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
