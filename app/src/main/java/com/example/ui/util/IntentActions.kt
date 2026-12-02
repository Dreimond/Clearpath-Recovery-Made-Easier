package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import android.widget.Toast
import com.example.data.model.Meeting
import java.util.Calendar

object IntentActions {

    fun dialPhone(context: Context, phoneNumber: String) {
        val cleaned = phoneNumber.filter { it.isDigit() || it == '+' || it == ',' || it == ';' }
        if (cleaned.isBlank()) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
        launchSafely(context, intent, "No phone dialer app found")
    }

    fun sendSms(context: Context, number: String, message: String = "") {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$number")).apply {
            if (message.isNotBlank()) {
                putExtra("sms_body", message)
            }
        }
        launchSafely(context, intent, "No messaging app found")
    }

    fun openUrl(context: Context, url: String) {
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) {
            url
        } else {
            "https://$url"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
        launchSafely(context, intent, "No browser app found")
    }

    fun openDirections(context: Context, meeting: Meeting) {
        val query = when {
            meeting.latitude != null && meeting.longitude != null -> {
                val label = Uri.encode(meeting.location.ifBlank { meeting.name })
                "geo:${meeting.latitude},${meeting.longitude}?q=${meeting.latitude},${meeting.longitude}($label)"
            }
            meeting.fullAddressLine().isNotBlank() -> {
                "geo:0,0?q=${Uri.encode(meeting.fullAddressLine())}"
            }
            else -> return
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(query))
        launchSafely(context, intent, "No maps app found")
    }

    fun shareMeeting(context: Context, meeting: Meeting) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${meeting.fellowship.shortLabel} Meeting: ${meeting.name}")
            putExtra(Intent.EXTRA_TEXT, meeting.shareSummary())
        }
        launchSafely(context, Intent.createChooser(intent, "Share ${meeting.fellowship.shortLabel} Meeting"), "Unable to share")
    }

    fun addMeetingToCalendar(context: Context, meeting: Meeting) {
        val now = Calendar.getInstance()
        val startCal = Calendar.getInstance()

        val timeParts = meeting.time.split(":")
        val startHour = timeParts.getOrNull(0)?.toIntOrNull() ?: 19
        val startMin = timeParts.getOrNull(1)?.toIntOrNull() ?: 0

        val targetDayOfWeek = meeting.days.firstOrNull()?.let { it + 1 } // 0=Sun -> Calendar.SUNDAY=1
        if (targetDayOfWeek != null) {
            val diff = (targetDayOfWeek - now.get(Calendar.DAY_OF_WEEK) + 7) % 7
            startCal.add(Calendar.DAY_OF_YEAR, diff)
        }
        startCal.set(Calendar.HOUR_OF_DAY, startHour)
        startCal.set(Calendar.MINUTE, startMin)
        startCal.set(Calendar.SECOND, 0)

        val endCal = (startCal.clone() as Calendar).apply {
            add(Calendar.HOUR_OF_DAY, 1)
        }

        val locationText = listOf(meeting.location, meeting.fullAddressLine(), meeting.conferenceUrl)
            .filter { it.isNotBlank() }
            .joinToString(" • ")

        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, "${meeting.fellowship.shortLabel} Meeting: ${meeting.name}")
            putExtra(CalendarContract.Events.EVENT_LOCATION, locationText)
            putExtra(CalendarContract.Events.DESCRIPTION, meeting.shareSummary())
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startCal.timeInMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endCal.timeInMillis)
        }
        launchSafely(context, intent, "No calendar app found")
    }

    const val DEVELOPER_SUPPORT_EMAIL = "christopherburkett@gmail.com"

    fun sendThankYouEmail(context: Context, note: String) {
        val subject = Uri.encode("Thank you for ClearPath")
        val bodyText = note.trim().ifBlank {
            "Thank you for building ClearPath and helping make A.A. and N.A. meetings and recovery resources easier to find."
        }
        val body = Uri.encode(bodyText)
        val uri = Uri.parse("mailto:$DEVELOPER_SUPPORT_EMAIL?subject=$subject&body=$body")
        val intent = Intent(Intent.ACTION_SENDTO, uri)
        launchSafely(context, intent, "No email app found")
    }

    fun sendFeedbackEmail(context: Context) {
        val subject = Uri.encode("ClearPath Feedback & Support")
        val uri = Uri.parse("mailto:$DEVELOPER_SUPPORT_EMAIL?subject=$subject")
        val intent = Intent(Intent.ACTION_SENDTO, uri)
        launchSafely(context, intent, "No email app found")
    }

    fun shareApp(context: Context) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "ClearPath — A.A. & N.A. Meetings & Recovery Support")
            putExtra(
                Intent.EXTRA_TEXT,
                "ClearPath helps you find nearby or online A.A. and N.A. meetings and access 24/7 confidential addiction recovery helplines and literature."
            )
        }
        launchSafely(context, Intent.createChooser(intent, "Share ClearPath"), "Unable to share")
    }

    private fun launchSafely(context: Context, intent: Intent, fallbackMessage: String) {
        runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, fallbackMessage, Toast.LENGTH_SHORT).show()
        }
    }
}
