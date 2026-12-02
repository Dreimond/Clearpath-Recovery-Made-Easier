package com.example.data.model

import java.util.Locale

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class ContactRole(val label: String) {
    SPONSOR("Sponsor"),
    HOME_GROUP("Home Group"),
    FRIEND("Recovery Friend"),
    COUNSELOR("Counselor"),
    FAMILY("Family")
}

data class RecoveryContact(
    val id: Long = 0L,
    val name: String,
    val role: ContactRole,
    val phoneNumber: String,
    val note: String = "",
    val isPrimarySponsor: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

enum class MoodLevel(val label: String, val guidance: String) {
    CALM("Calm", "Take a moment to appreciate steady ground today."),
    STEADY("Steady", "One day at a time—staying connected keeps momentum."),
    TRIGGERED("Triggered", "Consider calling your sponsor, breathing, or joining an online meeting."),
    STRUGGLING("Struggling", "You don't have to carry this alone—reach out via 24/7 Help or your support network.")
}

data class RecoveryCheckIn(
    val id: Long = 0L,
    val epochDay: Long,
    val moodLevel: MoodLevel,
    val gratitudeText: String,
    val reflectionNote: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class SobrietyMilestone(
    val daysRequired: Int,
    val shortLabel: String,
    val title: String
)

object SobrietyMilestones {
    val ALL: List<SobrietyMilestone> = listOf(
        SobrietyMilestone(1, "24h", "24 Hours"),
        SobrietyMilestone(7, "1w", "1 Week"),
        SobrietyMilestone(30, "30d", "30 Days"),
        SobrietyMilestone(60, "60d", "60 Days"),
        SobrietyMilestone(90, "90d", "90 Days"),
        SobrietyMilestone(180, "6m", "6 Months"),
        SobrietyMilestone(270, "9m", "9 Months"),
        SobrietyMilestone(365, "1y", "1 Year"),
        SobrietyMilestone(548, "18m", "18 Months"),
        SobrietyMilestone(730, "2y", "2 Years"),
        SobrietyMilestone(1095, "3y", "3 Years"),
        SobrietyMilestone(1825, "5y", "5 Years"),
        SobrietyMilestone(3650, "10y", "10 Years")
    )

    fun earnedForDays(daysSober: Long): List<SobrietyMilestone> =
        ALL.filter { daysSober >= it.daysRequired }

    fun nextForDays(daysSober: Long): SobrietyMilestone? =
        ALL.firstOrNull { daysSober < it.daysRequired }

    fun progressToNext(daysSober: Long): Float {
        if (daysSober <= 0L) return 0f
        val next = nextForDays(daysSober) ?: return 1f
        val prevDays = ALL.lastOrNull { daysSober >= it.daysRequired }?.daysRequired ?: 0
        val span = (next.daysRequired - prevDays).coerceAtLeast(1)
        return ((daysSober - prevDays).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    fun formatDurationBreakdown(daysSober: Long): String {
        if (daysSober <= 0L) return "Day 1 begins today"
        val years = daysSober / 365
        val remAfterYears = daysSober % 365
        val months = remAfterYears / 30
        val days = remAfterYears % 30
        val parts = mutableListOf<String>()
        if (years > 0) parts.add(if (years == 1L) "1 year" else "$years years")
        if (months > 0) parts.add(if (months == 1L) "1 month" else "$months months")
        if (days > 0 || parts.isEmpty()) parts.add(if (days == 1L) "1 day" else "$days days")
        return parts.joinToString(", ")
    }

    fun formatEpochDayShort(epochDay: Long): String {
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = epochDay * 86_400_000L
        }
        val month = cal.getDisplayName(java.util.Calendar.MONTH, java.util.Calendar.SHORT, Locale.US) ?: ""
        val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
        val year = cal.get(java.util.Calendar.YEAR)
        return "$month $day, $year"
    }
}
