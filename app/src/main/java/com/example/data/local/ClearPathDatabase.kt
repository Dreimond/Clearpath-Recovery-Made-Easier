package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AttendanceMode
import com.example.data.model.ContactRole
import com.example.data.model.Meeting
import com.example.data.model.MoodLevel
import com.example.data.model.RecoveryCheckIn
import com.example.data.model.RecoveryContact
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_meetings")
data class CachedMeetingEntity(
    @PrimaryKey val id: String,
    val feedId: String,
    val name: String,
    val daysCsv: String,
    val time: String,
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
    val typesCsv: String,
    val notes: String,
    val locationNotes: String,
    val conferenceUrl: String,
    val conferenceUrlNotes: String,
    val conferencePhone: String,
    val conferencePhoneNotes: String,
    val groupName: String,
    val websiteUrl: String,
    val attendanceMode: String
)

@Entity(tableName = "saved_meetings")
data class SavedMeetingEntity(
    @PrimaryKey val id: String,
    val feedId: String,
    val name: String,
    val daysCsv: String,
    val time: String,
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
    val typesCsv: String,
    val notes: String,
    val locationNotes: String,
    val conferenceUrl: String,
    val conferenceUrlNotes: String,
    val conferencePhone: String,
    val conferencePhoneNotes: String,
    val groupName: String,
    val websiteUrl: String,
    val attendanceMode: String,
    val savedAtMillis: Long
)

@Entity(tableName = "recovery_contacts")
data class RecoveryContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val role: String,
    val phoneNumber: String,
    val note: String,
    val isPrimarySponsor: Boolean,
    val createdAtMillis: Long
)

@Entity(tableName = "recovery_checkins")
data class RecoveryCheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val epochDay: Long,
    val moodLevel: String,
    val gratitudeText: String,
    val reflectionNote: String,
    val createdAtMillis: Long
)

fun CachedMeetingEntity.toDomain(): Meeting = Meeting(
    id = id,
    feedId = feedId,
    name = name,
    days = daysCsv.split(",").mapNotNull { it.toIntOrNull() },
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
    types = typesCsv.split("|").filter { it.isNotBlank() },
    notes = notes,
    locationNotes = locationNotes,
    conferenceUrl = conferenceUrl,
    conferenceUrlNotes = conferenceUrlNotes,
    conferencePhone = conferencePhone,
    conferencePhoneNotes = conferencePhoneNotes,
    groupName = groupName,
    websiteUrl = websiteUrl,
    attendanceMode = runCatching { AttendanceMode.valueOf(attendanceMode) }.getOrDefault(AttendanceMode.IN_PERSON)
)

fun SavedMeetingEntity.toDomain(): Meeting = Meeting(
    id = id,
    feedId = feedId,
    name = name,
    days = daysCsv.split(",").mapNotNull { it.toIntOrNull() },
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
    types = typesCsv.split("|").filter { it.isNotBlank() },
    notes = notes,
    locationNotes = locationNotes,
    conferenceUrl = conferenceUrl,
    conferenceUrlNotes = conferenceUrlNotes,
    conferencePhone = conferencePhone,
    conferencePhoneNotes = conferencePhoneNotes,
    groupName = groupName,
    websiteUrl = websiteUrl,
    attendanceMode = runCatching { AttendanceMode.valueOf(attendanceMode) }.getOrDefault(AttendanceMode.IN_PERSON)
)

fun RecoveryContactEntity.toDomain(): RecoveryContact = RecoveryContact(
    id = id,
    name = name,
    role = runCatching { ContactRole.valueOf(role) }.getOrDefault(ContactRole.FRIEND),
    phoneNumber = phoneNumber,
    note = note,
    isPrimarySponsor = isPrimarySponsor,
    createdAtMillis = createdAtMillis
)

fun RecoveryContact.toEntity(): RecoveryContactEntity = RecoveryContactEntity(
    id = id,
    name = name.trim(),
    role = role.name,
    phoneNumber = phoneNumber.trim(),
    note = note.trim(),
    isPrimarySponsor = isPrimarySponsor,
    createdAtMillis = createdAtMillis
)

fun RecoveryCheckInEntity.toDomain(): RecoveryCheckIn = RecoveryCheckIn(
    id = id,
    epochDay = epochDay,
    moodLevel = runCatching { MoodLevel.valueOf(moodLevel) }.getOrDefault(MoodLevel.STEADY),
    gratitudeText = gratitudeText,
    reflectionNote = reflectionNote,
    createdAtMillis = createdAtMillis
)

fun RecoveryCheckIn.toEntity(): RecoveryCheckInEntity = RecoveryCheckInEntity(
    id = id,
    epochDay = epochDay,
    moodLevel = moodLevel.name,
    gratitudeText = gratitudeText.trim(),
    reflectionNote = reflectionNote.trim(),
    createdAtMillis = createdAtMillis
)

