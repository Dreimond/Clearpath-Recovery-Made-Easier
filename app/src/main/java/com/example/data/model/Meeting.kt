package com.example.data.model

import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class Fellowship(val shortLabel: String, val fullName: String) {
    AA("A.A.", "Alcoholics Anonymous"),
    NA("N.A.", "Narcotics Anonymous")
}

enum class AttendanceMode(val label: String) {
    IN_PERSON("In-Person"),
    ONLINE("Online"),
    HYBRID("Hybrid")
}

data class MeetingFeedSource(
    val id: String,
    val name: String,
    val regionLabel: String,
    val url: String,
    val fellowship: Fellowship = Fellowship.AA,
    val centerLat: Double? = null,
    val centerLng: Double? = null,
    val isCustom: Boolean = false
) {
    companion object {
        const val NA_NEARBY_GPS_FEED_ID = "na_nearby_gps"

        private fun bmltNearbyUrl(lat: Double, lng: Double, radiusMiles: Double = 25.0): String =
            String.format(
                Locale.US,
                "https://aggregator.bmltenabled.org/main_server/client_interface/json/?switcher=GetSearchResults&lat_val=%.4f&long_val=%.4f&geo_width=%.1f",
                lat,
                lng,
                radiusMiles
            )

        fun buildNaGpsFeed(lat: Double, lng: Double): MeetingFeedSource = MeetingFeedSource(
            id = NA_NEARBY_GPS_FEED_ID,
            name = "Nearby N.A. Meetings",
            regionLabel = "Live GPS Search (BMLT Worldwide)",
            url = String.format(
                Locale.US,
                "https://aggregator.bmltenabled.org/main_server/client_interface/json/?switcher=GetSearchResults&lat_val=%.5f&long_val=%.5f&geo_width=-120",
                lat,
                lng
            ),
            fellowship = Fellowship.NA,
            centerLat = lat,
            centerLng = lng
        )

        val AA_FEEDS: List<MeetingFeedSource> = listOf(
            MeetingFeedSource(
                id = "sf_marin",
                name = "San Francisco & Marin A.A.",
                regionLabel = "San Francisco Bay Area, CA",
                url = "https://aasfmarin.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 37.7749,
                centerLng = -122.4194
            ),
            MeetingFeedSource(
                id = "new_york",
                name = "New York Inter-Group A.A.",
                regionLabel = "New York Metro Area, NY",
                url = "https://nyintergroup.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 40.7128,
                centerLng = -74.0060
            ),
            MeetingFeedSource(
                id = "los_angeles",
                name = "Los Angeles Central Office A.A.",
                regionLabel = "Greater Los Angeles, CA",
                url = "https://lacoaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 34.0522,
                centerLng = -118.2437
            ),
            MeetingFeedSource(
                id = "chicago",
                name = "Chicago Area Service Office A.A.",
                regionLabel = "Chicago Metro, IL",
                url = "https://www.chicagoaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 41.8781,
                centerLng = -87.6298
            ),
            MeetingFeedSource(
                id = "atlanta",
                name = "Atlanta Area Intergroup A.A.",
                regionLabel = "Greater Atlanta, GA",
                url = "https://atlantaaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 33.7490,
                centerLng = -84.3880
            ),
            MeetingFeedSource(
                id = "seattle",
                name = "Greater Seattle Intergroup A.A.",
                regionLabel = "Seattle & King County, WA",
                url = "https://www.seattleaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 47.6062,
                centerLng = -122.3321
            ),
            MeetingFeedSource(
                id = "boston",
                name = "Eastern Massachusetts A.A.",
                regionLabel = "Greater Boston, MA",
                url = "https://aaboston.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 42.3601,
                centerLng = -71.0589
            ),
            MeetingFeedSource(
                id = "denver",
                name = "Denver Area Central Committee A.A.",
                regionLabel = "Denver Metro, CO",
                url = "https://daccaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 39.7392,
                centerLng = -104.9903
            ),
            MeetingFeedSource(
                id = "austin",
                name = "Hill Country Intergroup A.A.",
                regionLabel = "Austin & Central Texas, TX",
                url = "https://austinaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 30.2672,
                centerLng = -97.7431
            ),
            MeetingFeedSource(
                id = "miami",
                name = "Miami-Dade Intergroup A.A.",
                regionLabel = "Miami & South Florida, FL",
                url = "https://aamiamidade.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 25.7617,
                centerLng = -80.1918
            ),
            MeetingFeedSource(
                id = "phoenix",
                name = "Salt River Intergroup A.A.",
                regionLabel = "Phoenix Metro, AZ",
                url = "https://aaphoenix.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 33.4484,
                centerLng = -112.0740
            ),
            MeetingFeedSource(
                id = "washington_dc",
                name = "Washington Area Intergroup A.A.",
                regionLabel = "Washington, D.C. & MD/VA",
                url = "https://aa-dc.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 38.9072,
                centerLng = -77.0369
            ),
            MeetingFeedSource(
                id = "portland",
                name = "Portland Area Intergroup A.A.",
                regionLabel = "Portland Metro, OR",
                url = "https://www.pdxaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 45.5152,
                centerLng = -122.6784
            ),
            MeetingFeedSource(
                id = "toronto",
                name = "Greater Toronto Area A.A.",
                regionLabel = "Toronto, ON, Canada",
                url = "https://www.aatoronto.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 43.6532,
                centerLng = -79.3832
            ),
            MeetingFeedSource(
                id = "oiaa_online",
                name = "Online Intergroup of A.A.",
                regionLabel = "24/7 Worldwide Virtual A.A.",
                url = "https://aa-intergroup.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA
            )
        )

        val NA_FEEDS: List<MeetingFeedSource> = listOf(
            MeetingFeedSource(
                id = "na_sf_bay",
                name = "San Francisco Bay Area N.A.",
                regionLabel = "San Francisco & Bay Area, CA",
                url = bmltNearbyUrl(37.7749, -122.4194),
                fellowship = Fellowship.NA,
                centerLat = 37.7749,
                centerLng = -122.4194
            ),
            MeetingFeedSource(
                id = "na_new_york",
                name = "Greater New York N.A.",
                regionLabel = "New York Metro Area, NY",
                url = bmltNearbyUrl(40.7128, -74.0060),
                fellowship = Fellowship.NA,
                centerLat = 40.7128,
                centerLng = -74.0060
            ),
            MeetingFeedSource(
                id = "na_los_angeles",
                name = "Greater Los Angeles N.A.",
                regionLabel = "Los Angeles Metro, CA",
                url = bmltNearbyUrl(34.0522, -118.2437),
                fellowship = Fellowship.NA,
                centerLat = 34.0522,
                centerLng = -118.2437
            ),
            MeetingFeedSource(
                id = "na_chicago",
                name = "Chicagoland Region N.A.",
                regionLabel = "Chicago Metro, IL",
                url = bmltNearbyUrl(41.8781, -87.6298),
                fellowship = Fellowship.NA,
                centerLat = 41.8781,
                centerLng = -87.6298
            ),
            MeetingFeedSource(
                id = "na_atlanta",
                name = "Georgia / Atlanta Area N.A.",
                regionLabel = "Greater Atlanta, GA",
                url = bmltNearbyUrl(33.7490, -84.3880),
                fellowship = Fellowship.NA,
                centerLat = 33.7490,
                centerLng = -84.3880
            ),
            MeetingFeedSource(
                id = "na_seattle",
                name = "Seattle & Puget Sound N.A.",
                regionLabel = "Seattle & King County, WA",
                url = bmltNearbyUrl(47.6062, -122.3321),
                fellowship = Fellowship.NA,
                centerLat = 47.6062,
                centerLng = -122.3321
            ),
            MeetingFeedSource(
                id = "na_boston",
                name = "New England / Boston N.A.",
                regionLabel = "Greater Boston, MA",
                url = bmltNearbyUrl(42.3601, -71.0589),
                fellowship = Fellowship.NA,
                centerLat = 42.3601,
                centerLng = -71.0589
            ),
            MeetingFeedSource(
                id = "na_denver",
                name = "Colorado / Denver Metro N.A.",
                regionLabel = "Denver Metro, CO",
                url = bmltNearbyUrl(39.7392, -104.9903),
                fellowship = Fellowship.NA,
                centerLat = 39.7392,
                centerLng = -104.9903
            ),
            MeetingFeedSource(
                id = "na_austin",
                name = "Central Texas / Austin N.A.",
                regionLabel = "Austin & Central Texas, TX",
                url = bmltNearbyUrl(30.2672, -97.7431),
                fellowship = Fellowship.NA,
                centerLat = 30.2672,
                centerLng = -97.7431
            ),
            MeetingFeedSource(
                id = "na_miami",
                name = "South Florida / Miami N.A.",
                regionLabel = "Miami & South Florida, FL",
                url = bmltNearbyUrl(25.7617, -80.1918),
                fellowship = Fellowship.NA,
                centerLat = 25.7617,
                centerLng = -80.1918
            ),
            MeetingFeedSource(
                id = "na_phoenix",
                name = "Arizona / Phoenix Metro N.A.",
                regionLabel = "Phoenix Metro, AZ",
                url = bmltNearbyUrl(33.4484, -112.0740),
                fellowship = Fellowship.NA,
                centerLat = 33.4484,
                centerLng = -112.0740
            ),
            MeetingFeedSource(
                id = "na_washington_dc",
                name = "Chesapeake & Potomac / D.C. N.A.",
                regionLabel = "Washington, D.C. & MD/VA",
                url = bmltNearbyUrl(38.9072, -77.0369),
                fellowship = Fellowship.NA,
                centerLat = 38.9072,
                centerLng = -77.0369
            ),
            MeetingFeedSource(
                id = "na_portland",
                name = "Portland Area N.A.",
                regionLabel = "Portland Metro, OR",
                url = bmltNearbyUrl(45.5152, -122.6784),
                fellowship = Fellowship.NA,
                centerLat = 45.5152,
                centerLng = -122.6784
            ),
            MeetingFeedSource(
                id = "na_toronto",
                name = "Greater Toronto Area N.A.",
                regionLabel = "Toronto, ON, Canada",
                url = bmltNearbyUrl(43.6532, -79.3832),
                fellowship = Fellowship.NA,
                centerLat = 43.6532,
                centerLng = -79.3832
            ),
            MeetingFeedSource(
                id = "na_virtual",
                name = "Virtual N.A. Worldwide",
                regionLabel = "24/7 Worldwide Online & Phone N.A.",
                url = "https://bmlt.virtual-na.org/main_server/client_interface/json/?switcher=GetSearchResults",
                fellowship = Fellowship.NA
            )
        )

        val OFFICIAL_FEEDS: List<MeetingFeedSource> = AA_FEEDS + NA_FEEDS
    }
}

