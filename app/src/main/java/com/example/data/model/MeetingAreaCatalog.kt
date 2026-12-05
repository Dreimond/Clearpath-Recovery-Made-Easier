package com.example.data.model

/**
 * Complete catalog of the remaining U.S. & Canada A.A. General Service Conference Areas
 * so that all 93 official General Service Areas (Areas 01–93) are directly available
 * alongside major metro intergroups and international directories.
 */
object MeetingAreaCatalog {

    val ADDITIONAL_AA_GENERAL_SERVICE_AREAS: List<MeetingFeedSource> = listOf(
        MeetingFeedSource(
            id = "area_03_arizona",
            name = "Arizona Statewide Area 03 A.A.",
            regionLabel = "Flagstaff, Prescott, Yuma & Rural Arizona, AZ",
            url = "https://www.area03.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 34.0489,
            centerLng = -111.0937,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_05_socal",
            name = "Southern California Area 05 A.A.",
            regionLabel = "Los Angeles Basin & Southern California, CA",
            url = "https://www.area05aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 34.1478,
            centerLng = -118.1445,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_08_san_diego",
            name = "San Diego & Imperial Area 08 A.A.",
            regionLabel = "San Diego, El Centro & Imperial Valley, CA",
            url = "https://www.area8aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 32.7920,
            centerLng = -116.5647,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_09_mid_socal",
            name = "Mid-Southern California Area 09 A.A.",
            regionLabel = "Inland Empire, Coachella Valley & Desert CA, CA",
            url = "https://www.msca09aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 33.9533,
            centerLng = -117.3962,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_13_dc",
            name = "Washington D.C. Area 13 A.A.",
            regionLabel = "District of Columbia & Suburban MD/VA, DC",
            url = "https://www.area13aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 38.9072,
            centerLng = -77.0369,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_15_south_florida",
            name = "South Florida, Bahamas & USVI Area 15 A.A.",
            regionLabel = "South Florida, Keys, Bahamas & USVI, FL",
            url = "https://www.area15aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 26.1224,
            centerLng = -80.1373,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_20_northern_illinois",
            name = "Northern Illinois Area 20 A.A.",
            regionLabel = "Rockford, Elgin, Aurora & Rural N. Illinois, IL",
            url = "https://www.aa-nia.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 42.2711,
            centerLng = -89.0940,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_21_southern_illinois",
            name = "Southern Illinois Area 21 A.A.",
            regionLabel = "Springfield, Peoria, Carbondale & Rural IL, IL",
            url = "https://www.area21aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 39.7817,
            centerLng = -89.6501,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_22_northern_indiana",
            name = "Northern Indiana Area 22 A.A.",
            regionLabel = "Fort Wayne, South Bend & Rural N. Indiana, IN",
            url = "https://www.area22indiana.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 41.0793,
            centerLng = -85.1394,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_23_southern_indiana",
            name = "Southern Indiana Area 23 A.A.",
            regionLabel = "Bloomington, Evansville & Rural S. Indiana, IN",
            url = "https://www.area23aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 39.1653,
            centerLng = -86.5264,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_26_kentucky",
            name = "Kentucky Statewide Area 26 A.A.",
            regionLabel = "Lexington, Bowling Green & Rural Kentucky, KY",
            url = "https://www.area26.net/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 38.0406,
            centerLng = -84.5037,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_27_louisiana",
            name = "Louisiana Statewide Area 27 A.A.",
            regionLabel = "Baton Rouge, Shreveport, Lafayette & Rural LA, LA",
            url = "https://aa-louisiana.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 30.4515,
            centerLng = -91.1871,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_29_maryland",
            name = "Maryland Statewide Area 29 A.A.",
            regionLabel = "Annapolis, Eastern Shore, Western MD & Rural MD, MD",
            url = "https://www.marylandaa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 38.9784,
            centerLng = -76.4922,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_30_eastern_mass",
            name = "Eastern Massachusetts Area 30 A.A.",
            regionLabel = "Cape Cod, North Shore, Worcester & E. Mass, MA",
            url = "https://aaemass.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 42.2626,
            centerLng = -71.8023,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_31_western_mass",
            name = "Western Massachusetts Area 31 A.A.",
            regionLabel = "Springfield, Berkshires & Pioneer Valley, MA",
            url = "https://area31aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 42.1015,
            centerLng = -72.5898,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_33_southeast_michigan",
            name = "Southeastern Michigan Area 33 A.A.",
            regionLabel = "Ann Arbor, Flint, Monroe & SE Michigan, MI",
            url = "https://aa-semi.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 42.2808,
            centerLng = -83.7430,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_34_western_michigan",
            name = "Western Michigan Area 34 A.A.",
            regionLabel = "Grand Rapids, Kalamazoo, Traverse City & Rural MI, MI",
            url = "https://area34aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 42.9634,
            centerLng = -85.6681,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_36_southern_minnesota",
            name = "Southern Minnesota Area 36 A.A.",
            regionLabel = "Rochester, Mankato & Rural Southern MN, MN",
            url = "https://area36.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 44.0121,
            centerLng = -92.4802,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_38_eastern_missouri",
            name = "Eastern Missouri Area 38 A.A.",
            regionLabel = "Columbia, Cape Girardeau & Rural Eastern MO, MO",
            url = "https://eamo.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 38.9517,
            centerLng = -92.3341,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_39_western_missouri",
            name = "Western Missouri Area 39 A.A.",
            regionLabel = "Springfield, Joplin, Ozarks & Rural Western MO, MO",
            url = "https://wamo-aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 37.2090,
            centerLng = -93.2923,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_45_south_jersey",
            name = "Southern New Jersey Area 45 A.A.",
            regionLabel = "Atlantic City, Cherry Hill, Pine Barrens & South NJ, NJ",
            url = "https://area45snjaa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 39.3643,
            centerLng = -74.4229,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_48_hmb_ny",
            name = "Northeast NY Hudson-Mohawk-Berkshire Area 48 A.A.",
            regionLabel = "Saratoga, Glens Falls, Adirondacks & NENY, NY",
            url = "https://nenyaa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 43.0831,
            centerLng = -73.7846,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_49_southeast_ny",
            name = "Southeastern New York Area 49 A.A.",
            regionLabel = "Long Island, Westchester, Hudson Valley & SENY, NY",
            url = "https://aaseny.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 41.0339,
            centerLng = -73.7629,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_50_western_ny",
            name = "Western New York Area 50 A.A.",
            regionLabel = "Buffalo, Niagara, Southern Tier & Rural WNY, NY",
            url = "https://area50wny.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 42.6000,
            centerLng = -78.7500,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_51_north_carolina",
            name = "North Carolina Statewide Area 51 A.A.",
            regionLabel = "Asheville, Wilmington, Blue Ridge & Rural NC, NC",
            url = "https://aanorthcarolina.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 35.5951,
            centerLng = -82.5515,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_53_central_se_ohio",
            name = "Central & Southeast Ohio Area 53 A.A.",
            regionLabel = "Athens, Zanesville, Appalachian & Central OH, OH",
            url = "https://area53aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 39.3292,
            centerLng = -82.1013,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_54_northeast_ohio",
            name = "Northeast Ohio Area 54 A.A.",
            regionLabel = "Akron, Canton, Youngstown & Rural NE Ohio, OH",
            url = "https://www.aaneoh.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 41.0814,
            centerLng = -81.5190,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_55_northwest_ohio",
            name = "Northwest Ohio & SE Michigan Area 55 A.A.",
            regionLabel = "Toledo, Findlay, Lima & Rural NW Ohio, OH",
            url = "https://area55aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 41.6528,
            centerLng = -83.5379,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_56_southwest_ohio",
            name = "Southwest Ohio Area 56 A.A.",
            regionLabel = "Dayton, Springfield & Rural SW Ohio, OH",
            url = "https://aaarea56.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 39.7589,
            centerLng = -84.1916,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_57_oklahoma",
            name = "Oklahoma Statewide Area 57 A.A.",
            regionLabel = "Tulsa, Lawton, Norman & Rural Oklahoma, OK",
            url = "https://aaoklahoma.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 36.1540,
            centerLng = -95.9928,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_64_tennessee",
            name = "Tennessee Statewide Area 64 A.A.",
            regionLabel = "Knoxville, Chattanooga, Tri-Cities & Rural TN, TN",
            url = "https://www.area64assembly.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 35.9606,
            centerLng = -83.9207,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_65_northeast_texas",
            name = "Northeast Texas Area 65 A.A.",
            regionLabel = "Tyler, Waco, East Texas & Rural NE TX, TX",
            url = "https://www.neta65.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 32.3513,
            centerLng = -95.3011,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_67_southeast_texas",
            name = "Southeast Texas Area 67 A.A.",
            regionLabel = "Beaumont, Galveston, Bryan & Rural SE TX, TX",
            url = "https://aa-seta.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 30.0802,
            centerLng = -94.1266,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_68_southwest_texas",
            name = "Southwest Texas Area 68 A.A.",
            regionLabel = "Corpus Christi, Hill Country, Laredo & Rio Grande, TX",
            url = "https://www.aa-swta.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 27.8006,
            centerLng = -97.3964,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_72_western_washington",
            name = "Western Washington Area 72 A.A.",
            regionLabel = "Tacoma, Olympia, Bellingham & Olympic Peninsula, WA",
            url = "https://area72aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 47.0379,
            centerLng = -122.9007,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_75_southern_wisconsin",
            name = "Southern Wisconsin Area 75 A.A.",
            regionLabel = "Madison, La Crosse, Janesville & Rural S. WI, WI",
            url = "https://area75.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 43.0731,
            centerLng = -89.4012,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_77_puerto_rico",
            name = "Puerto Rico Area 77 A.A.",
            regionLabel = "San Juan, Ponce, Mayaguez & Islandwide PR, PR",
            url = "https://pr-area77.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 18.4655,
            centerLng = -66.1057,
            worldRegion = WorldRegion.LATIN_AMERICA,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_78_alberta_nwt",
            name = "Alberta & Northwest Territories Area 78 A.A.",
            regionLabel = "Edmonton, Red Deer, Yellowknife & Rural AB/NT, AB",
            url = "https://area78aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 53.5461,
            centerLng = -113.4938,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_83_eastern_ontario",
            name = "Eastern Ontario Area 83 A.A.",
            regionLabel = "Kingston, Peterborough & Rural Eastern ON, ON",
            url = "https://www.area83aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 44.2312,
            centerLng = -76.4860,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_84_northeast_ontario",
            name = "Northeastern Ontario Area 84 A.A.",
            regionLabel = "Sudbury, North Bay, Timmins & Sault Ste. Marie, ON",
            url = "https://www.area84aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 46.4917,
            centerLng = -80.9930,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_85_northwest_ontario",
            name = "Northwestern Ontario Area 85 A.A.",
            regionLabel = "Thunder Bay, Kenora & Rural NW Ontario, ON",
            url = "https://www.aa-nwo-area85.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 48.3809,
            centerLng = -89.2477,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_86_western_ontario",
            name = "Western Ontario Area 86 A.A.",
            regionLabel = "London, Hamilton, Kitchener-Waterloo & Windsor, ON",
            url = "https://area86aa.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 42.9849,
            centerLng = -81.2453,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_88_southeast_quebec",
            name = "Southeast Quebec Area 88 A.A.",
            regionLabel = "Sherbrooke, Estrie & Southeast Quebec, QC",
            url = "https://aaregion88.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 45.4042,
            centerLng = -71.8929,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_89_northeast_quebec",
            name = "Northeast Quebec Area 89 A.A.",
            regionLabel = "Quebec City, Saguenay & Gaspe Peninsula, QC",
            url = "https://aa89.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 46.8139,
            centerLng = -71.2080,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_90_northwest_quebec",
            name = "Northwest Quebec Area 90 A.A.",
            regionLabel = "Gatineau, Outaouais, Laurentians & Abitibi, QC",
            url = "https://aaregion90.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 45.4765,
            centerLng = -75.7013,
            isRuralOrStatewide = true
        ),
        MeetingFeedSource(
            id = "area_93_central_california",
            name = "Central California Area 93 A.A.",
            regionLabel = "Santa Barbara, Bakersfield, San Luis Obispo & Central CA, CA",
            url = "https://area93.org/wp-admin/admin-ajax.php?action=meetings",
            fellowship = Fellowship.AA,
            centerLat = 35.3733,
            centerLng = -119.0187,
            isRuralOrStatewide = true
        )
    )
}
