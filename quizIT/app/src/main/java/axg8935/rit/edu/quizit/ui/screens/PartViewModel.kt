package axg8935.rit.edu.quizit.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import axg8935.rit.edu.quizit.QuizItApplication
import axg8935.rit.edu.quizit.data.local.Chapter
import axg8935.rit.edu.quizit.data.local.ChapterProgress
import axg8935.rit.edu.quizit.data.local.Part
import axg8935.rit.edu.quizit.data.local.QuizDao
import axg8935.rit.edu.quizit.navigation.ARG_CHAPTER_ID
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class PartListUiState(
    val chapter: Chapter? = null,
    val parts: List<Part> = emptyList(),
    val progress: ChapterProgress? = null,
    val isLoading: Boolean = true
)

class PartViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val quizDao: QuizDao = (application as QuizItApplication).database.quizDao()

    private val chapterId: StateFlow<Int> = savedStateHandle.getStateFlow(ARG_CHAPTER_ID, -1)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<PartListUiState> = combine(
        chapterId.filter { it != -1 }.flatMapLatest { id ->
            flow { emit(quizDao.getChapterById(id)) }
        },
        chapterId.filter { it != -1 }.flatMapLatest { id ->
            quizDao.getPartsForChapter(id)
        },
        chapterId.filter { it != -1 }.flatMapLatest { id ->
            quizDao.getChapterProgress(id)
        }
    ) { chapter, partsList, chapterProgress ->
        PartListUiState(
            chapter = chapter,
            parts = partsList,
            progress = chapterProgress,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PartListUiState(isLoading = true)
    )

}