data class Meeting(
    val id: String,
    val feedId: String,
    val name: String,
    val days: List<Int>, // 0 = Sun, 1 = Mon, ..., 6 = Sat
    val time: String, // "HH:mm" 24-hour format or empty
    val endTime: String,
    val timezone: String,
    val location: String,
    val address: String,
    val city: String,
    val state: String,
    val postalCode: String,
    val country: String,
    val region: String,
    val latitude: Double?,
    val longitude: Double?,
    val types: List<String>,
    val notes: String,
    val locationNotes: String,
    val conferenceUrl: String,
    val conferenceUrlNotes: String,
    val conferencePhone: String,
    val conferencePhoneNotes: String,
    val groupName: String,
    val websiteUrl: String,
    val attendanceMode: AttendanceMode
) {
    val fellowship: Fellowship
        get() = if (feedId.startsWith("na_", ignoreCase = true)) Fellowship.NA else Fellowship.AA

    val timeMinutesFromMidnight: Int
        get() {
            val parts = time.split(":")
            if (parts.size < 2) return Int.MAX_VALUE
            val h = parts[0].toIntOrNull() ?: return Int.MAX_VALUE
            val m = parts[1].toIntOrNull() ?: 0
            return h * 60 + m
        }

    fun formattedTime(): String {
        if (time.isBlank()) return "Ongoing"
        val parts = time.split(":")
        if (parts.size < 2) return time
        val hour24 = parts[0].toIntOrNull() ?: return time
        val minute = parts[1].toIntOrNull() ?: 0
        val period = if (hour24 >= 12) "PM" else "AM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%d:%02d %s", hour12, minute, period)
    }

    fun formattedTimeRange(): String {
        val start = formattedTime()
        if (endTime.isBlank() || time.isBlank()) return start
        val parts = endTime.split(":")
        if (parts.size < 2) return start
        val hour24 = parts[0].toIntOrNull() ?: return start
        val minute = parts[1].toIntOrNull() ?: 0
        val period = if (hour24 >= 12) "PM" else "AM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return "$start – ${String.format(Locale.US, "%d:%02d %s", hour12, minute, period)}"
    }

    fun daySummary(): String {
        if (days.isEmpty()) return "Check schedule"
        if (days.size == 7) return "Daily"
        val sorted = days.distinct().sorted()
        if (sorted == listOf(1, 2, 3, 4, 5)) return "Weekdays"
        return sorted.joinToString(", ") { dayShortName(it) }
    }

    fun fullAddressLine(): String {
        val streetPart = address.trim()
        val cityState = listOf(city.trim(), state.trim()).filter { it.isNotEmpty() }.joinToString(", ")
        val withZip = listOf(cityState, postalCode.trim()).filter { it.isNotEmpty() }.joinToString(" ")
        return listOf(streetPart, withZip).filter { it.isNotEmpty() }.joinToString(", ")
    }

    fun displaySubtitle(): String {
        return when {
            attendanceMode == AttendanceMode.ONLINE -> {
                val base = if (region.isNotBlank()) "Online • $region" else "Online Video / Phone Meeting"
                if (timezone.isNotBlank()) "$base ($timezone)" else base
            }
            location.isNotBlank() && city.isNotBlank() -> "$location • $city"
            location.isNotBlank() -> location
            fullAddressLine().isNotBlank() -> fullAddressLine()
            else -> region.ifBlank { "In-Person Meeting" }
        }
    }

    fun distanceMilesFrom(userLat: Double, userLng: Double): Double? {
        val lat = latitude ?: return null
        val lng = longitude ?: return null
        val earthRadiusMiles = 3958.8
        val dLat = Math.toRadians(lat - userLat)
        val dLng = Math.toRadians(lng - userLng)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(userLat)) * cos(Math.toRadians(lat)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusMiles * c
    }

    fun shareSummary(): String {
        val sb = StringBuilder()
        sb.appendLine("${name} (${fellowship.shortLabel})")
        sb.appendLine("${daySummary()} at ${formattedTimeRange()}")
        if (location.isNotBlank()) sb.appendLine(location)
        if (fullAddressLine().isNotBlank()) sb.appendLine(fullAddressLine())
        if (conferenceUrl.isNotBlank()) sb.appendLine("Online link: $conferenceUrl")
        if (conferencePhone.isNotBlank()) sb.appendLine("Dial-in: $conferencePhone")
        if (websiteUrl.isNotBlank()) sb.appendLine("Details: $websiteUrl")
        return sb.toString().trim()
    }

    companion object {
        fun dayShortName(day: Int): String = when (day) {
            0 -> "Sun"
            1 -> "Mon"
            2 -> "Tue"
            3 -> "Wed"
            4 -> "Thu"
            5 -> "Fri"
            6 -> "Sat"
            else -> "Day"
        }

        fun dayFullName(day: Int): String = when (day) {
            0 -> "Sunday"
            1 -> "Monday"
            2 -> "Tuesday"
            3 -> "Wednesday"
            4 -> "Thursday"
            5 -> "Friday"
            6 -> "Saturday"
            else -> "All Days"
        }
    }
}

