package com.example.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "chat_sessions")
data class ChatSessionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val model: String,
    val updatedAt: Long
)

@Entity(
    tableName = "chat_messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val role: String, // "user", "model", "system"
    val content: String,
    val modelUsed: String,
    val timestamp: Long
)

@Entity(tableName = "project_files", indices = [Index("projectId")])
data class ProjectFileEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val path: String,
    val content: String,
    val isDirectory: Boolean
)

@Dao
interface VanteDao {
    @Query("SELECT * FROM chat_sessions ORDER BY updatedAt DESC")
    fun getSessions(): Flow<List<ChatSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChatSessionEntity)

    @Query("DELETE FROM chat_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getMessagesForSession(sessionId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("SELECT * FROM project_files WHERE projectId = :projectId")
    fun getFilesForProject(projectId: String): Flow<List<ProjectFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: ProjectFileEntity)

    @Query("DELETE FROM project_files WHERE projectId = :projectId")
    suspend fun clearProjectFiles(projectId: String)
}

@Database(entities = [ChatSessionEntity::class, ChatMessageEntity::class, ProjectFileEntity::class], version = 1, exportSchema = false)
abstract class VanteDatabase : RoomDatabase() {
    abstract fun vanteDao(): VanteDao

    companion object {
        @Volatile
        private var INSTANCE: VanteDatabase? = null

        fun getDatabase(context: Context): VanteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VanteDatabase::class.java,
                    "vante_ai_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
