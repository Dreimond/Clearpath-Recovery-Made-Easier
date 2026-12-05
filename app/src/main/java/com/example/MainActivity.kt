package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ThemeMode
import com.example.ui.components.CrisisHelpSheet
import com.example.ui.components.FeedSelectorSheet
import com.example.ui.components.MeetingDetailSheet
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.MeetingsScreen
import com.example.ui.screens.MyRecoveryScreen
import com.example.ui.screens.ResourcesScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SettingsAndSupportScreen
import com.example.ui.theme.ClearPathTheme
import com.example.viewmodel.ClearPathViewModel
import com.example.viewmodel.RecoveryViewModel

private enum class AppDestination(
    val titleRes: Int,
    val navLabelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTagName: String
) {
    MEETINGS(
        titleRes = R.string.app_name,
        navLabelRes = R.string.nav_meetings,
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTagName = "nav_tab_meetings"
    ),
    RECOVERY(
        titleRes = R.string.nav_recovery,
        navLabelRes = R.string.nav_recovery_short,
        selectedIcon = Icons.Rounded.SelfImprovement,
        unselectedIcon = Icons.Outlined.SelfImprovement,
        testTagName = "nav_tab_recovery"
    ),
    RESOURCES(
        titleRes = R.string.nav_resources,
        navLabelRes = R.string.nav_resources,
        selectedIcon = Icons.Rounded.VolunteerActivism,
        unselectedIcon = Icons.Outlined.VolunteerActivism,
        testTagName = "nav_tab_resources"
    ),
    GUIDE(
        titleRes = R.string.nav_guide,
        navLabelRes = R.string.nav_guide,
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTagName = "nav_tab_guide"
    ),
    SAVED(
        titleRes = R.string.nav_saved,
        navLabelRes = R.string.nav_saved,
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTagName = "nav_tab_saved"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val recoveryViewModel: RecoveryViewModel = viewModel()
            val recoveryState by recoveryViewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (recoveryState.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            ClearPathTheme(darkTheme = darkTheme) {
                ClearPathApp(recoveryViewModel = recoveryViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClearPathApp(
    meetingsViewModel: ClearPathViewModel = viewModel(),
    recoveryViewModel: RecoveryViewModel = viewModel()
) {
    val uiState by meetingsViewModel.uiState.collectAsStateWithLifecycle()
    val recoveryState by recoveryViewModel.uiState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppDestination.MEETINGS) }
    var showSettingsScreen by rememberSaveable { mutableStateOf(false) }

    if (showSettingsScreen) {
        SettingsAndSupportScreen(
            themeMode = recoveryState.themeMode,
            onSelectThemeMode = recoveryViewModel::setThemeMode,
            onClearPersonalData = recoveryViewModel::clearAllPersonalRecoveryData,
            onBack = { showSettingsScreen = false }
        )
        return
    }

    BackHandler(enabled = currentTab != AppDestination.MEETINGS) {
        currentTab = AppDestination.MEETINGS
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Text(
                                text = stringResource(currentTab.titleRes),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        actions = {
                            FilledTonalButton(
                                onClick = meetingsViewModel::openCrisisSheet,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                ),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .testTag("top_bar_urgent_help_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Emergency,
                                    contentDescription = stringResource(R.string.cd_urgent_help),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_urgent_help),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                            IconButton(
                                onClick = { showSettingsScreen = true },
                                modifier = Modifier.testTag("top_bar_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = stringResource(R.string.cd_open_settings),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 0.dp
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentTab == dest
                            val label = stringResource(dest.navLabelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = dest },
                                icon = {
                                    DestinationIcon(
                                        dest = dest,
                                        selected = selected,
                                        savedCount = uiState.savedIds.size
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTagName)
                            )
                        }
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.size(12.dp))
                        AppDestination.entries.forEach { dest ->
                            val selected = currentTab == dest
                            val label = stringResource(dest.navLabelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = dest },
                                icon = {
                                    DestinationIcon(
                                        dest = dest,
                                        selected = selected,
                                        savedCount = uiState.savedIds.size
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTagName)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Crossfade(
                        targetState = currentTab,
                        animationSpec = tween(durationMillis = 180),
                        label = "tab_crossfade"
                    ) { tab ->
                        when (tab) {
                            AppDestination.MEETINGS -> MeetingsScreen(
                                uiState = uiState,
                                onSelectFellowship = meetingsViewModel::selectFellowship,
                                onSearchChange = meetingsViewModel::updateSearchQuery,
                                onSelectViewMode = meetingsViewModel::setViewMode,
                                onSelectDay = meetingsViewModel::selectDay,
                                onSelectTimeOfDay = meetingsViewModel::selectTimeOfDay,
                                onSelectAttendanceMode = meetingsViewModel::selectAttendanceMode,
                                onToggleMeetingType = meetingsViewModel::toggleMeetingType,
                                onToggleWheelchair = meetingsViewModel::toggleWheelchairOnly,
                                onToggleStartingSoon = meetingsViewModel::toggleStartingSoon,
                                onClearFilters = meetingsViewModel::clearAllFilters,
                                onOpenFeedSelector = meetingsViewModel::openFeedSelector,
                                onRefresh = meetingsViewModel::refreshCurrentFeed,
                                onLocationPermissionResult = meetingsViewModel::onLocationPermissionResult,
                                onToggleNearMe = meetingsViewModel::toggleSortByDistance,
                                onSelectMeeting = meetingsViewModel::openMeetingDetail,
                                onToggleSave = meetingsViewModel::toggleSaveMeeting
                            )

                            AppDestination.RECOVERY -> MyRecoveryScreen(
                                uiState = recoveryState,
                                onSetSobrietyDateMillis = recoveryViewModel::setSobrietyStartDateMillis,
                                onPledgeToday = recoveryViewModel::pledgeToday,
                                onSaveContact = recoveryViewModel::saveContact,
                                onDeleteContact = recoveryViewModel::deleteContact,
                                onAddCheckIn = recoveryViewModel::addCheckIn,
                                onDeleteCheckIn = recoveryViewModel::deleteCheckIn,
                                onOpenCrisisSheet = meetingsViewModel::openCrisisSheet
                            )

                            AppDestination.RESOURCES -> ResourcesScreen(
                                onOpenCrisisSheet = meetingsViewModel::openCrisisSheet,
                                onOpenSettings = { showSettingsScreen = true }
                            )

                            AppDestination.GUIDE -> GuideScreen()

                            AppDestination.SAVED -> SavedScreen(
                                savedMeetings = uiState.savedMeetings,
                                userLocation = uiState.userLocation,
                                onSelectMeeting = meetingsViewModel::openMeetingDetail,
                                onRemoveSaved = { meetingsViewModel.removeSavedMeeting(it.id) },
                                onBrowseMeetings = { currentTab = AppDestination.MEETINGS }
                            )
                        }
                    }
                }
            }
        }
    }

    // Meeting detail modal sheet
    val selectedMeeting = uiState.selectedMeeting
    if (selectedMeeting != null) {
        val dist = uiState.userLocation?.let {
            selectedMeeting.distanceMilesFrom(it.latitude, it.longitude)
        }
        MeetingDetailSheet(
            meeting = selectedMeeting,
            isSaved = selectedMeeting.id in uiState.savedIds,
            distanceMiles = dist,
            onToggleSave = { meetingsViewModel.toggleSaveMeeting(selectedMeeting) },
            onDismiss = meetingsViewModel::closeMeetingDetail
        )
    }

    // Intergroup feed selector modal sheet
    if (uiState.showFeedSelectorSheet) {
        FeedSelectorSheet(
            activeFeedId = uiState.activeFeed.id,
            activeFellowship = uiState.activeFellowship,
            currentCustomUrl = uiState.customFeedUrl,
            worldwideNaServiceBodies = uiState.worldwideNaServiceBodies,
            isLoadingNaServiceBodies = uiState.isLoadingNaServiceBodies,
            naServiceBodiesError = uiState.naServiceBodiesError,
            onSelectOfficialFeed = meetingsViewModel::selectOfficialFeed,
            onSelectDynamicFeed = meetingsViewModel::selectDynamicFeed,
            onRetryLoadNaServiceBodies = { meetingsViewModel.loadWorldwideNaServiceBodies(forceRefresh = true) },
            onApplyCustomFeed = meetingsViewModel::applyCustomFeedUrl,
            onDismiss = meetingsViewModel::closeFeedSelector
        )
    }

    // Immediate 24/7 crisis help modal sheet (now includes Sponsor & Trusted Contacts quick-dial!)
    if (uiState.showCrisisSheet) {
        CrisisHelpSheet(
            trustedContacts = recoveryState.contacts,
            onDismiss = meetingsViewModel::closeCrisisSheet
        )
    }
}

@Composable
private fun DestinationIcon(
    dest: AppDestination,
    selected: Boolean,
    savedCount: Int
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    val desc = stringResource(dest.titleRes)
    if (dest == AppDestination.SAVED && savedCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(if (savedCount > 99) "99+" else savedCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = desc)
        }
    } else {
        Icon(imageVector = icon, contentDescription = desc)
    }
}
