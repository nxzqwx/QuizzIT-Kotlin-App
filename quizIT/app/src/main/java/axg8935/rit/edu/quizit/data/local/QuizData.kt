package axg8935.rit.edu.quizit.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(tableName = "chapters")
data class Chapter(
    @PrimaryKey val chapterId: Int,
    val title: String
)

@Entity(
    tableName = "parts",
    foreignKeys = [ForeignKey(
        entity = Chapter::class,
        parentColumns = ["chapterId"],
        childColumns = ["parentChapterId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("parentChapterId")]
)
data class Part(
    @PrimaryKey val partId: Int,
    val parentChapterId: Int,
    val title: String,
    val order: Int
)

@Entity(
    tableName = "questions",
    foreignKeys = [ForeignKey(
        entity = Part::class,
        parentColumns = ["partId"],
        childColumns = ["parentPartId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("parentPartId")]
)
data class Question(
    @PrimaryKey(autoGenerate = true) val questionId: Long = 0,
    val parentPartId: Int,
    val text: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val keyPart: String
)

@Entity(
    tableName = "chapter_progress",
    primaryKeys = ["chapterId"],
    foreignKeys = [ForeignKey(
        entity = Chapter::class,
        parentColumns = ["chapterId"],
        childColumns = ["chapterId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class ChapterProgress(
    val chapterId: Int,
    val completedParts: Set<Int> = emptySet(),
    val collectedKeyParts: Map<Int, String> = emptyMap(),
    val isChapterComplete: Boolean = false,
    val finalKey: String? = null
)

@Entity(tableName = "leaderboard")
data class LeaderboardEntry(
    @PrimaryKey(autoGenerate = true) val entryId: Long = 0,
    val score: Int,
    val timestamp: Long,
    val description: String
)

@Entity(
    tableName = "rewards",
    primaryKeys = ["chapterId"],
    foreignKeys = [ForeignKey(
        entity = Chapter::class,
        parentColumns = ["chapterId"],
        childColumns = ["chapterId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Reward(
    val chapterId: Int,
    val quote: String
)
