package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Fellowship
import com.example.data.model.LiteratureItem
import com.example.data.model.RecoveryArticle
import com.example.data.model.RecoveryResource
import com.example.data.model.WorldRegion
import com.example.data.repository.GlobalRegistriesCatalog
import com.example.data.repository.GlobalRegistry
import com.example.data.repository.ResourcesCatalog
import com.example.ui.util.IntentActions

private enum class ResourceSectionFilter(val label: String) {
    ALL("All"),
    GLOBAL_REGISTRIES("Global Registries"),
    HOTLINES("24/7 Hotlines"),
    LITERATURE("A.A. Literature"),
    NA_LITERATURE("N.A. Literature"),
    ARTICLES("Support Articles"),
    ORGANIZATIONS("Organizations")
}

@Composable
fun ResourcesScreen(
    onOpenCrisisSheet: () -> Unit,
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedSection by remember { mutableStateOf(ResourceSectionFilter.ALL) }
    var registryFellowshipFilter by remember { mutableStateOf<Fellowship?>(null) }
    var registryRegionFilter by remember { mutableStateOf<WorldRegion?>(null) }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .testTag("resources_list")
        ) {
            // Serene Hero Banner
            item(key = "hero_banner") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_recovery_hero_1796184650118),
                        contentDescription = stringResource(R.string.cd_hero_recovery),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xD9102A26),
                                        Color(0x99163B36),
                                        Color(0x26163B36)
                                    )
                                )
                            )
                    )
                    Column(
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.resources_hero_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.resources_hero_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            // Prominent "Get Help Now" Crisis CTA Card
            item(key = "get_help_now_card") {
                ElevatedCard(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("get_help_now_card")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary,
                                shape = CircleShape,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.SupportAgent,
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Need to talk to someone right now?",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.resources_get_help_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.88f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = onOpenCrisisSheet,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("get_help_now_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Emergency,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.action_get_help_now),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // Section Filter Chips
            item(key = "section_chips") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("resources_section_chips")
                ) {
                    ResourceSectionFilter.entries.forEach { section ->
                        FilterChip(
                            selected = selectedSection == section,
                            onClick = { selectedSection = section },
                            label = {
                                Text(
                                    text = section.label,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            modifier = Modifier.testTag("resources_filter_${section.name.lowercase()}")
                        )
                    }
                }
            }

            // 0. Global A.A. & N.A. Registries Worldwide
            if (selectedSection == ResourceSectionFilter.ALL || selectedSection == ResourceSectionFilter.GLOBAL_REGISTRIES) {
                item(key = "hdr_global_registries") {
                    SectionHeading(
                        title = "Global A.A. & N.A. Registries",
                        subtitle = "Official worldwide, continental, and national A.A. & N.A. meeting registries (${GlobalRegistriesCatalog.allRegistries.size} directories)"
                    )
                }

                if (selectedSection == ResourceSectionFilter.GLOBAL_REGISTRIES) {
                    item(key = "global_registries_filters") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                FilterChip(
                                    selected = registryFellowshipFilter == null,
                                    onClick = { registryFellowshipFilter = null },
                                    label = { Text("All (${GlobalRegistriesCatalog.allRegistries.size})", maxLines = 1, softWrap = false) }
                                )
                                FilterChip(
                                    selected = registryFellowshipFilter == Fellowship.AA,
                                    onClick = { registryFellowshipFilter = Fellowship.AA },
                                    label = { Text("A.A. (${GlobalRegistriesCatalog.aaRegistries.size})", maxLines = 1, softWrap = false) }
                                )
                                FilterChip(
                                    selected = registryFellowshipFilter == Fellowship.NA,
                                    onClick = { registryFellowshipFilter = Fellowship.NA },
                                    label = { Text("N.A. (${GlobalRegistriesCatalog.naRegistries.size})", maxLines = 1, softWrap = false) }
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                FilterChip(
                                    selected = registryRegionFilter == null,
                                    onClick = { registryRegionFilter = null },
                                    label = { Text("All Regions", maxLines = 1, softWrap = false) }
                                )
                                WorldRegion.entries.forEach { region ->
                                    FilterChip(
                                        selected = registryRegionFilter == region,
                                        onClick = { registryRegionFilter = if (registryRegionFilter == region) null else region },
                                        label = { Text(region.label, maxLines = 1, softWrap = false) }
                                    )
                                }
                            }
                        }
                    }

                    val displayedRegistries = GlobalRegistriesCatalog.allRegistries.filter { reg ->
                        (registryFellowshipFilter == null || reg.fellowship == registryFellowshipFilter) &&
                            (registryRegionFilter == null || reg.worldRegion == registryRegionFilter)
                    }
                    items(
                        items = displayedRegistries,
                        key = { "res_reg_${it.id}" }
                    ) { registry ->
                        ResourcesGlobalRegistryCard(
                            registry = registry,
                            onOpen = { IntentActions.openUrl(context, registry.url) }
                        )
                    }
                } else {
                    val flagshipRegistries = GlobalRegistriesCatalog.allRegistries.filter {
                        it.worldRegion == WorldRegion.WORLDWIDE
                    }
                    items(
                        items = flagshipRegistries,
                        key = { "res_reg_flagship_${it.id}" }
                    ) { registry ->
                        ResourcesGlobalRegistryCard(
                            registry = registry,
                            onOpen = { IntentActions.openUrl(context, registry.url) }
                        )
                    }
                    item(key = "view_all_global_registries_cta") {
                        FilledTonalButton(
                            onClick = { selectedSection = ResourceSectionFilter.GLOBAL_REGISTRIES },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("view_all_global_registries_button")
                        ) {
                            Text(
                                text = "Browse All ${GlobalRegistriesCatalog.allRegistries.size} National & Global Registries",
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // 1. Immediate 24/7 Helplines
            if (selectedSection == ResourceSectionFilter.ALL || selectedSection == ResourceSectionFilter.HOTLINES) {
                item(key = "hdr_hotlines") {
                    SectionHeading(
                        title = stringResource(R.string.resources_immediate_section),
                        subtitle = "Free, confidential support available 24 hours a day"
                    )
                }
                items(
                    items = ResourcesCatalog.immediateHelplines,
                    key = { "hotline_${it.id}" }
                ) { resource ->
                    ResourceCard(
                        resource = resource,
                        onCall = { phone -> IntentActions.dialPhone(context, phone) },
                        onText = { num, body -> IntentActions.sendSms(context, num, body) },
                        onOpenWebsite = { url -> IntentActions.openUrl(context, url) }
                    )
                }
            }

            // 2. Curated A.A. Literature Library
            if (selectedSection == ResourceSectionFilter.ALL || selectedSection == ResourceSectionFilter.LITERATURE) {
                item(key = "hdr_literature") {
                    SectionHeading(
                        title = stringResource(R.string.resources_literature_section),
                        subtitle = "Official Alcoholics Anonymous books, pamphlets, and daily readings"
                    )
                }
                items(
                    items = ResourcesCatalog.aaLiterature,
                    key = { it.id }
                ) { item ->
                    LiteratureCard(
                        item = item,
                        ctaLabel = "Read on AA.org",
                        onOpen = { IntentActions.openUrl(context, item.url) }
                    )
                }
            }

            // 2b. Curated N.A. Literature & Pamphlets
            if (selectedSection == ResourceSectionFilter.ALL || selectedSection == ResourceSectionFilter.NA_LITERATURE) {
                item(key = "hdr_na_literature") {
                    SectionHeading(
                        title = stringResource(R.string.resources_na_literature_section),
                        subtitle = "Official Narcotics Anonymous Basic Text, Just for Today, and newcomer pamphlets"
                    )
                }
                items(
                    items = ResourcesCatalog.naLiterature,
                    key = { it.id }
                ) { item ->
                    LiteratureCard(
                        item = item,
                        ctaLabel = "Read on NA.org",
                        onOpen = { IntentActions.openUrl(context, item.url) }
                    )
                }
            }

            // 3. Curated Addiction Recovery Support Articles
            if (selectedSection == ResourceSectionFilter.ALL || selectedSection == ResourceSectionFilter.ARTICLES) {
                item(key = "hdr_articles") {
                    SectionHeading(
                        title = stringResource(R.string.resources_articles_section),
                        subtitle = "Evidence-based reading from NIH, NIAAA, SAMHSA, and recovery educators"
                    )
                }
                items(
                    items = ResourcesCatalog.recoveryArticles,
                    key = { it.id }
                ) { article ->
                    RecoveryArticleCard(
                        article = article,
                        onOpen = { IntentActions.openUrl(context, article.url) }
                    )
                }
            }

            // 4. Trusted Recovery Organizations
            if (selectedSection == ResourceSectionFilter.ALL || selectedSection == ResourceSectionFilter.ORGANIZATIONS) {
                item(key = "hdr_orgs") {
                    SectionHeading(
                        title = stringResource(R.string.resources_directory_section),
                        subtitle = "Mutual-aid fellowships, treatment locators, and family groups"
                    )
                }
                val nonUrgentOrgs = ResourcesCatalog.allResources.filterNot { it.isUrgent }
                items(
                    items = nonUrgentOrgs,
                    key = { "org_${it.id}" }
                ) { resource ->
                    ResourceCard(
                        resource = resource,
                        onCall = { phone -> IntentActions.dialPhone(context, phone) },
                        onText = { num, body -> IntentActions.sendSms(context, num, body) },
                        onOpenWebsite = { url -> IntentActions.openUrl(context, url) }
                    )
                }
            }

            // Medical Safety Callout
            item(key = "medical_safety_card") {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocalHospital,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.resources_safety_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.resources_safety_body),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            item(key = "resources_support_clearpath") {
                OutlinedCard(
                    onClick = onOpenSettings,
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("resources_open_support_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Support ClearPath Development",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "ClearPath is ad-free and private. Visit Settings & Support to leave a thank-you note or voluntary tip.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item(key = "resources_bottom_spacer") {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SectionHeading(
    title: String,
    subtitle: String
) {
    Column(modifier = Modifier.padding(top = 6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LiteratureCard(
    item: LiteratureItem,
    ctaLabel: String,
    onOpen: () -> Unit
) {
    OutlinedCard(
        onClick = onOpen,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("literature_card_${item.id}")
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(16.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = item.tag,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = item.authorOrSource,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = ctaLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RecoveryArticleCard(
    article: RecoveryArticle,
    onOpen: () -> Unit
) {
    OutlinedCard(
        onClick = onOpen,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("article_card_${article.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Article,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = article.topic,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = article.readTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = article.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = article.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Read Article",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ResourceCard(
    resource: RecoveryResource,
    onCall: (String) -> Unit,
    onText: (String, String) -> Unit,
    onOpenWebsite: (String) -> Unit
) {
    OutlinedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(
            width = if (resource.isUrgent) 1.25.dp else 1.dp,
            color = if (resource.isUrgent) {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("resource_card_${resource.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(
                color = if (resource.isUrgent) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                },
                contentColor = if (resource.isUrgent) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = resource.availability,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = resource.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = resource.subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = resource.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            val callLabel = resource.phoneDisplay ?: stringResource(R.string.action_call)
            val hasCall = resource.phoneDial != null
            val hasSms = resource.smsNumber != null
            val hasWeb = resource.websiteUrl != null
            val actionCount = listOf(hasCall, hasSms, hasWeb).count { it }
            val callLabelIsLong = callLabel.length > 10

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (hasCall && (actionCount != 2 || callLabelIsLong)) {
                    Button(
                        onClick = { onCall(resource.phoneDial!!) },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        colors = if (resource.isUrgent) {
                            ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            )
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (callLabel.startsWith("Call", ignoreCase = true)) callLabel else "Call $callLabel",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Pair remaining buttons cleanly in a balanced Row (with compact 12dp padding so labels stay 100% readable)
                val pairCallInRow = hasCall && actionCount == 2 && !callLabelIsLong
                if (pairCallInRow || hasSms || hasWeb) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (pairCallInRow) {
                            Button(
                                onClick = { onCall(resource.phoneDial!!) },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                colors = if (resource.isUrgent) {
                                    ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                        contentColor = MaterialTheme.colorScheme.onTertiary
                                    )
                                } else {
                                    ButtonDefaults.buttonColors()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (callLabel.startsWith("Call", ignoreCase = true)) callLabel else "Call $callLabel",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        if (hasSms) {
                            FilledTonalButton(
                                onClick = { onText(resource.smsNumber!!, resource.smsBody.orEmpty()) },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Text ${resource.smsNumber}",
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        if (hasWeb) {
                            OutlinedButton(
                                onClick = { onOpenWebsite(resource.websiteUrl!!) },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_visit_website),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResourcesGlobalRegistryCard(
    registry: GlobalRegistry,
    onOpen: () -> Unit
) {
    OutlinedCard(
        onClick = onOpen,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("resources_registry_card_${registry.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = if (registry.fellowship == Fellowship.NA) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    contentColor = if (registry.fellowship == Fellowship.NA) {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = registry.fellowship.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = registry.worldRegion.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = registry.name,
                style = MaterialTheme.typography.titleMedium,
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Open Official Registry",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
