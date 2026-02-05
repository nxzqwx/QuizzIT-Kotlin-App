package axg8935.rit.edu.quizit.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import axg8935.rit.edu.quizit.QuizItApplication
import axg8935.rit.edu.quizit.data.local.Chapter
import axg8935.rit.edu.quizit.data.local.ChapterProgress
import axg8935.rit.edu.quizit.data.local.QuizDao
import kotlinx.coroutines.flow.*

data class ChapterListUiState(
    val chaptersWithProgress: List<Pair<Chapter, Boolean>> = emptyList(),
    val isLoading: Boolean = true
)

class ChapterViewModel(application: Application) : AndroidViewModel(application) {

    private val quizDao: QuizDao = (application as QuizItApplication).database.quizDao()

    val uiState: StateFlow<ChapterListUiState> = combine(
        quizDao.getAllChapters(),
        quizDao.getAllChapterProgress()
    ) { chapters, progresses ->
        val progressMap = progresses.associate { it.chapterId to it.isChapterComplete }
        val chaptersWithCompletion = chapters.map { chapter ->
            val isComplete = progressMap[chapter.chapterId] ?: false
            Pair(chapter, isComplete)
        }
        ChapterListUiState(chaptersWithProgress = chaptersWithCompletion, isLoading = false)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = ChapterListUiState(isLoading = true)
    )
}
