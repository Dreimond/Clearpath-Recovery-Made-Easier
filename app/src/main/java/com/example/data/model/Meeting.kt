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

enum class WorldRegion(val label: String) {
    WORLDWIDE("Worldwide Online"),
    NORTH_AMERICA("North America"),
    EUROPE("Europe"),
    LATIN_AMERICA("Latin America"),
    ASIA_PACIFIC("Asia-Pacific"),
    AFRICA_MIDDLE_EAST("Africa & Middle East")
}

data class MeetingFeedSource(
    val id: String,
    val name: String,
    val regionLabel: String,
    val url: String,
    val fellowship: Fellowship = Fellowship.AA,
    val centerLat: Double? = null,
    val centerLng: Double? = null,
    val worldRegion: WorldRegion = WorldRegion.NORTH_AMERICA,
    val isRuralOrStatewide: Boolean = false,
    val localFilterRadiusMiles: Double? = null,
    val isCustom: Boolean = false
) {
    fun filterMeetingsForLocalScope(meetings: List<Meeting>): List<Meeting> {
        val maxMiles = localFilterRadiusMiles ?: return meetings
        val lat = centerLat ?: return meetings
        val lng = centerLng ?: return meetings
        val localMatches = meetings.filter { meeting ->
            val distance = meeting.distanceMilesFrom(lat, lng)
            distance != null && distance <= maxMiles
        }
        return if (localMatches.isNotEmpty()) localMatches else meetings
    }

    companion object {
        const val NA_NEARBY_GPS_FEED_ID = "na_nearby_gps"
        const val NA_BMLT_SERVICE_BODY_PREFIX = "na_bmlt_sb_"

        fun buildNaServiceBodyUrl(serviceBodyId: String): String =
            "https://aggregator.bmltenabled.org/main_server/client_interface/json/?switcher=GetSearchResults&services[]=${serviceBodyId.trim()}&recursive=1"

        fun buildNaServiceBodyFeed(
            serviceBodyId: String,
            name: String,
            regionLabel: String,
            worldRegion: WorldRegion = WorldRegion.WORLDWIDE,
            isRegionalScope: Boolean = true
        ): MeetingFeedSource = MeetingFeedSource(
            id = "$NA_BMLT_SERVICE_BODY_PREFIX${serviceBodyId.trim()}",
            name = name,
            regionLabel = regionLabel,
            url = buildNaServiceBodyUrl(serviceBodyId),
            fellowship = Fellowship.NA,
            worldRegion = worldRegion,
            isRuralOrStatewide = isRegionalScope
        )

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
            // Core defaults & major hubs (existing IDs preserved)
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
                fellowship = Fellowship.AA,
                worldRegion = WorldRegion.WORLDWIDE
            ),
            // Expanded U.S. & Canadian Intergroup Directories
            MeetingFeedSource(
                id = "albuquerque",
                name = "Albuquerque Central Office A.A.",
                regionLabel = "Albuquerque & Central NM, NM",
                url = "https://albuquerqueaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 35.0844,
                centerLng = -106.6504
            ),
            MeetingFeedSource(
                id = "anchorage",
                name = "Anchorage Area Central Office A.A.",
                regionLabel = "Anchorage, AK",
                url = "https://anchorageaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 61.2181,
                centerLng = -149.9003
            ),
            MeetingFeedSource(
                id = "baltimore",
                name = "Baltimore Intergroup Council A.A.",
                regionLabel = "Baltimore Metro, MD",
                url = "https://baltimoreaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 39.2904,
                centerLng = -76.6122
            ),
            MeetingFeedSource(
                id = "calgary",
                name = "Calgary Central Office A.A.",
                regionLabel = "Calgary, AB, Canada",
                url = "https://calgaryaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 51.0447,
                centerLng = -114.0719
            ),
            MeetingFeedSource(
                id = "charlotte",
                name = "Metrolina Intergroup A.A.",
                regionLabel = "Charlotte Metro, NC",
                url = "https://charlotteaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 35.2271,
                centerLng = -80.8431
            ),
            MeetingFeedSource(
                id = "cincinnati",
                name = "Greater Cincinnati Intergroup A.A.",
                regionLabel = "Cincinnati & Northern KY, OH/KY",
                url = "https://aacincinnati.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 39.1031,
                centerLng = -84.5120
            ),
            MeetingFeedSource(
                id = "cleveland",
                name = "Cleveland District Office A.A.",
                regionLabel = "Cleveland & Northeast OH, OH",
                url = "https://www.aacle.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 41.4993,
                centerLng = -81.6944
            ),
            MeetingFeedSource(
                id = "columbus",
                name = "Central Ohio Group Fellowship A.A.",
                regionLabel = "Columbus Metro, OH",
                url = "https://aacentralohio.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 39.9612,
                centerLng = -82.9988
            ),
            MeetingFeedSource(
                id = "dallas",
                name = "Dallas Intergroup Association A.A.",
                regionLabel = "Dallas & North Texas, TX",
                url = "https://www.aadallas.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 32.7767,
                centerLng = -96.7970
            ),
            MeetingFeedSource(
                id = "detroit",
                name = "Southeastern Michigan A.A.",
                regionLabel = "Detroit Metro, MI",
                url = "https://aa-semi.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 42.3314,
                centerLng = -83.0458
            ),
            MeetingFeedSource(
                id = "east_bay",
                name = "East Bay Intergroup A.A.",
                regionLabel = "Oakland & East Bay, CA",
                url = "https://eastbayaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 37.8044,
                centerLng = -122.2712
            ),
            MeetingFeedSource(
                id = "edmonton",
                name = "Edmonton Central Office A.A.",
                regionLabel = "Edmonton, AB, Canada",
                url = "https://edmontonaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 53.5461,
                centerLng = -113.4938
            ),
            MeetingFeedSource(
                id = "fort_lauderdale",
                name = "Broward County Intergroup A.A.",
                regionLabel = "Fort Lauderdale & Broward, FL",
                url = "https://aabroward.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 26.1224,
                centerLng = -80.1373
            ),
            MeetingFeedSource(
                id = "honolulu",
                name = "Oahu Central Office A.A.",
                regionLabel = "Honolulu & Oahu, HI",
                url = "https://oahuaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 21.3069,
                centerLng = -157.8583
            ),
            MeetingFeedSource(
                id = "houston",
                name = "Houston Intergroup Association A.A.",
                regionLabel = "Greater Houston, TX",
                url = "https://aahouston.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 29.7604,
                centerLng = -95.3698
            ),
            MeetingFeedSource(
                id = "indianapolis",
                name = "Indianapolis Intergroup A.A.",
                regionLabel = "Indianapolis & Central IN, IN",
                url = "https://indyaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 39.7684,
                centerLng = -86.1581
            ),
            MeetingFeedSource(
                id = "jacksonville",
                name = "Northeast Florida Intergroup A.A.",
                regionLabel = "Jacksonville & NE Florida, FL",
                url = "https://neflaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 30.3322,
                centerLng = -81.6557
            ),
            MeetingFeedSource(
                id = "kansas_city",
                name = "Kansas City Central Office A.A.",
                regionLabel = "Kansas City Metro, MO/KS",
                url = "https://kc-aa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 39.0997,
                centerLng = -94.5786
            ),
            MeetingFeedSource(
                id = "las_vegas",
                name = "Las Vegas Central Office A.A.",
                regionLabel = "Las Vegas & Southern NV, NV",
                url = "https://lvcentraloffice.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 36.1699,
                centerLng = -115.1398
            ),
            MeetingFeedSource(
                id = "louisville",
                name = "Greater Louisville Intergroup A.A.",
                regionLabel = "Louisville Metro, KY",
                url = "https://loukyaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 38.2527,
                centerLng = -85.7585
            ),
            MeetingFeedSource(
                id = "memphis",
                name = "Memphis Area Intergroup A.A.",
                regionLabel = "Memphis & Mid-South, TN",
                url = "https://www.memphis-aa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 35.1495,
                centerLng = -90.0490
            ),
            MeetingFeedSource(
                id = "milwaukee",
                name = "Milwaukee Central Office A.A.",
                regionLabel = "Milwaukee Metro, WI",
                url = "https://www.aamilwaukee.com/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 43.0389,
                centerLng = -87.9065
            ),
            MeetingFeedSource(
                id = "minneapolis",
                name = "Greater Minneapolis Intergroup A.A.",
                regionLabel = "Minneapolis & Twin Cities, MN",
                url = "https://aaminneapolis.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 44.9778,
                centerLng = -93.2650
            ),
            MeetingFeedSource(
                id = "montreal",
                name = "Montreal Area 87 A.A.",
                regionLabel = "Montreal, QC, Canada",
                url = "https://www.aa87.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 45.5017,
                centerLng = -73.5673
            ),
            MeetingFeedSource(
                id = "nashville_tn",
                name = "Nashville Central Office A.A.",
                regionLabel = "Nashville & Middle Tennessee, TN",
                url = "https://aanashville.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 36.1627,
                centerLng = -86.7816
            ),
            MeetingFeedSource(
                id = "new_orleans",
                name = "Greater New Orleans A.A.",
                regionLabel = "New Orleans, LA",
                url = "https://aaneworleans.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 29.9511,
                centerLng = -90.0715
            ),
            MeetingFeedSource(
                id = "northern_nj",
                name = "Northern New Jersey Intergroup A.A.",
                regionLabel = "Northern New Jersey, NJ",
                url = "https://www.nnjaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 40.7357,
                centerLng = -74.1724
            ),
            MeetingFeedSource(
                id = "oklahoma_city",
                name = "Oklahoma City Intergroup A.A.",
                regionLabel = "Oklahoma City Metro, OK",
                url = "https://okcintergroup.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 35.4676,
                centerLng = -97.5164
            ),
            MeetingFeedSource(
                id = "orange_county",
                name = "Orange County Intergroup A.A.",
                regionLabel = "Orange County, CA",
                url = "https://www.oc-aa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 33.7175,
                centerLng = -117.8311
            ),
            MeetingFeedSource(
                id = "orlando",
                name = "Central Florida Intergroup A.A.",
                regionLabel = "Orlando & Central Florida, FL",
                url = "https://cflintergroup.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 28.5383,
                centerLng = -81.3792
            ),
            MeetingFeedSource(
                id = "ottawa",
                name = "Ottawa Area Intergroup A.A.",
                regionLabel = "Ottawa, ON, Canada",
                url = "https://ottawaaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 45.4215,
                centerLng = -75.6972
            ),
            MeetingFeedSource(
                id = "philadelphia",
                name = "Southeastern PA Intergroup A.A.",
                regionLabel = "Philadelphia Metro, PA",
                url = "https://www.aasepia.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 39.9526,
                centerLng = -75.1652
            ),
            MeetingFeedSource(
                id = "pittsburgh",
                name = "Pittsburgh Area Central Office A.A.",
                regionLabel = "Pittsburgh & Western PA, PA",
                url = "https://pghaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 40.4406,
                centerLng = -79.9959
            ),
            MeetingFeedSource(
                id = "raleigh",
                name = "Tri-County Intergroup A.A.",
                regionLabel = "Raleigh-Durham & Triangle, NC",
                url = "https://raleighaa.com/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 35.7796,
                centerLng = -78.6382
            ),
            MeetingFeedSource(
                id = "sacramento",
                name = "Central California Fellowship A.A.",
                regionLabel = "Sacramento Metro, CA",
                url = "https://aasacramento.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 38.5816,
                centerLng = -121.4944
            ),
            MeetingFeedSource(
                id = "salt_lake_city",
                name = "Salt Lake Central Office A.A.",
                regionLabel = "Salt Lake City & Wasatch Front, UT",
                url = "https://www.saltlakeaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 40.7608,
                centerLng = -111.8910
            ),
            MeetingFeedSource(
                id = "san_antonio",
                name = "San Antonio Central Service A.A.",
                regionLabel = "San Antonio, TX",
                url = "https://aasanantonio.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 29.4241,
                centerLng = -98.4936
            ),
            MeetingFeedSource(
                id = "san_diego",
                name = "San Diego County Intergroup A.A.",
                regionLabel = "San Diego, CA",
                url = "https://aasandiego.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 32.7157,
                centerLng = -117.1611
            ),
            MeetingFeedSource(
                id = "san_jose",
                name = "Santa Clara County Intergroup A.A.",
                regionLabel = "San Jose & Silicon Valley, CA",
                url = "https://aasanjose.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 37.3382,
                centerLng = -121.8863
            ),
            MeetingFeedSource(
                id = "st_louis",
                name = "Greater St. Louis Intergroup A.A.",
                regionLabel = "St. Louis Metro, MO",
                url = "https://aastl.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 38.6270,
                centerLng = -90.1994
            ),
            MeetingFeedSource(
                id = "tampa",
                name = "Tri-County Central Office A.A.",
                regionLabel = "Tampa Bay, FL",
                url = "https://aatampa-area.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 27.9506,
                centerLng = -82.4572
            ),
            MeetingFeedSource(
                id = "tucson",
                name = "Tucson Area Intergroup A.A.",
                regionLabel = "Tucson & Southern AZ, AZ",
                url = "https://aatucson.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 32.2226,
                centerLng = -110.9747
            ),
            MeetingFeedSource(
                id = "vancouver",
                name = "Greater Vancouver Intergroup A.A.",
                regionLabel = "Vancouver, BC, Canada",
                url = "https://vancouveraa.ca/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 49.2827,
                centerLng = -123.1207
            ),
            // International A.A. Live TSML Directories
            MeetingFeedSource(
                id = "europe_continental",
                name = "Continental European Region A.A.",
                regionLabel = "Continental Europe (English)",
                url = "https://alcoholics-anonymous.eu/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 50.1109,
                centerLng = 8.6821,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "paris_aa",
                name = "English-Speaking A.A. in Paris",
                regionLabel = "Paris, France",
                url = "https://www.aaparis.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 48.8566,
                centerLng = 2.3522,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "netherlands_aa",
                name = "A.A. Netherlands",
                regionLabel = "Amsterdam & Netherlands",
                url = "https://aa-netherlands.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 52.3676,
                centerLng = 4.9041,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "costa_rica_aa",
                name = "A.A. Costa Rica",
                regionLabel = "San José, Costa Rica",
                url = "https://costaricaaa.com/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 9.9281,
                centerLng = -84.0907,
                worldRegion = WorldRegion.LATIN_AMERICA
            ),
            MeetingFeedSource(
                id = "thailand_aa",
                name = "A.A. Thailand",
                regionLabel = "Bangkok & Thailand",
                url = "https://aathailand.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 13.7563,
                centerLng = 100.5018,
                worldRegion = WorldRegion.ASIA_PACIFIC
            ),
            MeetingFeedSource(
                id = "singapore_aa",
                name = "A.A. Singapore",
                regionLabel = "Singapore",
                url = "https://www.singaporeaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 1.3521,
                centerLng = 103.8198,
                worldRegion = WorldRegion.ASIA_PACIFIC
            ),
            MeetingFeedSource(
                id = "philippines_aa",
                name = "A.A. Philippines",
                regionLabel = "Manila & Philippines",
                url = "https://aa-philippines.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 14.5995,
                centerLng = 120.9842,
                worldRegion = WorldRegion.ASIA_PACIFIC
            ),
            MeetingFeedSource(
                id = "korea_aa",
                name = "A.A. in Korea",
                regionLabel = "Seoul & South Korea",
                url = "https://aainkorea.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 37.5665,
                centerLng = 126.9780,
                worldRegion = WorldRegion.ASIA_PACIFIC
            ),
            // Statewide & Rural General Service Area A.A. Directories (All 50 U.S. States & Rural Canada)
            MeetingFeedSource(
                id = "rural_alabama",
                name = "Alabama & NW Florida Area 01 A.A.",
                regionLabel = "Alabama & Rural Gulf Coast, AL/FL",
                url = "https://www.aaarea1.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 32.3668,
                centerLng = -86.3000,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_alaska",
                name = "Alaska Statewide Area 02 A.A.",
                regionLabel = "Fairbanks, Juneau & Rural Alaska, AK",
                url = "https://area02alaska.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 64.8378,
                centerLng = -147.7164,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_arkansas",
                name = "Arkansas Statewide Area 04 A.A.",
                regionLabel = "Little Rock, Ozarks & Rural Arkansas, AR",
                url = "https://www.arkansasaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 34.7465,
                centerLng = -92.2896,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_california_coastal",
                name = "California Northern Coastal Area 06 A.A.",
                regionLabel = "Rural North Coast & Redwood Empire, CA",
                url = "https://cnca06.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 39.1502,
                centerLng = -123.2078,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_california_interior",
                name = "California Northern Interior Area 07 A.A.",
                regionLabel = "Rural Central Valley & Sierra Nevada, CA",
                url = "https://cnia.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 36.7378,
                centerLng = -119.7871,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_colorado",
                name = "Colorado Statewide Area 10 A.A.",
                regionLabel = "Rural Colorado & Western Slope, CO",
                url = "https://coloradoaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 39.0639,
                centerLng = -108.5506,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_connecticut",
                name = "Connecticut Statewide Area 11 A.A.",
                regionLabel = "Connecticut & Rural Hills, CT",
                url = "https://ct-aa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 41.6032,
                centerLng = -72.7000,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_delaware",
                name = "Delaware Statewide Area 12 A.A.",
                regionLabel = "Delaware & Rural Delmarva, DE",
                url = "https://www.delawareaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 39.1582,
                centerLng = -75.5244,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_florida_north",
                name = "North Florida Area 14 A.A.",
                regionLabel = "Tallahassee & Rural North Florida, FL",
                url = "https://www.aanorthflorida.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 30.4383,
                centerLng = -84.2807,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_georgia",
                name = "Georgia Statewide Area 16 A.A.",
                regionLabel = "Macon, Savannah & Rural Georgia, GA",
                url = "https://www.aageorgia.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 32.8407,
                centerLng = -83.6324,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_hawaii",
                name = "Hawaii Statewide Area 17 A.A.",
                regionLabel = "Maui, Big Island, Kauai & Rural HI, HI",
                url = "https://area17aa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 20.7984,
                centerLng = -156.3319,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_idaho",
                name = "Idaho Statewide Area 18 A.A.",
                regionLabel = "Boise & Rural Idaho, ID",
                url = "https://idahoarea18aa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 43.6150,
                centerLng = -116.2023,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_iowa",
                name = "Iowa Statewide Area 24 A.A.",
                regionLabel = "Des Moines & Rural Iowa, IA",
                url = "https://aa-iowa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 41.5868,
                centerLng = -93.6250,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_kansas",
                name = "Kansas Statewide Area 25 A.A.",
                regionLabel = "Wichita & Rural Kansas Plains, KS",
                url = "https://ks-aa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 37.6872,
                centerLng = -97.3301,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_maine",
                name = "Maine Statewide Area 28 A.A.",
                regionLabel = "Bangor, Down East & Rural Maine, ME",
                url = "https://maineaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 44.8016,
                centerLng = -68.7712,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_michigan_central",
                name = "Central Michigan Area 32 A.A.",
                regionLabel = "Rural Central & Northern Michigan, MI",
                url = "https://www.cmia32.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 43.6156,
                centerLng = -84.2472,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_minnesota_north",
                name = "Northern Minnesota Area 35 A.A.",
                regionLabel = "Duluth & Rural Northern Minnesota, MN",
                url = "https://www.area35.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 46.7867,
                centerLng = -92.1005,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_mississippi",
                name = "Mississippi Statewide Area 37 A.A.",
                regionLabel = "Jackson, Delta & Rural Mississippi, MS",
                url = "https://aa-mississippi.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 32.2988,
                centerLng = -90.1848,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_montana",
                name = "Montana Statewide Area 40 A.A.",
                regionLabel = "Helena, Bozeman & Rural Montana, MT",
                url = "https://aa-montana.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 46.5891,
                centerLng = -112.0391,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_nebraska",
                name = "Nebraska Statewide Area 41 A.A.",
                regionLabel = "Omaha, Lincoln & Rural Nebraska, NE",
                url = "https://www.area41.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 41.2565,
                centerLng = -95.9345,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_nevada",
                name = "Nevada Statewide Area 42 A.A.",
                regionLabel = "Reno, Tahoe & Rural Nevada, NV",
                url = "https://nevadaarea42.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 39.5296,
                centerLng = -119.8138,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_new_hampshire",
                name = "New Hampshire Statewide Area 43 A.A.",
                regionLabel = "Concord, White Mtns & Rural NH, NH",
                url = "https://nhaa.net/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 43.2081,
                centerLng = -71.5376,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_new_mexico",
                name = "New Mexico Statewide Area 46 A.A.",
                regionLabel = "Santa Fe, Taos & Rural New Mexico, NM",
                url = "https://nm-aa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 35.6870,
                centerLng = -105.9378,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_ny_central",
                name = "Central New York Area 47 A.A.",
                regionLabel = "Syracuse, Finger Lakes & Rural NY, NY",
                url = "https://aacny.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 43.0481,
                centerLng = -76.1474,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_ny_upstate",
                name = "Upstate New York & Adirondacks A.A.",
                regionLabel = "Albany, Hudson Valley & Rural NY, NY",
                url = "https://aaalbanyny.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 42.6526,
                centerLng = -73.7562,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_north_dakota",
                name = "North Dakota Statewide Area 52 A.A.",
                regionLabel = "Fargo, Bismarck & Rural ND, ND",
                url = "https://aanorthdakota.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 46.8083,
                centerLng = -100.7837,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_oregon",
                name = "Oregon Statewide Area 58 A.A.",
                regionLabel = "Bend, Coast & Rural Oregon, OR",
                url = "https://aa-oregon.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 44.0582,
                centerLng = -121.3153,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_pennsylvania_central",
                name = "Central & Eastern PA Area 59 A.A.",
                regionLabel = "Harrisburg, Lancaster & Rural PA, PA",
                url = "https://area59aa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 40.2732,
                centerLng = -76.8867,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_pennsylvania_western",
                name = "Western Pennsylvania Area 60 A.A.",
                regionLabel = "Punxsutawney, DuBois, Erie & Rural Western PA, PA",
                url = "https://wpaarea60.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 41.0314,
                centerLng = -78.8655,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "punxsutawney_pa",
                name = "Punxsutawney, PA A.A. (District 15)",
                regionLabel = "Punxsutawney, Brookville & Jefferson County, PA",
                url = "https://wpaarea60.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 40.9437,
                centerLng = -78.9709,
                isRuralOrStatewide = true,
                localFilterRadiusMiles = 35.0
            ),
            MeetingFeedSource(
                id = "dubois_pa",
                name = "DuBois, PA A.A. (District 15)",
                regionLabel = "DuBois, Clearfield, Falls Creek & Curwensville, PA",
                url = "https://wpaarea60.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 41.1192,
                centerLng = -78.7600,
                isRuralOrStatewide = true,
                localFilterRadiusMiles = 35.0
            ),
            MeetingFeedSource(
                id = "rural_rhode_island",
                name = "Rhode Island Statewide Area 61 A.A.",
                regionLabel = "Providence & Rural Rhode Island, RI",
                url = "https://rhodeisland-aa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 41.8240,
                centerLng = -71.4128,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_south_carolina",
                name = "South Carolina Statewide Area 62 A.A.",
                regionLabel = "Columbia, Lowcountry & Rural SC, SC",
                url = "https://www.area62.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 34.0007,
                centerLng = -81.0348,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_south_dakota",
                name = "South Dakota Statewide Area 63 A.A.",
                regionLabel = "Sioux Falls, Black Hills & Rural SD, SD",
                url = "https://www.area63aa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 44.3683,
                centerLng = -100.3510,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_texas_west",
                name = "Northwest & West Texas Area 66 A.A.",
                regionLabel = "Lubbock, Amarillo & Rural West TX, TX",
                url = "https://nwta66.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 33.5779,
                centerLng = -101.8552,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_utah",
                name = "Utah Statewide Area 69 A.A.",
                regionLabel = "Rural Utah & Southern Red Rock, UT",
                url = "https://utahaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 38.5733,
                centerLng = -109.5498,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_vermont",
                name = "Vermont Statewide Area 70 A.A.",
                regionLabel = "Burlington, Green Mtns & Rural VT, VT",
                url = "https://www.aavt.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 44.2601,
                centerLng = -72.5754,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_virginia",
                name = "Virginia Statewide Area 71 A.A.",
                regionLabel = "Richmond, Shenandoah & Rural VA, VA",
                url = "https://aavirginia.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 37.5407,
                centerLng = -77.4360,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_washington_east",
                name = "Eastern WA & North Idaho Area 92 A.A.",
                regionLabel = "Spokane, Rural Eastern WA & N. ID, WA/ID",
                url = "https://area92aa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 47.6588,
                centerLng = -117.4260,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_west_virginia",
                name = "West Virginia Statewide Area 73 A.A.",
                regionLabel = "Appalachia & Rural West Virginia, WV",
                url = "https://aawv.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 38.3498,
                centerLng = -81.6326,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_wisconsin_north",
                name = "Northern WI & Upper Peninsula Area 74 A.A.",
                regionLabel = "Rural Northwoods WI & MI UP, WI/MI",
                url = "https://area74.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 45.6366,
                centerLng = -89.4121,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_wyoming",
                name = "Wyoming Statewide Area 76 A.A.",
                regionLabel = "Cheyenne, Casper & Rural Wyoming, WY",
                url = "https://wyomingaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 42.8501,
                centerLng = -106.3252,
                isRuralOrStatewide = true
            ),
            // Rural Canadian Provinces & Territories A.A. Areas
            MeetingFeedSource(
                id = "rural_bc_yukon",
                name = "BC & Yukon Area 79 A.A.",
                regionLabel = "Rural British Columbia & Yukon, BC/YT",
                url = "https://bcyukonaa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 53.9171,
                centerLng = -122.7497,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_manitoba",
                name = "Manitoba Statewide Area 80 A.A.",
                regionLabel = "Winnipeg & Rural Manitoba, MB, Canada",
                url = "https://aamanitoba.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 49.8951,
                centerLng = -97.1384,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_new_brunswick_pei",
                name = "New Brunswick & PEI Area 81 A.A.",
                regionLabel = "Rural New Brunswick & PEI, NB/PE",
                url = "https://www.area81aa.ca/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 46.0878,
                centerLng = -64.7782,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_nova_scotia_nl",
                name = "Nova Scotia & Newfoundland Area 82 A.A.",
                regionLabel = "Halifax & Rural Atlantic Canada, NS/NL",
                url = "https://area82aa.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 44.6488,
                centerLng = -63.5752,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "rural_saskatchewan",
                name = "Saskatchewan Statewide Area 91 A.A.",
                regionLabel = "Saskatoon, Regina & Rural SK, SK",
                url = "https://aasask.org/wp-admin/admin-ajax.php?action=meetings",
                fellowship = Fellowship.AA,
                centerLat = 52.1579,
                centerLng = -106.6702,
                isRuralOrStatewide = true
            )
        ) + MeetingAreaCatalog.ADDITIONAL_AA_GENERAL_SERVICE_AREAS

        val NA_FEEDS: List<MeetingFeedSource> = listOf(
            // Core defaults & major hubs (existing IDs preserved)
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
                fellowship = Fellowship.NA,
                worldRegion = WorldRegion.WORLDWIDE
            ),
            // Expanded U.S., Canadian & International BMLT Regional Hubs
            MeetingFeedSource(
                id = "na_albuquerque",
                name = "Rio Grande / Albuquerque N.A.",
                regionLabel = "Albuquerque & Central NM, NM",
                url = bmltNearbyUrl(35.0844, -106.6504),
                fellowship = Fellowship.NA,
                centerLat = 35.0844,
                centerLng = -106.6504
            ),
            MeetingFeedSource(
                id = "na_anchorage",
                name = "Alaska / Anchorage N.A.",
                regionLabel = "Anchorage, AK",
                url = bmltNearbyUrl(61.2181, -149.9003),
                fellowship = Fellowship.NA,
                centerLat = 61.2181,
                centerLng = -149.9003
            ),
            MeetingFeedSource(
                id = "na_baltimore",
                name = "Free State / Baltimore N.A.",
                regionLabel = "Baltimore Metro, MD",
                url = bmltNearbyUrl(39.2904, -76.6122),
                fellowship = Fellowship.NA,
                centerLat = 39.2904,
                centerLng = -76.6122
            ),
            MeetingFeedSource(
                id = "na_calgary",
                name = "Chinook / Calgary N.A.",
                regionLabel = "Calgary, AB, Canada",
                url = bmltNearbyUrl(51.0447, -114.0719),
                fellowship = Fellowship.NA,
                centerLat = 51.0447,
                centerLng = -114.0719
            ),
            MeetingFeedSource(
                id = "na_charlotte",
                name = "Greater Charlotte N.A.",
                regionLabel = "Charlotte Metro, NC",
                url = bmltNearbyUrl(35.2271, -80.8431),
                fellowship = Fellowship.NA,
                centerLat = 35.2271,
                centerLng = -80.8431
            ),
            MeetingFeedSource(
                id = "na_cincinnati",
                name = "Greater Cincinnati N.A.",
                regionLabel = "Cincinnati & Northern KY, OH/KY",
                url = bmltNearbyUrl(39.1031, -84.5120),
                fellowship = Fellowship.NA,
                centerLat = 39.1031,
                centerLng = -84.5120
            ),
            MeetingFeedSource(
                id = "na_cleveland",
                name = "Northeast Ohio / Cleveland N.A.",
                regionLabel = "Cleveland & Northeast OH, OH",
                url = bmltNearbyUrl(41.4993, -81.6944),
                fellowship = Fellowship.NA,
                centerLat = 41.4993,
                centerLng = -81.6944
            ),
            MeetingFeedSource(
                id = "na_columbus",
                name = "Central Ohio / Columbus N.A.",
                regionLabel = "Columbus Metro, OH",
                url = bmltNearbyUrl(39.9612, -82.9988),
                fellowship = Fellowship.NA,
                centerLat = 39.9612,
                centerLng = -82.9988
            ),
            MeetingFeedSource(
                id = "na_dallas",
                name = "Dallas–Fort Worth N.A.",
                regionLabel = "Dallas & North Texas, TX",
                url = bmltNearbyUrl(32.7767, -96.7970),
                fellowship = Fellowship.NA,
                centerLat = 32.7767,
                centerLng = -96.7970
            ),
            MeetingFeedSource(
                id = "na_detroit",
                name = "Metro Detroit Region N.A.",
                regionLabel = "Detroit Metro, MI",
                url = bmltNearbyUrl(42.3314, -83.0458),
                fellowship = Fellowship.NA,
                centerLat = 42.3314,
                centerLng = -83.0458
            ),
            MeetingFeedSource(
                id = "na_dublin",
                name = "Ireland / Dublin N.A.",
                regionLabel = "Dublin, Ireland",
                url = bmltNearbyUrl(53.3498, -6.2603),
                fellowship = Fellowship.NA,
                centerLat = 53.3498,
                centerLng = -6.2603,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "na_east_bay",
                name = "East Bay / Oakland N.A.",
                regionLabel = "Oakland & East Bay, CA",
                url = bmltNearbyUrl(37.8044, -122.2712),
                fellowship = Fellowship.NA,
                centerLat = 37.8044,
                centerLng = -122.2712
            ),
            MeetingFeedSource(
                id = "na_edmonton",
                name = "Northern Alberta / Edmonton N.A.",
                regionLabel = "Edmonton, AB, Canada",
                url = bmltNearbyUrl(53.5461, -113.4938),
                fellowship = Fellowship.NA,
                centerLat = 53.5461,
                centerLng = -113.4938
            ),
            MeetingFeedSource(
                id = "na_fort_lauderdale",
                name = "Broward / Fort Lauderdale N.A.",
                regionLabel = "Fort Lauderdale & Broward, FL",
                url = bmltNearbyUrl(26.1224, -80.1373),
                fellowship = Fellowship.NA,
                centerLat = 26.1224,
                centerLng = -80.1373
            ),
            MeetingFeedSource(
                id = "na_honolulu",
                name = "Hawaii / Oahu N.A.",
                regionLabel = "Honolulu & Oahu, HI",
                url = bmltNearbyUrl(21.3069, -157.8583),
                fellowship = Fellowship.NA,
                centerLat = 21.3069,
                centerLng = -157.8583
            ),
            MeetingFeedSource(
                id = "na_houston",
                name = "Houston Area N.A.",
                regionLabel = "Greater Houston, TX",
                url = bmltNearbyUrl(29.7604, -95.3698),
                fellowship = Fellowship.NA,
                centerLat = 29.7604,
                centerLng = -95.3698
            ),
            MeetingFeedSource(
                id = "na_indianapolis",
                name = "Central Indiana / Indianapolis N.A.",
                regionLabel = "Indianapolis & Central IN, IN",
                url = bmltNearbyUrl(39.7684, -86.1581),
                fellowship = Fellowship.NA,
                centerLat = 39.7684,
                centerLng = -86.1581
            ),
            MeetingFeedSource(
                id = "na_jacksonville",
                name = "First Coast / Jacksonville N.A.",
                regionLabel = "Jacksonville & NE Florida, FL",
                url = bmltNearbyUrl(30.3322, -81.6557),
                fellowship = Fellowship.NA,
                centerLat = 30.3322,
                centerLng = -81.6557
            ),
            MeetingFeedSource(
                id = "na_kansas_city",
                name = "Mid-America / Kansas City N.A.",
                regionLabel = "Kansas City Metro, MO/KS",
                url = bmltNearbyUrl(39.0997, -94.5786),
                fellowship = Fellowship.NA,
                centerLat = 39.0997,
                centerLng = -94.5786
            ),
            MeetingFeedSource(
                id = "na_las_vegas",
                name = "Southern Nevada / Las Vegas N.A.",
                regionLabel = "Las Vegas & Southern NV, NV",
                url = bmltNearbyUrl(36.1699, -115.1398),
                fellowship = Fellowship.NA,
                centerLat = 36.1699,
                centerLng = -115.1398
            ),
            MeetingFeedSource(
                id = "na_london_uk",
                name = "Greater London N.A.",
                regionLabel = "London, United Kingdom",
                url = bmltNearbyUrl(51.5074, -0.1278),
                fellowship = Fellowship.NA,
                centerLat = 51.5074,
                centerLng = -0.1278,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "na_louisville",
                name = "Kentuckiana / Louisville N.A.",
                regionLabel = "Louisville Metro, KY",
                url = bmltNearbyUrl(38.2527, -85.7585),
                fellowship = Fellowship.NA,
                centerLat = 38.2527,
                centerLng = -85.7585
            ),
            MeetingFeedSource(
                id = "na_melbourne",
                name = "Victoria / Melbourne N.A.",
                regionLabel = "Melbourne, VIC, Australia",
                url = bmltNearbyUrl(-37.8136, 144.9631),
                fellowship = Fellowship.NA,
                centerLat = -37.8136,
                centerLng = 144.9631,
                worldRegion = WorldRegion.ASIA_PACIFIC
            ),
            MeetingFeedSource(
                id = "na_memphis",
                name = "Volunteer / Memphis N.A.",
                regionLabel = "Memphis & Mid-South, TN",
                url = bmltNearbyUrl(35.1495, -90.0490),
                fellowship = Fellowship.NA,
                centerLat = 35.1495,
                centerLng = -90.0490
            ),
            MeetingFeedSource(
                id = "na_milwaukee",
                name = "Wisconsin / Milwaukee N.A.",
                regionLabel = "Milwaukee Metro, WI",
                url = bmltNearbyUrl(43.0389, -87.9065),
                fellowship = Fellowship.NA,
                centerLat = 43.0389,
                centerLng = -87.9065
            ),
            MeetingFeedSource(
                id = "na_minneapolis",
                name = "Minnesota / Twin Cities N.A.",
                regionLabel = "Minneapolis & St. Paul, MN",
                url = bmltNearbyUrl(44.9778, -93.2650),
                fellowship = Fellowship.NA,
                centerLat = 44.9778,
                centerLng = -93.2650
            ),
            MeetingFeedSource(
                id = "na_montreal",
                name = "Quebec / Montreal N.A.",
                regionLabel = "Montreal, QC, Canada",
                url = bmltNearbyUrl(45.5017, -73.5673),
                fellowship = Fellowship.NA,
                centerLat = 45.5017,
                centerLng = -73.5673
            ),
            MeetingFeedSource(
                id = "na_nashville",
                name = "Middle Tennessee / Nashville N.A.",
                regionLabel = "Nashville & Middle Tennessee, TN",
                url = bmltNearbyUrl(36.1627, -86.7816),
                fellowship = Fellowship.NA,
                centerLat = 36.1627,
                centerLng = -86.7816
            ),
            MeetingFeedSource(
                id = "na_new_orleans",
                name = "Greater New Orleans N.A.",
                regionLabel = "New Orleans, LA",
                url = bmltNearbyUrl(29.9511, -90.0715),
                fellowship = Fellowship.NA,
                centerLat = 29.9511,
                centerLng = -90.0715
            ),
            MeetingFeedSource(
                id = "na_northern_nj",
                name = "New Jersey Region N.A.",
                regionLabel = "Northern New Jersey, NJ",
                url = bmltNearbyUrl(40.7357, -74.1724),
                fellowship = Fellowship.NA,
                centerLat = 40.7357,
                centerLng = -74.1724
            ),
            MeetingFeedSource(
                id = "na_oklahoma_city",
                name = "Oklahoma / OKC Metro N.A.",
                regionLabel = "Oklahoma City Metro, OK",
                url = bmltNearbyUrl(35.4676, -97.5164),
                fellowship = Fellowship.NA,
                centerLat = 35.4676,
                centerLng = -97.5164
            ),
            MeetingFeedSource(
                id = "na_orange_county",
                name = "Orange County Area N.A.",
                regionLabel = "Orange County, CA",
                url = bmltNearbyUrl(33.7175, -117.8311),
                fellowship = Fellowship.NA,
                centerLat = 33.7175,
                centerLng = -117.8311
            ),
            MeetingFeedSource(
                id = "na_orlando",
                name = "Greater Orlando Area N.A.",
                regionLabel = "Orlando & Central Florida, FL",
                url = bmltNearbyUrl(28.5383, -81.3792),
                fellowship = Fellowship.NA,
                centerLat = 28.5383,
                centerLng = -81.3792
            ),
            MeetingFeedSource(
                id = "na_ottawa",
                name = "Ottawa Area N.A.",
                regionLabel = "Ottawa, ON, Canada",
                url = bmltNearbyUrl(45.4215, -75.6972),
                fellowship = Fellowship.NA,
                centerLat = 45.4215,
                centerLng = -75.6972
            ),
            MeetingFeedSource(
                id = "na_philadelphia",
                name = "Greater Philadelphia Region N.A.",
                regionLabel = "Philadelphia Metro, PA",
                url = bmltNearbyUrl(39.9526, -75.1652),
                fellowship = Fellowship.NA,
                centerLat = 39.9526,
                centerLng = -75.1652
            ),
            MeetingFeedSource(
                id = "na_pittsburgh",
                name = "Tri-State / Pittsburgh N.A.",
                regionLabel = "Pittsburgh & Western PA, PA",
                url = bmltNearbyUrl(40.4406, -79.9959),
                fellowship = Fellowship.NA,
                centerLat = 40.4406,
                centerLng = -79.9959
            ),
            MeetingFeedSource(
                id = "na_raleigh",
                name = "Capital Area / Raleigh-Durham N.A.",
                regionLabel = "Raleigh-Durham & Triangle, NC",
                url = bmltNearbyUrl(35.7796, -78.6382),
                fellowship = Fellowship.NA,
                centerLat = 35.7796,
                centerLng = -78.6382
            ),
            MeetingFeedSource(
                id = "na_sacramento",
                name = "Greater Sacramento N.A.",
                regionLabel = "Sacramento Metro, CA",
                url = bmltNearbyUrl(38.5816, -121.4944),
                fellowship = Fellowship.NA,
                centerLat = 38.5816,
                centerLng = -121.4944
            ),
            MeetingFeedSource(
                id = "na_salt_lake_city",
                name = "Utah / Salt Lake City N.A.",
                regionLabel = "Salt Lake City & Wasatch Front, UT",
                url = bmltNearbyUrl(40.7608, -111.8910),
                fellowship = Fellowship.NA,
                centerLat = 40.7608,
                centerLng = -111.8910
            ),
            MeetingFeedSource(
                id = "na_san_antonio",
                name = "San Antonio Area N.A.",
                regionLabel = "San Antonio, TX",
                url = bmltNearbyUrl(29.4241, -98.4936),
                fellowship = Fellowship.NA,
                centerLat = 29.4241,
                centerLng = -98.4936
            ),
            MeetingFeedSource(
                id = "na_san_diego",
                name = "San Diego / Imperial N.A.",
                regionLabel = "San Diego, CA",
                url = bmltNearbyUrl(32.7157, -117.1611),
                fellowship = Fellowship.NA,
                centerLat = 32.7157,
                centerLng = -117.1611
            ),
            MeetingFeedSource(
                id = "na_san_jose",
                name = "San Jose & Silicon Valley N.A.",
                regionLabel = "San Jose & Silicon Valley, CA",
                url = bmltNearbyUrl(37.3382, -121.8863),
                fellowship = Fellowship.NA,
                centerLat = 37.3382,
                centerLng = -121.8863
            ),
            MeetingFeedSource(
                id = "na_st_louis",
                name = "Show-Me / St. Louis N.A.",
                regionLabel = "St. Louis Metro, MO",
                url = bmltNearbyUrl(38.6270, -90.1994),
                fellowship = Fellowship.NA,
                centerLat = 38.6270,
                centerLng = -90.1994
            ),
            MeetingFeedSource(
                id = "na_sydney",
                name = "Australian Region / Sydney N.A.",
                regionLabel = "Sydney, NSW, Australia",
                url = bmltNearbyUrl(-33.8688, 151.2093),
                fellowship = Fellowship.NA,
                centerLat = -33.8688,
                centerLng = 151.2093,
                worldRegion = WorldRegion.ASIA_PACIFIC
            ),
            MeetingFeedSource(
                id = "na_tampa",
                name = "Tampa Bay Area N.A.",
                regionLabel = "Tampa Bay, FL",
                url = bmltNearbyUrl(27.9506, -82.4572),
                fellowship = Fellowship.NA,
                centerLat = 27.9506,
                centerLng = -82.4572
            ),
            MeetingFeedSource(
                id = "na_tucson",
                name = "Southern Arizona / Tucson N.A.",
                regionLabel = "Tucson & Southern AZ, AZ",
                url = bmltNearbyUrl(32.2226, -110.9747),
                fellowship = Fellowship.NA,
                centerLat = 32.2226,
                centerLng = -110.9747
            ),
            MeetingFeedSource(
                id = "na_vancouver",
                name = "British Columbia / Vancouver N.A.",
                regionLabel = "Vancouver, BC, Canada",
                url = bmltNearbyUrl(49.2827, -123.1207),
                fellowship = Fellowship.NA,
                centerLat = 49.2827,
                centerLng = -123.1207
            ),
            // Global BMLT N.A. Hubs — Europe
            MeetingFeedSource(
                id = "na_amsterdam",
                name = "Netherlands / Amsterdam N.A.",
                regionLabel = "Amsterdam, Netherlands",
                url = bmltNearbyUrl(52.3676, 4.9041),
                fellowship = Fellowship.NA,
                centerLat = 52.3676,
                centerLng = 4.9041,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "na_athens",
                name = "Greece / Athens N.A.",
                regionLabel = "Athens, Greece",
                url = bmltNearbyUrl(37.9838, 23.7275),
                fellowship = Fellowship.NA,
                centerLat = 37.9838,
                centerLng = 23.7275,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "na_barcelona",
                name = "Catalonia / Barcelona N.A.",
                regionLabel = "Barcelona, Spain",
                url = bmltNearbyUrl(41.3874, 2.1686),
                fellowship = Fellowship.NA,
                centerLat = 41.3874,
                centerLng = 2.1686,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "na_berlin",
                name = "Germany / Berlin N.A.",
                regionLabel = "Berlin, Germany",
                url = bmltNearbyUrl(52.5200, 13.4050),
                fellowship = Fellowship.NA,
                centerLat = 52.5200,
                centerLng = 13.4050,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "na_edinburgh",
                name = "Scotland / Edinburgh N.A.",
                regionLabel = "Edinburgh & Scotland, UK",
                url = bmltNearbyUrl(55.9533, -3.1883),
                fellowship = Fellowship.NA,
                centerLat = 55.9533,
                centerLng = -3.1883,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "na_lisbon",
                name = "Portugal / Lisbon N.A.",
                regionLabel = "Lisbon, Portugal",
                url = bmltNearbyUrl(38.7223, -9.1393),
                fellowship = Fellowship.NA,
                centerLat = 38.7223,
                centerLng = -9.1393,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "na_madrid",
                name = "Spain / Madrid N.A.",
                regionLabel = "Madrid, Spain",
                url = bmltNearbyUrl(40.4168, -3.7038),
                fellowship = Fellowship.NA,
                centerLat = 40.4168,
                centerLng = -3.7038,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "na_paris",
                name = "France / Paris N.A.",
                regionLabel = "Paris, France",
                url = bmltNearbyUrl(48.8566, 2.3522),
                fellowship = Fellowship.NA,
                centerLat = 48.8566,
                centerLng = 2.3522,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "na_rome",
                name = "Italy / Rome N.A.",
                regionLabel = "Rome, Italy",
                url = bmltNearbyUrl(41.9028, 12.4964),
                fellowship = Fellowship.NA,
                centerLat = 41.9028,
                centerLng = 12.4964,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "na_stockholm",
                name = "Sweden / Stockholm N.A.",
                regionLabel = "Stockholm, Sweden",
                url = bmltNearbyUrl(59.3293, 18.0686),
                fellowship = Fellowship.NA,
                centerLat = 59.3293,
                centerLng = 18.0686,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "na_warsaw",
                name = "Poland / Warsaw N.A.",
                regionLabel = "Warsaw, Poland",
                url = bmltNearbyUrl(52.2297, 21.0122),
                fellowship = Fellowship.NA,
                centerLat = 52.2297,
                centerLng = 21.0122,
                worldRegion = WorldRegion.EUROPE
            ),
            MeetingFeedSource(
                id = "na_zurich",
                name = "Switzerland / Zurich N.A.",
                regionLabel = "Zurich, Switzerland",
                url = bmltNearbyUrl(47.3769, 8.5417),
                fellowship = Fellowship.NA,
                centerLat = 47.3769,
                centerLng = 8.5417,
                worldRegion = WorldRegion.EUROPE
            ),
            // Global BMLT N.A. Hubs — Latin America
            MeetingFeedSource(
                id = "na_bogota",
                name = "Colombia / Bogotá N.A.",
                regionLabel = "Bogotá, Colombia",
                url = bmltNearbyUrl(4.7110, -74.0721),
                fellowship = Fellowship.NA,
                centerLat = 4.7110,
                centerLng = -74.0721,
                worldRegion = WorldRegion.LATIN_AMERICA
            ),
            MeetingFeedSource(
                id = "na_buenos_aires",
                name = "Argentina / Buenos Aires N.A.",
                regionLabel = "Buenos Aires, Argentina",
                url = bmltNearbyUrl(-34.6037, -58.3816),
                fellowship = Fellowship.NA,
                centerLat = -34.6037,
                centerLng = -58.3816,
                worldRegion = WorldRegion.LATIN_AMERICA
            ),
            MeetingFeedSource(
                id = "na_lima",
                name = "Peru / Lima N.A.",
                regionLabel = "Lima, Peru",
                url = bmltNearbyUrl(-12.0464, -77.0428),
                fellowship = Fellowship.NA,
                centerLat = -12.0464,
                centerLng = -77.0428,
                worldRegion = WorldRegion.LATIN_AMERICA
            ),
            MeetingFeedSource(
                id = "na_mexico_city",
                name = "Mexico / Mexico City N.A.",
                regionLabel = "Mexico City, Mexico",
                url = bmltNearbyUrl(19.4326, -99.1332),
                fellowship = Fellowship.NA,
                centerLat = 19.4326,
                centerLng = -99.1332,
                worldRegion = WorldRegion.LATIN_AMERICA
            ),
            MeetingFeedSource(
                id = "na_rio_de_janeiro",
                name = "Brazil / Rio de Janeiro N.A.",
                regionLabel = "Rio de Janeiro, Brazil",
                url = bmltNearbyUrl(-22.9068, -43.1729),
                fellowship = Fellowship.NA,
                centerLat = -22.9068,
                centerLng = -43.1729,
                worldRegion = WorldRegion.LATIN_AMERICA
            ),
            MeetingFeedSource(
                id = "na_santiago",
                name = "Chile / Santiago N.A.",
                regionLabel = "Santiago, Chile",
                url = bmltNearbyUrl(-33.4489, -70.6693),
                fellowship = Fellowship.NA,
                centerLat = -33.4489,
                centerLng = -70.6693,
                worldRegion = WorldRegion.LATIN_AMERICA
            ),
            MeetingFeedSource(
                id = "na_sao_paulo",
                name = "Brazil / São Paulo N.A.",
                regionLabel = "São Paulo, Brazil",
                url = bmltNearbyUrl(-23.5505, -46.6333),
                fellowship = Fellowship.NA,
                centerLat = -23.5505,
                centerLng = -46.6333,
                worldRegion = WorldRegion.LATIN_AMERICA
            ),
            // Global BMLT N.A. Hubs — Asia-Pacific
            MeetingFeedSource(
                id = "na_auckland",
                name = "New Zealand / Auckland N.A.",
                regionLabel = "Auckland, New Zealand",
                url = bmltNearbyUrl(-36.8485, 174.7633),
                fellowship = Fellowship.NA,
                centerLat = -36.8485,
                centerLng = 174.7633,
                worldRegion = WorldRegion.ASIA_PACIFIC
            ),
            MeetingFeedSource(
                id = "na_bangkok",
                name = "Thailand / Bangkok N.A.",
                regionLabel = "Bangkok, Thailand",
                url = bmltNearbyUrl(13.7563, 100.5018),
                fellowship = Fellowship.NA,
                centerLat = 13.7563,
                centerLng = 100.5018,
                worldRegion = WorldRegion.ASIA_PACIFIC
            ),
            MeetingFeedSource(
                id = "na_brisbane",
                name = "Queensland / Brisbane N.A.",
                regionLabel = "Brisbane, QLD, Australia",
                url = bmltNearbyUrl(-27.4705, 153.0260),
                fellowship = Fellowship.NA,
                centerLat = -27.4705,
                centerLng = 153.0260,
                worldRegion = WorldRegion.ASIA_PACIFIC
            ),
            MeetingFeedSource(
                id = "na_mumbai",
                name = "India / Mumbai N.A.",
                regionLabel = "Mumbai, India",
                url = bmltNearbyUrl(19.0760, 72.8777),
                fellowship = Fellowship.NA,
                centerLat = 19.0760,
                centerLng = 72.8777,
                worldRegion = WorldRegion.ASIA_PACIFIC
            ),
            MeetingFeedSource(
                id = "na_perth",
                name = "Western Australia / Perth N.A.",
                regionLabel = "Perth, WA, Australia",
                url = bmltNearbyUrl(-31.9505, 115.8605),
                fellowship = Fellowship.NA,
                centerLat = -31.9505,
                centerLng = 115.8605,
                worldRegion = WorldRegion.ASIA_PACIFIC
            ),
            MeetingFeedSource(
                id = "na_singapore",
                name = "Singapore N.A.",
                regionLabel = "Singapore",
                url = bmltNearbyUrl(1.3521, 103.8198),
                fellowship = Fellowship.NA,
                centerLat = 1.3521,
                centerLng = 103.8198,
                worldRegion = WorldRegion.ASIA_PACIFIC
            ),
            MeetingFeedSource(
                id = "na_tokyo",
                name = "Japan / Tokyo N.A.",
                regionLabel = "Tokyo, Japan",
                url = bmltNearbyUrl(35.6762, 139.6503),
                fellowship = Fellowship.NA,
                centerLat = 35.6762,
                centerLng = 139.6503,
                worldRegion = WorldRegion.ASIA_PACIFIC
            ),
            // Global BMLT N.A. Hubs — Africa & Middle East
            MeetingFeedSource(
                id = "na_cape_town",
                name = "South Africa / Cape Town N.A.",
                regionLabel = "Cape Town, South Africa",
                url = bmltNearbyUrl(-33.9249, 18.4241),
                fellowship = Fellowship.NA,
                centerLat = -33.9249,
                centerLng = 18.4241,
                worldRegion = WorldRegion.AFRICA_MIDDLE_EAST
            ),
            MeetingFeedSource(
                id = "na_johannesburg",
                name = "South Africa / Johannesburg N.A.",
                regionLabel = "Johannesburg, South Africa",
                url = bmltNearbyUrl(-26.2041, 28.0473),
                fellowship = Fellowship.NA,
                centerLat = -26.2041,
                centerLng = 28.0473,
                worldRegion = WorldRegion.AFRICA_MIDDLE_EAST
            ),
            MeetingFeedSource(
                id = "na_nairobi",
                name = "Kenya / Nairobi N.A.",
                regionLabel = "Nairobi, Kenya",
                url = bmltNearbyUrl(-1.2921, 36.8219),
                fellowship = Fellowship.NA,
                centerLat = -1.2921,
                centerLng = 36.8219,
                worldRegion = WorldRegion.AFRICA_MIDDLE_EAST
            ),
            MeetingFeedSource(
                id = "na_tel_aviv",
                name = "Israel / Tel Aviv N.A.",
                regionLabel = "Tel Aviv, Israel",
                url = bmltNearbyUrl(32.0853, 34.7818),
                fellowship = Fellowship.NA,
                centerLat = 32.0853,
                centerLng = 34.7818,
                worldRegion = WorldRegion.AFRICA_MIDDLE_EAST
            ),
            // Wide-Radius Statewide & Rural Regional N.A. BMLT Hubs (All 50 U.S. States, Rural Canada & International)
            MeetingFeedSource(
                id = "na_rural_alabama",
                name = "Alabama & Rural Gulf Coast N.A.",
                regionLabel = "Alabama & Rural Gulf Coast, AL/FL",
                url = bmltNearbyUrl(32.3668, -86.3000, radiusMiles = 175.0),
                fellowship = Fellowship.NA,
                centerLat = 32.3668,
                centerLng = -86.3000,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_alaska",
                name = "Rural Alaska Statewide N.A.",
                regionLabel = "Fairbanks, Juneau & Rural Alaska, AK",
                url = bmltNearbyUrl(64.8378, -147.7164, radiusMiles = 250.0),
                fellowship = Fellowship.NA,
                centerLat = 64.8378,
                centerLng = -147.7164,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_arkansas",
                name = "Arkansas & Ozarks Rural N.A.",
                regionLabel = "Little Rock, Ozarks & Rural Arkansas, AR",
                url = bmltNearbyUrl(34.7465, -92.2896, radiusMiles = 175.0),
                fellowship = Fellowship.NA,
                centerLat = 34.7465,
                centerLng = -92.2896,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_california_coastal",
                name = "Rural North Coast California N.A.",
                regionLabel = "Rural North Coast & Redwood Empire, CA",
                url = bmltNearbyUrl(39.1502, -123.2078, radiusMiles = 150.0),
                fellowship = Fellowship.NA,
                centerLat = 39.1502,
                centerLng = -123.2078,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_california_interior",
                name = "Central Valley & Sierra Rural N.A.",
                regionLabel = "Rural Central Valley & Sierra Nevada, CA",
                url = bmltNearbyUrl(36.7378, -119.7871, radiusMiles = 150.0),
                fellowship = Fellowship.NA,
                centerLat = 36.7378,
                centerLng = -119.7871,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_colorado",
                name = "Rural Colorado & Western Slope N.A.",
                regionLabel = "Rural Colorado & Western Slope, CO",
                url = bmltNearbyUrl(39.0639, -108.5506, radiusMiles = 175.0),
                fellowship = Fellowship.NA,
                centerLat = 39.0639,
                centerLng = -108.5506,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_connecticut",
                name = "Connecticut Statewide N.A.",
                regionLabel = "Connecticut & Rural Hills, CT",
                url = bmltNearbyUrl(41.6032, -72.7000, radiusMiles = 90.0),
                fellowship = Fellowship.NA,
                centerLat = 41.6032,
                centerLng = -72.7000,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_delaware",
                name = "Delaware & Rural Delmarva N.A.",
                regionLabel = "Delaware & Rural Delmarva, DE",
                url = bmltNearbyUrl(39.1582, -75.5244, radiusMiles = 90.0),
                fellowship = Fellowship.NA,
                centerLat = 39.1582,
                centerLng = -75.5244,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_florida_north",
                name = "North Florida & Panhandle Rural N.A.",
                regionLabel = "Tallahassee & Rural North Florida, FL",
                url = bmltNearbyUrl(30.4383, -84.2807, radiusMiles = 160.0),
                fellowship = Fellowship.NA,
                centerLat = 30.4383,
                centerLng = -84.2807,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_georgia",
                name = "Rural Georgia & Coastal Plains N.A.",
                regionLabel = "Macon, Savannah & Rural Georgia, GA",
                url = bmltNearbyUrl(32.8407, -83.6324, radiusMiles = 160.0),
                fellowship = Fellowship.NA,
                centerLat = 32.8407,
                centerLng = -83.6324,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_hawaii",
                name = "Hawaii Neighbor Islands Rural N.A.",
                regionLabel = "Maui, Big Island, Kauai & Rural HI, HI",
                url = bmltNearbyUrl(20.7984, -156.3319, radiusMiles = 200.0),
                fellowship = Fellowship.NA,
                centerLat = 20.7984,
                centerLng = -156.3319,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_idaho",
                name = "Idaho Statewide & Rural N.A.",
                regionLabel = "Boise & Rural Idaho, ID",
                url = bmltNearbyUrl(43.6150, -116.2023, radiusMiles = 200.0),
                fellowship = Fellowship.NA,
                centerLat = 43.6150,
                centerLng = -116.2023,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_iowa",
                name = "Iowa Statewide & Rural N.A.",
                regionLabel = "Des Moines & Rural Iowa, IA",
                url = bmltNearbyUrl(41.5868, -93.6250, radiusMiles = 175.0),
                fellowship = Fellowship.NA,
                centerLat = 41.5868,
                centerLng = -93.6250,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_kansas",
                name = "Kansas Plains & Rural N.A.",
                regionLabel = "Wichita & Rural Kansas Plains, KS",
                url = bmltNearbyUrl(37.6872, -97.3301, radiusMiles = 180.0),
                fellowship = Fellowship.NA,
                centerLat = 37.6872,
                centerLng = -97.3301,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_maine",
                name = "Maine Statewide & Rural N.A.",
                regionLabel = "Bangor, Down East & Rural Maine, ME",
                url = bmltNearbyUrl(44.8016, -68.7712, radiusMiles = 175.0),
                fellowship = Fellowship.NA,
                centerLat = 44.8016,
                centerLng = -68.7712,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_michigan_central",
                name = "Central & Northern Michigan Rural N.A.",
                regionLabel = "Rural Central & Northern Michigan, MI",
                url = bmltNearbyUrl(43.6156, -84.2472, radiusMiles = 150.0),
                fellowship = Fellowship.NA,
                centerLat = 43.6156,
                centerLng = -84.2472,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_minnesota_north",
                name = "Northern Minnesota Rural N.A.",
                regionLabel = "Duluth & Rural Northern Minnesota, MN",
                url = bmltNearbyUrl(46.7867, -92.1005, radiusMiles = 175.0),
                fellowship = Fellowship.NA,
                centerLat = 46.7867,
                centerLng = -92.1005,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_mississippi",
                name = "Mississippi Statewide & Rural N.A.",
                regionLabel = "Jackson, Delta & Rural Mississippi, MS",
                url = bmltNearbyUrl(32.2988, -90.1848, radiusMiles = 175.0),
                fellowship = Fellowship.NA,
                centerLat = 32.2988,
                centerLng = -90.1848,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_montana",
                name = "Montana Big Sky Rural N.A.",
                regionLabel = "Helena, Bozeman & Rural Montana, MT",
                url = bmltNearbyUrl(46.5891, -112.0391, radiusMiles = 250.0),
                fellowship = Fellowship.NA,
                centerLat = 46.5891,
                centerLng = -112.0391,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_nebraska",
                name = "Nebraska Statewide & Rural N.A.",
                regionLabel = "Omaha, Lincoln & Rural Nebraska, NE",
                url = bmltNearbyUrl(41.2565, -95.9345, radiusMiles = 200.0),
                fellowship = Fellowship.NA,
                centerLat = 41.2565,
                centerLng = -95.9345,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_nevada",
                name = "Reno & Rural Nevada N.A.",
                regionLabel = "Reno, Tahoe & Rural Nevada, NV",
                url = bmltNearbyUrl(39.5296, -119.8138, radiusMiles = 200.0),
                fellowship = Fellowship.NA,
                centerLat = 39.5296,
                centerLng = -119.8138,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_new_hampshire",
                name = "New Hampshire Statewide & Rural N.A.",
                regionLabel = "Concord, White Mtns & Rural NH, NH",
                url = bmltNearbyUrl(43.2081, -71.5376, radiusMiles = 120.0),
                fellowship = Fellowship.NA,
                centerLat = 43.2081,
                centerLng = -71.5376,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_new_mexico",
                name = "Northern & Rural New Mexico N.A.",
                regionLabel = "Santa Fe, Taos & Rural New Mexico, NM",
                url = bmltNearbyUrl(35.6870, -105.9378, radiusMiles = 180.0),
                fellowship = Fellowship.NA,
                centerLat = 35.6870,
                centerLng = -105.9378,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_ny_central",
                name = "Central NY & Finger Lakes Rural N.A.",
                regionLabel = "Syracuse, Finger Lakes & Rural NY, NY",
                url = bmltNearbyUrl(43.0481, -76.1474, radiusMiles = 130.0),
                fellowship = Fellowship.NA,
                centerLat = 43.0481,
                centerLng = -76.1474,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_ny_upstate",
                name = "Upstate NY & Adirondacks Rural N.A.",
                regionLabel = "Albany, Hudson Valley & Rural NY, NY",
                url = bmltNearbyUrl(42.6526, -73.7562, radiusMiles = 130.0),
                fellowship = Fellowship.NA,
                centerLat = 42.6526,
                centerLng = -73.7562,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_north_dakota",
                name = "North Dakota Statewide & Rural N.A.",
                regionLabel = "Fargo, Bismarck & Rural ND, ND",
                url = bmltNearbyUrl(46.8083, -100.7837, radiusMiles = 225.0),
                fellowship = Fellowship.NA,
                centerLat = 46.8083,
                centerLng = -100.7837,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_oregon",
                name = "Rural Oregon & High Desert N.A.",
                regionLabel = "Bend, Coast & Rural Oregon, OR",
                url = bmltNearbyUrl(44.0582, -121.3153, radiusMiles = 175.0),
                fellowship = Fellowship.NA,
                centerLat = 44.0582,
                centerLng = -121.3153,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_pennsylvania_central",
                name = "Central Pennsylvania Rural N.A.",
                regionLabel = "Harrisburg, Lancaster & Rural PA, PA",
                url = bmltNearbyUrl(40.2732, -76.8867, radiusMiles = 130.0),
                fellowship = Fellowship.NA,
                centerLat = 40.2732,
                centerLng = -76.8867,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_punxsutawney_pa",
                name = "Punxsutawney, PA N.A.",
                regionLabel = "Punxsutawney, Brookville & Jefferson County, PA",
                url = bmltNearbyUrl(40.9437, -78.9709, radiusMiles = 45.0),
                fellowship = Fellowship.NA,
                centerLat = 40.9437,
                centerLng = -78.9709,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_dubois_pa",
                name = "DuBois, PA N.A. (CAMNA)",
                regionLabel = "DuBois, Clearfield, St. Marys & Brockway, PA",
                url = bmltNearbyUrl(41.1192, -78.7600, radiusMiles = 45.0),
                fellowship = Fellowship.NA,
                centerLat = 41.1192,
                centerLng = -78.7600,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_rhode_island",
                name = "Rhode Island Statewide N.A.",
                regionLabel = "Providence & Rural Rhode Island, RI",
                url = bmltNearbyUrl(41.8240, -71.4128, radiusMiles = 60.0),
                fellowship = Fellowship.NA,
                centerLat = 41.8240,
                centerLng = -71.4128,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_south_carolina",
                name = "South Carolina Statewide & Rural N.A.",
                regionLabel = "Columbia, Lowcountry & Rural SC, SC",
                url = bmltNearbyUrl(34.0007, -81.0348, radiusMiles = 150.0),
                fellowship = Fellowship.NA,
                centerLat = 34.0007,
                centerLng = -81.0348,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_south_dakota",
                name = "South Dakota & Black Hills Rural N.A.",
                regionLabel = "Sioux Falls, Black Hills & Rural SD, SD",
                url = bmltNearbyUrl(44.3683, -100.3510, radiusMiles = 225.0),
                fellowship = Fellowship.NA,
                centerLat = 44.3683,
                centerLng = -100.3510,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_texas_west",
                name = "West Texas & Panhandle Rural N.A.",
                regionLabel = "Lubbock, Amarillo & Rural West TX, TX",
                url = bmltNearbyUrl(33.5779, -101.8552, radiusMiles = 225.0),
                fellowship = Fellowship.NA,
                centerLat = 33.5779,
                centerLng = -101.8552,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_utah",
                name = "Southern & Rural Utah N.A.",
                regionLabel = "Rural Utah & Southern Red Rock, UT",
                url = bmltNearbyUrl(38.5733, -109.5498, radiusMiles = 180.0),
                fellowship = Fellowship.NA,
                centerLat = 38.5733,
                centerLng = -109.5498,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_vermont",
                name = "Vermont Statewide & Rural N.A.",
                regionLabel = "Burlington, Green Mtns & Rural VT, VT",
                url = bmltNearbyUrl(44.2601, -72.5754, radiusMiles = 120.0),
                fellowship = Fellowship.NA,
                centerLat = 44.2601,
                centerLng = -72.5754,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_virginia",
                name = "Virginia & Shenandoah Rural N.A.",
                regionLabel = "Richmond, Shenandoah & Rural VA, VA",
                url = bmltNearbyUrl(37.5407, -77.4360, radiusMiles = 150.0),
                fellowship = Fellowship.NA,
                centerLat = 37.5407,
                centerLng = -77.4360,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_washington_east",
                name = "Eastern WA & North Idaho Rural N.A.",
                regionLabel = "Spokane, Rural Eastern WA & N. ID, WA/ID",
                url = bmltNearbyUrl(47.6588, -117.4260, radiusMiles = 175.0),
                fellowship = Fellowship.NA,
                centerLat = 47.6588,
                centerLng = -117.4260,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_west_virginia",
                name = "West Virginia & Appalachia Rural N.A.",
                regionLabel = "Appalachia & Rural West Virginia, WV",
                url = bmltNearbyUrl(38.3498, -81.6326, radiusMiles = 150.0),
                fellowship = Fellowship.NA,
                centerLat = 38.3498,
                centerLng = -81.6326,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_wisconsin_north",
                name = "Northwoods WI & Michigan UP Rural N.A.",
                regionLabel = "Rural Northwoods WI & MI UP, WI/MI",
                url = bmltNearbyUrl(45.6366, -89.4121, radiusMiles = 175.0),
                fellowship = Fellowship.NA,
                centerLat = 45.6366,
                centerLng = -89.4121,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_wyoming",
                name = "Wyoming Statewide & Rural N.A.",
                regionLabel = "Cheyenne, Casper & Rural Wyoming, WY",
                url = bmltNearbyUrl(42.8501, -106.3252, radiusMiles = 250.0),
                fellowship = Fellowship.NA,
                centerLat = 42.8501,
                centerLng = -106.3252,
                isRuralOrStatewide = true
            ),
            // Wide-Radius Rural Canadian Provinces & Territories N.A. Hubs
            MeetingFeedSource(
                id = "na_rural_bc_yukon",
                name = "Rural BC Interior & Yukon N.A.",
                regionLabel = "Rural British Columbia & Yukon, BC/YT",
                url = bmltNearbyUrl(53.9171, -122.7497, radiusMiles = 250.0),
                fellowship = Fellowship.NA,
                centerLat = 53.9171,
                centerLng = -122.7497,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_manitoba",
                name = "Manitoba Statewide & Rural N.A.",
                regionLabel = "Winnipeg & Rural Manitoba, MB, Canada",
                url = bmltNearbyUrl(49.8951, -97.1384, radiusMiles = 225.0),
                fellowship = Fellowship.NA,
                centerLat = 49.8951,
                centerLng = -97.1384,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_new_brunswick_pei",
                name = "New Brunswick & PEI Rural N.A.",
                regionLabel = "Rural New Brunswick & PEI, NB/PE",
                url = bmltNearbyUrl(46.0878, -64.7782, radiusMiles = 175.0),
                fellowship = Fellowship.NA,
                centerLat = 46.0878,
                centerLng = -64.7782,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_nova_scotia_nl",
                name = "Nova Scotia & Newfoundland Rural N.A.",
                regionLabel = "Halifax & Rural Atlantic Canada, NS/NL",
                url = bmltNearbyUrl(44.6488, -63.5752, radiusMiles = 200.0),
                fellowship = Fellowship.NA,
                centerLat = 44.6488,
                centerLng = -63.5752,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_saskatchewan",
                name = "Saskatchewan Statewide & Rural N.A.",
                regionLabel = "Saskatoon, Regina & Rural SK, SK",
                url = bmltNearbyUrl(52.1579, -106.6702, radiusMiles = 250.0),
                fellowship = Fellowship.NA,
                centerLat = 52.1579,
                centerLng = -106.6702,
                isRuralOrStatewide = true
            ),
            // Wide-Radius Regional & Rural International N.A. Hubs
            MeetingFeedSource(
                id = "na_rural_uk_regional",
                name = "Regional UK, Wales & Midlands N.A.",
                regionLabel = "Rural UK, Wales & Midlands, UK",
                url = bmltNearbyUrl(52.4862, -1.8904, radiusMiles = 150.0),
                fellowship = Fellowship.NA,
                centerLat = 52.4862,
                centerLng = -1.8904,
                worldRegion = WorldRegion.EUROPE,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_ireland_west",
                name = "Regional & Rural West Ireland N.A.",
                regionLabel = "Galway, Cork & Rural Ireland",
                url = bmltNearbyUrl(53.2707, -9.0568, radiusMiles = 150.0),
                fellowship = Fellowship.NA,
                centerLat = 53.2707,
                centerLng = -9.0568,
                worldRegion = WorldRegion.EUROPE,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_australia_regional",
                name = "Regional & Rural Australia N.A.",
                regionLabel = "Adelaide & Regional South/Outback Australia",
                url = bmltNearbyUrl(-34.9285, 138.6007, radiusMiles = 250.0),
                fellowship = Fellowship.NA,
                centerLat = -34.9285,
                centerLng = 138.6007,
                worldRegion = WorldRegion.ASIA_PACIFIC,
                isRuralOrStatewide = true
            ),
            MeetingFeedSource(
                id = "na_rural_nz_south",
                name = "South Island & Rural New Zealand N.A.",
                regionLabel = "Christchurch & Rural New Zealand",
                url = bmltNearbyUrl(-43.5321, 172.6362, radiusMiles = 200.0),
                fellowship = Fellowship.NA,
                centerLat = -43.5321,
                centerLng = 172.6362,
                worldRegion = WorldRegion.ASIA_PACIFIC,
                isRuralOrStatewide = true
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