data class MeetingTypeDefinition(
    val code: String,
    val label: String,
    val description: String
)

object MeetingTypeGlossary {
    val allDefinitions: List<MeetingTypeDefinition> = listOf(
        MeetingTypeDefinition(
            code = "O",
            label = "Open",
            description = "Open to anyone interested in recovery, including family members, friends, students, and newcomers exploring A.A. or N.A."
        ),
        MeetingTypeDefinition(
            code = "C",
            label = "Closed",
            description = "For individuals who identify as having a desire to stop drinking or using drugs. Provides a focused space for sharing among members."
        ),
        MeetingTypeDefinition(
            code = "BE",
            label = "Newcomer",
            description = "Especially welcoming to people attending their first meetings, with extra focus on basics and answering questions."
        ),
        MeetingTypeDefinition(
            code = "B",
            label = "Big Book (A.A.)",
            description = "Reads and discusses passages from the book Alcoholics Anonymous (the 'Big Book')."
        ),
        MeetingTypeDefinition(
            code = "BT",
            label = "Basic Text (N.A.)",
            description = "Reads and discusses chapters from the Narcotics Anonymous Basic Text."
        ),
        MeetingTypeDefinition(
            code = "JFT",
            label = "Just for Today (N.A.)",
            description = "Centers on the N.A. Just for Today daily meditation reading and group sharing."
        ),
        MeetingTypeDefinition(
            code = "12x12",
            label = "12 Steps & 12 Traditions",
            description = "Focuses on studying the Twelve Steps and Twelve Traditions."
        ),
        MeetingTypeDefinition(
            code = "D",
            label = "Discussion",
            description = "A leader introduces a recovery topic and members voluntarily share their experience."
        ),
        MeetingTypeDefinition(
            code = "SP",
            label = "Speaker",
            description = "One or more members share their personal story of what it was like, what happened, and what recovery is like now."
        ),
        MeetingTypeDefinition(
            code = "ST",
            label = "Step Study",
            description = "Dedicated to reading and working through one of the Twelve Steps in depth."
        ),
        MeetingTypeDefinition(
            code = "LIT",
            label = "Literature",
            description = "Centers on approved A.A. or N.A. recovery literature such as Daily Reflections, Living Sober, or It Works: How and Why."
        ),
        MeetingTypeDefinition(
            code = "MED",
            label = "Meditation",
            description = "Includes quiet reflection, mindfulness, or Step Eleven meditation practice."
        ),
        MeetingTypeDefinition(
            code = "W",
            label = "Women",
            description = "A meeting specifically designated for women in recovery."
        ),
        MeetingTypeDefinition(
            code = "M",
            label = "Men",
            description = "A meeting specifically designated for men in recovery."
        ),
        MeetingTypeDefinition(
            code = "LGBTQ",
            label = "LGBTQ+",
            description = "Welcoming space tailored for lesbian, gay, bisexual, transgender, and queer members."
        ),
        MeetingTypeDefinition(
            code = "Y",
            label = "Young People",
            description = "Focused on young adults and the young at heart seeking recovery."
        ),
        MeetingTypeDefinition(
            code = "X",
            label = "Wheelchair Accessible",
            description = "Venue has step-free access and wheelchair-accessible facilities (code X in A.A. and WCHR in N.A.)."
        ),
        MeetingTypeDefinition(
            code = "ASL",
            label = "Sign Language",
            description = "American Sign Language interpretation or ASL-led meeting."
        ),
        MeetingTypeDefinition(
            code = "S",
            label = "Spanish",
            description = "Meeting conducted in Spanish (Español)."
        ),
        MeetingTypeDefinition(
            code = "EN",
            label = "English",
            description = "Meeting conducted in English."
        ),
        MeetingTypeDefinition(
            code = "ONL",
            label = "Online",
            description = "Held virtually via video conference or phone dial-in."
        ),
        MeetingTypeDefinition(
            code = "OUT",
            label = "Outdoor",
            description = "Meets outdoors in a park or open-air setting."
        ),
        MeetingTypeDefinition(
            code = "CF",
            label = "Child-Friendly",
            description = "Children are welcome to accompany parents attending the meeting."
        ),
        MeetingTypeDefinition(
            code = "TR",
            label = "Tradition Study",
            description = "Studies the Twelve Traditions that guide group unity."
        ),
        MeetingTypeDefinition(
            code = "CL",
            label = "Candlelight",
            description = "A calm evening recovery meeting held by candlelight."
        ),
        MeetingTypeDefinition(
            code = "A",
            label = "Secular",
            description = "Secular, agnostic, or freethinker-friendly format."
        )
    )

