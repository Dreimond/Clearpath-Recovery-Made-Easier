package com.example.data.remote

import com.example.data.model.AttendanceMode
import com.example.data.model.Meeting
import com.example.data.model.MeetingFeedSource
import com.example.data.model.WorldRegion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit

class MeetingFeedService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()
) {

    suspend fun fetchMeetings(feedId: String, feedUrl: String): Result<List<Meeting>> =
        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url(feedUrl)
                    .header("Accept", "application/json")
                    .header("User-Agent", "ClearPath-Android/1.0 (AA-NA-MeetingClient)")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(
                            IOException("Directory returned HTTP ${response.code}")
                        )
                    }
                    val body = response.body?.string()
                    if (body.isNullOrBlank()) {
                        return@withContext Result.failure(
                            IOException("Directory returned an empty response")
                        )
                    }
                    val parsed = parseMeetingGuideJson(feedId, body)
                    if (parsed.isEmpty()) {
                        return@withContext Result.failure(
                            IOException("No meetings were found in this directory feed")
                        )
                    }
                    Result.success(parsed)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * Fetches the complete live catalog of all participating Narcotics Anonymous Zones, Regions,
     * Areas, and Metro service bodies from the worldwide BMLT Aggregator (1,200+ directories).
     */
    suspend fun fetchBmltServiceBodies(): Result<List<MeetingFeedSource>> =
        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url(BMLT_WORLDWIDE_SERVICE_BODIES_URL)
                    .header("Accept", "application/json")
                    .header("User-Agent", "ClearPath-Android/1.0 (AA-NA-MeetingClient)")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(
                            IOException("BMLT directory index returned HTTP ${response.code}")
                        )
                    }
                    val body = response.body?.string()
                    if (body.isNullOrBlank()) {
                        return@withContext Result.failure(
                            IOException("BMLT directory index returned an empty response")
                        )
                    }
                    val parsed = parseBmltServiceBodiesJson(body)
                    if (parsed.isEmpty()) {
                        return@withContext Result.failure(
                            IOException("No N.A. service bodies were found in BMLT index")
                        )
                    }
                    Result.success(parsed)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    internal fun parseBmltServiceBodiesJson(rawJson: String): List<MeetingFeedSource> {
        val trimmed = rawJson.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val array = JSONArray(trimmed)
        if (array.length() == 0) return emptyList()

        data class RawBody(
            val id: String,
            val name: String,
            val type: String,
            val parentId: String,
            val description: String
        )

        val rawList = ArrayList<RawBody>(array.length())
        val nameById = HashMap<String, String>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id", "").trim()
            val name = cleanText(obj.optString("name", ""))
            if (id.isBlank() || name.isBlank()) continue
            val type = obj.optString("type", "").trim().uppercase(Locale.US)
            val parentId = obj.optString("parent_id", "").trim()
            val description = cleanText(obj.optString("description", ""))
            rawList.add(RawBody(id, name, type, parentId, description))
            nameById[id] = name
        }

        val seenIds = HashSet<String>(rawList.size)
        return rawList.mapNotNull { item ->
            if (!seenIds.add(item.id)) return@mapNotNull null
            val parentName = if (item.parentId.isNotBlank() && item.parentId != "0") {
                nameById[item.parentId].orEmpty()
            } else {
                ""
            }
            val tierLabel = when (item.type) {
                "ZF" -> "Zone"
                "RG" -> "Region"
                "AS" -> "Area"
                "MA" -> "Metro"
                "CO" -> "Service Body"
                "GR" -> "Group"
                else -> "N.A. Directory"
            }
            val regionLabel = buildString {
                append(tierLabel)
                if (parentName.isNotBlank() && !parentName.equals(item.name, ignoreCase = true)) {
                    append(" • ")
                    append(parentName)
                } else if (item.description.isNotBlank()) {
                    append(" • ")
                    append(item.description.take(48))
                }
            }
            val inferredRegion = inferWorldRegionFromServiceBody(
                name = item.name,
                parentName = parentName,
                description = item.description
            )
            MeetingFeedSource.buildNaServiceBodyFeed(
                serviceBodyId = item.id,
                name = item.name,
                regionLabel = regionLabel,
                worldRegion = inferredRegion,
                isRegionalScope = item.type == "RG" || item.type == "ZF" || item.type == "AS"
            )
        }.sortedWith(
            compareBy<MeetingFeedSource>(
                {
                    when {
                        it.regionLabel.startsWith("Zone") -> 0
                        it.regionLabel.startsWith("Region") -> 1
                        else -> 2
                    }
                },
                { it.name.lowercase(Locale.US) }
            )
        )
    }

    private fun inferWorldRegionFromServiceBody(
        name: String,
        parentName: String,
        description: String
    ): WorldRegion {
        val text = "$name $parentName $description".lowercase(Locale.US)
        return when {
            listOf("virtual", "online", "worldwide", "global").any { it in text } -> WorldRegion.WORLDWIDE
            listOf(
                "europe", "uk", "united kingdom", "britain", "england", "scotland", "wales", "ireland",
                "france", "germany", "deutschland", "spain", "españa", "italy", "italia", "netherlands",
                "belgium", "sweden", "norway", "denmark", "finland", "poland", "polska", "portugal",
                "switzerland", "austria", "greece", "czech", "hungary", "romania", "ukraine", "russia",
                "iceland", "croatia", "serbia", "lithuania", "latvia", "estonia"
            ).any { it in text } -> WorldRegion.EUROPE
            listOf(
                "brazil", "brasil", "mexico", "méxico", "argentina", "colombia", "chile", "peru", "perú",
                "ecuador", "uruguay", "paraguay", "bolivia", "venezuela", "costa rica", "panama",
                "guatemala", "el salvador", "honduras", "nicaragua", "dominican", "puerto rico",
                "caribbean", "latin", "sudamérica", "centroamérica"
            ).any { it in text } -> WorldRegion.LATIN_AMERICA
            listOf(
                "australia", "new zealand", "aotearoa", "japan", "india", "thailand", "singapore",
                "philippines", "korea", "malaysia", "indonesia", "vietnam", "china", "hong kong",
                "taiwan", "asia", "pacific", "nepal", "pakistan", "bangladesh", "sri lanka"
            ).any { it in text } -> WorldRegion.ASIA_PACIFIC
            listOf(
                "africa", "kenya", "nigeria", "egypt", "morocco", "ghana", "uganda", "tanzania",
                "israel", "iran", "lebanon", "jordan", "dubai", "uae", "qatar", "bahrain", "kuwait",
                "middle east", "arab", "turkey", "türkiye"
            ).any { it in text } -> WorldRegion.AFRICA_MIDDLE_EAST
            else -> WorldRegion.NORTH_AMERICA
        }
    }

    companion object {
        const val BMLT_WORLDWIDE_SERVICE_BODIES_URL =
            "https://aggregator.bmltenabled.org/main_server/client_interface/json/?switcher=GetServiceBodies"
    }

    internal fun parseMeetingGuideJson(feedId: String, rawJson: String): List<Meeting> {
        val trimmed = rawJson.trim()
        val jsonArray = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                root.optJSONArray("meetings")
                    ?: root.optJSONArray("data")
                    ?: JSONArray()
            }
            else -> return emptyList()
        }

        val meetings = ArrayList<Meeting>(minOf(jsonArray.length(), 1500))
        val seenIds = HashSet<String>()

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.optJSONObject(i) ?: continue
            val isBmlt = obj.has("meeting_name") || obj.has("weekday_tinyint") || obj.has("id_bigint")
            val meeting = if (isBmlt) {
                parseBmltMeetingObject(feedId, obj, i)
            } else {
                parseTsmlMeetingObject(feedId, obj, i)
            } ?: continue
            if (seenIds.add(meeting.id)) {
                meetings.add(meeting)
            }
        }
        return meetings
    }

    /**
     * Parses official Narcotics Anonymous BMLT (Basic Meeting List Toolbox) JSON records
     * returned by GetSearchResults (regional aggregators and Virtual NA).
     */
    private fun parseBmltMeetingObject(feedId: String, obj: JSONObject, index: Int): Meeting? {
        val name = cleanText(obj.optString("meeting_name", ""))
        if (name.isBlank()) return null

        val rawId = obj.optString("id_bigint", "").ifBlank { "na_$index" }
        val id = "${feedId}__$rawId"

        // BMLT weekday_tinyint uses 1=Sunday .. 7=Saturday -> ClearPath uses 0=Sun .. 6=Sat
        val weekdayRaw = obj.optString("weekday_tinyint", "").trim().toIntOrNull()
        val days = if (weekdayRaw != null && weekdayRaw in 1..7) listOf(weekdayRaw - 1) else emptyList()

        val time = normalizeTime(obj.optString("start_time", "").trim())
        val endTime = computeBmltEndTime(time, obj.optString("duration_time", "").trim())
        val timezone = obj.optString("time_zone", "").trim()

        val location = cleanText(obj.optString("location_text", ""))
        val address = cleanText(obj.optString("location_street", ""))
        val city = cleanText(obj.optString("location_municipality", ""))
        val state = cleanText(obj.optString("location_province", ""))
        val postalCode = cleanText(obj.optString("location_postal_code_1", ""))
        val country = cleanText(obj.optString("location_nation", ""))
        val region = cleanText(obj.optString("location_sub_province", "")).ifBlank {
            cleanText(obj.optString("location_neighborhood", ""))
        }

        val latitude = parseNullableDouble(obj.opt("latitude"))
        val longitude = parseNullableDouble(obj.opt("longitude"))

        val rawFormats = obj.optString("formats", "")
        val types = normalizeBmltFormats(rawFormats)

        val notes = cleanText(obj.optString("comments", ""))
        val locationNotes = cleanText(obj.optString("location_info", ""))
        val conferenceUrl = obj.optString("virtual_meeting_link", "").trim()
        val conferenceUrlNotes = cleanText(obj.optString("virtual_meeting_additional_info", ""))
        val conferencePhone = obj.optString("phone_meeting_number", "").trim()

        val venueType = obj.optString("venue_type", "").trim()
        val hasAddress = address.isNotBlank() || (latitude != null && longitude != null)
        val attendanceMode = when (venueType) {
            "2" -> AttendanceMode.ONLINE
            "3" -> AttendanceMode.HYBRID
            "1" -> AttendanceMode.IN_PERSON
            else -> determineAttendanceMode(
                rawOption = "",
                types = types,
                conferenceUrl = conferenceUrl,
                conferencePhone = conferencePhone,
                hasAddress = hasAddress
            )
        }

        return Meeting(
            id = id,
            feedId = feedId,
            name = name,
            days = days,
            time = time,
            endTime = endTime,
            timezone = timezone,
            location = location,
            address = address,
            city = city,
            state = state,
            postalCode = postalCode,
            country = country,
            region = region,
            latitude = latitude,
            longitude = longitude,
            types = types,
            notes = notes,
            locationNotes = locationNotes,
            conferenceUrl = conferenceUrl,
            conferenceUrlNotes = conferenceUrlNotes,
            conferencePhone = conferencePhone,
            conferencePhoneNotes = "",
            groupName = "",
            websiteUrl = "https://www.na.org/meetingsearch/",
            attendanceMode = attendanceMode
        )
    }

    private fun normalizeBmltFormats(rawFormats: String): List<String> {
        if (rawFormats.isBlank() || rawFormats.equals("null", ignoreCase = true)) return emptyList()
        val result = mutableListOf<String>()
        rawFormats.split(",").forEach { token ->
            val clean = token.trim().uppercase(Locale.US)
            if (clean.isBlank()) return@forEach
            val mapped = when (clean) {
                "WCHR", "WC", "WHEELCHAIR" -> "X"
                "BEG" -> "BE"
                "SPK" -> "SP"
                "DISC", "TOP" -> "D"
                "STEP", "STEP1" -> "ST"
                "GL", "LGBT", "LGBTQ+" -> "LGBTQ"
                "ES", "SPAN" -> "S"
                "CW" -> "CF"
                "VM", "VIRTUAL" -> "ONL"
                "TRAD" -> "TR"
                "YP" -> "Y"
                else -> clean
            }
            result.add(mapped)
        }
        return result.distinct()
    }

    private fun computeBmltEndTime(startTime: String, duration: String): String {
        if (startTime.isBlank() || duration.isBlank()) return ""
        val sParts = startTime.split(":")
        val dParts = duration.split(":")
        if (sParts.size < 2 || dParts.size < 2) return ""
        val sh = sParts[0].toIntOrNull() ?: return ""
        val sm = sParts[1].toIntOrNull() ?: return ""
        val dh = dParts[0].toIntOrNull() ?: return ""
        val dm = dParts[1].toIntOrNull() ?: return ""
        if (dh == 0 && dm == 0) return ""
        val totalMinutes = (sh * 60 + sm + dh * 60 + dm) % (24 * 60)
        return String.format(Locale.US, "%02d:%02d", totalMinutes / 60, totalMinutes % 60)
    }

    private fun parseTsmlMeetingObject(feedId: String, obj: JSONObject, index: Int): Meeting? {
        val name = cleanText(obj.optString("name", ""))
        if (name.isBlank()) return null

        val slug = obj.optString("slug", "").ifBlank { "item_$index" }
        val id = "${feedId}__$slug"

        val days = parseDays(obj.opt("day"))
        val rawTime = obj.optString("time", "").trim()
        val time = normalizeTime(rawTime)
        val endTime = normalizeTime(obj.optString("end_time", "").trim())
        val timezone = obj.optString("timezone", "").trim()

        val location = cleanText(obj.optString("location", ""))
        val formattedAddress = cleanText(obj.optString("formatted_address", ""))
        val streetAddress = cleanText(obj.optString("address", ""))
        val city = cleanText(obj.optString("city", ""))
        val state = cleanText(obj.optString("state", ""))
        val postalCode = cleanText(obj.optString("postal_code", ""))
        val country = cleanText(obj.optString("country", ""))
        val region = cleanText(obj.optString("region", "")).ifBlank {
            parseRegionsArray(obj.optJSONArray("regions"))
        }

        val effectiveAddress = if (streetAddress.isNotBlank()) streetAddress else formattedAddress
        val latitude = parseNullableDouble(obj.opt("latitude"))
        val longitude = parseNullableDouble(obj.opt("longitude"))

        val types = parseTypes(obj.optJSONArray("types"))
        val notes = cleanText(obj.optString("notes", ""))
        val locationNotes = cleanText(obj.optString("location_notes", ""))
        val conferenceUrl = obj.optString("conference_url", "").trim()
        val conferenceUrlNotes = cleanText(obj.optString("conference_url_notes", ""))
        val conferencePhone = obj.optString("conference_phone", "").trim()
        val conferencePhoneNotes = cleanText(obj.optString("conference_phone_notes", ""))
        val groupName = cleanText(obj.optString("group", ""))
        val websiteUrl = obj.optString("url", "").trim()

        val attendanceMode = determineAttendanceMode(
            rawOption = obj.optString("attendance_option", ""),
            types = types,
            conferenceUrl = conferenceUrl,
            conferencePhone = conferencePhone,
            hasAddress = effectiveAddress.isNotBlank() || (latitude != null && longitude != null)
        )

        return Meeting(
            id = id,
            feedId = feedId,
            name = name,
            days = days,
            time = time,
            endTime = endTime,
            timezone = timezone,
            location = location,
            address = effectiveAddress,
            city = city,
            state = state,
            postalCode = postalCode,
            country = country,
            region = region,
            latitude = latitude,
            longitude = longitude,
            types = types,
            notes = notes,
            locationNotes = locationNotes,
            conferenceUrl = conferenceUrl,
            conferenceUrlNotes = conferenceUrlNotes,
            conferencePhone = conferencePhone,
            conferencePhoneNotes = conferencePhoneNotes,
            groupName = groupName,
            websiteUrl = websiteUrl,
            attendanceMode = attendanceMode
        )
    }

    private fun parseDays(raw: Any?): List<Int> {
        return when (raw) {
            is Int -> if (raw in 0..6) listOf(raw) else emptyList()
            is Long -> if (raw in 0..6) listOf(raw.toInt()) else emptyList()
            is String -> {
                val parsed = raw.trim().toIntOrNull()
                if (parsed != null && parsed in 0..6) listOf(parsed) else emptyList()
            }
            is JSONArray -> {
                val list = mutableListOf<Int>()
                for (i in 0 until raw.length()) {
                    val v = raw.opt(i)
                    val intVal = when (v) {
                        is Number -> v.toInt()
                        is String -> v.trim().toIntOrNull()
                        else -> null
                    }
                    if (intVal != null && intVal in 0..6) list.add(intVal)
                }
                list.distinct().sorted()
            }
            else -> emptyList()
        }
    }

    private fun normalizeTime(raw: String): String {
        if (raw.isBlank() || raw.equals("null", ignoreCase = true)) return ""
        val parts = raw.split(":")
        if (parts.size < 2) return ""
        val h = parts[0].toIntOrNull() ?: return ""
        val m = parts[1].toIntOrNull() ?: return ""
        if (h !in 0..23 || m !in 0..59) return ""
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    private fun parseNullableDouble(raw: Any?): Double? {
        return when (raw) {
            is Number -> raw.toDouble().takeIf { !it.isNaN() && it != 0.0 }
            is String -> raw.trim().toDoubleOrNull()?.takeIf { !it.isNaN() && it != 0.0 }
            else -> null
        }
    }

    private fun parseTypes(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val result = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val code = arr.optString(i, "").trim()
            if (code.isNotBlank() && !code.equals("null", ignoreCase = true)) {
                result.add(code)
            }
        }
        return result.distinct()
    }

    private fun parseRegionsArray(arr: JSONArray?): String {
        if (arr == null || arr.length() == 0) return ""
        val parts = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val s = cleanText(arr.optString(i, ""))
            if (s.isNotBlank()) parts.add(s)
        }
        return parts.joinToString(", ")
    }

    private fun determineAttendanceMode(
        rawOption: String,
        types: List<String>,
        conferenceUrl: String,
        conferencePhone: String,
        hasAddress: Boolean
    ): AttendanceMode {
        val option = rawOption.trim().lowercase(Locale.US)
        if (option == "hybrid") return AttendanceMode.HYBRID
        if (option == "online") return AttendanceMode.ONLINE
        if (option == "in_person") return AttendanceMode.IN_PERSON

        val upperTypes = types.map { it.uppercase(Locale.US) }
        val hasOnline = conferenceUrl.isNotBlank() ||
            conferencePhone.isNotBlank() ||
            "ONL" in upperTypes
        val isTempClosed = "TC" in upperTypes

        return when {
            hasOnline && (!hasAddress || isTempClosed) -> AttendanceMode.ONLINE
            hasOnline && hasAddress -> AttendanceMode.HYBRID
            else -> AttendanceMode.IN_PERSON
        }
    }

    private fun cleanText(input: String): String {
        if (input.isBlank() || input.equals("null", ignoreCase = true)) return ""
        return input
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#039;", "'")
            .replace("&#8217;", "'")
            .replace("&#8211;", "–")
            .replace("&nbsp;", " ")
            .replace(Regex("<[^>]*>"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
