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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val key: String, // e.g., "AYAH_1_1", "DUA_m1", "HADITH_b1"
    val itemType: String,
    val title: String,
    val arabicText: String,
    val bodyText: String,
    val reference: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_greetings")
data class SavedGreetingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val occasion: String,
    val recipientCategory: String,
    val recipientName: String,
    val senderName: String,
    val title: String,
    val arabicPhrase: String,
    val message: String,
    val languageCode: String,
    val backgroundStyle: String,
    val animationPreset: String,
    val isAiGenerated: Boolean = false,
    val sourceNote: String = "",
    val photoPath: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbih_sessions")
data class TasbihSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dhikrLabel: String,
    val arabic: String,
    val count: Int,
    val target: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_reminders")
data class CustomReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val hour: Int,
    val minute: Int,
    val repeatDaily: Boolean = true,
    val category: String = "CUSTOM",
    val targetRoute: String = "home",
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notification_logs")
data class NotificationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val category: String,
    val actionRoute: String,
    val sentAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ramadan_days")
data class RamadanDayEntity(
    @PrimaryKey val dayNumber: Int, // 1..30
    val fasted: Boolean = false,
    val taraweeh: Boolean = false,
    val quranPages: Int = 0,
    val charityNote: String = ""
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val id: Int = 1,
    val surahNumber: Int,
    val surahName: String,
    val lastAyahNumber: Int,
    val todayAyahsRead: Int = 0,
    val lastReadDate: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "memorized_names")
data class MemorizedNameEntity(
    @PrimaryKey val nameNumber: Int,
    val memorized: Boolean = true
)

@Entity(tableName = "cached_ayahs", primaryKeys = ["surahNumber", "ayahNumber"])
data class CachedAyahEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabic: String,
    val english: String,
    val swahili: String
)

@Dao
interface AppDao {
    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE `key` = :key")
    suspend fun deleteBookmark(key: String)

    // Saved Greetings
    @Query("SELECT * FROM saved_greetings ORDER BY createdAt DESC")
    fun observeSavedGreetings(): Flow<List<SavedGreetingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGreeting(greeting: SavedGreetingEntity): Long

    @Query("DELETE FROM saved_greetings WHERE id = :id")
    suspend fun deleteGreeting(id: Long)

    // Tasbih Sessions
    @Query("SELECT * FROM tasbih_sessions ORDER BY completedAt DESC LIMIT 50")
    fun observeTasbihSessions(): Flow<List<TasbihSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasbihSession(session: TasbihSessionEntity)

    // Custom Reminders
    @Query("SELECT * FROM custom_reminders ORDER BY hour ASC, minute ASC")
    fun observeReminders(): Flow<List<CustomReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: CustomReminderEntity): Long

    @Query("UPDATE custom_reminders SET enabled = :enabled WHERE id = :id")
    suspend fun setReminderEnabled(id: Long, enabled: Boolean)

    @Query("DELETE FROM custom_reminders WHERE id = :id")
    suspend fun deleteReminder(id: Long)

    // Notification Logs
    @Query("SELECT * FROM notification_logs ORDER BY sentAt DESC LIMIT 50")
    fun observeNotificationLogs(): Flow<List<NotificationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotificationLog(log: NotificationLogEntity)

    @Query("DELETE FROM notification_logs")
    suspend fun clearNotificationLogs()

    // Ramadan Tracker
    @Query("SELECT * FROM ramadan_days ORDER BY dayNumber ASC")
    fun observeRamadanDays(): Flow<List<RamadanDayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRamadanDay(day: RamadanDayEntity)

    // Reading Progress
    @Query("SELECT * FROM reading_progress WHERE id = 1")
    fun observeReadingProgress(): Flow<ReadingProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingProgress(progress: ReadingProgressEntity)

    // Memorized 99 Names
    @Query("SELECT * FROM memorized_names WHERE memorized = 1")
    fun observeMemorizedNames(): Flow<List<MemorizedNameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setNameMemorized(entity: MemorizedNameEntity)

    // Offline Cached Quran Ayahs (fetched from api.alquran.cloud)
    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    suspend fun getCachedSurahAyahs(surahNumber: Int): List<CachedAyahEntity>

    @Query("SELECT DISTINCT surahNumber FROM cached_ayahs ORDER BY surahNumber ASC")
    fun observeCachedSurahNumbers(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedAyahs(ayahs: List<CachedAyahEntity>)

    @Query(
        "SELECT * FROM cached_ayahs WHERE arabic LIKE '%' || :query || '%' " +
            "OR english LIKE '%' || :query || '%' " +
            "OR swahili LIKE '%' || :query || '%' " +
            "ORDER BY surahNumber ASC, ayahNumber ASC LIMIT 40"
    )
    suspend fun searchCachedAyahs(query: String): List<CachedAyahEntity>
}

@Database(
    entities = [
        BookmarkEntity::class,
        SavedGreetingEntity::class,
        TasbihSessionEntity::class,
        CustomReminderEntity::class,
        NotificationLogEntity::class,
        RamadanDayEntity::class,
        ReadingProgressEntity::class,
        MemorizedNameEntity::class,
        CachedAyahEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "islamic_wishes_tz.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