    private val lookupMap: Map<String, MeetingTypeDefinition> =
        allDefinitions.associateBy { it.code.uppercase(Locale.US) }

    fun labelFor(code: String): String {
        val normalized = code.trim().uppercase(Locale.US)
        return lookupMap[normalized]?.label ?: when (normalized) {
            "ES" -> "Spanish"
            "FR" -> "French"
            "TC" -> "Temp Closed"
            "G" -> "Gay"
            "L" -> "Lesbian"
            "T" -> "Transgender"
            "H" -> "Birthday"
            "DR" -> "Daily Reflections"
            "LS" -> "Living Sober"
            "ABSI" -> "As Bill Sees It"
            "NS" -> "Non-Smoking"
            "WCHR", "WC" -> "Wheelchair Accessible"
            "BEG" -> "Newcomer"
            "SPK" -> "Speaker"
            "DISC", "TOP" -> "Discussion"
            "STEP", "STEP1" -> "Step Study"
            "IT", "IW" -> "It Works: How & Why"
            "IP" -> "Informational Pamphlet"
            "CW" -> "Child-Friendly"
            "VM" -> "Online"
            "HY" -> "Hybrid"
            "BA" -> "Babysitting"
            else -> code
        }
    }

    fun definitionFor(code: String): MeetingTypeDefinition? {
        val normalized = code.trim().uppercase(Locale.US)
        return lookupMap[normalized]
    }
}
