package com.example.data.repository

import com.example.data.model.Fellowship
import com.example.data.model.WorldRegion

data class GlobalRegistry(
    val id: String,
    val name: String,
    val countryOrArea: String,
    val description: String,
    val url: String,
    val fellowship: Fellowship,
    val worldRegion: WorldRegion,
    val liveFeedId: String? = null
)

/**
 * Comprehensive global directory of official Alcoholics Anonymous (A.A.) General Service Offices,
 * Online Intergroups, and Narcotics Anonymous (N.A.) World/Regional/Zonal meeting registries
 * across every continent.
 */
object GlobalRegistriesCatalog {

    val allRegistries: List<GlobalRegistry> = listOf(
        // ==================== WORLDWIDE ====================
        GlobalRegistry(
            id = "reg_aa_world",
            name = "A.A. World Services Global Directory",
            countryOrArea = "Worldwide (180+ Countries)",
            description = "Official A.A. General Service Office directory connecting to national offices, intergroups, and international contacts worldwide.",
            url = "https://www.aa.org/find-aa/world",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.WORLDWIDE
        ),
        GlobalRegistry(
            id = "reg_aa_oiaa",
            name = "Online Intergroup of A.A. (OIAA)",
            countryOrArea = "Worldwide • 24/7 Online",
            description = "Global virtual A.A. meeting registry listing thousands of 24/7 video and phone meetings in 40+ languages.",
            url = "https://aa-intergroup.org/meetings/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.WORLDWIDE,
            liveFeedId = "oiaa_online"
        ),
        GlobalRegistry(
            id = "reg_na_world",
            name = "N.A. World Services (NAWS) Global Locator",
            countryOrArea = "Worldwide (140+ Countries)",
            description = "Official Narcotics Anonymous World Services meeting, local helpline, and regional website search across all continents.",
            url = "https://www.na.org/meetingsearch/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.WORLDWIDE
        ),
        GlobalRegistry(
            id = "reg_na_virtual",
            name = "Virtual N.A. Worldwide Registry",
            countryOrArea = "Worldwide • 24/7 Online",
            description = "Official international registry of online, phone, and marathon N.A. meetings spanning every timezone and major language.",
            url = "https://virtual-na.org/meetings/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.WORLDWIDE,
            liveFeedId = "na_virtual"
        ),
        GlobalRegistry(
            id = "reg_na_bmlt",
            name = "BMLT Worldwide N.A. Aggregator",
            countryOrArea = "Worldwide • 120+ Root Servers",
            description = "Open-source Basic Meeting List Toolbox network aggregating live N.A. regional databases around the globe.",
            url = "https://bmlt.app/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.WORLDWIDE
        ),

        // ==================== NORTH AMERICA ====================
        GlobalRegistry(
            id = "reg_aa_north_america",
            name = "A.A. United States & Canada Directory",
            countryOrArea = "United States & Canada",
            description = "Official G.S.O. New York directory of local A.A. intergroups, central offices, and area committees across North America.",
            url = "https://www.aa.org/find-aa/north-america",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.NORTH_AMERICA
        ),
        GlobalRegistry(
            id = "reg_na_us",
            name = "N.A. United States & Regional Committees",
            countryOrArea = "United States",
            description = "Official NAWS locator for U.S. regional service committees, local area websites, and 24-hour regional phonelines.",
            url = "https://www.na.org/meetingsearch/find-na/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.NORTH_AMERICA
        ),
        GlobalRegistry(
            id = "reg_na_canada",
            name = "Canadian Assembly of N.A. (CANA/ACNA)",
            countryOrArea = "Canada",
            description = "National zonal forum connecting regional Narcotics Anonymous meeting registries and helplines across Canadian provinces.",
            url = "https://www.canadianassembly.ca/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.NORTH_AMERICA
        ),
        GlobalRegistry(
            id = "reg_na_canada_atlantic",
            name = "N.A. Canada Atlantic Region",
            countryOrArea = "Atlantic Canada",
            description = "Regional N.A. service directory covering Nova Scotia, New Brunswick, Prince Edward Island, and Newfoundland.",
            url = "https://carna.ca/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.NORTH_AMERICA
        ),

        // ==================== EUROPE ====================
        GlobalRegistry(
            id = "reg_aa_europe_continental",
            name = "Continental European Region of A.A.",
            countryOrArea = "Continental Europe (English)",
            description = "Official English-speaking A.A. meeting registry covering cities across Western, Central, and Southern Europe.",
            url = "https://alcoholics-anonymous.eu/meetings/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.EUROPE,
            liveFeedId = "europe_continental"
        ),
        GlobalRegistry(
            id = "reg_aa_uk",
            name = "Alcoholics Anonymous Great Britain",
            countryOrArea = "United Kingdom (England, Scotland, Wales)",
            description = "Official A.A. Great Britain meeting finder and national helpline directory.",
            url = "https://www.alcoholics-anonymous.org.uk/AA-Meetings/Find-a-Meeting",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.EUROPE
        ),
        GlobalRegistry(
            id = "reg_aa_ireland",
            name = "Alcoholics Anonymous Ireland",
            countryOrArea = "Ireland",
            description = "Official General Service Office of A.A. Ireland nationwide meeting registry.",
            url = "https://www.alcoholicsanonymous.ie/find-meeting/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.EUROPE
        ),
        GlobalRegistry(
            id = "reg_aa_france",
            name = "Alcooliques Anonymes France",
            countryOrArea = "France",
            description = "Official French national A.A. General Service directory of in-person and online meetings.",
            url = "https://www.alcooliques-anonymes.fr/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.EUROPE,
            liveFeedId = "paris_aa"
        ),
        GlobalRegistry(
            id = "reg_aa_germany",
            name = "Anonyme Alkoholiker Germany",
            countryOrArea = "Germany",
            description = "Official German-speaking A.A. national meeting directory and contact points.",
            url = "https://www.anonyme-alkoholiker.de/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.EUROPE
        ),
        GlobalRegistry(
            id = "reg_aa_spain",
            name = "Alcohólicos Anónimos España",
            countryOrArea = "Spain",
            description = "Official A.A. Spain national meeting locator and regional service directory.",
            url = "https://www.alcoholicos-anonimos.org/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.EUROPE
        ),
        GlobalRegistry(
            id = "reg_aa_italy",
            name = "Alcolisti Anonimi Italia",
            countryOrArea = "Italy",
            description = "Official A.A. Italy national registry of groups and regional helplines.",
            url = "https://www.alcolistianonimiitalia.it/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.EUROPE
        ),
        GlobalRegistry(
            id = "reg_aa_netherlands",
            name = "Alcoholics Anonymous Netherlands",
            countryOrArea = "Netherlands",
            description = "Official directory of English-speaking and local A.A. meetings across the Netherlands.",
            url = "https://aa-netherlands.org/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.EUROPE,
            liveFeedId = "netherlands_aa"
        ),
        GlobalRegistry(
            id = "reg_aa_sweden",
            name = "Anonyma Alkoholister Sweden",
            countryOrArea = "Sweden",
            description = "Official A.A. Sweden national meeting schedule and helpline portal.",
            url = "https://www.aa.se/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.EUROPE
        ),
        GlobalRegistry(
            id = "reg_aa_poland",
            name = "Anonimowi Alkoholicy Poland",
            countryOrArea = "Poland",
            description = "Official A.A. Poland national meeting directory and intergroup portal.",
            url = "https://www.aa.org.pl/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.EUROPE
        ),
        GlobalRegistry(
            id = "reg_aa_switzerland",
            name = "Anonyme Alkoholiker Switzerland",
            countryOrArea = "Switzerland",
            description = "Official A.A. Switzerland directory covering German, French, and Italian cantons.",
            url = "https://www.anonyme-alkoholiker.ch/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.EUROPE
        ),
        GlobalRegistry(
            id = "reg_aa_portugal",
            name = "Alcoólicos Anónimos Portugal",
            countryOrArea = "Portugal",
            description = "Official A.A. Portugal national meeting directory and service office.",
            url = "https://www.aaportugal.org/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.EUROPE
        ),
        GlobalRegistry(
            id = "reg_na_europe_edm",
            name = "European Delegates Meeting (EDM N.A.)",
            countryOrArea = "Pan-European Zonal Forum",
            description = "Official European N.A. zonal forum linking national Narcotics Anonymous communities across Europe.",
            url = "https://www.edmna.org/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.EUROPE
        ),
        GlobalRegistry(
            id = "reg_na_uk",
            name = "Narcotics Anonymous UK (UKNA)",
            countryOrArea = "United Kingdom",
            description = "Official UKNA national meeting search, online meetings, and 24-hour UK helpline.",
            url = "https://www.ukna.org/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.EUROPE,
            liveFeedId = "na_london_uk"
        ),
        GlobalRegistry(
            id = "reg_na_ireland",
            name = "Narcotics Anonymous Ireland",
            countryOrArea = "Ireland",
            description = "Official N.A. Ireland nationwide meeting list and helpline directory.",
            url = "https://www.na-ireland.org/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.EUROPE,
            liveFeedId = "na_dublin"
        ),
        GlobalRegistry(
            id = "reg_na_germany",
            name = "N.A. Germany, Austria & Switzerland",
            countryOrArea = "Germany / Austria / Switzerland",
            description = "Official German-speaking region N.A. meeting finder and helpline.",
            url = "https://narcotics-anonymous.de/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.EUROPE,
            liveFeedId = "na_berlin"
        ),
        GlobalRegistry(
            id = "reg_na_france",
            name = "Narcotiques Anonymes France",
            countryOrArea = "France",
            description = "Official N.A. France national meeting directory and helpline.",
            url = "https://www.narcotiquesanonymes.org/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.EUROPE,
            liveFeedId = "na_paris"
        ),
        GlobalRegistry(
            id = "reg_na_italy",
            name = "Narcotici Anonimi Italia",
            countryOrArea = "Italy",
            description = "Official N.A. Italy national meeting search and regional service directory.",
            url = "https://www.na-italia.org/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.EUROPE,
            liveFeedId = "na_rome"
        ),
        GlobalRegistry(
            id = "reg_na_spain",
            name = "Narcóticos Anónimos Spain",
            countryOrArea = "Spain",
            description = "Official N.A. Spain national meeting directory in Spanish and English.",
            url = "https://naspain.org/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.EUROPE,
            liveFeedId = "na_madrid"
        ),
        GlobalRegistry(
            id = "reg_na_netherlands",
            name = "Narcotics Anonymous Netherlands",
            countryOrArea = "Netherlands",
            description = "Official N.A. Netherlands meeting finder and local helpline.",
            url = "https://www.nanederland.nl/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.EUROPE,
            liveFeedId = "na_amsterdam"
        ),
        GlobalRegistry(
            id = "reg_na_sweden",
            name = "Narcotics Anonymous Sweden",
            countryOrArea = "Sweden",
            description = "Official N.A. Sweden nationwide meeting directory.",
            url = "https://www.nasverige.org/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.EUROPE,
            liveFeedId = "na_stockholm"
        ),

        // ==================== LATIN AMERICA ====================
        GlobalRegistry(
            id = "reg_aa_mexico",
            name = "Alcohólicos Anónimos México (OSG)",
            countryOrArea = "Mexico",
            description = "Official General Service Office of A.A. Mexico national meeting directory.",
            url = "https://www.aamexico.org.mx/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.LATIN_AMERICA
        ),
        GlobalRegistry(
            id = "reg_aa_brazil",
            name = "Alcoólicos Anônimos Brazil (JUNAAB)",
            countryOrArea = "Brazil",
            description = "Official General Service Board of A.A. Brazil national group locator.",
            url = "https://www.alcoolicosanonimos.org.br/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.LATIN_AMERICA
        ),
        GlobalRegistry(
            id = "reg_aa_argentina",
            name = "Alcohólicos Anónimos Argentina",
            countryOrArea = "Argentina",
            description = "Official A.A. Argentina General Service directory of local groups.",
            url = "https://www.aa.org.ar/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.LATIN_AMERICA
        ),
        GlobalRegistry(
            id = "reg_aa_costa_rica",
            name = "Alcohólicos Anónimos Costa Rica",
            countryOrArea = "Costa Rica",
            description = "Official A.A. Costa Rica directory with national Spanish and English listings.",
            url = "https://aacostarica.org/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.LATIN_AMERICA,
            liveFeedId = "costa_rica_aa"
        ),
        GlobalRegistry(
            id = "reg_na_mexico",
            name = "Narcóticos Anónimos México",
            countryOrArea = "Mexico",
            description = "Official N.A. Mexico national meeting finder and regional service directory.",
            url = "https://www.narcoticosanonimos.org.mx/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.LATIN_AMERICA,
            liveFeedId = "na_mexico_city"
        ),
        GlobalRegistry(
            id = "reg_na_brazil",
            name = "Narcóticos Anônimos Brazil",
            countryOrArea = "Brazil",
            description = "Official N.A. Brazil nationwide meeting locator and helpline.",
            url = "https://www.na.org.br/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.LATIN_AMERICA,
            liveFeedId = "na_sao_paulo"
        ),
        GlobalRegistry(
            id = "reg_na_latin_america_virtual",
            name = "N.A. Latin America & Spanish Virtual Hub",
            countryOrArea = "Latin America & Spanish-Speaking",
            description = "24/7 Spanish-language online N.A. meetings serving South America, Central America, and the Caribbean.",
            url = "https://virtual-na.org/meetings/?lang=es",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.LATIN_AMERICA,
            liveFeedId = "na_buenos_aires"
        ),

        // ==================== ASIA-PACIFIC ====================
        GlobalRegistry(
            id = "reg_aa_australia",
            name = "Alcoholics Anonymous Australia",
            countryOrArea = "Australia",
            description = "Official A.A. Australia national meeting finder across NSW, VIC, QLD, WA, SA, TAS, ACT, and NT.",
            url = "https://aa.org.au/meetings/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.ASIA_PACIFIC
        ),
        GlobalRegistry(
            id = "reg_aa_new_zealand",
            name = "Alcoholics Anonymous New Zealand",
            countryOrArea = "New Zealand",
            description = "Official A.A. New Zealand nationwide meeting directory and 0800 helpline.",
            url = "https://aa.org.nz/meetings/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.ASIA_PACIFIC
        ),
        GlobalRegistry(
            id = "reg_aa_japan",
            name = "Alcoholics Anonymous Japan (G.S.O.)",
            countryOrArea = "Japan",
            description = "Official A.A. Japan General Service Office directory with Japanese and English group schedules.",
            url = "https://aajapan.org/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.ASIA_PACIFIC
        ),
        GlobalRegistry(
            id = "reg_aa_india",
            name = "Alcoholics Anonymous India (G.S.O.)",
            countryOrArea = "India",
            description = "Official A.A. India General Service directory of intergroups and meetings nationwide.",
            url = "https://www.aaindia.org/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.ASIA_PACIFIC
        ),
        GlobalRegistry(
            id = "reg_aa_thailand",
            name = "Alcoholics Anonymous Thailand",
            countryOrArea = "Thailand",
            description = "Official A.A. Thailand meeting directory for Bangkok, Chiang Mai, Phuket, and nationwide.",
            url = "https://aathailand.org/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.ASIA_PACIFIC,
            liveFeedId = "thailand_aa"
        ),
        GlobalRegistry(
            id = "reg_aa_singapore",
            name = "Alcoholics Anonymous Singapore",
            countryOrArea = "Singapore",
            description = "Official A.A. Singapore in-person and online meeting schedule.",
            url = "https://www.singaporeaa.org/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.ASIA_PACIFIC,
            liveFeedId = "singapore_aa"
        ),
        GlobalRegistry(
            id = "reg_aa_philippines",
            name = "Alcoholics Anonymous Philippines (G.S.O.)",
            countryOrArea = "Philippines",
            description = "Official A.A. Philippines national meeting schedule across Metro Manila, Cebu, and Davao.",
            url = "https://aa-philippines.org/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.ASIA_PACIFIC,
            liveFeedId = "philippines_aa"
        ),
        GlobalRegistry(
            id = "reg_aa_korea",
            name = "Alcoholics Anonymous South Korea",
            countryOrArea = "South Korea",
            description = "Official A.A. Korea General Service directory covering Seoul, Busan, and nationwide meetings.",
            url = "https://www.aakorea.org/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.ASIA_PACIFIC,
            liveFeedId = "korea_aa"
        ),
        GlobalRegistry(
            id = "reg_na_australia",
            name = "Narcotics Anonymous Australia",
            countryOrArea = "Australia",
            description = "Official N.A. Australia national meeting search, SMS lookup, and Australian online rooms.",
            url = "https://www.na.org.au/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.ASIA_PACIFIC,
            liveFeedId = "na_sydney"
        ),
        GlobalRegistry(
            id = "reg_na_new_zealand",
            name = "Narcotics Anonymous New Zealand",
            countryOrArea = "New Zealand",
            description = "Official N.A. Aotearoa / New Zealand national meeting directory and helpline.",
            url = "https://nzna.org/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.ASIA_PACIFIC,
            liveFeedId = "na_auckland"
        ),
        GlobalRegistry(
            id = "reg_na_india",
            name = "Narcotics Anonymous India (SOSONA)",
            countryOrArea = "India",
            description = "Official Society of Service of Narcotics Anonymous India nationwide meeting directory.",
            url = "https://naindia.in/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.ASIA_PACIFIC,
            liveFeedId = "na_mumbai"
        ),
        GlobalRegistry(
            id = "reg_na_japan",
            name = "Narcotics Anonymous Japan",
            countryOrArea = "Japan",
            description = "Official N.A. Japan regional service office and meeting listings.",
            url = "https://www.najapan.org/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.ASIA_PACIFIC,
            liveFeedId = "na_tokyo"
        ),

        // ==================== AFRICA & MIDDLE EAST ====================
        GlobalRegistry(
            id = "reg_aa_south_africa",
            name = "Alcoholics Anonymous Southern Africa",
            countryOrArea = "South Africa & Southern Africa",
            description = "Official A.A. Southern Africa G.S.O. meeting finder covering Johannesburg, Cape Town, Durban, and neighboring nations.",
            url = "https://aasouthafrica.org.za/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.AFRICA_MIDDLE_EAST
        ),
        GlobalRegistry(
            id = "reg_aa_israel",
            name = "Alcoholics Anonymous Israel",
            countryOrArea = "Israel",
            description = "Official A.A. Israel directory of Hebrew, English, and Russian-speaking meetings.",
            url = "https://www.aa-israel.co.il/",
            fellowship = Fellowship.AA,
            worldRegion = WorldRegion.AFRICA_MIDDLE_EAST
        ),
        GlobalRegistry(
            id = "reg_na_south_africa",
            name = "Narcotics Anonymous South Africa",
            countryOrArea = "South Africa",
            description = "Official N.A. South Africa national meeting directory and 24-hour helpline.",
            url = "https://na.org.za/",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.AFRICA_MIDDLE_EAST,
            liveFeedId = "na_johannesburg"
        ),
        GlobalRegistry(
            id = "reg_na_middle_east_virtual",
            name = "N.A. Middle East & Farsi Virtual Hub",
            countryOrArea = "Middle East & Regional Online",
            description = "Regional N.A. online meeting directory connecting Middle Eastern, Persian/Farsi, and Arabic-speaking recovery communities.",
            url = "https://virtual-na.org/meetings/?lang=fa",
            fellowship = Fellowship.NA,
            worldRegion = WorldRegion.AFRICA_MIDDLE_EAST,
            liveFeedId = "na_tel_aviv"
        )
    )

    val aaRegistries: List<GlobalRegistry> = allRegistries.filter { it.fellowship == Fellowship.AA }
    val naRegistries: List<GlobalRegistry> = allRegistries.filter { it.fellowship == Fellowship.NA }
}
