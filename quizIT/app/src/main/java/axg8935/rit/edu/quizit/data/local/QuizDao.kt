package axg8935.rit.edu.quizit.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<Chapter>)

    @Query("SELECT * FROM chapters ORDER BY chapterId ASC")
    fun getAllChapters(): Flow<List<Chapter>>

    @Query("SELECT * FROM chapters WHERE chapterId = :id LIMIT 1")
    suspend fun getChapterById(id: Int): Chapter?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParts(parts: List<Part>)

    @Query("SELECT * FROM parts WHERE parentChapterId = :chapterId ORDER BY `order` ASC")
    fun getPartsForChapter(chapterId: Int): Flow<List<Part>>

    @Query("SELECT COUNT(partId) FROM parts WHERE parentChapterId = :chapterId")
    suspend fun getPartCountForChapter(chapterId: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<Question>)

    @Query("SELECT * FROM questions WHERE parentPartId = :partId")
    suspend fun getQuestionsForPart(partId: Int): List<Question>

    @Upsert
    suspend fun upsertChapterProgress(progress: ChapterProgress)

    @Query("SELECT * FROM chapter_progress WHERE chapterId = :chapterId")
    fun getChapterProgress(chapterId: Int): Flow<ChapterProgress?>

    @Query("SELECT * FROM chapter_progress")
    fun getAllChapterProgress(): Flow<List<ChapterProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRewards(rewards: List<Reward>)

    @Query("SELECT * FROM rewards WHERE chapterId = :chapterId LIMIT 1")
    suspend fun getRewardForChapter(chapterId: Int): Reward?

    @Insert
    suspend fun insertLeaderboardEntry(entry: LeaderboardEntry)

    @Query("SELECT * FROM leaderboard ORDER BY score DESC, timestamp DESC")
    fun getLeaderboard(): Flow<List<LeaderboardEntry>>

    @Query("DELETE FROM leaderboard")
    suspend fun clearLeaderboard()

    @Query("SELECT * FROM parts WHERE partId = :id LIMIT 1")
    suspend fun getPartById(id: Int): Part?
}