fun Meeting.toCachedEntity(): CachedMeetingEntity = CachedMeetingEntity(
    id = id,
    feedId = feedId,
    name = name,
    daysCsv = days.joinToString(","),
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
    typesCsv = types.joinToString("|"),
    notes = notes,
    locationNotes = locationNotes,
    conferenceUrl = conferenceUrl,
    conferenceUrlNotes = conferenceUrlNotes,
    conferencePhone = conferencePhone,
    conferencePhoneNotes = conferencePhoneNotes,
    groupName = groupName,
    websiteUrl = websiteUrl,
    attendanceMode = attendanceMode.name
)

fun Meeting.toSavedEntity(savedAtMillis: Long = System.currentTimeMillis()): SavedMeetingEntity = SavedMeetingEntity(
    id = id,
    feedId = feedId,
    name = name,
    daysCsv = days.joinToString(","),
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
    typesCsv = types.joinToString("|"),
    notes = notes,
    locationNotes = locationNotes,
    conferenceUrl = conferenceUrl,
    conferenceUrlNotes = conferenceUrlNotes,
    conferencePhone = conferencePhone,
    conferencePhoneNotes = conferencePhoneNotes,
    groupName = groupName,
    websiteUrl = websiteUrl,
    attendanceMode = attendanceMode.name,
    savedAtMillis = savedAtMillis
)

@Dao
interface MeetingDao {
    @Query("SELECT * FROM cached_meetings WHERE feedId = :feedId ORDER BY time ASC, name ASC")
    fun observeCachedMeetings(feedId: String): Flow<List<CachedMeetingEntity>>

    @Query("SELECT COUNT(*) FROM cached_meetings WHERE feedId = :feedId")
    suspend fun getCachedCount(feedId: String): Int

    @Query("DELETE FROM cached_meetings WHERE feedId = :feedId")
    suspend fun clearFeedCache(feedId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedMeetings(meetings: List<CachedMeetingEntity>)

    @Transaction
    suspend fun replaceFeedCache(feedId: String, meetings: List<CachedMeetingEntity>) {
        clearFeedCache(feedId)
        insertCachedMeetings(meetings)
    }

    @Query("SELECT * FROM saved_meetings ORDER BY savedAtMillis DESC")
    fun observeSavedMeetings(): Flow<List<SavedMeetingEntity>>

    @Query("SELECT id FROM saved_meetings")
    fun observeSavedMeetingIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMeeting(entity: SavedMeetingEntity)

    @Query("DELETE FROM saved_meetings WHERE id = :meetingId")
    suspend fun removeSavedMeeting(meetingId: String)
}

@Dao
interface RecoveryDao {
    @Query("SELECT * FROM recovery_contacts ORDER BY isPrimarySponsor DESC, createdAtMillis ASC")
    fun observeContacts(): Flow<List<RecoveryContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContact(contact: RecoveryContactEntity)

    @Query("UPDATE recovery_contacts SET isPrimarySponsor = 0 WHERE id != :keepId")
    suspend fun clearOtherPrimarySponsors(keepId: Long)

    @Query("DELETE FROM recovery_contacts WHERE id = :contactId")
    suspend fun deleteContact(contactId: Long)

    @Query("DELETE FROM recovery_contacts")
    suspend fun deleteAllContacts()

    @Query("SELECT * FROM recovery_checkins ORDER BY createdAtMillis DESC")
    fun observeCheckIns(): Flow<List<RecoveryCheckInEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkIn: RecoveryCheckInEntity)

    @Query("DELETE FROM recovery_checkins WHERE id = :checkInId")
    suspend fun deleteCheckIn(checkInId: Long)

    @Query("DELETE FROM recovery_checkins")
    suspend fun deleteAllCheckIns()
}

@Database(
    entities = [
        CachedMeetingEntity::class,
        SavedMeetingEntity::class,
        RecoveryContactEntity::class,
        RecoveryCheckInEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class ClearPathDatabase : RoomDatabase() {
    abstract fun meetingDao(): MeetingDao
    abstract fun recoveryDao(): RecoveryDao

    companion object {
        @Volatile
        private var instance: ClearPathDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recovery_contacts` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `role` TEXT NOT NULL,
                        `phoneNumber` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `isPrimarySponsor` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recovery_checkins` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `epochDay` INTEGER NOT NULL,
                        `moodLevel` TEXT NOT NULL,
                        `gratitudeText` TEXT NOT NULL,
                        `reflectionNote` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): ClearPathDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ClearPathDatabase::class.java,
                    "clearpath_cache.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
