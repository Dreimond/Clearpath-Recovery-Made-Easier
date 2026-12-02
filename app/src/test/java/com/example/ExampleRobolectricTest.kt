package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AttendanceMode
import com.example.data.model.Fellowship
import com.example.data.model.MeetingFeedSource
import com.example.data.model.SobrietyMilestones
import com.example.data.remote.MeetingFeedService
import com.example.data.repository.ResourcesCatalog
import com.example.ui.util.IntentActions
import com.example.viewmodel.TimeOfDayFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ClearPath", appName)
    }

    @Test
    fun `parse polymorphic meeting guide json feeds accurately`() {
        val sampleJson = """
            [
              {
                "name": "Morning Serenity",
                "slug": "morning-serenity",
                "day": [1, 3, 5],
                "time": "08:00",
                "end_time": "09:00",
                "location": "Community Center",
                "address": "123 Market St",
                "city": "San Francisco",
                "state": "CA",
                "latitude": "37.7749",
                "longitude": -122.4194,
                "types": ["O", "X", "BE"],
                "conference_url": "https://zoom.us/j/123456789"
              },
              {
                "name": "Midnight Online Hope",
                "slug": "midnight-hope",
                "day": 0,
                "time": "22:30",
                "types": ["C", "ONL"],
                "conference_url": "https://zoom.us/j/987654321"
              }
            ]
        """.trimIndent()

        val service = MeetingFeedService()
        val meetings = service.parseMeetingGuideJson("test_feed", sampleJson)

        assertEquals(2, meetings.size)
        val first = meetings[0]
        assertEquals("Morning Serenity", first.name)
        assertEquals(Fellowship.AA, first.fellowship)
        assertEquals(listOf(1, 3, 5), first.days)
        assertEquals("8:00 AM", first.formattedTime())
        assertEquals(AttendanceMode.HYBRID, first.attendanceMode)
        assertTrue(TimeOfDayFilter.MORNING.matches(first.timeMinutesFromMidnight))
        assertTrue("X" in first.types)

        val second = meetings[1]
        assertEquals(AttendanceMode.ONLINE, second.attendanceMode)
        assertTrue(TimeOfDayFilter.LATE_NIGHT.matches(second.timeMinutesFromMidnight))
    }

    @Test
    fun `parse narcotics anonymous bmlt json accurately`() {
        val bmltJson = """
            [
              {
                "id_bigint": "42001",
                "meeting_name": "Just For Today Recovery",
                "weekday_tinyint": "4",
                "start_time": "19:30:00",
                "duration_time": "01:00:00",
                "venue_type": "3",
                "location_text": "Hope Fellowship Hall",
                "location_street": "450 Pine St",
                "location_municipality": "Seattle",
                "location_province": "WA",
                "location_postal_code_1": "98101",
                "latitude": "47.6114",
                "longitude": "-122.3376",
                "formats": "O,BT,JFT,WCHR,BEG",
                "virtual_meeting_link": "https://zoom.us/j/555111222"
              },
              {
                "id_bigint": "42002",
                "meeting_name": "Virtual NA Marathon",
                "weekday_tinyint": "1",
                "start_time": "23:00:00",
                "duration_time": "01:00:00",
                "venue_type": "2",
                "formats": "O,VM",
                "virtual_meeting_link": "https://virtual-na.org/room/1"
              }
            ]
        """.trimIndent()

        val service = MeetingFeedService()
        val meetings = service.parseMeetingGuideJson("na_seattle", bmltJson)

        assertEquals(2, meetings.size)
        val first = meetings[0]
        assertEquals(Fellowship.NA, first.fellowship)
        assertEquals("Just For Today Recovery", first.name)
        assertEquals(listOf(3), first.days) // weekday_tinyint 4 = Wednesday -> index 3
        assertEquals("7:30 PM", first.formattedTime())
        assertEquals("20:30", first.endTime)
        assertEquals(AttendanceMode.HYBRID, first.attendanceMode)
        assertTrue("X" in first.types) // WCHR normalized to X for wheelchair filter
        assertTrue("BE" in first.types) // BEG normalized to BE for newcomer filter
        assertTrue("BT" in first.types)
        assertTrue("JFT" in first.types)

        val second = meetings[1]
        assertEquals(Fellowship.NA, second.fellowship)
        assertEquals(listOf(0), second.days) // Sunday
        assertEquals(AttendanceMode.ONLINE, second.attendanceMode)
    }

    @Test
    fun `sobriety milestones, AA and NA catalogs, and support email are configured`() {
        assertEquals(15, MeetingFeedSource.AA_FEEDS.size)
        assertEquals(15, MeetingFeedSource.NA_FEEDS.size)
        assertEquals(30, MeetingFeedSource.OFFICIAL_FEEDS.size)

        val gpsNaFeed = MeetingFeedSource.buildNaGpsFeed(37.7749, -122.4194)
        assertEquals(Fellowship.NA, gpsNaFeed.fellowship)
        assertTrue(gpsNaFeed.url.contains("aggregator.bmltenabled.org"))

        assertTrue(ResourcesCatalog.naLiterature.size >= 5)
        assertTrue(ResourcesCatalog.immediateHelplines.any { it.id == "never_use_alone" })
        assertTrue(ResourcesCatalog.allResources.any { it.id == "na_official" })
        assertTrue(ResourcesCatalog.allResources.any { it.id == "virtual_na" })
        assertTrue(ResourcesCatalog.allResources.any { it.id == "nar_anon" })
        assertEquals("christopherburkett@gmail.com", IntentActions.DEVELOPER_SUPPORT_EMAIL)

        val earnedAt95 = SobrietyMilestones.earnedForDays(95)
        assertEquals("90 Days", earnedAt95.last().title)
        assertEquals("6 Months", SobrietyMilestones.nextForDays(95)?.title)
        assertEquals("3 months, 5 days", SobrietyMilestones.formatDurationBreakdown(95))
    }
}
