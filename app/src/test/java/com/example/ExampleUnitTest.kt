package com.example

import com.example.data.model.AttendanceMode
import com.example.data.model.Fellowship
import com.example.data.model.Meeting
import com.example.data.model.MeetingFeedSource
import com.example.data.model.WorldRegion
import com.example.data.repository.GlobalRegistriesCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun builtInMeetingDirectories_areValidAndUnique() {
        assertEquals(159, MeetingFeedSource.AA_FEEDS.size)
        assertEquals(142, MeetingFeedSource.NA_FEEDS.size)
        assertEquals(301, MeetingFeedSource.OFFICIAL_FEEDS.size)

        val uniqueIds = MeetingFeedSource.OFFICIAL_FEEDS.map { it.id }.toSet()
        assertEquals(MeetingFeedSource.OFFICIAL_FEEDS.size, uniqueIds.size)

        assertTrue(MeetingFeedSource.AA_FEEDS.count { it.isRuralOrStatewide } >= 89)
        assertTrue(MeetingFeedSource.NA_FEEDS.count { it.isRuralOrStatewide } >= 47)

        val expectedLocalPaIds = setOf(
            "punxsutawney_pa",
            "dubois_pa",
            "rural_pennsylvania_western",
            "na_punxsutawney_pa",
            "na_dubois_pa"
        )
        expectedLocalPaIds.forEach { id ->
            assertTrue("Missing expected PA directory $id", id in uniqueIds)
        }

        MeetingFeedSource.AA_FEEDS.forEach { feed ->
            assertEquals(Fellowship.AA, feed.fellowship)
            assertTrue("AA feed ${feed.id} must not start with na_", !feed.id.startsWith("na_", ignoreCase = true))
            assertTrue("Feed ${feed.id} must use HTTPS", feed.url.startsWith("https://"))
            if (feed.id != "oiaa_online") {
                val lat = feed.centerLat
                val lng = feed.centerLng
                assertTrue(
                    "Regional AA feed ${feed.id} needs valid coordinates",
                    lat != null && lng != null && lat in -90.0..90.0 && lng in -180.0..180.0
                )
            }
        }

        MeetingFeedSource.NA_FEEDS.forEach { feed ->
            assertEquals(Fellowship.NA, feed.fellowship)
            assertTrue("NA feed ${feed.id} must start with na_", feed.id.startsWith("na_", ignoreCase = true))
            assertTrue("Feed ${feed.id} must use HTTPS", feed.url.startsWith("https://"))
            if (feed.id != "na_virtual") {
                val lat = feed.centerLat
                val lng = feed.centerLng
                assertTrue(
                    "Regional NA feed ${feed.id} needs valid coordinates",
                    lat != null && lng != null && lat in -90.0..90.0 && lng in -180.0..180.0
                )
            }
        }

        // Confirm worldwide coverage across all 6 world regions
        val coveredFeedRegions = MeetingFeedSource.OFFICIAL_FEEDS.map { it.worldRegion }.toSet()
        assertEquals(WorldRegion.entries.toSet(), coveredFeedRegions)
    }

    @Test
    fun globalRegistriesCatalog_coversBothFellowshipsWorldwide() {
        assertEquals(53, GlobalRegistriesCatalog.allRegistries.size)
        assertEquals(29, GlobalRegistriesCatalog.aaRegistries.size)
        assertEquals(24, GlobalRegistriesCatalog.naRegistries.size)

        val uniqueRegIds = GlobalRegistriesCatalog.allRegistries.map { it.id }.toSet()
        assertEquals(GlobalRegistriesCatalog.allRegistries.size, uniqueRegIds.size)

        val feedById = MeetingFeedSource.OFFICIAL_FEEDS.associateBy { it.id }
        GlobalRegistriesCatalog.allRegistries.forEach { reg ->
            assertTrue("Registry ${reg.id} must use HTTPS", reg.url.startsWith("https://"))
            reg.liveFeedId?.let { linkedId ->
                val linkedFeed = feedById[linkedId]
                assertNotNull("Registry ${reg.id} references unknown liveFeedId $linkedId", linkedFeed)
                assertEquals(
                    "Registry ${reg.id} fellowship must match liveFeedId $linkedId",
                    reg.fellowship,
                    linkedFeed?.fellowship
                )
            }
        }

        // Both A.A. and N.A. must have official registries in every world region
        assertEquals(
            WorldRegion.entries.toSet(),
            GlobalRegistriesCatalog.aaRegistries.map { it.worldRegion }.toSet()
        )
        assertEquals(
            WorldRegion.entries.toSet(),
            GlobalRegistriesCatalog.naRegistries.map { it.worldRegion }.toSet()
        )
    }

    @Test
    fun bmltServiceBodyBuilder_andLocalRadiusScope_workAccurately() {
        val camna = MeetingFeedSource.buildNaServiceBodyFeed(
            serviceBodyId = "42",
            name = "Central Allegany Mountain Area",
            regionLabel = "Area • Tri-State Region",
            worldRegion = WorldRegion.NORTH_AMERICA
        )
        assertEquals("na_bmlt_sb_42", camna.id)
        assertEquals(Fellowship.NA, camna.fellowship)
        assertTrue(camna.url.contains("switcher=GetSearchResults"))
        assertTrue(camna.url.contains("services[]=42"))
        assertTrue(camna.url.contains("recursive=1"))

        val punxyFeed = MeetingFeedSource.AA_FEEDS.first { it.id == "punxsutawney_pa" }
        val nearMeeting = Meeting(
            id = "near_1",
            feedId = punxyFeed.id,
            name = "Punxsutawney Group",
            days = listOf(3),
            time = "19:00",
            endTime = "20:00",
            timezone = "America/New_York",
            location = "First Presbyterian",
            address = "106 E Union St",
            city = "Punxsutawney",
            state = "PA",
            postalCode = "15767",
            country = "US",
            region = "District 15",
            latitude = 40.9437,
            longitude = -78.9709,
            types = listOf("O"),
            notes = "",
            locationNotes = "",
            conferenceUrl = "",
            conferenceUrlNotes = "",
            conferencePhone = "",
            conferencePhoneNotes = "",
            groupName = "",
            websiteUrl = "",
            attendanceMode = AttendanceMode.IN_PERSON
        )
        val farMeeting = nearMeeting.copy(
            id = "far_1",
            name = "Erie Lakefront Group",
            city = "Erie",
            latitude = 42.1292,
            longitude = -80.0851
        )

        val scoped = punxyFeed.filterMeetingsForLocalScope(listOf(nearMeeting, farMeeting))
        assertEquals(1, scoped.size)
        assertEquals("near_1", scoped.first().id)
    }
}
