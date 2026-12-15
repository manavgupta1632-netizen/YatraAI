package com.yatra.ai.core.database

import androidx.room.AutoMigration
import androidx.room.ColumnInfo
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_trips")
data class SavedTripEntity(
    @PrimaryKey val id: String,
    val title: String,
    val destination: String,
    @ColumnInfo(defaultValue = "0") val completed: Boolean = false
)

@Dao
interface SavedTripDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(trip: SavedTripEntity)

    @Query("UPDATE saved_trips SET completed = :done WHERE id = :id")
    suspend fun setCompleted(id: String, done: Boolean)

    @Query("SELECT * FROM saved_trips ORDER BY title COLLATE NOCASE, id")
    fun observeAll(): Flow<List<SavedTripEntity>>
}

@Entity(tableName = "conversation_turns")
data class ChatRow(
    @PrimaryKey(autoGenerate = true) val sequence: Long = 0,
    val conversation: String,
    val question: String,
    val answer: String,
    val city: String?,
    val live: Boolean
)

@Dao
interface ChatDao {
    @Insert
    suspend fun append(row: ChatRow)

    @Query("SELECT * FROM conversation_turns ORDER BY sequence")
    suspend fun load(): List<ChatRow>
}

@Database(
    entities = [SavedTripEntity::class, ChatRow::class],
    version = 3,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3)]
)
abstract class YatraDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun savedTripDao(): SavedTripDao
}
